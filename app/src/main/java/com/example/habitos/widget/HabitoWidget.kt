package com.example.habitos.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.currentState
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.room.withTransaction
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.repository.HabitoRepository
import com.example.habitos.data.repository.RegistroRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal val CHAVE_HABITO =
    longPreferencesKey("id_habito")

private data class DadosWidget(
    val habitos: List<Habito>,
    val previstos: Set<Long>,
    val registros: Map<Long, Double>
)

// Data compartilhada com a Activity de quantidade
internal fun diaAtual(): Pair<String, Int> {

    val calendario = Calendar.getInstance()

    val data = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.ROOT
    ).format(calendario.time)

    val diaSemana =
        (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1

    return Pair(data, diaSemana)
}

class HabitoWidget : GlanceAppWidget() {

    override val stateDefinition =
        PreferencesGlanceStateDefinition

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {

        val banco = AppDatabase.getDatabase(context)

        val habitoRepository = HabitoRepository(banco)
        val registroRepository = RegistroRepository(banco)

        val (data, diaSemana) = diaAtual()

        val fluxo = combine(
            habitoRepository.listar(),
            habitoRepository.listarPorDia(diaSemana),
            registroRepository.listarPorData(data)
        ) { habitos, previstos, registros ->

            DadosWidget(
                habitos = habitos,
                previstos = previstos.map {
                    it.idHabito
                }.toSet(),
                registros = registros.associate {
                    it.idHabito to it.quantidade
                }
            )
        }

        val inicial = fluxo.first()

        provideContent {

            val dados by fluxo.collectAsState(
                initial = inicial
            )

            val idHabito =
                currentState<Preferences>()[CHAVE_HABITO]

            // Aceita os dois tipos de hábito
            val habito = dados.habitos.firstOrNull {
                it.idHabito == idHabito
            }

            val previsto = habito != null &&
                    habito.idHabito in dados.previstos

            val quantidade = habito?.let {
                dados.registros[it.idHabito]
            } ?: 0.0

            // Compara o progresso com a meta
            val concluido = habito != null &&
                    quantidade >= habito.meta

            ConteudoWidgetMinimalista(
                habito = habito,
                previsto = previsto,
                concluido = concluido
            )
        }
    }
}

// Ação exclusiva dos hábitos simples
class AlternarHabitoAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        val preferencias = getAppWidgetState(
            context,
            PreferencesGlanceStateDefinition,
            glanceId
        )

        val idHabito =
            preferencias[CHAVE_HABITO] ?: return

        val banco = AppDatabase.getDatabase(context)

        val habitoRepository = HabitoRepository(banco)
        val registroRepository = RegistroRepository(banco)

        val (data, diaSemana) = diaAtual()

        banco.withTransaction {

            val habito = habitoRepository
                .listarPorDia(diaSemana)
                .first()
                .firstOrNull {
                    it.idHabito == idHabito &&
                            it.tipo == "SIMPLES"
                } ?: return@withTransaction

            val quantidade = registroRepository
                .listarPorData(data)
                .first()
                .firstOrNull {
                    it.idHabito == idHabito
                }?.quantidade ?: 0.0

            val novaQuantidade =
                if (quantidade >= 1.0) 0.0 else 1.0

            registroRepository.salvarProgresso(
                idHabito = habito.idHabito,
                data = data,
                quantidade = novaQuantidade
            )
        }

        HabitoWidget().updateAll(context)
    }
}

// Receiver do widget
class HabitoWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget = HabitoWidget()
}