package com.example.habitos.widget

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.repository.HabitoRepository
import com.example.habitos.data.repository.RegistroRepository
import com.example.habitos.ui.theme.HabitosTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.math.BigDecimal

private const val EXTRA_HABITO = "id_habito_widget"

private val CHAVE_QUANTITATIVO =
    ActionParameters.Key<Long>(EXTRA_HABITO)

// Define o comportamento de cada tipo de widget
internal fun acaoHabitoWidget(habito: Habito): Action {

    return if (habito.tipo == "QUANTITATIVO") {

        actionStartActivity<RegistrarQuantidadeWidgetActivity>(
            actionParametersOf(
                CHAVE_QUANTITATIVO to habito.idHabito
            )
        )

    } else {

        actionRunCallback<AlternarHabitoAction>()
    }
}

private fun formatarQuantidade(valor: Double): String {

    return BigDecimal.valueOf(valor)
        .stripTrailingZeros()
        .toPlainString()
        .replace('.', ',')
}

class RegistrarQuantidadeWidgetActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val idHabito = intent.getLongExtra(
            EXTRA_HABITO,
            -1L
        )

        if (idHabito == -1L) {
            finish()
            return
        }

        val banco = AppDatabase.getDatabase(applicationContext)

        val habitoRepository = HabitoRepository(banco)
        val registroRepository = RegistroRepository(banco)

        val (data, diaSemana) = diaAtual()

        lifecycleScope.launch {

            val habito = habitoRepository
                .listarPorDia(diaSemana)
                .first()
                .firstOrNull {
                    it.idHabito == idHabito &&
                            it.tipo == "QUANTITATIVO"
                }

            if (habito == null) {

                Toast.makeText(
                    this@RegistrarQuantidadeWidgetActivity,
                    "Hábito indisponível hoje.",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
                return@launch
            }

            val quantidadeAtual = registroRepository
                .listarPorData(data)
                .first()
                .firstOrNull {
                    it.idHabito == idHabito
                }?.quantidade ?: 0.0

            setContent {

                HabitosTheme {

                    var quantidade by remember {
                        mutableStateOf(
                            formatarQuantidade(quantidadeAtual)
                        )
                    }

                    var erro by remember {
                        mutableStateOf<String?>(null)
                    }

                    var salvando by remember {
                        mutableStateOf(false)
                    }

                    AlertDialog(

                        onDismissRequest = {
                            if (!salvando) {
                                finish()
                            }
                        },

                        title = {
                            Text(
                                text = habito.nome,
                                style = MaterialTheme.typography.headlineSmall
                            )
                        },

                        text = {

                            Column {

                                Text(
                                    text = "Meta diária: ${
                                        formatarQuantidade(habito.meta)
                                    } ${habito.unidade.orEmpty()}",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Spacer(
                                    modifier = Modifier.height(18.dp)
                                )

                                OutlinedTextField(

                                    value = quantidade,

                                    onValueChange = {
                                        quantidade = it
                                        erro = null
                                    },

                                    label = {
                                        Text("Quantidade de hoje")
                                    },

                                    suffix = {
                                        Text(
                                            habito.unidade.orEmpty()
                                        )
                                    },

                                    modifier = Modifier.fillMaxWidth(),

                                    singleLine = true,

                                    enabled = !salvando,

                                    isError = erro != null,

                                    supportingText = {
                                        erro?.let {
                                            Text(it)
                                        }
                                    },

                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal
                                    )
                                )
                            }
                        },

                        confirmButton = {

                            Button(

                                enabled = !salvando,

                                onClick = {

                                    val novaQuantidade =
                                        quantidade.trim()
                                            .replace(',', '.')
                                            .toDoubleOrNull()

                                    if (
                                        novaQuantidade == null ||
                                        !novaQuantidade.isFinite() ||
                                        novaQuantidade < 0
                                    ) {

                                        erro = "Informe um valor válido."

                                    } else {

                                        salvando = true

                                        lifecycleScope.launch {

                                            try {

                                                if (diaAtual().first != data) {

                                                    erro = "O dia mudou. Abra o widget novamente."
                                                    salvando = false

                                                } else {

                                                    registroRepository.salvarProgresso(
                                                        idHabito = idHabito,
                                                        data = data,
                                                        quantidade = novaQuantidade
                                                    )

                                                    runCatching {
                                                        HabitoWidget().updateAll(
                                                            applicationContext
                                                        )
                                                    }

                                                    finish()
                                                }

                                            } catch (e: Exception) {

                                                erro = "Não foi possível salvar."
                                                salvando = false
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    if (salvando) "Salvando..."
                                    else "Salvar"
                                )
                            }
                        },

                        dismissButton = {

                            TextButton(
                                enabled = !salvando,
                                onClick = { finish() }
                            ) {
                                Text("Cancelar")
                            }
                        }
                    )
                }
            }
        }
    }
}