package com.example.habitos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Converter a cor hexadecimal do banco para o Compose
fun corHabito(hex: String): Color {

    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: IllegalArgumentException) {
        Color(0xFF6F42C1)
    }
}

// Ícone personalizado exibido nos cards
@Composable
fun HabitoIcone(
    cor: String,
    icone: String
) {

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(corHabito(cor).copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = icone,
            fontSize = 25.sp
        )
    }
}

// Seletor de cores e ícones
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeletorVisualHabito(
    cor: String,
    icone: String,
    aoSelecionarCor: (String) -> Unit,
    aoSelecionarIcone: (String) -> Unit
) {

    val cores = listOf(
        "Roxo" to "#915AC5",
        "Rosa" to "#D75B94",
        "Azul" to "#5A92CA",
        "Verde" to "#5AAB87",
        "Laranja" to "#E0A14E",
        "Vermelho" to "#D86969",
        "Turquesa" to "#419B9D",
        "Cinza" to "#788296"
    )

    val icones = listOf(
        "✨", "📚", "💧", "🧘",
        "🏃", "🎨", "📝", "🛏️",
        "🌱", "🎧", "☕", "🌙",
        "💻", "🧹", "💪", "🦋"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Cor",
            style = MaterialTheme.typography.titleSmall
        )

        FlowRow(
            maxItemsInEachRow = 4,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            cores.forEach { (nome, hex) ->

                val selecionada = cor.equals(hex, ignoreCase = true)

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .selectable(
                            selected = selecionada,
                            role = Role.RadioButton,
                            onClick = { aoSelecionarCor(hex) }
                        )
                        .semantics {
                            contentDescription = nome
                        },
                    contentAlignment = Alignment.Center
                ) {

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(corHabito(hex)),
                        contentAlignment = Alignment.Center
                    ) {

                        if (selecionada) {
                            Text(
                                text = "✓",
                                color = Color.White,
                                fontSize = 20.sp
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Ícone",
            style = MaterialTheme.typography.titleSmall
        )

        FlowRow(
            maxItemsInEachRow = 4,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            icones.forEach { emoji ->

                FilterChip(
                    selected = icone == emoji,
                    onClick = {
                        aoSelecionarIcone(emoji)
                    },
                    label = {
                        Text(
                            text = emoji,
                            fontSize = 20.sp
                        )
                    }
                )
            }
        }

        // Prévia da personalização
        HabitoIcone(cor = cor, icone = icone)
    }
}