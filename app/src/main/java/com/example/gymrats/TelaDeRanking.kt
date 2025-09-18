package App.gymrats

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.gymrats.R

class RankingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TelaDeRanking()
        }
    }
}

data class Classificacao(val img: Int, val nome: String, val descricao: String, val posicao: String)

@Composable
fun TelaDeRanking() {
    val contexto = LocalContext.current
    var abaSelecionada by remember { mutableStateOf("Semana") }

    val classificacoes = listOf(
        Classificacao(R.drawable.gabriel, "Gabriel reded", "2 dias ativo", "1º"),
        Classificacao(R.drawable.arthur, "Arthur Niwa", "1 dias ativo", "2º"),
        Classificacao(R.drawable.eduardo, "Eduardo Rech", "1 dias ativo", "2º")
    )

    val vitorias = listOf(
        Classificacao(R.drawable.arthur, "Arthur Niwa", "4 vitórias semanais", "1º"),
        Classificacao(R.drawable.gabriel, "Gabriel reded", "2 vitórias semanais", "2º"),
        Classificacao(R.drawable.eduardo, "Eduardo Rech", "0 vitórias semanais", "3º")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("<", color = Color.White, fontSize = 18.sp)
            Text("", color = Color.White)
            Text("", color = Color.White)
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Título
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Tropa dos mamaco", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("setembro 15 - setembro 21", color = Color.Gray, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Abas
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Semana", "Mês", "Ano", "Todas").forEach { aba ->
                Button(
                    onClick = { abaSelecionada = aba },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (abaSelecionada == aba) Color(0xFFE63946) else Color.Transparent
                    )
                ) {
                    Text(aba, color = if (abaSelecionada == aba) Color.White else Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            // Classificações
            item {
                Text("Classificações", color = Color.Gray, fontSize = 16.sp)
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        classificacoes.forEach { item ->
                            ItemRanking(item)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Todas as classificações", color = Color.White)
                            Text(">", color = Color.Gray)
                        }
                    }
                }
            }

            // Vitórias
            item {
                Text("Vitórias", color = Color.Gray, fontSize = 16.sp)
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        vitorias.forEach { item ->
                            ItemRanking(item)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Todas as vitórias", color = Color.White)
                            Text(">", color = Color.Gray)
                        }
                    }
                }
            }

            // Estatísticas
            item {
                Text("Estatísticas do grupo", color = Color.Gray, fontSize = 16.sp)
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2A2A))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row {
                            Text("📊", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("4", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Check-ins totais", color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row {
                            Text("📅", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("2", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Dias ativos do grupo", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemRanking(item: Classificacao) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = item.img),
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(item.nome, color = Color.White, fontWeight = FontWeight.Medium)
                Text(item.descricao, color = Color.Gray, fontSize = 14.sp)
            }
        }
        Text(item.posicao, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
