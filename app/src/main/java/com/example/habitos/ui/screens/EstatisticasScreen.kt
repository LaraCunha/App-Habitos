package com.example.habitos.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitos.ui.components.*
import com.example.habitos.ui.viewmodel.AnaliseHabito
import com.example.habitos.ui.viewmodel.EstatisticasUiState
import com.example.habitos.ui.viewmodel.EstatisticasViewModel
import kotlinx.coroutines.delay
import java.util.Locale

// ==========================================
// TELA PRINCIPAL
// ==========================================

@Composable
fun EstatisticasScreen(
    viewModel: EstatisticasViewModel = viewModel()
) {

    val estado by viewModel.estado
        .collectAsStateWithLifecycle()

    var idSelecionado by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val selecionado = estado.estatisticas
        .firstOrNull {
            it.habito.idHabito == idSelecionado
        }

    LaunchedEffect(viewModel) {

        while (true) {

            viewModel.atualizarDia()

            delay(30_000)
        }
    }

    BackHandler(enabled = selecionado != null) {

        idSelecionado = null
    }

    Scaffold { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when {

                estado.carregando -> {

                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.Center
                        )
                    )
                }

                estado.erro != null -> {

                    Text(
                        text = estado.erro.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }

                selecionado != null -> {

                    key(selecionado.habito.idHabito) {

                        DetalheEstatistica(
                            analise = selecionado,
                            aoVoltar = {
                                idSelecionado = null
                            }
                        )
                    }
                }

                else -> {

                    PaginaEstatisticas(
                        estado = estado,
                        aoSelecionar = {
                            idSelecionado = it
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// PÁGINA GERAL
// ==========================================

@Composable
private fun PaginaEstatisticas(
    estado: EstatisticasUiState,
    aoSelecionar: (Long) -> Unit
) {

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {

            CabecalhoPagina(
                titulo = "Estatísticas",
                descricao = "Acompanhe sua evolução"
            )
        }

        item {

            ResumoGeralEstatisticas(estado)
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                MiniCardEstatistica(
                    titulo = "Este mês",
                    valor = estado.conclusoesMes.toString(),
                    descricao = "Conclusões",
                    icone = "🌷",
                    modifier = Modifier.weight(1f)
                )

                MiniCardEstatistica(
                    titulo = "Conquistas",
                    valor = estado.totalMedalhas.toString(),
                    descricao = "Medalhas",
                    icone = "🏆",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Meus hábitos",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (estado.estatisticas.isEmpty()) {

            item {

                CardEstatistica {

                    Text(
                        text = "🌱",
                        fontSize = 36.sp
                    )

                    Text(
                        text = "Sua jornada começa aqui",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Cadastre um hábito para acompanhar sua evolução.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(
            items = estado.estatisticas,
            key = { it.habito.idHabito }
        ) { analise ->

            CardResumoHabito(
                analise = analise,
                aoClicar = {
                    aoSelecionar(
                        analise.habito.idHabito
                    )
                }
            )
        }

        item {

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}

// ==========================================
// CARD PRINCIPAL EM DEGRADÊ
// ==========================================

@Composable
private fun ResumoGeralEstatisticas(
    estado: EstatisticasUiState
) {

    val cores = MaterialTheme.colorScheme

    val percentual = estado.taxaGeral

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        cores.primaryContainer,
                        cores.secondaryContainer
                    )
                )
            )
            .padding(22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            Text(
                text = "Sua jornada",
                color = cores.primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = estado.totalConclusoes.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = cores.onPrimaryContainer
            )

            Text(
                text = "Hábitos concluídos",
                fontSize = 13.sp,
                color = cores.onPrimaryContainer
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Box(
                modifier = Modifier.size(88.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    progress = {
                        ((percentual ?: 0.0) / 100.0)
                            .toFloat()
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier.fillMaxSize(),
                    color = cores.primary,
                    trackColor = cores.primary.copy(
                        alpha = 0.12f
                    ),
                    strokeWidth = 8.dp
                )

                Text(
                    text = percentual?.let {
                        "${it.toInt()}%"
                    } ?: "—",
                    color = cores.onPrimaryContainer,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Sucesso geral",
                fontSize = 11.sp,
                color = cores.onPrimaryContainer
            )
        }
    }
}

// ==========================================
// MINI CARDS
// ==========================================

@Composable
private fun MiniCardEstatistica(
    titulo: String,
    valor: String,
    descricao: String,
    icone: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            Text(
                text = icone,
                fontSize = 24.sp
            )

            Text(
                text = titulo,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = valor,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = descricao,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==========================================
// CARD INDIVIDUAL DO HÁBITO
// ==========================================

@Composable
private fun CardResumoHabito(
    analise: AnaliseHabito,
    aoClicar: () -> Unit
) {

    val habito = analise.habito

    val cor = corHabito(habito.cor)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                aoClicar()
            },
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                HabitoIcone(
                    cor = habito.cor,
                    icone = habito.icone
                )

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = habito.nome,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (analise.flexivel) {
                            "${analise.metaSemanal} vezes por semana"
                        } else {
                            "Todos os dias"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "›",
                    fontSize = 28.sp,
                    color = cor
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
                    .copy(alpha = 0.6f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceEvenly
            ) {

                IndicadorEstatistica(
                    titulo = "Conclusões",
                    valor = analise.conclusoes.total
                        .toInt().toString(),
                    modifier = Modifier.weight(1f)
                )

                IndicadorEstatistica(
                    titulo = "Sequência",
                    valor = "🔥 ${analise.sequencias.atual}",
                    modifier = Modifier.weight(1f)
                )

                IndicadorEstatistica(
                    titulo = "Sucesso",
                    valor = analise.sucesso.percentual
                        ?.let { "${it.toInt()}%" }
                        ?: "—",
                    modifier = Modifier.weight(1f)
                )
            }

            LinearProgressIndicator(
                progress = {
                    ((analise.sucesso.percentual ?: 0.0) / 100.0)
                        .toFloat()
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = cor,
                trackColor = cor.copy(alpha = 0.13f)
            )
        }
    }
}

// ==========================================
// INDICADORES
// ==========================================

@Composable
private fun IndicadorEstatistica(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = valor,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = titulo,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// ==========================================
// PÁGINA INDIVIDUAL
// ==========================================

@Composable
private fun DetalheEstatistica(
    analise: AnaliseHabito,
    aoVoltar: () -> Unit
) {

    var abaSelecionada by rememberSaveable {
        mutableIntStateOf(0)
    }

    val habito = analise.habito

    val cor = corHabito(habito.cor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        cor.copy(alpha = 0.12f)
                    )
                    .clickable {
                        aoVoltar()
                    },
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "‹",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            HabitoIcone(
                cor = habito.cor,
                icone = habito.icone
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = habito.nome,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Sua evolução",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        AbasEstatisticas(
            selecionada = abaSelecionada,
            cor = cor,
            aoSelecionar = {
                abaSelecionada = it
            }
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Box(
            modifier = Modifier.weight(1f)
        ) {

            when (abaSelecionada) {

                0 -> AbaVisaoGeral(analise)

                1 -> AbaDesempenho(analise)

                2 -> AbaConquistas(analise)
            }
        }
    }
}

// ==========================================
// SELETOR DE ABAS
// ==========================================

@Composable
private fun AbasEstatisticas(
    selecionada: Int,
    cor: Color,
    aoSelecionar: (Int) -> Unit
) {

    val abas = listOf(
        "Visão geral",
        "Desempenho",
        "Conquistas"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant
                    .copy(alpha = 0.5f)
            )
            .padding(4.dp)
    ) {

        abas.forEachIndexed { indice, titulo ->

            val ativa = selecionada == indice

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (ativa) {
                            cor.copy(alpha = 0.20f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .clickable {
                        aoSelecionar(indice)
                    }
                    .padding(
                        horizontal = 2.dp,
                        vertical = 12.dp
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = titulo,
                    fontSize = 12.sp,
                    fontWeight = if (ativa) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    color = if (ativa) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ==========================================
// ABA 1 — VISÃO GERAL
// ==========================================

@Composable
private fun AbaVisaoGeral(
    analise: AnaliseHabito
) {

    val cor = corHabito(analise.habito.cor)

    val realizadas = analise.conclusoes.semana.toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            cor.copy(alpha = 0.23f),
                            cor.copy(alpha = 0.07f)
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = "Esta semana",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                text = "$realizadas de ${analise.metaSemanal} dias",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp
            )

            LinearProgressIndicator(
                progress = {
                    (realizadas.toFloat() / analise.metaSemanal)
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape),
                color = cor,
                trackColor = cor.copy(alpha = 0.15f)
            )

            Text(
                text = if (realizadas >= analise.metaSemanal) {
                    "✨ Meta semanal atingida!"
                } else {
                    "Faltam ${analise.metaSemanal - realizadas} conclusões"
                },
                fontSize = 13.sp
            )
        }

        CardEstatistica {

            TituloEstatistica("🔥 Sequência")

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                IndicadorEstatistica(
                    titulo = "Atual",
                    valor = "${analise.sequencias.atual} " +
                            analise.sequencias.unidade,
                    modifier = Modifier.weight(1f)
                )

                IndicadorEstatistica(
                    titulo = "Melhor",
                    valor = "${analise.sequencias.melhor} " +
                            analise.sequencias.unidade,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (analise.quantitativo) {

            val valores = analise.quantidadesAcumuladas

            CardEstatistica {

                TituloEstatistica(
                    "📚 ${analise.unidade.replaceFirstChar {
                        it.uppercase()
                    }} acumulados"
                )

                LinhaEstatistica(
                    "Esta semana",
                    numeroEstatistica(valores.semana)
                )

                LinhaEstatistica(
                    "Este mês",
                    numeroEstatistica(valores.mes)
                )

                LinhaEstatistica(
                    "Este ano",
                    numeroEstatistica(valores.ano)
                )

                LinhaEstatistica(
                    "Total",
                    numeroEstatistica(valores.total)
                )
            }
        }

        CardEstatistica {

            TituloEstatistica("✓ Vezes concluído")

            LinhaEstatistica(
                "Esta semana",
                analise.conclusoes.semana.toInt().toString()
            )

            LinhaEstatistica(
                "Este mês",
                analise.conclusoes.mes.toInt().toString()
            )

            LinhaEstatistica(
                "Este ano",
                analise.conclusoes.ano.toInt().toString()
            )

            LinhaEstatistica(
                "Total",
                analise.conclusoes.total.toInt().toString()
            )
        }
        GraficoSucessoHabito(
            analise = analise
        )
        CardEstatistica {

            TituloEstatistica("✨ Descobertas")

            analise.insights.forEach { insight ->

                Text(
                    text = insight,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ==========================================
// ABA 2 — DESEMPENHO
// ==========================================

@Composable
private fun AbaDesempenho(
    analise: AnaliseHabito
) {

    val cor = corHabito(analise.habito.cor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Gráfico diário apenas para hábitos quantitativos

        if (analise.quantitativo) {

            GraficoDiarioHabito(
                analise = analise
            )
        }

        // Gráfico de evolução

        GraficoEvolucaoHabito(
            analise = analise
        )

        // Mapa de calor

        MapaCalorHabito(
            analise = analise
        )

        // Frequência por dia da semana

        CardEstatistica {

            TituloEstatistica("Dias da semana")

            Text(
                text = "Descubra em quais dias você costuma realizar este hábito.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            analise.diasSemana.forEach { dia ->

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = dia.nome,
                        modifier = Modifier.width(68.dp),
                        fontSize = 12.sp
                    )

                    LinearProgressIndicator(
                        progress = {
                            ((dia.percentual ?: 0.0) / 100.0)
                                .toFloat()
                                .coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .clip(CircleShape),
                        color = cor,
                        trackColor = cor.copy(alpha = 0.12f)
                    )

                    Text(
                        text = dia.percentual?.let {
                            "${it.toInt()}%"
                        } ?: "—",
                        modifier = Modifier.width(40.dp),
                        textAlign = TextAlign.End,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Médias

        CardEstatistica {

            TituloEstatistica("Médias")

            LinhaEstatistica(
                "Diária",
                numeroEstatistica(
                    analise.medias.mediaDiaria
                )
            )

            LinhaEstatistica(
                "Dias ativos",
                numeroEstatistica(
                    analise.medias.mediaDiasAtivos
                )
            )

            LinhaEstatistica(
                "Semanal",
                numeroEstatistica(
                    analise.medias.mediaSemanal
                )
            )

            LinhaEstatistica(
                "Mensal",
                numeroEstatistica(
                    analise.medias.mediaMensal
                )
            )

            if (analise.quantitativo) {

                LinhaEstatistica(
                    "Meta média nos dias ativos",
                    numeroEstatistica(
                        analise.medias.percentualMedioMeta
                    ) + "%"
                )
            }

            Text(
                text = "Quantidades em ${analise.unidade}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Retomadas

        CardEstatistica {

            TituloEstatistica("Capacidade de retomada")

            LinhaEstatistica(
                "Maior pausa",
                "${analise.retomadas.maiorPausa} " +
                        analise.retomadas.unidade
            )

            LinhaEstatistica(
                "Tempo médio",
                numeroEstatistica(
                    analise.retomadas.mediaRetomada
                ) + " " + analise.retomadas.unidade
            )

            LinhaEstatistica(
                "Retomadas",
                analise.retomadas.quantidadeRetomadas
                    .toString()
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )
    }
}
// ==========================================
// ABA 3 — CONQUISTAS
// ==========================================

@Composable
private fun AbaConquistas(
    analise: AnaliseHabito
) {

    val cor = corHabito(analise.habito.cor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        CardEstatistica {

            TituloEstatistica("🏆 Minhas conquistas")

            Text(
                text = "${analise.medalhasDesbloqueadas} de " +
                        "${analise.medalhas.size} medalhas",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            LinearProgressIndicator(
                progress = {
                    analise.medalhasDesbloqueadas.toFloat() /
                            analise.medalhas.size.coerceAtLeast(1)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape),
                color = cor,
                trackColor = cor.copy(alpha = 0.15f)
            )
        }

        CardEstatistica {

            TituloEstatistica("✨ Coleção de medalhas")

            analise.medalhas.forEach { medalha ->

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (medalha.desbloqueada) {
                                    cor.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = if (medalha.desbloqueada) {
                                medalha.icone
                            } else {
                                "🔒"
                            },
                            fontSize = 25.sp
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            text = medalha.nome,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        Text(
                            text = "${medalha.objetivo} " +
                                    medalha.unidade + " em sequência",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LinearProgressIndicator(
                            progress = {
                                medalha.progresso
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = cor,
                            trackColor = cor.copy(alpha = 0.12f)
                        )
                    }

                    if (medalha.desbloqueada) {

                        Text(
                            text = "✓",
                            fontSize = 22.sp,
                            color = cor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        CardEstatistica {

            TituloEstatistica("👑 Recordes pessoais")

            LinhaEstatistica(
                "Maior sequência",
                "${analise.recordes.maiorSequencia} " +
                        analise.sequencias.unidade
            )

            if (analise.quantitativo) {

                LinhaEstatistica(
                    "Melhor dia",
                    numeroEstatistica(
                        analise.recordes.maiorQuantidadeDia
                    )
                )
            }

            LinhaEstatistica(
                "Melhor semana",
                numeroEstatistica(
                    analise.recordes.maiorQuantidadeSemana
                )
            )

            LinhaEstatistica(
                "Melhor mês",
                numeroEstatistica(
                    analise.recordes.maiorQuantidadeMes
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ==========================================
// COMPONENTES REUTILIZÁVEIS
// ==========================================

@Composable
private fun CardEstatistica(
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = conteudo
        )
    }
}

@Composable
private fun TituloEstatistica(
    titulo: String
) {

    Text(
        text = titulo,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp
    )
}

@Composable
private fun LinhaEstatistica(
    titulo: String,
    valor: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = valor,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            textAlign = TextAlign.End
        )
    }
}

private fun numeroEstatistica(
    valor: Double
): String {

    val formato = java.text.NumberFormat
        .getNumberInstance(
            Locale.forLanguageTag("pt-BR")
        )

    formato.maximumFractionDigits = 2

    return formato.format(valor)
}