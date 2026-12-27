package com.example.habitos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitos.ui.components.CardHabitoHoje
import com.example.habitos.ui.components.ResumoHoje
import com.example.habitos.ui.viewmodel.HojeViewModel
import com.example.habitos.ui.viewmodel.HabitoComProgresso
import kotlinx.coroutines.delay

@Composable
fun HojeScreen(
    viewModel: HojeViewModel = viewModel()
) {

    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val ocupado by viewModel.ocupado.collectAsStateWithLifecycle()

    val erro by viewModel.erro.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var selecionado by remember {
        mutableStateOf<HabitoComProgresso?>(null)
    }

    var dataSelecionada by remember {
        mutableStateOf("")
    }

    var quantidade by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {

        while (true) {

            viewModel.atualizarDia()

            delay(30_000)
        }
    }

    LaunchedEffect(erro) {

        erro?.let {

            snackbarHostState.showSnackbar(it)

            viewModel.limparErro()
        }
    }

    // Resumo diário
    val total = estado.habitos.count {
        it.contaNoResumo
    }

    val concluidos = estado.habitos.count {
        it.contaNoResumo && it.concluido
    }

    val diasSemana = listOf(
        "Segunda-feira",
        "Terça-feira",
        "Quarta-feira",
        "Quinta-feira",
        "Sexta-feira",
        "Sábado",
        "Domingo"
    )

    val meses = listOf(
        "janeiro", "fevereiro", "março",
        "abril", "maio", "junho",
        "julho", "agosto", "setembro",
        "outubro", "novembro", "dezembro"
    )

    val partesData = estado.dia.data.split("-")

    val dataFormatada =
        "${diasSemana[estado.dia.diaSemana - 1]}, " +
                "${partesData[2].toInt()} de " +
                meses[partesData[1].toInt() - 1]

    Scaffold(

        snackbarHost = {
            SnackbarHost(snackbarHostState)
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
                Arrangement.spacedBy(12.dp)
        ) {

            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = "Hoje",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = dataFormatada,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (estado.carregando) {

                item {

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),

                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator()
                    }
                }

            } else {

                if (total > 0) {

                    item {

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        ResumoHoje(
                            total = total,
                            concluidos = concluidos
                        )
                    }
                }

                // Lista única de hábitos
                item {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),

                        horizontalArrangement =
                            Arrangement.SpaceBetween,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Meus hábitos",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(

                            text = if (total == 0) {
                                "Dia livre"
                            } else {
                                "${total - concluidos} restantes"
                            },

                            style = MaterialTheme.typography.bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                if (estado.habitos.isEmpty()) {

                    item {

                        Surface(

                            modifier = Modifier.fillMaxWidth(),

                            shape = MaterialTheme.shapes.large,

                            color = MaterialTheme.colorScheme.surface
                        ) {

                            Column(

                                modifier = Modifier.padding(24.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally,

                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text("Nenhum hábito cadastrado.")

                                Text(
                                    text = "Adicione hábitos na aba Hábitos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant
                                )
                            }
                        }
                    }

                } else {

                    items(

                        items = estado.habitos,

                        key = {
                            it.habito.idHabito
                        }

                    ) { item ->

                        Column(

                            verticalArrangement =
                                Arrangement.spacedBy(5.dp)
                        ) {

                            CardHabitoHoje(

                                item = item,

                                ocupado = ocupado,

                                aoMarcar = { marcado ->

                                    viewModel.salvarProgresso(

                                        idHabito =
                                            item.habito.idHabito,

                                        data = estado.dia.data,

                                        quantidade = if (marcado) {
                                            1.0
                                        } else {
                                            0.0
                                        }
                                    )
                                },

                                aoRegistrar = {

                                    selecionado = item

                                    dataSelecionada = estado.dia.data

                                    quantidade = item.quantidade
                                        .toString()
                                        .removeSuffix(".0")
                                        .replace('.', ',')
                                }
                            )

                            // Informação discreta da meta semanal
                            if (item.flexivel) {

                                val realizados =
                                    item.concluidosSemana

                                val meta =
                                    item.metaSemanal

                                Text(

                                    text = if (
                                        item.metaSemanalAtingida
                                    ) {

                                        "✓ Meta semanal atingida · $realizados/$meta"

                                    } else {

                                        "$realizados de $meta vezes na semana"
                                    },

                                    modifier = Modifier.padding(
                                        start = 14.dp,
                                        bottom = 4.dp
                                    ),

                                    style = MaterialTheme.typography.labelMedium,

                                    color = if (
                                        item.metaSemanalAtingida
                                    ) {

                                        MaterialTheme.colorScheme.primary

                                    } else {

                                        MaterialTheme.colorScheme
                                            .onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Formulário de progresso quantitativo
    selecionado?.let { item ->

        val valor = quantidade
            .replace(',', '.')
            .toDoubleOrNull()

        val valido = valor != null &&
                valor.isFinite() &&
                valor >= 0

        AlertDialog(

            onDismissRequest = {
                selecionado = null
            },

            title = {
                Text(item.habito.nome)
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text("Informe o total realizado no dia.")

                    OutlinedTextField(

                        value = quantidade,

                        onValueChange = {
                            quantidade = it
                        },

                        label = {
                            Text(
                                item.habito.unidade ?: "Quantidade"
                            )
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),

                        singleLine = true
                    )
                }
            },

            confirmButton = {

                Button(

                    enabled = valido && !ocupado,

                    onClick = {

                        if (valor != null && valido) {

                            viewModel.salvarProgresso(

                                idHabito = item.habito.idHabito,

                                data = dataSelecionada,

                                quantidade = valor
                            )

                            selecionado = null
                        }
                    }
                ) {

                    Text("Salvar")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        selecionado = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}