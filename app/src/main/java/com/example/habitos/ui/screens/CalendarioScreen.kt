package com.example.habitos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitos.data.entity.Habito
import com.example.habitos.ui.components.*
import com.example.habitos.ui.viewmodel.CalendarioViewModel
import com.example.habitos.ui.viewmodel.MesCalendario
import com.example.habitos.ui.viewmodel.RegistroHistorico
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ==========================================
// DIA SELECIONADO
// ==========================================

private data class DetalheDia(
    val habito: Habito,
    val data: String,
    val quantidade: Double
)

// ==========================================
// TELA PRINCIPAL
// ==========================================

@Composable
fun CalendarioScreen(
    viewModel: CalendarioViewModel = viewModel()
) {

    val estado by viewModel.estado
        .collectAsStateWithLifecycle()

    val hoje by viewModel.hoje
        .collectAsStateWithLifecycle()

    val edicao by viewModel.edicao
        .collectAsStateWithLifecycle()

    val mes = estado.mes

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    var detalhe by remember {
        mutableStateOf<DetalheDia?>(null)
    }

    LaunchedEffect(viewModel) {

        while (true) {

            viewModel.atualizarDia()

            delay(30_000)
        }
    }

    val registrosPorHabito = remember(
        estado.historico
    ) {

        estado.historico
            .values
            .flatten()
            .groupBy {
                it.habito.idHabito
            }
    }

    Scaffold(

        snackbarHost = {

            SnackbarHost(
                hostState = snackbarHostState
            )
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 20.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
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
                    anterior = {
                        viewModel.mesAnterior()
                    },
                    proximo = {
                        viewModel.proximoMes()
                    }
                )
            }

            item {

                Text(
                    text = "Toque em um dia anterior para editar seu progresso.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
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

                        Text(
                            text = "Nenhum hábito cadastrado."
                        )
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
                        hoje = hoje,
                        registros = registros,

                        aoSelecionarDia = {
                                data, quantidade ->

                            viewModel.limparErro()

                            detalhe = DetalheDia(
                                habito = habito,
                                data = data,
                                quantidade = quantidade
                            )
                        }
                    )
                }
            }

            item {

                Spacer(
                    modifier = Modifier.height(12.dp)
                )
            }
        }
    }

    // ==========================================
    // JANELA DE EDIÇÃO
    // ==========================================

    detalhe?.let { item ->

        key(item.habito.idHabito, item.data) {

            EditarDiaDialog(
                detalhe = item,
                salvando = edicao.salvando,
                erro = edicao.erro,

                aoFechar = {

                    if (!edicao.salvando) {

                        viewModel.limparErro()

                        detalhe = null
                    }
                },

                aoSalvar = { quantidade ->

                    viewModel.salvarProgresso(
                        habito = item.habito,
                        data = item.data,
                        quantidade = quantidade,

                        aoSalvar = {

                            detalhe = null

                            val dataFormatada = item.data
                                .split("-")
                                .reversed()
                                .joinToString("/")

                            scope.launch {

                                snackbarHostState
                                    .currentSnackbarData
                                    ?.dismiss()

                                snackbarHostState.showSnackbar(
                                    message =
                                        "Progresso de $dataFormatada atualizado!",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    )
                }
            )
        }
    }
}

// ==========================================
// CALENDÁRIO INDIVIDUAL
// ==========================================

@Composable
private fun CalendarioHabito(
    habito: Habito,
    mes: MesCalendario,
    hoje: String,
    registros: Map<String, RegistroHistorico>,
    aoSelecionarDia: (String, Double) -> Unit
) {

    val cor = corHabito(habito.cor)

    val diasSemana = listOf(
        "Seg",
        "Ter",
        "Qua",
        "Qui",
        "Sex",
        "Sáb",
        "Dom"
    )

    val celulas: List<Int?> =
        List<Int?>(mes.deslocamento) { null } +
                (1..mes.quantidadeDias).toList()

    val restantes = (7 - celulas.size % 7) % 7

    val grade = celulas +
            List<Int?>(restantes) { null }

    val dataCriacao = habito.dataCriacao.take(10)

    CardPainel {

        // Cabeçalho do hábito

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

            Text(
                text = habito.nome,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(2.dp)
        )

        // Dias da semana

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
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Grade de dias

        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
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

                            val quantidade = registros[data]
                                ?.registro
                                ?.quantidade ?: 0.0

                            val concluido =
                                quantidade >= habito.meta

                            val parcial =
                                quantidade > 0.0 &&
                                        !concluido

                            val futuro = data > hoje

                            val anteriorCriacao =
                                data < dataCriacao

                            val diaAtual = data == hoje

                            val editavel =
                                data < hoje &&
                                        !anteriorCriacao

                            val corFundo = when {

                                futuro || anteriorCriacao ->

                                    MaterialTheme.colorScheme
                                        .surfaceVariant
                                        .copy(alpha = 0.25f)

                                concluido -> cor

                                parcial -> cor.copy(
                                    alpha = 0.30f
                                )

                                else ->

                                    MaterialTheme.colorScheme
                                        .surfaceVariant
                            }

                            val corTexto = when {

                                futuro || anteriorCriacao ->

                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                                        .copy(alpha = 0.35f)

                                concluido -> {

                                    if (cor.luminance() > 0.179f) {
                                        Color.Black
                                    } else {
                                        Color.White
                                    }
                                }

                                else ->

                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                            }

                            val formato =
                                RoundedCornerShape(10.dp)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                                    .height(38.dp)
                                    .clip(formato)
                                    .background(corFundo)
                                    .then(

                                        if (diaAtual) {

                                            Modifier.border(
                                                width = 2.dp,
                                                color = cor,
                                                shape = formato
                                            )

                                        } else {

                                            Modifier
                                        }
                                    )
                                    .clickable(
                                        enabled = editavel
                                    ) {

                                        aoSelecionarDia(
                                            data,
                                            quantidade
                                        )
                                    },

                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = dia.toString(),
                                    fontSize = 12.sp,

                                    fontWeight = if (
                                        concluido || diaAtual
                                    ) {

                                        FontWeight.Bold

                                    } else {

                                        FontWeight.Normal
                                    },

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

// ==========================================
// JANELA PARA EDITAR O PROGRESSO
// ==========================================

@Composable
private fun EditarDiaDialog(
    detalhe: DetalheDia,
    salvando: Boolean,
    erro: String?,
    aoFechar: () -> Unit,
    aoSalvar: (Double) -> Unit
) {

    val habito = detalhe.habito

    val cor = corHabito(habito.cor)

    val simples = habito.tipo == "SIMPLES"

    val concluido =
        detalhe.quantidade >= habito.meta

    val dataFormatada = detalhe.data
        .split("-")
        .reversed()
        .joinToString("/")

    var quantidadeTexto by rememberSaveable {

        mutableStateOf(

            if (detalhe.quantidade > 0.0) {

                formatarQuantidadeCalendario(
                    detalhe.quantidade
                )

            } else {

                ""
            }
        )
    }

    val quantidadeDigitada = quantidadeTexto
        .trim()
        .replace(',', '.')
        .toDoubleOrNull()

    val quantidadeValida =
        quantidadeDigitada != null &&
                quantidadeDigitada.isFinite() &&
                quantidadeDigitada >= 0.0

    val corBotao = if (simples && concluido) {

        MaterialTheme.colorScheme.errorContainer

    } else {

        cor
    }

    val corTextoBotao = if (simples && concluido) {

        MaterialTheme.colorScheme.onErrorContainer

    } else if (cor.luminance() > 0.179f) {

        Color.Black

    } else {

        Color.White
    }

    AlertDialog(

        onDismissRequest = {

            if (!salvando) {

                aoFechar()
            }
        },

        shape = RoundedCornerShape(28.dp),

        containerColor = MaterialTheme.colorScheme.surface,

        // Ícone do hábito

        icon = {

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        cor.copy(alpha = 0.16f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = habito.icone,
                    fontSize = 36.sp
                )
            }
        },

        // Nome e data

        title = {

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = habito.nome,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            cor.copy(alpha = 0.12f)
                        )
                        .padding(
                            horizontal = 14.dp,
                            vertical = 6.dp
                        )
                ) {

                    Text(
                        text = dataFormatada,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },

        // Conteúdo

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    ),

                horizontalAlignment = Alignment.CenterHorizontally,

                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                if (simples) {

                    Text(
                        text = if (concluido) {

                            "Este hábito já foi concluído nesse dia."

                        } else {

                            "Você realizou este hábito nesse dia?"
                        },

                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )

                    if (concluido) {

                        Text(
                            text = "Você pode desfazer a conclusão.",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                } else {

                    // Meta diária

                    Text(
                        text = "Meta de " +
                                formatarQuantidadeCalendario(
                                    habito.meta
                                ) +
                                " ${habito.unidade.orEmpty()}",

                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Campo de quantidade

                    OutlinedTextField(

                        value = quantidadeTexto,

                        onValueChange = {
                            quantidadeTexto = it
                        },

                        modifier = Modifier.fillMaxWidth(),

                        label = {
                            Text("Quantidade realizada")
                        },

                        suffix = {
                            Text(
                                text = habito.unidade.orEmpty(),
                                fontSize = 12.sp
                            )
                        },

                        singleLine = true,

                        enabled = !salvando,

                        shape = RoundedCornerShape(16.dp),

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),

                        isError = quantidadeTexto.isNotBlank() &&
                                !quantidadeValida,

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cor
                        )
                    )

                    if (
                        quantidadeTexto.isNotBlank() &&
                        !quantidadeValida
                    ) {

                        Text(
                            text = "Informe uma quantidade válida.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Text(
                        text = "Informe o total realizado nesse dia.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Progresso em tempo real

                    if (
                        quantidadeValida &&
                        quantidadeDigitada != null &&
                        quantidadeDigitada > 0.0
                    ) {

                        val progresso =
                            (quantidadeDigitada / habito.meta)
                                .toFloat()
                                .coerceIn(0f, 1f)

                        LinearProgressIndicator(
                            progress = { progresso },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),

                            color = cor,

                            trackColor = cor.copy(
                                alpha = 0.15f
                            )
                        )

                        Text(
                            text = if (
                                quantidadeDigitada >= habito.meta
                            ) {

                                "✨ Meta atingida!"

                            } else {

                                "${(progresso * 100).toInt()}% da meta"
                            },

                            fontWeight = FontWeight.Bold,

                            fontSize = 14.sp
                        )
                    }

                    // Zerar progresso

                    if (detalhe.quantidade > 0.0) {

                        TextButton(
                            enabled = !salvando,

                            onClick = {
                                quantidadeTexto = "0"
                            }
                        ) {

                            Text(
                                text = "Zerar progresso",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Mensagem de erro

                if (erro != null) {

                    Text(
                        text = erro,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },

        // Botão principal

        confirmButton = {

            Button(

                enabled = !salvando &&
                        (simples || quantidadeValida),

                onClick = {

                    if (simples) {

                        aoSalvar(
                            if (concluido) {
                                0.0
                            } else {
                                1.0
                            }
                        )

                    } else {

                        quantidadeDigitada?.let {

                            aoSalvar(it)
                        }
                    }
                },

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = corBotao,
                    contentColor = corTextoBotao
                )
            ) {

                if (salvando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = corTextoBotao
                    )

                } else {

                    Text(
                        text = when {

                            !simples ->
                                "Salvar"

                            concluido ->
                                "Desfazer conclusão"

                            else ->
                                "✓ Concluir"
                        },

                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },

        // Botão cancelar

        dismissButton = {

            TextButton(
                enabled = !salvando,
                onClick = aoFechar
            ) {

                Text("Cancelar")
            }
        }
    )
}

// ==========================================
// FORMATAÇÃO DE QUANTIDADES
// ==========================================

private fun formatarQuantidadeCalendario(
    valor: Double
): String {

    return valor
        .toString()
        .removeSuffix(".0")
        .replace('.', ',')
}