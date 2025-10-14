package App.GymRats

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "mensagens")
data class MensagemChat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val autor: String,
    val texto: String,
    val dataHora: Long = System.currentTimeMillis()
)

@Dao
interface MensagemDao {
    @Query("SELECT * FROM mensagens ORDER BY dataHora ASC")
    fun getTodasMensagens(): Flow<List<MensagemChat>>

    @Insert
    suspend fun insert(mensagem: MensagemChat)

    @Update
    suspend fun update(mensagem: MensagemChat)

    @Delete
    suspend fun delete(mensagem: MensagemChat)
}

@Database(entities = [MensagemChat::class], version = 1)
abstract class ChatDatabase : RoomDatabase() {

    abstract fun mensagemDao(): MensagemDao


    private class ChatDatabaseCallback(
        private val scope: CoroutineScope,
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            scope.launch {
                val dao = getDatabase(context).mensagemDao()
                dao.insert(MensagemChat(autor = "Gabriel reded", texto = "Não se preocupe"))
                dao.insert(MensagemChat(autor = "Arthur Niwa", texto = "O fds aí da pra dale um"))
                dao.insert(MensagemChat(autor = "Gabriel reded", texto = "Te esperando"))
                dao.insert(MensagemChat(autor = "Arthur Niwa", texto = "To blindado mano"))
            }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ChatDatabase? = null

        fun getDatabase(context: Context): ChatDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChatDatabase::class.java,
                    "gymrats_chat_database"
                )

                    .addCallback(ChatDatabaseCallback(CoroutineScope(Dispatchers.IO), context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}