package App.GymRats

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch


data class DialogState(
    val show: Boolean = false,
    val mensagem: MensagemChat? = null
)

@Composable
fun TelaChat(navVoltar: () -> Unit, abrirDetalhes: () -> Unit) {

    val context = LocalContext.current
    val dao = remember { ChatDatabase.getDatabase(context).mensagemDao() }
    val coroutineScope = rememberCoroutineScope()


    val mensagens by dao.getTodasMensagens().collectAsState(initial = emptyList())


    var textoInput by remember { mutableStateOf("") }
    var editDialogState by remember { mutableStateOf(DialogState()) }


    if (editDialogState.show && editDialogState.mensagem != null) {
        EditDeleteDialog(
            mensagem = editDialogState.mensagem!!,
            onDismiss = { editDialogState = DialogState(show = false) },
            onEdit = { mensagemAtualizada ->
                coroutineScope.launch { dao.update(mensagemAtualizada) }
                editDialogState = DialogState(show = false)
            },
            onDelete = { mensagemParaApagar ->
                coroutineScope.launch { dao.delete(mensagemParaApagar) }
                editDialogState = DialogState(show = false)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = navVoltar) {
                Text("<", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
            Text("Tropa dos mamaco", color = Color.White, fontWeight = FontWeight.W600, fontSize = 18.sp)
            IconButton(onClick = abrirDetalhes) {
                Text("⋮", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }


        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(mensagens, key = { it.id }) { mensagem ->
                MensagemItem(
                    mensagem = mensagem,
                    onLongClick = {
                        // Ao segurar uma mensagem, abrimos o dialog de editar/apagar
                        editDialogState = DialogState(show = true, mensagem = mensagem)
                    }
                )
            }
        }


        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = textoInput,
                onValueChange = { textoInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Digite uma mensagem...", color = Color.Gray, fontSize = 16.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF2A2A2A),
                    unfocusedContainerColor = Color(0xFF2A2A2A),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))


            Button(
                onClick = {
                    if (textoInput.isNotBlank()) {
                        val novaMensagem = MensagemChat(
                            autor = "Eduardo Rech", // Fixo por simplicidade
                            texto = textoInput
                        )
                        coroutineScope.launch { dao.insert(novaMensagem) }
                        textoInput = ""
                    }
                },
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63946))
            ) {
                Icon(painter = painterResource(id = R.drawable.enviar), contentDescription = "Enviar", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MensagemItem(mensagem: MensagemChat, onLongClick: () -> Unit) {

    val profileImage = when (mensagem.autor) {
        "Arthur Niwa" -> R.drawable.arthur
        "Gabriel reded" -> R.drawable.gabriel
        else -> R.drawable.eduardo
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Image(
            painter = painterResource(id = profileImage),
            contentDescription = null,
            modifier = Modifier.size(32.dp).clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = mensagem.autor,
                color = Color.Gray,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
            Surface(
                color = Color(0xFF2A2A2A),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.combinedClickable(
                    onClick = {},
                    onLongClick = onLongClick
                )
            ) {
                Text(
                    text = mensagem.texto,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun EditDeleteDialog(
    mensagem: MensagemChat,
    onDismiss: () -> Unit,
    onEdit: (MensagemChat) -> Unit,
    onDelete: (MensagemChat) -> Unit
) {
    var editText by remember { mutableStateOf(mensagem.texto) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("O que deseja fazer?") },
        text = {

            TextField(
                value = editText,
                onValueChange = { editText = it },
                label = { Text("Editar mensagem") }
            )
        },
        confirmButton = {
            Row {

                Button(
                    onClick = { onDelete(mensagem) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                ) {
                    Text("Apagar")
                }
                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { onEdit(mensagem.copy(texto = editText)) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63946))
                ) {
                    Text("Salvar")
                }
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}