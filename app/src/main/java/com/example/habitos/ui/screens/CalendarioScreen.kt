package com.example.habitos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitos.data.entity.Habito
import com.example.habitos.ui.components.*
import com.example.habitos.ui.viewmodel.CalendarioViewModel
import com.example.habitos.ui.viewmodel.MesCalendario
import com.example.habitos.ui.viewmodel.RegistroHistorico

private data class DetalheDia(
    val habito: Habito,
    val data: String,
    val quantidade: Double?
)

@Composable
fun CalendarioScreen(
    viewModel: CalendarioViewModel = viewModel()
) {

    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val mes = estado.mes

    var detalhe by remember {
        mutableStateOf<DetalheDia?>(null)
    }

    val registrosPorHabito = estado.historico
        .values
        .flatten()
        .groupBy {
            it.habito.idHabito
        }

    Scaffold { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {

                CabecalhoPagina(
                    titulo = "Calendário",
                    descricao = "Seu histórico de hábitos"
                )
            }

            item {

                SeletorPeriodoVisual(
                    titulo = "${mes.nome} ${mes.ano}",
                    anterior = { viewModel.mesAnterior() },
                    proximo = { viewModel.proximoMes() }
                )
            }

            if (estado.carregando) {

                item {

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

            } else if (estado.habitos.isEmpty()) {

                item {

                    CardPainel {
                        Text("Nenhum hábito cadastrado.")
                    }
                }

            } else {

                items(
                    items = estado.habitos,
                    key = { it.idHabito }
                ) { habito ->

                    val registros = registrosPorHabito[
                        habito.idHabito
                    ].orEmpty().associateBy {
                        it.registro.data
                    }

                    CalendarioHabito(
                        habito = habito,
                        mes = mes,
                        registros = registros,

                        aoSelecionarDia = { data, quantidade ->

                            detalhe = DetalheDia(
                                habito = habito,
                                data = data,
                                quantidade = quantidade
                            )
                        }
                    )
                }
            }
        }
    }

    // Detalhes de um dia
    detalhe?.let { item ->

        val dataFormatada = item.data
            .split("-")
            .reversed()
            .joinToString("/")

        val quantidade = item.quantidade

        AlertDialog(

            onDismissRequest = {
                detalhe = null
            },

            title = {
                Text(item.habito.nome)
            },

            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(dataFormatada)

                    if (quantidade == null) {

                        Text("Nenhum progresso registrado.")

                    } else {

                        val valor = quantidade
                            .toString()
                            .removeSuffix(".0")
                            .replace('.', ',')

                        Text(
                            text = if (item.habito.tipo == "SIMPLES") {

                                if (quantidade >= 1.0) {
                                    "Realizado"
                                } else {
                                    "Não concluído"
                                }

                            } else {

                                "$valor ${item.habito.unidade.orEmpty()} registrados"
                            }
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = { detalhe = null }
                ) {
                    Text("Fechar")
                }
            }
        )
    }
}

@Composable
private fun CalendarioHabito(
    habito: Habito,
    mes: MesCalendario,
    registros: Map<String, RegistroHistorico>,
    aoSelecionarDia: (String, Double?) -> Unit
) {

    val cor = corHabito(habito.cor)

    val diasSemana = listOf(
        "Seg", "Ter", "Qua", "Qui",
        "Sex", "Sáb", "Dom"
    )

    val celulas: List<Int?> =
        List<Int?>(mes.deslocamento) { null } +
                (1..mes.quantidadeDias).toList()

    val restantes = (7 - celulas.size % 7) % 7

    val grade = celulas + List<Int?>(restantes) { null }

    CardPainel {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            HabitoIcone(
                cor = habito.cor,
                icone = habito.icone
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = habito.nome,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            diasSemana.forEach { dia ->

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = dia,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            grade.chunked(7).forEach { semana ->

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    semana.forEach { dia ->

                        if (dia == null) {

                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            )

                        } else {

                            val data = mes.dataDoDia(dia)

                            val registro = registros[data]?.registro

                            val concluido = registro != null &&
                                    registro.quantidade >= habito.meta

                            val corFundo = if (concluido) {
                                cor
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }

                            val corTexto = if (concluido) {

                                if (cor.luminance() > 0.179f) {
                                    Color.Black
                                } else {
                                    Color.White
                                }

                            } else {

                                MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(corFundo)
                                    .clickable {

                                        aoSelecionarDia(
                                            data,
                                            registro?.quantidade
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = dia.toString(),
                                    fontSize = 12.sp,
                                    color = corTexto
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}