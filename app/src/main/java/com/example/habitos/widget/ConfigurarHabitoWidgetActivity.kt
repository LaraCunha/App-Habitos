package com.example.habitos.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.lifecycle.lifecycleScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.repository.HabitoRepository
import com.example.habitos.ui.theme.HabitosTheme
import kotlinx.coroutines.launch

class ConfigurarHabitoWidgetActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )

        val resultado = Intent().putExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            appWidgetId
        )

        setResult(Activity.RESULT_CANCELED, resultado)

        if (
            appWidgetId ==
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) {
            finish()
            return
        }

        val banco = AppDatabase.getDatabase(applicationContext)
        val repository = HabitoRepository(banco)

        val fluxo = repository.listar()

        setContent {

            HabitosTheme {

                val habitos by fluxo.collectAsState(
                    initial = emptyList()
                )

                val habitosSimples = habitos.filter {
                    it.tipo == "SIMPLES" || it.tipo == "QUANTITATIVO"
                }

                var salvando by remember {
                    mutableStateOf(false)
                }

                var erro by remember {
                    mutableStateOf<String?>(null)
                }

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(24.dp)
                    ) {

                        Text(
                            text = "Escolher hábito",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Qual hábito você quer colocar na tela inicial?",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.height(24.dp))

                        if (habitosSimples.isEmpty()) {
                            Text(
                                "Nenhum hábito cadastrado."
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            items(
                                items = habitosSimples,
                                key = { it.idHabito }
                            ) { habito ->

                                OutlinedButton(
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !salvando,
                                    onClick = {

                                        salvando = true
                                        erro = null

                                        lifecycleScope.launch {

                                            try {

                                                val glanceId =
                                                    GlanceAppWidgetManager(
                                                        applicationContext
                                                    ).getGlanceIdBy(
                                                        appWidgetId
                                                    )

                                                updateAppWidgetState(
                                                    applicationContext,
                                                    glanceId
                                                ) { preferencias ->

                                                    preferencias[
                                                        CHAVE_HABITO
                                                    ] = habito.idHabito
                                                }

                                                HabitoWidget().update(
                                                    applicationContext,
                                                    glanceId
                                                )

                                                setResult(
                                                    Activity.RESULT_OK,
                                                    resultado
                                                )

                                                finish()

                                            } catch (e: Exception) {

                                                salvando = false
                                                erro = "Não foi possível configurar o widget."
                                            }
                                        }
                                    }
                                ) {

                                    Text(
                                        text = "${habito.icone}  ${habito.nome}",
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }

                        erro?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        TextButton(
                            onClick = { finish() },
                            enabled = !salvando
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }
    }
}