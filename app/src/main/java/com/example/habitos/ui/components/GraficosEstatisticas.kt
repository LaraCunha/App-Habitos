package com.example.habitos.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitos.ui.viewmodel.AnaliseHabito
import com.example.habitos.ui.viewmodel.CalculadoraEstatisticas
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ==========================================
// CONFIGURAÇÕES GERAIS
// ==========================================

private val mesesGrafico = listOf(
    "Janeiro",
    "Fevereiro",
    "Março",
    "Abril",
    "Maio",
    "Junho",
    "Julho",
    "Agosto",
    "Setembro",
    "Outubro",
    "Novembro",
    "Dezembro"
)

private data class BarraEstatistica(
    val rotulo: String,
    val descricao: String,
    val valor: Double,
    val disponivel: Boolean = true,
    val parcial: Boolean = false
)

private fun formatarValorGrafico(
    valor: Double
): String {

    val formato = NumberFormat.getNumberInstance(
        Locale.forLanguageTag("pt-BR")
    )

    formato.maximumFractionDigits = 2

    return formato.format(valor)
}

private fun dataGrafico(
    ano: Int,
    mes: Int,
    dia: Int
): String {

    return String.format(
        Locale.ROOT,
        "%04d-%02d-%02d",
        ano,
        mes,
        dia
    )
}

private fun calendarioGrafico(
    ano: Int,
    mes: Int,
    dia: Int
): Calendar {

    return Calendar.getInstance().apply {

        clear()

        set(
            ano,
            mes - 1,
            dia,
            12,
            0,
            0
        )
    }
}

private fun textoDataGrafico(
    calendario: Calendar
): String {

    return SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.ROOT
    ).format(calendario.time)
}

private fun dataBonitaGrafico(
    data: String
): String {

    return data.substring(8, 10) + "/" +
            data.substring(5, 7) + "/" +
            data.substring(0, 4)
}

private fun valorDoDia(
    analise: AnaliseHabito,
    data: String
): Double {

    return if (analise.quantitativo) {

        analise.quantidades[data] ?: 0.0

    } else {

        if (data in analise.datasConcluidas) {
            1.0
        } else {
            0.0
        }
    }
}

// ==========================================
// CARD PADRÃO DOS GRÁFICOS
// ==========================================

@Composable
private fun CardGraficoEstatistica(
    titulo: String,
    descricao: String? = null,
    conteudo: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                if (descricao != null) {

                    Text(
                        text = descricao,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            conteudo()
        }
    }
}

// ==========================================
// GRÁFICO CIRCULAR
// ==========================================

