package com.example.habitos.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

enum class TipoAcaoHabito {
    EDITAR,
    EXCLUIR
}

@Composable
fun AcaoHabito(
    tipo: TipoAcaoHabito,
    aoClicar: () -> Unit
) {

    val cor = when (tipo) {

        TipoAcaoHabito.EDITAR ->
            MaterialTheme.colorScheme.primary

        TipoAcaoHabito.EXCLUIR ->
            MaterialTheme.colorScheme.error
    }

    IconButton(

        onClick = aoClicar,

        modifier = Modifier
            .size(48.dp)
            .semantics {

                contentDescription = if (tipo == TipoAcaoHabito.EDITAR) {
                    "Editar hábito"
                } else {
                    "Excluir hábito"
                }
            }

    ) {

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(cor.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {

            Canvas(
                modifier = Modifier.size(18.dp)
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

                when (tipo) {

                    TipoAcaoHabito.EDITAR -> {

                        val lapis = Path().apply {

                            moveTo(4f * u, 16f * u)
                            lineTo(15f * u, 5f * u)
                            lineTo(19f * u, 9f * u)
                            lineTo(8f * u, 20f * u)
                            lineTo(3f * u, 21f * u)

                            close()
                        }

                        drawPath(
                            path = lapis,
                            color = cor,
                            style = Stroke(
                                width = espessura,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        linha(12.5f, 7.5f, 16.5f, 11.5f)
                    }

                    TipoAcaoHabito.EXCLUIR -> {

                        drawRoundRect(
                            color = cor,
                            topLeft = ponto(6f, 7f),
                            size = Size(12f * u, 14f * u),
                            cornerRadius = CornerRadius(2f * u),
                            style = Stroke(espessura)
                        )

                        linha(3f, 7f, 21f, 7f)
                        linha(9f, 3f, 15f, 3f)
                        linha(9f, 3f, 9f, 7f)
                        linha(15f, 3f, 15f, 7f)
                        linha(10f, 10f, 10f, 17f)
                        linha(14f, 10f, 14f, 17f)
                    }
                }
            }
        }
    }
}