package com.example.GymRats


import App.GymRats.TelaChat
import App.GymRats.TelaDeRanking
import App.GymRats.TelaDetalhes
import App.GymRats.TelaPrincipal
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.*



@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val currentBackStack = navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack.value?.destination?.route

    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            BottomBar(
                selected = currentRoute,
                onMain = { navController.navigate("main") { popUpTo("main") { inclusive = true } } },
                onDetalhes = { navController.navigate("detalhes") { popUpTo("main") } },
                onRanking = { navController.navigate("ranking") { popUpTo("main") } },
                onChat = { navController.navigate("chat") { popUpTo("main") } }
            )
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "main",
            modifier = Modifier.padding(padding)
        ) {
            composable("main") { TelaPrincipal() }
            composable(route = "detalhes") { TelaDetalhes({ navController.popBackStack() }) }
            composable("ranking") { TelaDeRanking() }
            composable("chat") { TelaChat(navVoltar = { navController.popBackStack() }, abrirDetalhes = { navController.navigate("detalhes") }) }
        }
    }
}

@Composable
fun BottomBar(
    selected: String?,
    onMain: () -> Unit,
    onDetalhes: () -> Unit,
    onRanking: () -> Unit,
    onChat: () -> Unit
) {
    NavigationBar(containerColor = Color.Black, contentColor = Color.White) {
        NavigationBarItem(
            selected = selected == "main",
            onClick = onMain,
            icon = {},
            label = { Text("Início") }
        )
        NavigationBarItem(
            selected = selected == "detalhes",
            onClick = onDetalhes,
            icon = {},
            label = { Text("Detalhes") }
        )
        NavigationBarItem(
            selected = selected == "ranking",
            onClick = onRanking,
            icon = {},
            label = { Text("Classificações") }
        )
        NavigationBarItem(
            selected = selected == "chat",
            onClick = onChat,
            icon = {},
            label = { Text("Bate-papo") }
        )
    }
}