package com.example.habitos.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitos.ui.components.*
import com.example.habitos.ui.viewmodel.EstatisticasViewModel
import com.example.habitos.ui.viewmodel.EstatisticaHabito
import com.example.habitos.ui.viewmodel.MesCalendario
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun EstatisticasScreen(
    viewModel: EstatisticasViewModel = viewModel()
) {

    val estado by viewModel.estado.collectAsStateWithLifecycle()

    var idSelecionado by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val selecionado = estado.estatisticas.firstOrNull {
        it.habito.idHabito == idSelecionado
    }

    LaunchedEffect(Unit) {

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
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                estado.erro != null -> {

                    Text(
                        text = estado.erro ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                selecionado != null -> {

                    DetalheEstatistica(
                        estatistica = selecionado,
                        aoVoltar = {
                            idSelecionado = null
                        }
                    )
                }

                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            horizontal = 20.dp,
                            vertical = 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        item {

                            CabecalhoPagina(
                                titulo = "Estatísticas",
                                descricao = "Acompanhe sua evolução"
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        // Resumo geral em degradê
                        item {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                MaterialTheme.colorScheme.secondaryContainer
                                            )
                                        )
                                    )
                                    .padding(20.dp),
                                horizontalArrangement =
                                    Arrangement.spacedBy(16.dp)
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement =
                                        Arrangement.spacedBy(6.dp)
                                ) {

                                    Text(
                                        text = "Total de conclusões",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )

                                    Text(
                                        text = estado.totalConclusoes.toString(),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement =
                                        Arrangement.spacedBy(6.dp)
                                ) {

                                    Text(
                                        text = "Maior sequência",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )

                                    Text(
                                        text = "🔥 ${estado.maiorSequencia}",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        item {

                            Text(
                                text = "Meus hábitos",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        if (estado.estatisticas.isEmpty()) {

                            item {

                                CardPainel {
                                    Text("Nenhum hábito cadastrado.")
                                }
                            }
                        }

                        items(
                            items = estado.estatisticas,
                            key = { it.habito.idHabito }
                        ) { item ->

                            CardPainel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable {
                                        idSelecionado = item.habito.idHabito
                                    }
                            ) {

                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    HabitoIcone(
                                        cor = item.habito.cor,
                                        icone = item.habito.icone
                                    )

                                    Spacer(
                                        modifier = Modifier.width(12.dp)
                                    )

                                    Text(
                                        text = item.habito.nome,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = "›",
                                        fontSize = 24.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween
                                ) {

                                    IndicadorSimples(
                                        titulo = "Atual",
                                        valor = "🔥 ${item.sequenciaAtual}"
                                    )

                                    IndicadorSimples(
                                        titulo = "Recorde",
                                        valor = item.melhorSequencia.toString()
                                    )

                                    IndicadorSimples(
                                        titulo = "Conclusões",
                                        valor = item.totalConclusoes.toString()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Página individual do hábito
@Composable
private fun DetalheEstatistica(
    estatistica: EstatisticaHabito,
    aoVoltar: () -> Unit
) {

    val calendarioAtual = Calendar.getInstance()

    val habito = estatistica.habito

    var anoMensal by rememberSaveable(habito.idHabito) {
        mutableStateOf(calendarioAtual.get(Calendar.YEAR))
    }

    var mesMensal by rememberSaveable(habito.idHabito) {
        mutableStateOf(calendarioAtual.get(Calendar.MONTH) + 1)
    }

    var anoAnual by rememberSaveable(habito.idHabito) {
        mutableStateOf(calendarioAtual.get(Calendar.YEAR))
    }

    fun mudarMes(quantidade: Int) {

        val calendario = Calendar.getInstance().apply {
            clear()
            set(anoMensal, mesMensal - 1, 1)
            add(Calendar.MONTH, quantidade)
        }

        anoMensal = calendario.get(Calendar.YEAR)
        mesMensal = calendario.get(Calendar.MONTH) + 1
    }

    val pontosMensais = remember(
        estatistica, anoMensal, mesMensal
    ) {

        estatistica.frequenciaMensal(
            anoMensal, mesMensal
        )
    }

    val pontosAnuais = remember(estatistica, anoAnual) {

        estatistica.frequenciaAnual(anoAnual)
    }

    val resumoMensal = estatistica.resumoMensal(
        anoMensal, mesMensal
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        TextButton(
            onClick = aoVoltar,
            contentPadding = PaddingValues(0.dp)
        ) {
            Text("‹  Estatísticas")
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            HabitoIcone(
                cor = habito.cor,
                icone = habito.icone
            )

            Spacer(modifier = Modifier.width(12.dp))

            CabecalhoPagina(
                titulo = habito.nome
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            IndicadorResumo(
                titulo = "Sequência atual",
                valor = "🔥 ${estatistica.sequenciaAtual}",
                modifier = Modifier.weight(1f)
            )

            IndicadorResumo(
                titulo = "Melhor sequência",
                valor = estatistica.melhorSequencia.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            IndicadorResumo(
                titulo = "Total de conclusões",
                valor = estatistica.totalConclusoes.toString(),
                modifier = Modifier.weight(1f)
            )

            IndicadorResumo(
                titulo = "Frequência do mês",
                valor = formatarPercentual(
                    resumoMensal.percentual
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = "Frequência mensal",
            style = MaterialTheme.typography.titleLarge
        )

        SeletorPeriodoVisual(
            titulo = "${MesCalendario(anoMensal, mesMensal).nome} $anoMensal",
            anterior = { mudarMes(-1) },
            proximo = { mudarMes(1) }
        )

        GraficoFrequencia(
            pontos = pontosMensais,
            cor = habito.cor
        )

        Text(
            text = "Frequência anual",
            style = MaterialTheme.typography.titleLarge
        )

        SeletorPeriodoVisual(
            titulo = anoAnual.toString(),
            anterior = { anoAnual-- },
            proximo = { anoAnual++ }
        )

        GraficoFrequencia(
            pontos = pontosAnuais,
            cor = habito.cor
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun IndicadorResumo(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {

    CardPainel(modifier = modifier) {

        Text(
            text = titulo,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = valor,
            style = MaterialTheme.typography.headlineSmall
        )
    }
}

@Composable
private fun IndicadorSimples(
    titulo: String,
    valor: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = titulo,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = valor,
            style = MaterialTheme.typography.titleLarge
        )
    }
}