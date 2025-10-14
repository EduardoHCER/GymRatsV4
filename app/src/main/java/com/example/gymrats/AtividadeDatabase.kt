package App.GymRats

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "atividades")
data class Atividade(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val autor: String,
    val imagem: Int,
    val dataHora: Long = System.currentTimeMillis()
)

@Dao
interface AtividadeDao {
    @Query("SELECT * FROM atividades ORDER BY dataHora DESC")
    fun getTodasAtividades(): Flow<List<Atividade>>

    @Insert
    suspend fun insert(atividade: Atividade)

    @Update
    suspend fun update(atividade: Atividade)

    @Delete
    suspend fun delete(atividade: Atividade)
}

@Database(entities = [Atividade::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun atividadeDao(): AtividadeDao

    // CRIAÇÃO DE UMA CLASSE DE CALLBACK SEPARADA E CORRIGIDA
    private class AppDatabaseCallback(
        private val scope: CoroutineScope,
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Usamos o 'scope' para garantir que a coroutine não seja perdida
            scope.launch {
                // Chamamos o getDatabase novamente de forma segura para obter o DAO
                val dao = getDatabase(context).atividadeDao()
                dao.insert(Atividade(titulo = "Costas + corrida", autor = "Arthur Niwa", imagem = R.drawable.arthur, dataHora = System.currentTimeMillis() - 1000 * 60 * 60 * 12))
                dao.insert(Atividade(titulo = "Peito/tríceps/ombro", autor = "Gabriel reded", imagem = R.drawable.gabriel, dataHora = System.currentTimeMillis() - 1000 * 60 * 60 * 24 * 1))
                dao.insert(Atividade(titulo = "Peitinho + tríceps", autor = "Eduardo Rech", imagem = R.drawable.eduardo, dataHora = System.currentTimeMillis() - 1000 * 60 * 60 * 24 * 1 - 60000))
                dao.insert(Atividade(titulo = "Treino de gambitos", autor = "Eduardo Rech", imagem = R.drawable.eduardo, dataHora = System.currentTimeMillis() - 1000 * 60 * 60 * 24 * 3))
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gymrats_database"
                )
                    // USAMOS NOSSO NOVO CALLBACK AQUI
                    .addCallback(AppDatabaseCallback(CoroutineScope(Dispatchers.IO), context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}