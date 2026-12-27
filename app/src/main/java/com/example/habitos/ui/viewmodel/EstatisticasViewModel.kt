package com.example.habitos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.repository.HabitoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

// Mantido para compatibilidade com o gráfico existente

data class PontoFrequencia(
    val rotulo: String,
    val concluidos: Int,
    val previstos: Int
) {
    val percentual: Float?
        get() = if (previstos > 0) {
            (concluidos.toFloat() / previstos * 100f)
                .coerceIn(0f, 100f)
        } else {
            null
        }
}

// ==========================================
// ESTADO DA TELA
// ==========================================

data class EstatisticasUiState(
    val estatisticas: List<AnaliseHabito> = emptyList(),
    val carregando: Boolean = true,
    val erro: String? = null
) {

    val totalHabitos: Int
        get() = estatisticas.size

    val totalConclusoes: Int
        get() = estatisticas.sumOf {
            it.datasConcluidas.size
        }

    val totalMedalhas: Int
        get() = estatisticas.sumOf {
            it.medalhasDesbloqueadas
        }

    val totalSemanasCompletas: Int
        get() = estatisticas.sumOf {
            it.semanasCompletas
        }

    val conclusoesMes: Int
        get() = estatisticas.sumOf {
            it.conclusoes.mes.toInt()
        }

    val taxaGeral: Double?
        get() {

            val realizados = estatisticas.sumOf {
                it.sucesso.realizados
            }

            val previstos = estatisticas.sumOf {
                it.sucesso.previstos
            }

            return if (previstos > 0) {

                (realizados.toDouble() / previstos * 100.0)
                    .coerceIn(0.0, 100.0)

            } else {
                null
            }
        }
}

// ==========================================
// VIEWMODEL
// ==========================================

class EstatisticasViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val banco =
        AppDatabase.getDatabase(application)

    private val repository =
        HabitoRepository(banco)

    private val hoje = MutableStateFlow(
        CalculadoraEstatisticas.dataHoje()
    )

    val estado: StateFlow<EstatisticasUiState> =
        combine(
            repository.listarComHistorico(),
            hoje
        ) { habitos, dataAtual ->

            val analises = habitos.map { dados ->

                CalculadoraEstatisticas.calcular(
                    dados = dados,
                    hoje = dataAtual
                )
            }

            EstatisticasUiState(
                estatisticas = analises,
                carregando = false
            )
        }
            .flowOn(Dispatchers.Default)
            .catch { erro ->

                emit(
                    EstatisticasUiState(
                        carregando = false,
                        erro = erro.message
                            ?: "Erro ao carregar estatísticas."
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(
                    5000
                ),
                initialValue = EstatisticasUiState()
            )

    fun atualizarDia() {

        hoje.value =
            CalculadoraEstatisticas.dataHoje()
    }
}