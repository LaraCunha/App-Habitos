package com.example.habitos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.entity.Registro
import com.example.habitos.data.repository.HabitoRepository
import com.example.habitos.data.repository.RegistroRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ==========================================
// INFORMAÇÕES DO MÊS
// ==========================================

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
            "Janeiro",
            "Fevereiro",
            "Março",
            "Abril",
            "Maio",
            "Junho",
            "Julho",
            "Agosto",
            "Setembro",
            "Outubro",
            "Novembro",
            "Dezembro"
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

// ==========================================
// HISTÓRICO
// ==========================================

data class RegistroHistorico(
    val registro: Registro,
    val habito: Habito
)

// ==========================================
// ESTADO DA TELA
// ==========================================

data class CalendarioUiState(
    val mes: MesCalendario,
    val habitos: List<Habito> = emptyList(),
    val historico: Map<String, List<RegistroHistorico>> =
        emptyMap(),
    val carregando: Boolean = true
)

// ==========================================
// ESTADO DA EDIÇÃO
// ==========================================

data class EdicaoCalendarioState(
    val salvando: Boolean = false,
    val erro: String? = null
)

// ==========================================
// VIEWMODEL
// ==========================================

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarioViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val banco =
        AppDatabase.getDatabase(application)

    private val habitoRepository =
        HabitoRepository(banco)

    private val registroRepository =
        RegistroRepository(banco)

    private val _mes =
        MutableStateFlow(obterMesAtual())

    private val _hoje =
        MutableStateFlow(obterDataAtual())

    val hoje = _hoje.asStateFlow()

    private val _edicao =
        MutableStateFlow(EdicaoCalendarioState())

    val edicao = _edicao.asStateFlow()

    // ==========================================
    // CARREGAR CALENDÁRIO
    // ==========================================

    val estado = _mes.flatMapLatest { mes ->

        combine(

            habitoRepository.listar(),

            registroRepository.listarPorPeriodo(
                inicio = mes.dataDoDia(1),
                fim = mes.dataDoDia(
                    mes.quantidadeDias
                )
            )

        ) { habitos, registros ->

            val habitosPorId = habitos.associateBy {
                it.idHabito
            }

            val historico = registros.mapNotNull {
                    registro ->

                val habito =
                    habitosPorId[registro.idHabito]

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

            emit(
                CalendarioUiState(
                    mes = mes
                )
            )
        }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(
            5000
        ),
        initialValue = CalendarioUiState(
            mes = _mes.value
        )
    )

    // ==========================================
    // SALVAR PROGRESSO RETROATIVO
    // ==========================================

    fun salvarProgresso(
        habito: Habito,
        data: String,
        quantidade: Double,
        aoSalvar: () -> Unit
    ) {

        if (_edicao.value.salvando) return

        _edicao.value = EdicaoCalendarioState(
            salvando = true
        )

        viewModelScope.launch {

            try {

                val dataAtual = obterDataAtual()

                val formatador = SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.ROOT
                ).apply {
                    isLenient = false
                }

                val dataConvertida = runCatching {
                    formatador.parse(data)
                }.getOrNull()

                require(
                    dataConvertida != null &&
                            formatador.format(dataConvertida) == data
                ) {
                    "Data inválida."
                }

                require(data < dataAtual) {
                    "Selecione uma data anterior a hoje."
                }

                require(
                    data >= habito.dataCriacao.take(10)
                ) {
                    "O hábito ainda não existia nessa data."
                }

                require(
                    quantidade.isFinite() &&
                            quantidade >= 0.0
                ) {
                    "Informe uma quantidade válida."
                }

                if (habito.tipo == "SIMPLES") {

                    require(
                        quantidade == 0.0 ||
                                quantidade == 1.0
                    ) {
                        "Valor inválido para um hábito simples."
                    }
                }

                registroRepository.salvarProgresso(
                    idHabito = habito.idHabito,
                    data = data,
                    quantidade = quantidade
                )

                _edicao.value =
                    EdicaoCalendarioState()

                aoSalvar()

            } catch (erro: CancellationException) {

                throw erro

            } catch (erro: Exception) {

                _edicao.value = EdicaoCalendarioState(
                    salvando = false,
                    erro = erro.message
                        ?: "Não foi possível salvar o progresso."
                )
            }
        }
    }

    // ==========================================
    // LIMPAR ERROS
    // ==========================================

    fun limparErro() {

        if (!_edicao.value.salvando) {

            _edicao.value =
                EdicaoCalendarioState()
        }
    }

    // ==========================================
    // ATUALIZAR DATA
    // ==========================================

    fun atualizarDia() {

        _hoje.value = obterDataAtual()
    }

    private fun obterDataAtual(): String {

        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.ROOT
        ).format(
            Calendar.getInstance().time
        )
    }

    // ==========================================
    // NAVEGAÇÃO ENTRE MESES
    // ==========================================

    fun mesAnterior() {

        mudarMes(-1)
    }

    fun proximoMes() {

        mudarMes(1)
    }

    private fun mudarMes(
        quantidade: Int
    ) {

        val calendario = _mes.value.calendario()

        calendario.add(
            Calendar.MONTH,
            quantidade
        )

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