package com.example.habitos.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.habitos.data.entity.Habito
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CadastroHabitoDialog(
    ocupado: Boolean,
    erro: String?,
    aoCancelar: () -> Unit,
    aoSalvar: (Habito, List<Int>) -> Unit,
    habitoExistente: Habito? = null,
    diasIniciais: List<Int> = (1..7).toList()
) {

    val editando = habitoExistente != null

    var nome by remember {
        mutableStateOf(habitoExistente?.nome ?: "")
    }

    var tipo by remember {
        mutableStateOf(
            habitoExistente?.tipo ?: "SIMPLES"
        )
    }

    var meta by remember {
        mutableStateOf(
            habitoExistente?.meta?.toString() ?: ""
        )
    }

    var unidade by remember {
        mutableStateOf(
            habitoExistente?.unidade ?: ""
        )
    }

    var dias by remember {
        mutableStateOf(diasIniciais.distinct())
    }

    var erroLocal by remember {
        mutableStateOf<String?>(null)
    }

    val diasSemana = listOf(
        "Seg", "Ter", "Qua", "Qui",
        "Sex", "Sáb", "Dom"
    )

    var cor by remember {
        mutableStateOf(
            habitoExistente?.cor ?: "#915AC5"
        )
    }

    var icone by remember {
        mutableStateOf(
            habitoExistente?.icone ?: "✨"
        )
    }

    AlertDialog(

        onDismissRequest = {
            if (!ocupado) aoCancelar()
        },

        title = {
            Text(
                if (editando) {
                    "Editar hábito"
                } else {
                    "Novo hábito"
                }
            )
        },

        text = {

            Column(

                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(

                    value = nome,

                    onValueChange = {
                        nome = it
                        erroLocal = null
                    },

                    label = {
                        Text("Nome do hábito")
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Tipo de hábito",
                    style = MaterialTheme.typography.titleSmall
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    FilterChip(
                        selected = tipo == "SIMPLES",
                        onClick = {
                            tipo = "SIMPLES"
                        },
                        label = {
                            Text("Simples")
                        }
                    )

                    FilterChip(
                        selected = tipo == "QUANTITATIVO",
                        onClick = {
                            tipo = "QUANTITATIVO"
                        },
                        label = {
                            Text("Quantitativo")
                        }
                    )
                }

                if (tipo == "QUANTITATIVO") {

                    OutlinedTextField(

                        value = meta,

                        onValueChange = {
                            meta = it
                            erroLocal = null
                        },

                        label = {
                            Text("Meta diária")
                        },

                        singleLine = true,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),

                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(

                        value = unidade,

                        onValueChange = {
                            unidade = it
                            erroLocal = null
                        },

                        label = {
                            Text("Unidade (ex.: páginas)")
                        },

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Planejamento semanal
                Text(
                    text = "Dias da semana",
                    style = MaterialTheme.typography.titleSmall
                )

                diasSemana.chunked(4)
                    .forEachIndexed { linha, grupo ->

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            grupo.forEachIndexed { indice, dia ->

                                val numero =
                                    linha * 4 + indice + 1

                                FilterChip(

                                    selected = numero in dias,

                                    onClick = {

                                        erroLocal = null

                                        dias = if (numero in dias) {

                                            dias - numero

                                        } else {

                                            (dias + numero).sorted()
                                        }
                                    },

                                    label = {
                                        Text(dia)
                                    }
                                )
                            }
                        }
                    }

                // Frequência calculada automaticamente
                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(18.dp),

                    color = MaterialTheme.colorScheme
                        .primaryContainer.copy(alpha = 0.65f)
                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(5.dp)
                    ) {

                        Text(
                            text = "Frequência",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(

                            text = when (dias.size) {

                                0 -> "Selecione os dias"

                                1 -> "1 vez por semana"

                                7 -> "Todos os dias"

                                else -> "${dias.size} vezes por semana"
                            },

                            style = MaterialTheme.typography.titleMedium,

                            color = MaterialTheme.colorScheme
                                .onPrimaryContainer
                        )

                        if (dias.size in 1..6) {

                            Text(
                                text = "Você pode realizar este hábito em qualquer dia da semana.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme
                                    .onPrimaryContainer
                            )
                        }
                    }
                }

                // Personalização visual
                SeletorVisualHabito(
                    cor = cor,
                    icone = icone,
                    aoSelecionarCor = {
                        cor = it
                    },
                    aoSelecionarIcone = {
                        icone = it
                    }
                )

                val mensagem = erroLocal ?: erro

                if (mensagem != null) {

                    Text(
                        text = mensagem,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },

        confirmButton = {

            Button(

                enabled = !ocupado,

                onClick = {

                    erroLocal = null

                    val valorMeta = if (tipo == "SIMPLES") {

                        1.0

                    } else {

                        meta.trim()
                            .replace(',', '.')
                            .toDoubleOrNull()
                    }

                    when {

                        nome.isBlank() -> {

                            erroLocal =
                                "Informe o nome do hábito."
                        }

                        dias.isEmpty() -> {

                            erroLocal =
                                "Selecione pelo menos um dia."
                        }

                        valorMeta == null ||
                                !valorMeta.isFinite() ||
                                valorMeta <= 0 -> {

                            erroLocal =
                                "Informe uma meta válida."
                        }

                        tipo == "QUANTITATIVO" &&
                                unidade.isBlank() -> {

                            erroLocal =
                                "Informe uma unidade."
                        }

                        else -> {

                            val dataAtual = SimpleDateFormat(
                                "yyyy-MM-dd",
                                Locale.ROOT
                            ).format(Date())

                            val habito = Habito(

                                idHabito =
                                    habitoExistente?.idHabito ?: 0L,

                                nome = nome.trim(),

                                tipo = tipo,

                                meta = valorMeta,

                                unidade = if (tipo == "SIMPLES") {
                                    null
                                } else {
                                    unidade.trim()
                                },

                                cor = cor,

                                icone = icone,

                                dataCriacao =
                                    habitoExistente?.dataCriacao
                                        ?: dataAtual
                            )

                            aoSalvar(
                                habito,
                                dias.distinct().sorted()
                            )
                        }
                    }
                }
            ) {

                Text(
                    if (ocupado) "Salvando..." else "Salvar"
                )
            }
        },

        dismissButton = {

            TextButton(
                enabled = !ocupado,
                onClick = aoCancelar
            ) {
                Text("Cancelar")
            }
        }
    )
}