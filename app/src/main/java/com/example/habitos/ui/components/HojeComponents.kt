package com.example.habitos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitos.ui.viewmodel.HabitoComProgresso
import kotlin.math.roundToInt

// Card circular de progresso geral
@Composable
fun ResumoHoje(
    total: Int,
    concluidos: Int
) {

    val progresso = if (total > 0) {
        (concluidos.toFloat() / total).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer
                    )
                )
            )
            .padding(22.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = "Progresso de hoje",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "$concluidos de $total",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Hábitos concluídos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    progress = { progresso },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary
                        .copy(alpha = 0.15f),
                    strokeWidth = 8.dp,
                    strokeCap = StrokeCap.Round
                )

                Text(
                    text = "${(progresso * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// Card individual de hábito
@Composable
fun CardHabitoHoje(
    item: HabitoComProgresso,
    ocupado: Boolean,
    aoMarcar: (Boolean) -> Unit,
    aoRegistrar: () -> Unit
) {

    val habito = item.habito
    val cor = corHabito(habito.cor)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                HabitoIcone(
                    cor = habito.cor,
                    icone = habito.icone
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {

                    Text(
                        text = habito.nome,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (habito.tipo == "SIMPLES") {

                            if (item.concluido) {
                                "Concluído"
                            } else {
                                "Pendente"
                            }

                        } else {

                            "${formatarValor(item.quantidade)} de " +
                                    "${formatarValor(habito.meta)} " +
                                    "${habito.unidade}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (habito.tipo == "SIMPLES") {

                    // Checkbox circular personalizado
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .toggleable(
                                value = item.concluido,
                                enabled = !ocupado,
                                role = Role.Checkbox,
                                onValueChange = aoMarcar
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (item.concluido) {
                                        cor
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (item.concluido) {
                                        cor
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            if (item.concluido) {

                                Text(
                                    text = "✓",
                                    fontSize = 18.sp,
                                    color = if (cor.luminance() > 0.179f) {
                                        Color.Black
                                    } else {
                                        Color.White
                                    }
                                )
                            }
                        }
                    }

                } else {

                    OutlinedButton(
                        enabled = !ocupado,
                        onClick = aoRegistrar,
                        border = BorderStroke(
                            1.dp,
                            cor.copy(alpha = 0.6f)
                        ),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                    ) {

                        Text(
                            text = if (item.concluido) {
                                "Atualizar"
                            } else {
                                "Registrar"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Barra de progresso quantitativo
            if (habito.tipo == "QUANTITATIVO") {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(cor.copy(alpha = 0.15f))
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(item.progresso)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(cor)
                    )
                }
            }
        }
    }
}

private fun formatarValor(valor: Double): String {

    return valor.toString()
        .removeSuffix(".0")
        .replace('.', ',')
}