@Composable
fun GraficoSucessoHabito(
    analise: AnaliseHabito
) {

    val cor = corHabito(analise.habito.cor)

    val sucesso = analise.sucesso

    val percentual = sucesso.percentual

    val progresso by animateFloatAsState(
        targetValue = ((percentual ?: 0.0) / 100.0)
            .toFloat()
            .coerceIn(0f, 1f),
        animationSpec = tween(800),
        label = "ProgressoSucesso"
    )

    CardGraficoEstatistica(
        titulo = "Taxa de sucesso",
        descricao = "Cumprimento das metas desde o início"
    ) {

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {

            Box(
                modifier = Modifier.size(165.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    progress = { progresso },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 16.dp,
                    color = cor,
                    trackColor = cor.copy(alpha = 0.13f)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = percentual?.let {
                            "${it.toInt()}%"
                        } ?: "—",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "Sucesso",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            LegendaSucesso(
                cor = cor,
                titulo = "Cumpridas",
                valor = sucesso.realizados
            )

            LegendaSucesso(
                cor = cor.copy(alpha = 0.25f),
                titulo = "Não cumpridas",
                valor = sucesso.faltantes
            )
        }

        if (percentual == null) {

            Text(
                text = "Ainda não há períodos avaliados.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (analise.flexivel) {

            Text(
                text = "As metas são avaliadas por semana, " +
                        "independentemente dos dias escolhidos.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LegendaSucesso(
    cor: Color,
    titulo: String,
    valor: Int
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(cor)
            )

            Text(
                text = titulo,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = valor.toString(),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ==========================================
// SELETOR DE PERÍODO
// ==========================================

@Composable
private fun NavegacaoGrafico(
    titulo: String,
    subtitulo: String? = null,
    cor: Color,
    podeAvancar: Boolean,
    podeVoltar: Boolean,
    anterior: () -> Unit,
    proximo: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        BotaoNavegacaoGrafico(
            texto = "‹",
            cor = cor,
            habilitado = podeVoltar,
            aoClicar = anterior
        )

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = titulo,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            if (subtitulo != null) {

                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BotaoNavegacaoGrafico(
            texto = "›",
            cor = cor,
            habilitado = podeAvancar,
            aoClicar = proximo
        )
    }
}

@Composable
private fun BotaoNavegacaoGrafico(
    texto: String,
    cor: Color,
    habilitado: Boolean,
    aoClicar: () -> Unit
) {

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                cor.copy(
                    alpha = if (habilitado) 0.13f else 0.04f
                )
            )
            .clickable(
                enabled = habilitado,
                onClick = aoClicar
            ),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = texto,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(
                alpha = if (habilitado) 1f else 0.25f
            )
        )
    }
}

// ==========================================
// GRÁFICO DIÁRIO
// ==========================================

@Composable
fun GraficoDiarioHabito(
    analise: AnaliseHabito
) {

    val cor = corHabito(analise.habito.cor)

    val anoAtual = analise.hoje.take(4).toInt()

    val mesAtual = analise.hoje
        .substring(5, 7)
        .toInt()

    val anoCriacao = analise.habito.dataCriacao
        .take(4)
        .toInt()

    val mesCriacao = analise.habito.dataCriacao
        .substring(5, 7)
        .toInt()

    var ano by rememberSaveable {
        mutableIntStateOf(anoAtual)
    }

    var mes by rememberSaveable {
        mutableIntStateOf(mesAtual)
    }

    val barras = remember(analise, ano, mes) {

        val calendario = calendarioGrafico(
            ano,
            mes,
            1
        )

        val dias = calendario.getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

        (1..dias).map { dia ->

            val data = dataGrafico(
                ano,
                mes,
                dia
            )

            val valor = valorDoDia(
                analise,
                data
            )

            BarraEstatistica(
                rotulo = dia.toString(),
                descricao = dataBonitaGrafico(data),
                valor = valor,
                disponivel = data <= analise.hoje &&
                        data >= analise.habito.dataCriacao.take(10),
                parcial = analise.quantitativo &&
                        valor > 0.0 &&
                        valor < analise.habito.meta
            )
        }
    }

    val total = barras
        .filter { it.disponivel }
        .sumOf { it.valor }

    CardGraficoEstatistica(
        titulo = "Atividade diária",
        descricao = "Toque nas barras para consultar os valores"
    ) {

        NavegacaoGrafico(
            titulo = mesesGrafico[mes - 1],
            subtitulo = ano.toString(),
            cor = cor,

            podeVoltar = ano > anoCriacao ||
                    (ano == anoCriacao && mes > mesCriacao),

            podeAvancar = ano < anoAtual ||
                    (ano == anoAtual && mes < mesAtual),

            anterior = {

                if (mes == 1) {
                    mes = 12
                    ano--
                } else {
                    mes--
                }
            },

            proximo = {

                if (mes == 12) {
                    mes = 1
                    ano++
                } else {
                    mes++
                }
            }
        )

        ResumoValorGrafico(
            titulo = "Total do mês",
            valor = formatarValorGrafico(total),
            unidade = analise.unidade,
            cor = cor
        )

        key(ano, mes) {

            BarrasInterativas(
                barras = barras,
                cor = cor,
                unidade = analise.unidade,
                larguraBarra = 34,
                valorReferencia = if (analise.quantitativo) {
                    analise.habito.meta
                } else {
                    1.0
                }
            )
        }

        if (analise.quantitativo) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                LegendaGrafico(
                    cor = cor.copy(alpha = 0.35f),
                    texto = "Parcial"
                )

                LegendaGrafico(
                    cor = cor,
                    texto = "Meta atingida"
                )
            }
        }
    }
}

// ==========================================
// RESUMO DO VALOR
// ==========================================

@Composable
private fun ResumoValorGrafico(
    titulo: String,
    valor: String,
    unidade: String,
    cor: Color
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cor.copy(alpha = 0.09f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = titulo,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "$valor $unidade",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ==========================================
// BARRAS INTERATIVAS
// ==========================================

@Composable
private fun BarrasInterativas(
    barras: List<BarraEstatistica>,
    cor: Color,
    unidade: String,
    larguraBarra: Int = 40,
    valorReferencia: Double = 0.0
) {

    var selecionada by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    val maiorValor = maxOf(
        barras.filter { it.disponivel }
            .maxOfOrNull { it.valor } ?: 0.0,
        valorReferencia,
        1.0
    )

    val scroll = rememberScrollState()

    val barraSelecionada = selecionada?.let {
        barras.getOrNull(it)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    cor.copy(alpha = 0.07f)
                )
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = if (barraSelecionada != null) {

                    "${barraSelecionada.descricao}  •  " +
                            "${formatarValorGrafico(barraSelecionada.valor)} " +
                            unidade

                } else {

                    "Selecione uma barra"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier
                    .width(44.dp)
                    .height(155.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = formatarValorGrafico(maiorValor),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = formatarValorGrafico(maiorValor / 2),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "0",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {

                    repeat(3) {

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                                .copy(alpha = 0.5f)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scroll),
                    verticalAlignment = Alignment.Bottom
                ) {

                    barras.forEachIndexed { indice, barra ->

                        val selecionado = selecionada == indice

                        val altura by animateFloatAsState(
                            targetValue = if (barra.disponivel) {
                                (barra.valor / maiorValor)
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                            } else {
                                0f
                            },
                            animationSpec = tween(500),
                            label = "AlturaBarra"
                        )

                        Column(
                            modifier = Modifier
                                .width(larguraBarra.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selecionado) {
                                        cor.copy(alpha = 0.09f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable(
                                    enabled = barra.disponivel
                                ) {

                                    selecionada = if (selecionado) {
                                        null
                                    } else {
                                        indice
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Box(
                                modifier = Modifier
                                    .height(155.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {

                                val corBarra = when {

                                    !barra.disponivel ->
                                        Color.Transparent

                                    barra.valor == 0.0 ->
                                        cor.copy(alpha = 0.16f)

                                    barra.parcial ->
                                        cor.copy(alpha = 0.35f)

                                    else -> cor
                                }

                                Box(
                                    modifier = Modifier
                                        .width(
                                            if (selecionado) {
                                                22.dp
                                            } else {
                                                17.dp
                                            }
                                        )
                                        .height(
                                            (altura * 150f)
                                                .coerceAtLeast(3f).dp
                                        )
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 8.dp,
                                                topEnd = 8.dp,
                                                bottomStart = 3.dp,
                                                bottomEnd = 3.dp
                                            )
                                        )
                                        .background(corBarra)
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = barra.rotulo,
                                fontSize = 10.sp,
                                fontWeight = if (selecionado) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                                color = MaterialTheme.colorScheme.onSurface
                                    .copy(
                                        alpha = if (barra.disponivel) {
                                            1f
                                        } else {
                                            0.3f
                                        }
                                    )
                            )

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Deslize para ver mais →",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ==========================================
// GRÁFICO DE EVOLUÇÃO
// ==========================================

@Composable
fun GraficoEvolucaoHabito(
    analise: AnaliseHabito
) {

    val cor = corHabito(analise.habito.cor)

    val anoAtual = analise.hoje.take(4).toInt()

    val anoCriacao = analise.habito.dataCriacao
        .take(4)
        .toInt()

    var ano by rememberSaveable {
        mutableIntStateOf(anoAtual)
    }

    var agrupamento by rememberSaveable {
        mutableIntStateOf(1)
    }

    var tipoValor by rememberSaveable {
        mutableIntStateOf(0)
    }

    val barras = remember(
        analise,
        ano,
        agrupamento,
        tipoValor
    ) {

        gerarBarrasEvolucao(
            analise = analise,
            ano = ano,
            agrupamento = agrupamento,
            media = tipoValor == 1
        )
    }

    CardGraficoEstatistica(
        titulo = "Evolução",
        descricao = "Acompanhe seu desempenho ao longo do tempo"
    ) {

        if (agrupamento != 2) {

            NavegacaoGrafico(
                titulo = ano.toString(),

                subtitulo = if (tipoValor == 0) {
                    "Total de ${analise.unidade}"
                } else {
                    "Média diária"
                },

                cor = cor,

                podeVoltar = ano > anoCriacao,

                podeAvancar = ano < anoAtual,

                anterior = { ano-- },

                proximo = { ano++ }
            )

        } else {

            Text(
                text = "Histórico anual",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }

        key(ano, agrupamento, tipoValor) {

            BarrasInterativas(
                barras = barras,
                cor = cor,
                unidade = if (tipoValor == 1) {
                    "${analise.unidade}/dia"
                } else {
                    analise.unidade
                },
                larguraBarra = when (agrupamento) {
                    0 -> 38
                    1 -> 41
                    else -> 58
                }
            )
        }

        SeletorGrafico(
            opcoes = listOf(
                "Semana",
                "Mês",
                "Ano"
            ),
            selecionado = agrupamento,
            cor = cor,
            aoSelecionar = {
                agrupamento = it
            }
        )

        SeletorGrafico(
            opcoes = listOf(
                "Total",
                "Média diária"
            ),
            selecionado = tipoValor,
            cor = cor,
            aoSelecionar = {
                tipoValor = it
            }
        )
    }
}

// ==========================================
// CÁLCULO DAS BARRAS DE EVOLUÇÃO
// ==========================================

private fun gerarBarrasEvolucao(
    analise: AnaliseHabito,
    ano: Int,
    agrupamento: Int,
    media: Boolean
): List<BarraEstatistica> {

    val criacao = analise.habito.dataCriacao.take(10)

    val hoje = analise.hoje

    val anoCriacao = criacao.take(4).toInt()

    val anoAtual = hoje.take(4).toInt()

    val barras = mutableListOf<BarraEstatistica>()

    fun criarBarra(
        inicio: Calendar,
        fim: Calendar,
        rotulo: String,
        descricao: String
    ): BarraEstatistica {

        val cursor = inicio.clone() as Calendar

        var total = 0.0

        var dias = 0

        while (!cursor.after(fim)) {

            val data = textoDataGrafico(cursor)

            if (data >= criacao && data <= hoje) {

                total += valorDoDia(
                    analise,
                    data
                )

                dias++
            }

            cursor.add(
                Calendar.DAY_OF_MONTH,
                1
            )
        }

        return BarraEstatistica(
            rotulo = rotulo,
            descricao = descricao,
            valor = if (media && dias > 0) {
                total / dias
            } else {
                total
            },
            disponivel = dias > 0
        )
    }

    when (agrupamento) {

        // SEMANAS

        0 -> {

            val cursor = calendarioGrafico(
                ano,
                1,
                1
            )

            val ultimoDia = calendarioGrafico(
                ano,
                12,
                31
            )

            var numeroSemana = 1

            while (!cursor.after(ultimoDia)) {

                val inicio = cursor.clone() as Calendar

                val fim = cursor.clone() as Calendar

                val diaSemana =
                    (fim.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1

                fim.add(
                    Calendar.DAY_OF_MONTH,
                    7 - diaSemana
                )

                if (fim.after(ultimoDia)) {

                    fim.time = ultimoDia.time
                }

                val formato = SimpleDateFormat(
                    "dd/MM",
                    Locale.ROOT
                )

                barras.add(
                    criarBarra(
                        inicio = inicio,
                        fim = fim,
                        rotulo = "S$numeroSemana",
                        descricao =
                            "${formato.format(inicio.time)} a " +
                                    formato.format(fim.time)
                    )
                )

                cursor.time = fim.time

                cursor.add(
                    Calendar.DAY_OF_MONTH,
                    1
                )

                numeroSemana++
            }
        }

        // MESES

        1 -> {

            for (mes in 1..12) {

                val inicio = calendarioGrafico(
                    ano,
                    mes,
                    1
                )

                val fim = inicio.clone() as Calendar

                fim.set(
                    Calendar.DAY_OF_MONTH,
                    fim.getActualMaximum(
                        Calendar.DAY_OF_MONTH
                    )
                )

                barras.add(
                    criarBarra(
                        inicio = inicio,
                        fim = fim,
                        rotulo = mesesGrafico[mes - 1]
                            .take(3),
                        descricao = "${mesesGrafico[mes - 1]} de $ano"
                    )
                )
            }
        }

        // ANOS

        2 -> {

            for (anoBarra in anoCriacao..anoAtual) {

                barras.add(
                    criarBarra(
                        inicio = calendarioGrafico(
                            anoBarra,
                            1,
                            1
                        ),
                        fim = calendarioGrafico(
                            anoBarra,
                            12,
                            31
                        ),
                        rotulo = anoBarra.toString(),
                        descricao = anoBarra.toString()
                    )
                )
            }
        }
    }

    return barras
}

// ==========================================
// SELETORES
// ==========================================

@Composable
private fun SeletorGrafico(
    opcoes: List<String>,
    selecionado: Int,
    cor: Color,
    aoSelecionar: (Int) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant
                    .copy(alpha = 0.45f)
            )
            .padding(4.dp)
    ) {

        opcoes.forEachIndexed { indice, opcao ->

            val ativo = selecionado == indice

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        if (ativo) {
                            cor.copy(alpha = 0.22f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .clickable {
                        aoSelecionar(indice)
                    }
                    .padding(
                        vertical = 11.dp,
                        horizontal = 3.dp
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = opcao,
                    fontSize = 12.sp,
                    fontWeight = if (ativo) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    textAlign = TextAlign.Center,
                    color = if (ativo) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

// ==========================================
// MAPA DE CALOR ANUAL
// ==========================================

@Composable
fun MapaCalorHabito(
    analise: AnaliseHabito
) {

    val cor = corHabito(analise.habito.cor)

    val anoAtual = analise.hoje.take(4).toInt()

    val anoCriacao = analise.habito.dataCriacao
        .take(4)
        .toInt()

    var ano by rememberSaveable {
        mutableIntStateOf(anoAtual)
    }

    var dataSelecionada by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val dias = remember(analise, ano) {

        CalculadoraEstatisticas.mapaCalor(
            analise = analise,
            ano = ano
        )
    }

    val primeiroDia = calendarioGrafico(
        ano,
        1,
        1
    )

    val deslocamento =
        (primeiroDia.get(Calendar.DAY_OF_WEEK) + 5) % 7

    val quantidadeSemanas =
        (dias.size + deslocamento + 6) / 7

    val selecionado = dias.firstOrNull {
        it.data == dataSelecionada
    }

    val corVazia = MaterialTheme.colorScheme
        .surfaceVariant.copy(alpha = 0.65f)

    CardGraficoEstatistica(
        titulo = "Mapa de atividade",
        descricao = "Cada quadradinho representa um dia"
    ) {

        NavegacaoGrafico(
            titulo = ano.toString(),
            cor = cor,
            podeVoltar = ano > anoCriacao,
            podeAvancar = ano < anoAtual,
            anterior = {
                ano--
                dataSelecionada = null
            },
            proximo = {
                ano++
                dataSelecionada = null
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                listOf(
                    "S", "T", "Q", "Q", "S", "S", "D"
                ).forEach { nome ->

                    Box(
                        modifier = Modifier.size(15.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = nome,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            key(ano) {

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(
                            rememberScrollState()
                        ),
                    horizontalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    repeat(quantidadeSemanas) { semana ->

                        val inicioIndice =
                            semana * 7 - deslocamento

                        val primeiroDiaMes = (0..6)
                            .mapNotNull {
                                dias.getOrNull(
                                    inicioIndice + it
                                )
                            }
                            .firstOrNull {
                                it.data.endsWith("-01")
                            }

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {

                            Box(
                                modifier = Modifier
                                    .width(15.dp)
                                    .height(20.dp),
                                contentAlignment = Alignment.Center
                            ) {

                                if (primeiroDiaMes != null) {

                                    val mes = primeiroDiaMes.data
                                        .substring(5, 7)
                                        .toInt()

                                    Text(
                                        text = mesesGrafico[mes - 1]
                                            .take(1),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            repeat(7) { diaSemana ->

                                val indice =
                                    inicioIndice + diaSemana

                                val dia = dias.getOrNull(
                                    indice
                                )

                                val fundo = when (
                                    dia?.intensidade
                                ) {

                                    0 -> corVazia

                                    1 -> cor.copy(
                                        alpha = 0.30f
                                    )

                                    2 -> cor.copy(
                                        alpha = 0.72f
                                    )

                                    3 -> cor

                                    else -> Color.Transparent
                                }

                                Box(
                                    modifier = Modifier
                                        .size(15.dp)
                                        .clip(
                                            RoundedCornerShape(4.dp)
                                        )
                                        .background(fundo)
                                        .clickable(
                                            enabled = dia?.disponivel == true
                                        ) {

                                            dataSelecionada =
                                                dia?.data
                                        },
                                    contentAlignment = Alignment.Center
                                ) {

                                    if (
                                        dia != null &&
                                        dia.data == dataSelecionada
                                    ) {

                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    MaterialTheme.colorScheme
                                                        .onSurface
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selecionado != null) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        cor.copy(alpha = 0.10f)
                    )
                    .padding(12.dp)
            ) {

                Text(
                    text = if (analise.quantitativo) {

                        "${dataBonitaGrafico(selecionado.data)}  •  " +
                                "${formatarValorGrafico(selecionado.quantidade)} " +
                                analise.unidade

                    } else {

                        "${dataBonitaGrafico(selecionado.data)}  •  " +
                                if (selecionado.quantidade >= 1.0) {
                                    "Concluído"
                                } else {
                                    "Sem conclusão"
                                }
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

        } else {

            Text(
                text = "Toque em um dia para consultar seu progresso.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Menos",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.width(8.dp))

            val cores = if (analise.quantitativo) {

                listOf(
                    corVazia,
                    cor.copy(alpha = 0.30f),
                    cor.copy(alpha = 0.72f),
                    cor
                )

            } else {

                listOf(
                    corVazia,
                    cor.copy(alpha = 0.72f)
                )
            }

            cores.forEach { corQuadrado ->

                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(15.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(corQuadrado)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Mais",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==========================================
// LEGENDA
// ==========================================

@Composable
private fun LegendaGrafico(
    cor: Color,
    texto: String
) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(cor)
        )

        Text(
            text = texto,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}