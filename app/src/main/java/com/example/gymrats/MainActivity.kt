package com.example.gymrats;


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavGraph()
        }
    }
}

@Composable
fun TelaPrincipal() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 72.dp)
    ) {
        CabecalhoGrupo()
        ListaAtividades()
    }
}

@Composable
fun CabecalhoGrupo() {
    Column {
        Text(
            text = "Tropa dos mamaco",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.pizza),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp)
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                    .background(Color(0xCC1E1E1E))
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
        Image(
            painter = painterResource(id = imagem),
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = numero, color = Color.White, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
    }
}

data class Atividade(
    val titulo: String,
    val autor: String,
    val hora: String,
    val imagem: Int,
    val dia: String
)

@Composable
fun ListaAtividades() {
    val atividades = listOf(
        Atividade("Costas + corrida", "Arthur Niwa", "10:25", R.drawable.arthur, "Hoje"),
        Atividade("Peito/tríceps/ombro", "Gabriel reded", "16:07", R.drawable.gabriel, "Ontem"),
        Atividade("Peitinho + tríceps", "Eduardo Rech", "16:01", R.drawable.eduardo, "Ontem"),
        Atividade("Peito, braço completo 👍", "Arthur Niwa", "22:10", R.drawable.arthur, "Sexta-feira, set. 12"),
        Atividade("Treinin de braço", "Eduardo rech", "11;35", R.drawable.eduardo, "Quinta-feira, set. 11"),
        Atividade("Treino de gambitos", "Eduardo rech", "22;15", R.drawable.eduardo, "Quarta-feira, set. 10"),
        Atividade("Costas e biceps", "Arthur Niwa", "13:12", R.drawable.arthur, "Terça-feira, set. 09"),
    )

    val atividadesPorDia = atividades.groupBy { it.dia }

    LazyColumn {
        atividadesPorDia.forEach { (dia, lista) ->
            item {
                Text(
                    text = dia,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(lista) { atividade ->
                AtividadeCard(atividade)
            }
        }
    }
}

@Composable
fun AtividadeCard(atividade: Atividade) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E2E2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = atividade.imagem),
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(atividade.titulo, color = Color.White)
                Text(atividade.autor, color = Color.LightGray)
            }
            Text(atividade.hora, color = Color.LightGray)
        }
    }
}
