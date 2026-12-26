package com.example.habitos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.entity.HabitoComHistorico
import com.example.habitos.data.repository.HabitoRepository
import kotlinx.coroutines.flow.*
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

// Representa um ponto do gráfico de frequência
data class PontoFrequencia(
    val rotulo: String,
    val concluidos: Int,
    val previstos: Int
) {

    val percentual: Float?
        get() = if (previstos > 0) {
            concluidos.toFloat() / previstos * 100
        } else {
            null
        }
}

// Estatísticas individuais de um hábito
data class EstatisticaHabito(
    val habito: Habito,
    val diasProgramados: Set<Int>,
    val datasConcluidas: Set<String>,
    val sequenciaAtual: Int,
    val melhorSequencia: Int,
    val hoje: String
) {

    val totalConclusoes: Int
        get() = datasConcluidas.size

    // Frequência mensal em intervalos de sete dias
    fun frequenciaMensal(
        ano: Int,
        mes: Int
    ): List<PontoFrequencia> {

        val ultimoDia = ultimoDiaDoMes(ano, mes)

        return (1..ultimoDia step 7).map { inicio ->

            val fim = minOf(inicio + 6, ultimoDia)

            calcularFrequencia(
                ano = ano,
                mes = mes,
                inicio = inicio,
                fim = fim,
                rotulo = "$inicio-$fim"
            )
        }
    }

    // Frequência anual dividida por mês
    fun frequenciaAnual(ano: Int): List<PontoFrequencia> {

        val meses = listOf(
            "Jan", "Fev", "Mar", "Abr",
            "Mai", "Jun", "Jul", "Ago",
            "Set", "Out", "Nov", "Dez"
        )

        return (1..12).map { mes ->

            calcularFrequencia(
                ano = ano,
                mes = mes,
                inicio = 1,
                fim = ultimoDiaDoMes(ano, mes),
                rotulo = meses[mes - 1]
            )
        }
    }

    // Resumo de um mês inteiro
    fun resumoMensal(
        ano: Int,
        mes: Int
    ): PontoFrequencia {

        return calcularFrequencia(
            ano = ano,
            mes = mes,
            inicio = 1,
            fim = ultimoDiaDoMes(ano, mes),
            rotulo = "Mês"
        )
    }

    // Calcular a frequência de determinado período
    private fun calcularFrequencia(
        ano: Int,
        mes: Int,
        inicio: Int,
        fim: Int,
        rotulo: String
    ): PontoFrequencia {

        var previstos = 0
        var concluidos = 0

        for (dia in inicio..fim) {

            val calendario = criarCalendario(ano, mes, dia)
            val data = formatarData(calendario)

            // Ignorar datas anteriores à criação ou futuras
            if (data < habito.dataCriacao || data > hoje) {
                continue
            }

            val diaSemana = obterDiaSemana(calendario)

            // Considerar apenas dias programados
            if (diaSemana in diasProgramados) {

                previstos++

                if (data in datasConcluidas) {
                    concluidos++
                }
            }
        }

        return PontoFrequencia(
            rotulo = rotulo,
            concluidos = concluidos,
            previstos = previstos
        )
    }
}

// Estado da tela de estatísticas
data class EstatisticasUiState(
    val estatisticas: List<EstatisticaHabito> = emptyList(),
    val carregando: Boolean = true,
    val erro: String? = null
) {

    val totalConclusoes: Int
        get() = estatisticas.sumOf {
            it.totalConclusoes
        }

    val maiorSequencia: Int
        get() = estatisticas.maxOfOrNull {
            it.melhorSequencia
        } ?: 0
}

class EstatisticasViewModel(application: Application) :
    AndroidViewModel(application) {

    private val banco = AppDatabase.getDatabase(application)
    private val repository = HabitoRepository(banco)

    private val _hoje = MutableStateFlow(
        formatarData(GregorianCalendar())
    )

    // Observar todos os hábitos e seus históricos
    val estado = combine(
        repository.listarComHistorico(),
        _hoje
    ) { habitos, hoje ->

        EstatisticasUiState(
            estatisticas = habitos.map {
                calcularEstatistica(it, hoje)
            },
            carregando = false
        )

    }.catch { erro ->

        emit(
            EstatisticasUiState(
                carregando = false,
                erro = erro.message
                    ?: "Erro ao carregar estatísticas."
            )
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EstatisticasUiState()
    )

    // Atualizar a referência do dia atual
    fun atualizarDia() {
        _hoje.value = formatarData(GregorianCalendar())
    }

    // Calcular as estatísticas individuais
    private fun calcularEstatistica(
        dados: HabitoComHistorico,
        hoje: String
    ): EstatisticaHabito {

        val habito = dados.habito

        val diasProgramados = dados.dias.map {
            it.diaSemana
        }.toSet()

        // Selecionar somente datas com meta atingida
        val datasConcluidas = dados.registros.filter {

            it.quantidade >= habito.meta &&
                    it.data >= habito.dataCriacao &&
                    it.data <= hoje

        }.map {
            it.data
        }.toSet()

        var sequenciaAtual = 0
        var melhorSequencia = 0

        val calendario = calendarioDaData(habito.dataCriacao)
            ?: GregorianCalendar()

        // Percorrer os dias desde o cadastro do hábito
        while (formatarData(calendario) <= hoje) {

            val data = formatarData(calendario)
            val diaSemana = obterDiaSemana(calendario)

            if (diaSemana in diasProgramados) {

                if (data in datasConcluidas) {

                    sequenciaAtual++

                    melhorSequencia = maxOf(
                        melhorSequencia,
                        sequenciaAtual
                    )

                } else if (data != hoje) {

                    // Um dia programado perdido encerra a sequência
                    sequenciaAtual = 0
                }
            }

            calendario.add(Calendar.DAY_OF_MONTH, 1)
        }

        return EstatisticaHabito(
            habito = habito,
            diasProgramados = diasProgramados,
            datasConcluidas = datasConcluidas,
            sequenciaAtual = sequenciaAtual,
            melhorSequencia = melhorSequencia,
            hoje = hoje
        )
    }
}

// Funções auxiliares de data

private fun criarCalendario(
    ano: Int,
    mes: Int,
    dia: Int
): Calendar {

    return GregorianCalendar().apply {
        clear()
        set(ano, mes - 1, dia, 12, 0, 0)
    }
}

private fun ultimoDiaDoMes(
    ano: Int,
    mes: Int
): Int {

    return criarCalendario(ano, mes, 1)
        .getActualMaximum(Calendar.DAY_OF_MONTH)
}

private fun obterDiaSemana(
    calendario: Calendar
): Int {

    return (
            calendario.get(Calendar.DAY_OF_WEEK) + 5
            ) % 7 + 1
}

private fun formatarData(
    calendario: Calendar
): String {

    return String.format(
        Locale.ROOT,
        "%04d-%02d-%02d",
        calendario.get(Calendar.YEAR),
        calendario.get(Calendar.MONTH) + 1,
        calendario.get(Calendar.DAY_OF_MONTH)
    )
}

private fun calendarioDaData(
    data: String
): Calendar? {

    return try {

        val partes = data.split("-")

        val calendario = criarCalendario(
            partes[0].toInt(),
            partes[1].toInt(),
            partes[2].toInt()
        )

        calendario.isLenient = false

        // Forçar a validação da data
        calendario.timeInMillis

        calendario

    } catch (e: Exception) {
        null
    }
}