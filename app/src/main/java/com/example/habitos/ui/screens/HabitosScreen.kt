package com.example.habitos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitos.data.entity.Habito
import com.example.habitos.ui.components.*
import com.example.habitos.ui.viewmodel.HabitoViewModel
import kotlinx.coroutines.CancellationException

@Composable
fun HabitosScreen(
    viewModel: HabitoViewModel = viewModel()
) {

    val habitos by viewModel.habitos.collectAsStateWithLifecycle()
    val ocupado by viewModel.ocupado.collectAsStateWithLifecycle()
    val erro by viewModel.erro.collectAsStateWithLifecycle()

    // Estados do formulário
    var mostrarCadastro by remember {
        mutableStateOf(false)
    }

    var habitoEdicao by remember {
        mutableStateOf<Habito?>(null)
    }

    var diasEdicao by remember {
        mutableStateOf<List<Int>?>(null)
    }

    var erroCarregamento by remember {
        mutableStateOf<String?>(null)
    }

    // Estado da confirmação de exclusão
    var habitoExclusao by remember {
        mutableStateOf<Habito?>(null)
    }

    // Carregar os dias da semana para edição
    LaunchedEffect(mostrarCadastro, habitoEdicao?.idHabito) {

        val habito = habitoEdicao

        if (mostrarCadastro && habito != null) {

            try {

                diasEdicao = viewModel.listarDias(
                    habito.idHabito
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                erroCarregamento = "Não foi possível carregar o hábito."
            }
        }
    }

    Scaffold(

        // Botão para cadastrar um novo hábito
        floatingActionButton = {

            ExtendedFloatingActionButton(

                onClick = {

                    viewModel.limparErro()

                    habitoEdicao = null
                    diasEdicao = (1..7).toList()
                    erroCarregamento = null

                    mostrarCadastro = true
                },

                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),

                icon = {
                    Text("+", fontSize = 24.sp)
                },

                text = {
                    Text("Novo hábito")
                }
            )
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Cabeçalho da página
            item {

                CabecalhoPagina(
                    titulo = "Hábitos",
                    descricao = "${habitos.size} hábitos cadastrados"
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Mensagem quando não existem hábitos
            if (habitos.isEmpty()) {

                item {

                    CardPainel {

                        Text("Nenhum hábito cadastrado.")

                        Text(
                            text = "Toque em Novo hábito para começar.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Lista de hábitos cadastrados
            items(
                items = habitos,
                key = { it.idHabito }
            ) { habito ->

                CardPainel {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // Ícone personalizado do hábito
                        HabitoIcone(
                            cor = habito.cor,
                            icone = habito.icone
                        )

                        Spacer(
                            modifier = Modifier.width(12.dp)
                        )

                        // Informações do hábito
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {

                            Text(
                                text = habito.nome,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = if (habito.tipo == "SIMPLES") {
                                    "Hábito simples"
                                } else {
                                    "${habito.meta.toString().removeSuffix(".0")} " +
                                            "${habito.unidade} por dia"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Botão personalizado de edição
                        AcaoHabito(
                            tipo = TipoAcaoHabito.EDITAR,
                            aoClicar = {

                                viewModel.limparErro()

                                habitoEdicao = habito
                                diasEdicao = null
                                erroCarregamento = null

                                mostrarCadastro = true
                            }
                        )

                        // Botão personalizado de exclusão
                        AcaoHabito(
                            tipo = TipoAcaoHabito.EXCLUIR,
                            aoClicar = {

                                viewModel.limparErro()
                                habitoExclusao = habito
                            }
                        )
                    }
                }
            }
        }
    }

    // Formulário de cadastro ou edição
    if (mostrarCadastro) {

        val dias = diasEdicao

        if (dias != null) {

            CadastroHabitoDialog(

                ocupado = ocupado,
                erro = erro,
                habitoExistente = habitoEdicao,
                diasIniciais = dias,

                aoCancelar = {

                    mostrarCadastro = false
                    viewModel.limparErro()
                },

                aoSalvar = { habito, diasSelecionados ->

                    if (habitoEdicao == null) {

                        // Cadastrar um novo hábito
                        viewModel.criar(
                            habito,
                            diasSelecionados
                        ) {
                            mostrarCadastro = false
                        }

                    } else {

                        // Atualizar um hábito existente
                        viewModel.atualizar(
                            habito,
                            diasSelecionados
                        ) {
                            mostrarCadastro = false
                        }
                    }
                }
            )

        } else {

            // Aguardar carregamento dos dias do hábito
            AlertDialog(

                onDismissRequest = {
                    mostrarCadastro = false
                },

                title = {
                    Text("Editar hábito")
                },

                text = {

                    if (erroCarregamento != null) {

                        Text(erroCarregamento ?: "")

                    } else {

                        CircularProgressIndicator()
                    }
                },

                confirmButton = {

                    TextButton(
                        onClick = {
                            mostrarCadastro = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }

    // Confirmação de exclusão
    habitoExclusao?.let { habito ->

        AlertDialog(

            onDismissRequest = {

                if (!ocupado) {
                    habitoExclusao = null
                }
            },

            title = {
                Text("Excluir hábito?")
            },

            text = {

                Column {

                    Text(
                        "Deseja excluir o hábito \"${habito.nome}\"? " +
                                "Seu histórico também será excluído."
                    )

                    if (erro != null) {

                        Text(
                            text = erro ?: "",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    enabled = !ocupado,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),

                    onClick = {

                        viewModel.excluir(habito) {
                            habitoExclusao = null
                        }
                    }

                ) {
                    Text("Excluir")
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !ocupado,
                    onClick = {
                        habitoExclusao = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}