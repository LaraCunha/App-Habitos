package com.example.habitos.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitos.ui.viewmodel.PontoFrequencia
import java.util.Locale
import androidx.compose.foundation.BorderStroke

@Composable
fun GraficoFrequencia(
    pontos: List<PontoFrequencia>,
    cor: String
) {

    val corGrafico = corHabito(cor)

    var indiceSelecionado by remember(pontos) {
        mutableStateOf<Int?>(null)
    }

    val selecionado = indiceSelecionado?.let {
        pontos.getOrNull(it)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                // Eixo vertical
                Column(
                    modifier = Modifier
                        .width(36.dp)
                        .height(120.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {

                    Text("100%", fontSize = 10.sp)
                    Text("50%", fontSize = 10.sp)
                    Text("0%", fontSize = 10.sp)
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {

                        // Linhas horizontais de referência
                        Column(
                            modifier = Modifier.matchParentSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {

                            repeat(3) {
                                HorizontalDivider(
                                    color = MaterialTheme
                                        .colorScheme
                                        .outlineVariant
                                )
                            }
                        }

                        // Barras do gráfico
                        Row(
                            modifier = Modifier.matchParentSize(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {

                            pontos.forEachIndexed { indice, ponto ->

                                val percentual =
                                    ponto.percentual?.coerceIn(0f, 100f)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable {
                                            indiceSelecionado = indice
                                        },
                                    contentAlignment = Alignment.BottomCenter
                                ) {

                                    if (percentual != null) {

                                        val altura = if (percentual == 0f) {
                                            2.dp
                                        } else {
                                            (120 * percentual / 100).dp
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.8f)
                                                .height(altura)
                                                .clip(
                                                    RoundedCornerShape(
                                                        topStart = 4.dp,
                                                        topEnd = 4.dp
                                                    )
                                                )
                                                .background(
                                                    corGrafico.copy(
                                                        alpha = if (
                                                            indiceSelecionado == null ||
                                                            indiceSelecionado == indice
                                                        ) {
                                                            1f
                                                        } else {
                                                            0.5f
                                                        }
                                                    )
                                                )
                                        )

                                    } else {

                                        Text(
                                            text = "—",
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Rótulos do eixo horizontal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {

                        pontos.forEachIndexed { indice, ponto ->

                            Text(
                                text = ponto.rotulo,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        indiceSelecionado = indice
                                    },
                                textAlign = TextAlign.Center,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Detalhes da barra selecionada
            if (selecionado != null) {

                Text(
                    text = "${selecionado.rotulo}: " +
                            formatarPercentual(selecionado.percentual),
                    style = MaterialTheme.typography.titleMedium
                )

                if (selecionado.previstos > 0) {

                    Text(
                        "${selecionado.concluidos} de " +
                                "${selecionado.previstos} dias concluídos"
                    )

                } else {
                    Text("Nenhum dia programado no período.")
                }

            } else {

                Text(
                    text = "Toque em uma barra para ver os detalhes.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// Formatar percentual para exibição
fun formatarPercentual(valor: Float?): String {

    return if (valor == null) {
        "—"
    } else {
        String.format(
            Locale.forLanguageTag("pt-BR"),
            "%.1f%%",
            valor
        )
    }
}