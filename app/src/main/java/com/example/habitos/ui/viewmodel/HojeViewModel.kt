package com.example.habitos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.repository.HabitoRepository
import com.example.habitos.data.repository.RegistroRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Representa a data e o dia da semana atual
data class DiaAtual(
    val data: String,
    val diaSemana: Int
)

// Representa um hábito acompanhado de seu progresso
data class HabitoComProgresso(
    val habito: Habito,
    val quantidade: Double
) {

    // Verifica se o hábito foi concluído
    val concluido: Boolean
        get() = quantidade >= habito.meta

    // Calcula o progresso entre 0 e 1
    val progresso: Float
        get() = (quantidade / habito.meta)
            .coerceIn(0.0, 1.0)
            .toFloat()
}

// Estado da tela Hoje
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

    // Combina os hábitos do dia com os registros de progresso
    val estado = _dia.flatMapLatest { dia ->

        combine(
            habitoRepository.listarPorDia(dia.diaSemana),
            registroRepository.listarPorData(dia.data)
        ) { habitos, registros ->

            val registrosPorHabito = registros.associateBy {
                it.idHabito
            }

            val lista = habitos.map { habito ->

                HabitoComProgresso(
                    habito = habito,
                    quantidade = registrosPorHabito[
                        habito.idHabito
                    ]?.quantidade ?: 0.0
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
        initialValue = HojeUiState(dia = _dia.value)
    )

    // Salvar progresso de um hábito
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
                    idHabito,
                    data,
                    quantidade
                )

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

    fun limparErro() {
        _erro.value = null
    }

    // Atualizar a data caso o dia tenha mudado
    fun atualizarDia() {
        _dia.value = obterDiaAtual()
    }

    // Obter data e dia da semana do celular
    private fun obterDiaAtual(): DiaAtual {

        val calendario = Calendar.getInstance()

        val data = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.ROOT
        ).format(calendario.time)

        // Converter para segunda = 1 e domingo = 7
        val diaSemana =
            (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1

        return DiaAtual(
            data = data,
            diaSemana = diaSemana
        )
    }
}