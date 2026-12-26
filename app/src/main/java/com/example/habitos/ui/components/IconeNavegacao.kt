package com.example.habitos.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun IconeNavegacao(
    tela: String,
    selecionado: Boolean
) {

    val cor = if (selecionado) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {

        val u = size.minDimension / 24f
        val espessura = 1.8f * u

        fun ponto(x: Float, y: Float) =
            Offset(x * u, y * u)

        fun linha(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float
        ) {

            drawLine(
                color = cor,
                start = ponto(x1, y1),
                end = ponto(x2, y2),
                strokeWidth = espessura,
                cap = StrokeCap.Round
            )
        }

        when (tela) {

            "hoje" -> {

                drawCircle(
                    color = cor,
                    radius = 9f * u,
                    center = ponto(12f, 12f),
                    style = Stroke(espessura)
                )

                linha(7.5f, 12f, 10.5f, 15f)
                linha(10.5f, 15f, 16.5f, 9f)
            }

            "habitos" -> {

                linha(9f, 5f, 21f, 5f)
                linha(9f, 12f, 21f, 12f)
                linha(9f, 19f, 21f, 19f)

                linha(3f, 5f, 4.5f, 6.5f)
                linha(4.5f, 6.5f, 6.5f, 3.5f)

                linha(3f, 12f, 4.5f, 13.5f)
                linha(4.5f, 13.5f, 6.5f, 10.5f)

                linha(3f, 19f, 4.5f, 20.5f)
                linha(4.5f, 20.5f, 6.5f, 17.5f)
            }

            "calendario" -> {

                drawRoundRect(
                    color = cor,
                    topLeft = ponto(3f, 5f),
                    size = Size(18f * u, 16f * u),
                    cornerRadius = CornerRadius(3f * u),
                    style = Stroke(espessura)
                )

                linha(7f, 3f, 7f, 7f)
                linha(17f, 3f, 17f, 7f)

                linha(3f, 10f, 21f, 10f)

                drawCircle(
                    color = cor,
                    radius = 1.4f * u,
                    center = ponto(9f, 15f)
                )

                drawCircle(
                    color = cor,
                    radius = 1.4f * u,
                    center = ponto(15f, 15f)
                )
            }

            "estatisticas" -> {

                linha(4f, 20f, 21f, 20f)
                linha(4f, 4f, 4f, 20f)

                linha(9f, 15f, 9f, 20f)
                linha(14f, 10f, 14f, 20f)
                linha(19f, 5f, 19f, 20f)
            }
        }
    }
}