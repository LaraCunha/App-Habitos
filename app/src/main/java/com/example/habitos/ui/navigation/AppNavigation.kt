package com.example.habitos.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitos.ui.components.IconeNavegacao
import com.example.habitos.ui.screens.HojeScreen
import com.example.habitos.ui.screens.HabitosScreen
import com.example.habitos.ui.screens.CalendarioScreen
import com.example.habitos.ui.screens.EstatisticasScreen

@Composable
fun AppNavigation() {

    var telaAtual by rememberSaveable {
        mutableStateOf("hoje")
    }

    val abas = listOf(
        "hoje" to "Hoje",
        "habitos" to "Hábitos",
        "calendario" to "Calendário",
        "estatisticas" to "Estatísticas"
    )

    Scaffold(

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        bottomBar = {

            Column {

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {

                    abas.forEach { (tela, nome) ->

                        NavigationBarItem(

                            selected = telaAtual == tela,

                            onClick = {
                                telaAtual = tela
                            },

                            icon = {
                                IconeNavegacao(
                                    tela = tela,
                                    selecionado = telaAtual == tela
                                )
                            },

                            label = {
                                Text(
                                    text = nome,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            },

                            colors = NavigationBarItemDefaults.colors(

                                selectedIconColor =
                                    MaterialTheme.colorScheme.primary,

                                selectedTextColor =
                                    MaterialTheme.colorScheme.primary,

                                indicatorColor =
                                    MaterialTheme.colorScheme.primaryContainer,

                                unselectedIconColor =
                                    MaterialTheme.colorScheme.onSurfaceVariant,

                                unselectedTextColor =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {

            when (telaAtual) {

                "hoje" -> HojeScreen()

                "habitos" -> HabitosScreen()

                "calendario" -> CalendarioScreen()

                "estatisticas" -> EstatisticasScreen()
            }
        }
    }
}