package App.GymRats

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavGraph()
        }
    }
}


data class EditState(
    val show: Boolean = false,
    val atividade: Atividade? = null
)


@Composable
fun TelaPrincipal() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).atividadeDao() }
    val coroutineScope = rememberCoroutineScope()

    val atividades by dao.getTodasAtividades().collectAsState(initial = emptyList())

    var showAddDialog by remember { mutableStateOf(false) }

    var editState by remember { mutableStateOf(EditState()) }


    if (showAddDialog) {
        AdicionarAtividadeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { titulo ->
                val novaAtividade = Atividade(titulo = titulo, autor = "Arthur Niwa", imagem = R.drawable.arthur)
                coroutineScope.launch { dao.insert(novaAtividade) }
                showAddDialog = false
            }
        )
    }


    if (editState.show && editState.atividade != null) {
        EditarAtividadeDialog(
            atividade = editState.atividade!!,
            onDismiss = { editState = EditState(show = false) },
            onConfirm = { atividadeAtualizada ->
                coroutineScope.launch { dao.update(atividadeAtualizada) }
                editState = EditState(show = false)
            }
        )
    }


    Scaffold(
        containerColor = Color.Black,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFFE63946)) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar Atividade", tint = Color.White)
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            CabecalhoGrupo()
            ListaAtividades(
                atividades = atividades,
                onDelete = { atividade -> coroutineScope.launch { dao.delete(atividade) } },

                onEdit = { atividade -> editState = EditState(show = true, atividade = atividade) }

            )
        }
    }
}

@Composable
fun AdicionarAtividadeDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova Atividade") },
        text = { TextField(value = text, onValueChange = { text = it }, label = { Text("Ex: Peito e Tríceps") }) },
        confirmButton = {
            Button(onClick = { if (text.isNotBlank()) onConfirm(text) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63946))) { Text("Salvar") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}


@Composable
fun EditarAtividadeDialog(atividade: Atividade, onDismiss: () -> Unit, onConfirm: (Atividade) -> Unit) {
    var text by remember { mutableStateOf(atividade.titulo) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Atividade") },
        text = { TextField(value = text, onValueChange = { text = it }, label = { Text("Descrição") }) },
        confirmButton = {
            Button(onClick = { if (text.isNotBlank()) onConfirm(atividade.copy(titulo = text)) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63946))) { Text("Salvar") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun CabecalhoGrupo() {
    Column {
        Text(text = "Tropa dos mamaco", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(painter = painterResource(id = R.drawable.pizza), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)).padding(horizontal = 16.dp))
            Row(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)).background(Color(0xCC1E1E1E)).padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                MiniPlacarItem(R.drawable.arthur, "19", "Arthur")
                MiniPlacarItem(R.drawable.eduardo, "3", "Eduardo")
                MiniPlacarItem(R.drawable.gabriel, "7", "Gabriel")
            }
        }
    }
}

@Composable
fun MiniPlacarItem(imagem: Int, numero: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painter = painterResource(id = imagem), contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = numero, color = Color.White, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    }
}


fun formatarData(timestamp: Long): String {
    val sdf = SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("pt", "BR"))
    return sdf.format(Date(timestamp)).replaceFirstChar { it.uppercase() }
}
fun formatarHora(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}


@Composable
fun ListaAtividades(atividades: List<Atividade>, onDelete: (Atividade) -> Unit, onEdit: (Atividade) -> Unit) {
    val atividadesPorDia = atividades.groupBy { formatarData(it.dataHora) }
    LazyColumn(modifier = Modifier.padding(bottom = 72.dp)) {
        atividadesPorDia.forEach { (dia, lista) ->
            item {
                Text(text = dia, color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            items(lista, key = { it.id }) { atividade ->
                AtividadeCard(
                    atividade = atividade,
                    onDelete = { onDelete(atividade) },
                    onEdit = { onEdit(atividade) }
                )
            }
        }
    }
}


@Composable
fun AtividadeCard(atividade: Atividade, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onEdit() }, // Adiciona o clique para editar
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = atividade.imagem), contentDescription = null, modifier = Modifier.size(44.dp).clip(CircleShape))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(atividade.titulo, color = Color.White)
                Text(atividade.autor, color = Color.LightGray)
            }
            Text(formatarHora(atividade.dataHora), color = Color.LightGray)
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Apagar", tint = Color.Gray)
            }
        }
    }
}