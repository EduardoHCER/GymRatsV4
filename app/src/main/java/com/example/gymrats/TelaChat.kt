package com.example.gymrats;

import android.view.Surface
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import com.example.gymrats.R // Adicionado import para R

data class MensagemChat(
    val autor: String,
    val texto: String,
    val imagemPerfil: Int,
    val isResponse: Boolean = false
)

@Composable
fun TelaChat(navVoltar: () -> Unit, abrirDetalhes: () -> Unit) {
    val contexto = LocalContext.current
    var texto by remember { mutableStateOf("") }

    val mensagens = remember {
        mutableStateListOf(
            MensagemChat("Gabriel reded", "Não se preocupe", R.drawable.gabriel),
            MensagemChat("Gabriel reded", "Nada", R.drawable.gabriel, isResponse = true),
            MensagemChat("Arthur Niwa", "O fds aí da pra dale um", R.drawable.arthur),
            MensagemChat("Arthur Niwa", "Aio", R.drawable.arthur, isResponse = true),
            MensagemChat("Gabriel reded", "Te esperando", R.drawable.gabriel),
            MensagemChat("Gabriel reded", "Não fode kakkaakkaka", R.drawable.gabriel, isResponse = true),
            MensagemChat("Arthur Niwa", "To blindado mano", R.drawable.arthur),
            MensagemChat("Arthur Niwa", "Alakkakakakakak", R.drawable.arthur, isResponse = true),
            MensagemChat("Gabriel reded", "Mee too", R.drawable.gabriel),
            MensagemChat("Arthur Niwa", "Mete kcal pra dentro", R.drawable.arthur),
            MensagemChat("Gabriel reded", "Não se preocupe", R.drawable.gabriel)

        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 16.dp)
    ) {
        // Cabeçalho do Chat
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "<",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                "Tropa dos mamaco",
                color = Color.White,
                fontWeight = FontWeight.W600,
                fontSize = 18.sp
            )
            Text(
                "⋮",
                color = Color.White,
                fontSize = 18.sp
            )
        }

        // Lista de mensagens
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(mensagens) { mensagem ->
                Column {
                    if (!mensagem.isResponse) {
                        Text(
                            text = mensagem.autor,
                            color = Color.Gray,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(start = 48.dp, bottom = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        if (!mensagem.isResponse) {
                            Image(
                                painter = painterResource(id = mensagem.imagemPerfil),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                        } else {
                            Spacer(modifier = Modifier.width(44.dp))
                        }

                        Surface(
                            color = Color(0xFF2A2A2A),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.wrapContentWidth()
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
        }

        // Campo de input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                color = Color(0xFF2A2A2A),
                shape = CircleShape
            ) {
                IconButton(
                    onClick = { },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.image),
                        contentDescription = "Anexar imagem",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            TextField(
                value = texto,
                onValueChange = { texto = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        "Digite uma mensagem...",
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF2A2A2A),
                    focusedTextColor = Color.White,
                    unfocusedContainerColor = Color(0xFF2A2A2A),
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                modifier = Modifier.size(38.dp),
                color = Color(0xFFE63946),
                shape = CircleShape
            ) {
                IconButton(
                    onClick = {
                        if (texto.isNotBlank()) {
                            mensagens.add(MensagemChat("Você", texto, R.drawable.eduardo))
                            Toast.makeText(contexto, "Mensagem enviada", Toast.LENGTH_SHORT).show()
                            texto = ""
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.enviar),
                        contentDescription = "Enviar",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}