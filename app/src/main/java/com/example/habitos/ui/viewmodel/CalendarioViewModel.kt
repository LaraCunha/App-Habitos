package com.example.habitos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.entity.Registro
import com.example.habitos.data.repository.HabitoRepository
import com.example.habitos.data.repository.RegistroRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.util.Calendar
import java.util.Locale

data class MesCalendario(
    val ano: Int,
    val mes: Int
) {

    fun calendario(): Calendar {

        return Calendar.getInstance().apply {
            clear()
            set(ano, mes - 1, 1)
        }
    }

    val quantidadeDias: Int
        get() = calendario().getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

    val deslocamento: Int
        get() = (
                calendario().get(Calendar.DAY_OF_WEEK) + 5
                ) % 7

    val nome: String
        get() = listOf(
            "Janeiro", "Fevereiro", "Março",
            "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro",
            "Outubro", "Novembro", "Dezembro"
        )[mes - 1]

    fun dataDoDia(dia: Int): String {

        return String.format(
            Locale.ROOT,
            "%04d-%02d-%02d",
            ano,
            mes,
            dia
        )
    }
}

data class RegistroHistorico(
    val registro: Registro,
    val habito: Habito
)

// Agora inclui todos os hábitos cadastrados
data class CalendarioUiState(
    val mes: MesCalendario,
    val habitos: List<Habito> = emptyList(),
    val historico: Map<String, List<RegistroHistorico>> = emptyMap(),
    val carregando: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarioViewModel(application: Application) :
    AndroidViewModel(application) {

    private val banco = AppDatabase.getDatabase(application)

    private val habitoRepository = HabitoRepository(banco)
    private val registroRepository = RegistroRepository(banco)

    private val _mes = MutableStateFlow(obterMesAtual())

    val estado = _mes.flatMapLatest { mes ->

        combine(
            habitoRepository.listar(),

            registroRepository.listarPorPeriodo(
                inicio = mes.dataDoDia(1),
                fim = mes.dataDoDia(mes.quantidadeDias)
            )

        ) { habitos, registros ->

            val habitosPorId = habitos.associateBy {
                it.idHabito
            }

            val historico = registros.mapNotNull { registro ->

                val habito = habitosPorId[registro.idHabito]

                habito?.let {
                    RegistroHistorico(
                        registro = registro,
                        habito = it
                    )
                }

            }.groupBy {
                it.registro.data
            }

            CalendarioUiState(
                mes = mes,
                habitos = habitos,
                historico = historico,
                carregando = false
            )

        }.onStart {
            emit(CalendarioUiState(mes = mes))
        }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarioUiState(
            mes = _mes.value
        )
    )

    fun mesAnterior() {
        mudarMes(-1)
    }

    fun proximoMes() {
        mudarMes(1)
    }

    private fun mudarMes(quantidade: Int) {

        val calendario = _mes.value.calendario()

        calendario.add(Calendar.MONTH, quantidade)

        _mes.value = MesCalendario(
            ano = calendario.get(Calendar.YEAR),
            mes = calendario.get(Calendar.MONTH) + 1
        )
    }

    private fun obterMesAtual(): MesCalendario {

        val calendario = Calendar.getInstance()

        return MesCalendario(
            ano = calendario.get(Calendar.YEAR),
            mes = calendario.get(Calendar.MONTH) + 1
        )
    }
}