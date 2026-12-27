package com.example.habitos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.glance.appwidget.updateAll
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.repository.HabitoRepository
import com.example.habitos.data.repository.RegistroRepository
import com.example.habitos.widget.HabitoWidget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DiaAtual(
    val data: String,
    val diaSemana: Int
)

data class HabitoComProgresso(

    val habito: Habito,

    val quantidade: Double,

    val metaSemanal: Int = 7,

    val concluidosSemana: Int = 0,

    val planejadoHoje: Boolean = true
) {

    // Conclusão exclusivamente do dia atual
    val concluido: Boolean
        get() = quantidade >= habito.meta

    // Progresso quantitativo diário
    val progresso: Float
        get() = (quantidade / habito.meta)
            .coerceIn(0.0, 1.0)
            .toFloat()

    // Flexibilidade automática
    val flexivel: Boolean
        get() = metaSemanal < 7

    // Verifica se a meta semanal foi atingida
    val metaSemanalAtingida: Boolean
        get() = metaSemanal > 0 &&
                concluidosSemana >= metaSemanal

    // Percentual semanal limitado a 100%
    val progressoSemanal: Float
        get() = if (metaSemanal > 0) {

            (concluidosSemana.toFloat() / metaSemanal)
                .coerceIn(0f, 1f)

        } else {

            0f
        }

    // Define se o hábito participa do resumo diário
    val contaNoResumo: Boolean
        get() {

            if (!flexivel) return true

            if (concluido) return true

            return planejadoHoje && !metaSemanalAtingida
        }
}

data class HojeUiState(

    val dia: DiaAtual,

    val habitos: List<HabitoComProgresso> = emptyList(),

    val carregando: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class HojeViewModel(application: Application) :
    AndroidViewModel(application) {

    private val banco = AppDatabase.getDatabase(application)

    private val habitoRepository = HabitoRepository(banco)

    private val registroRepository = RegistroRepository(banco)

    private val _dia = MutableStateFlow(obterDiaAtual())

    private val _ocupado = MutableStateFlow(false)

    val ocupado = _ocupado.asStateFlow()

    private val _erro = MutableStateFlow<String?>(null)

    val erro = _erro.asStateFlow()

    val estado = _dia.flatMapLatest { dia ->

        val inicioSemana = obterInicioSemana(dia.data)

        habitoRepository.listarComHistorico()
            .map { historicos ->

                val lista = historicos.map { dados ->

                    val habito = dados.habito

                    val diasProgramados = dados.dias
                        .map {
                            it.diaSemana
                        }
                        .toSet()

                    val quantidadeHoje = dados.registros
                        .firstOrNull {
                            it.data == dia.data
                        }?.quantidade ?: 0.0

                    // Conta todos os dias realizados
                    // independentemente do planejamento
                    val concluidosSemana = dados.registros
                        .filter {

                            it.data >= inicioSemana &&
                                    it.data <= dia.data &&
                                    it.data >= habito.dataCriacao &&
                                    it.quantidade >= habito.meta
                        }
                        .map {
                            it.data
                        }
                        .distinct()
                        .size

                    HabitoComProgresso(

                        habito = habito,

                        quantidade = quantidadeHoje,

                        metaSemanal = diasProgramados.size,

                        concluidosSemana = concluidosSemana,

                        planejadoHoje =
                            dia.diaSemana in diasProgramados
                    )
                }

                HojeUiState(
                    dia = dia,
                    habitos = lista,
                    carregando = false
                )

            }.onStart {

                emit(HojeUiState(dia = dia))
            }

    }.stateIn(

        scope = viewModelScope,

        started = SharingStarted.WhileSubscribed(5000),

        initialValue = HojeUiState(
            dia = _dia.value
        )
    )

    // Salvar progresso
    fun salvarProgresso(
        idHabito: Long,
        data: String,
        quantidade: Double
    ) {

        if (_ocupado.value) return

        _ocupado.value = true
        _erro.value = null

        viewModelScope.launch {

            try {

                registroRepository.salvarProgresso(
                    idHabito = idHabito,
                    data = data,
                    quantidade = quantidade
                )

                atualizarWidgets()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _erro.value = e.message
                    ?: "Erro ao registrar progresso."

            } finally {

                _ocupado.value = false
            }
        }
    }

    // Atualizar widgets
    private suspend fun atualizarWidgets() {

        try {

            HabitoWidget().updateAll(
                getApplication<Application>()
            )

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            android.util.Log.w(
                "Habitos",
                "Erro ao atualizar widgets.",
                e
            )
        }
    }

    fun limparErro() {

        _erro.value = null
    }

    fun atualizarDia() {

        _dia.value = obterDiaAtual()
    }

    private fun obterDiaAtual(): DiaAtual {

        val calendario = Calendar.getInstance()

        val data = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.ROOT
        ).format(calendario.time)

        val diaSemana =
            (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1

        return DiaAtual(
            data = data,
            diaSemana = diaSemana
        )
    }

    // Segunda-feira da semana atual
    private fun obterInicioSemana(data: String): String {

        val formato = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.ROOT
        )

        val calendario = Calendar.getInstance()

        calendario.time = formato.parse(data)
            ?: return data

        val diaSemana =
            (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1

        calendario.add(
            Calendar.DAY_OF_MONTH,
            1 - diaSemana
        )

        return formato.format(calendario.time)
    }
}