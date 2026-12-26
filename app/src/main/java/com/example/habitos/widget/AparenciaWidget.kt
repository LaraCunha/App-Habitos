package com.example.habitos.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.background
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.size
import com.example.habitos.data.entity.Habito
import java.util.Locale

@Composable
internal fun ConteudoWidgetMinimalista(
    habito: Habito?,
    previsto: Boolean,
    concluido: Boolean
) {
    val imagem = remember(
        habito?.nome,
        habito?.icone,
        habito?.cor,
        concluido
    ) {
        criarImagemHabito(habito, concluido)
    }

    val descricao = (habito?.nome ?: "Hábito") + ": " + when {
        concluido -> "Concluído"
        previsto -> "Pendente"
        else -> "Indisponível hoje"
    }

    var modifier = GlanceModifier.size(60.dp)

    if (habito != null && previsto) {
        modifier = modifier.clickable(
            acaoHabitoWidget(habito)
        )
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Image(
            provider = ImageProvider(imagem),
            contentDescription = descricao,
            modifier = modifier
        )
    }
}

// Desenho do quadradinho
private fun criarImagemHabito(
    habito: Habito?,
    concluido: Boolean
): Bitmap {

    val corOriginal = runCatching {
        AndroidColor.parseColor(habito?.cor ?: "#9567C5")
    }.getOrDefault(AndroidColor.rgb(149, 103, 197))

    val cor = AndroidColor.rgb(
        AndroidColor.red(corOriginal),
        AndroidColor.green(corOriginal),
        AndroidColor.blue(corOriginal)
    )

    val fundo = if (concluido) {
        cor
    } else {
        ColorUtils.blendARGB(AndroidColor.WHITE, cor, 0.10f)
    }

    val corIcone = when {
        !concluido -> cor

        ColorUtils.calculateContrast(
            AndroidColor.WHITE,
            cor
        ) >= 3.0 -> AndroidColor.WHITE

        else -> AndroidColor.parseColor("#30233F")
    }

    val bitmap = Bitmap.createBitmap(
        192, 192, Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)
    canvas.scale(3f, 3f)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fundo
        style = Paint.Style.FILL
    }

    canvas.drawRoundRect(
        1f, 1f, 63f, 63f,
        17f, 17f, paint
    )

    // Contorno quando incompleto
    if (!concluido) {
        paint.color = cor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f

        canvas.drawRoundRect(
            1.5f, 1.5f, 62.5f, 62.5f,
            16.5f, 16.5f, paint
        )
    }

    // Centralização do ícone
    canvas.translate(16f, 16f)
    canvas.scale(32f / 24f, 32f / 24f)

    paint.color = corIcone
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1.8f
    paint.strokeCap = Paint.Cap.ROUND
    paint.strokeJoin = Paint.Join.ROUND

    val referencia = (
            habito?.nome.orEmpty() + " " +
                    habito?.icone.orEmpty()
            ).lowercase(Locale.ROOT)

    desenharIcone(canvas, referencia, paint)

    return bitmap
}

// Ícones minimalistas
private fun desenharIcone(
    canvas: Canvas,
    nome: String,
    paint: Paint
) {
    when {

        // Academia: halter
        nome.contains("academia") ||
                nome.contains("treino") ||
                nome.contains("🏃") ||
                nome.contains("🏋") -> {

            canvas.drawRoundRect(
                4f, 6f, 8f, 18f,
                1.5f, 1.5f, paint
            )

            canvas.drawRoundRect(
                16f, 6f, 20f, 18f,
                1.5f, 1.5f, paint
            )

            canvas.drawLine(8f, 12f, 16f, 12f, paint)
            canvas.drawLine(2f, 12f, 4f, 12f, paint)
            canvas.drawLine(20f, 12f, 22f, 12f, paint)
        }

        // Leitura: livro aberto
        nome.contains("ler") ||
                nome.contains("leitura") ||
                nome.contains("livro") ||
                nome.contains("📚") ||
                nome.contains("📖") -> {

            val livro = Path().apply {

                moveTo(12f, 6f)
                cubicTo(8f, 3f, 5f, 3f, 3f, 4f)

                lineTo(3f, 19f)
                cubicTo(6f, 18f, 9f, 18f, 12f, 21f)

                cubicTo(15f, 18f, 18f, 18f, 21f, 19f)

                lineTo(21f, 4f)
                cubicTo(19f, 3f, 16f, 3f, 12f, 6f)

                close()
            }

            canvas.drawPath(livro, paint)
            canvas.drawLine(12f, 6f, 12f, 21f, paint)
        }

        // Alimentação ou café: xícara
        nome.contains("dieta") ||
                nome.contains("café") ||
                nome.contains("cafe") ||
                nome.contains("aliment") ||
                nome.contains("☕") -> {

            canvas.drawRoundRect(
                3f, 5f, 16f, 18f,
                3f, 3f, paint
            )

            val alca = Path().apply {
                moveTo(16f, 8f)
                cubicTo(23f, 7f, 23f, 15f, 16f, 15f)
            }

            canvas.drawPath(alca, paint)
            canvas.drawLine(2f, 21f, 19f, 21f, paint)
        }

        // Estudos: notebook
        nome.contains("estud") ||
                nome.contains("program") ||
                nome.contains("💻") -> {

            canvas.drawRoundRect(
                4f, 4f, 20f, 16f,
                2f, 2f, paint
            )

            val base = Path().apply {
                moveTo(4f, 16f)
                lineTo(2f, 20f)
                lineTo(22f, 20f)
                lineTo(20f, 16f)
            }

            canvas.drawPath(base, paint)
        }

        // Água: gota
        nome.contains("água") ||
                nome.contains("agua") ||
                nome.contains("💧") -> {

            val gota = Path().apply {

                moveTo(12f, 2f)
                cubicTo(9f, 7f, 5f, 11f, 5f, 15f)
                cubicTo(5f, 24f, 19f, 24f, 19f, 15f)
                cubicTo(19f, 11f, 15f, 7f, 12f, 2f)

                close()
            }

            canvas.drawPath(gota, paint)
        }

        // Sono: lua
        nome.contains("dorm") ||
                nome.contains("sono") ||
                nome.contains("🌙") -> {

            val lua = Path().apply {

                moveTo(20f, 15f)
                cubicTo(8f, 19f, 5f, 8f, 12f, 3f)
                cubicTo(1f, 3f, 1f, 19f, 10f, 21f)
                cubicTo(15f, 23f, 19f, 19f, 20f, 15f)

                close()
            }

            canvas.drawPath(lua, paint)
        }

        // Ícone padrão: estrela
        else -> {

            val estrela = Path().apply {

                moveTo(12f, 2f)
                lineTo(15f, 9f)
                lineTo(22f, 12f)
                lineTo(15f, 15f)
                lineTo(12f, 22f)
                lineTo(9f, 15f)
                lineTo(2f, 12f)
                lineTo(9f, 9f)

                close()
            }

            canvas.drawPath(estrela, paint)
        }
    }
}