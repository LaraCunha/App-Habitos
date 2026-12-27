package com.example.habitos.ui.viewmodel

import com.example.habitos.data.entity.Habito
import com.example.habitos.data.entity.HabitoComHistorico
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ==========================================
// RESUMO DOS PERÍODOS
// ==========================================

data class ResumoPeriodo(
    val semana: Double,
    val mes: Double,
    val ano: Double,
    val total: Double
)

// ==========================================
// SEQUÊNCIAS
// ==========================================

data class ResumoSequencias(
    val atual: Int,
    val melhor: Int,
    val unidade: String
)

// ==========================================
// RECORDES PESSOAIS
// ==========================================

data class RecordesHabito(
    val maiorQuantidadeDia: Double,
    val melhorDia: String?,
    val maiorQuantidadeSemana: Double,
    val melhorSemana: String?,
    val maiorQuantidadeMes: Double,
    val melhorMes: String?,
    val maiorSequencia: Int
)

// ==========================================
// MÉDIAS
// ==========================================

data class MediasHabito(
    val mediaDiaria: Double,
    val mediaDiasAtivos: Double,
    val mediaSemanal: Double,
    val mediaMensal: Double,
    val percentualMedioMeta: Double
)

// ==========================================
// COMPARAÇÕES
// ==========================================

data class ComparacaoPeriodo(
    val atual: Double,
    val anterior: Double
) {
    val variacao: Double?
        get() = if (anterior > 0.0) {
            ((atual - anterior) / anterior) * 100.0
        } else {
            null
        }
}

data class ComparacoesHabito(
    val semana: ComparacaoPeriodo,
    val mes: ComparacaoPeriodo,
    val ano: ComparacaoPeriodo
)

// ==========================================
// PROJEÇÕES
// ==========================================

data class ProjecoesHabito(
    val mediaUltimos30Dias: Double,
    val previsaoMes: Double,
    val previsaoAno: Double,
    val diasObservados: Int
)

// ==========================================
// FREQUÊNCIA POR DIA DA SEMANA
// ==========================================

data class DesempenhoDiaSemana(
    val diaSemana: Int,
    val nome: String,
    val realizados: Int,
    val oportunidades: Int
) {
    val percentual: Double?
        get() = if (oportunidades > 0) {
            realizados.toDouble() / oportunidades * 100.0
        } else {
            null
        }
}

// ==========================================
// MAPA DE CALOR
// ==========================================

data class DiaMapaCalor(
    val data: String,
    val quantidade: Double,
    val intensidade: Int,
    val disponivel: Boolean
)

// ==========================================
// RETOMADAS
// ==========================================

data class ResumoRetomadas(
    val maiorPausa: Int,
    val mediaRetomada: Double,
    val quantidadeRetomadas: Int,
    val unidade: String
)

// ==========================================
// TAXA DE SUCESSO
// ==========================================

data class TaxaSucesso(
    val realizados: Int,
    val previstos: Int
) {
    val percentual: Double?
        get() = if (previstos > 0) {
            (realizados.toDouble() / previstos * 100.0)
                .coerceIn(0.0, 100.0)
        } else {
            null
        }

    val faltantes: Int
        get() = (previstos - realizados).coerceAtLeast(0)
}

// ==========================================
// CONQUISTAS
// ==========================================

data class MedalhaHabito(
    val nome: String,
    val icone: String,
    val objetivo: Int,
    val desbloqueada: Boolean,
    val progresso: Float,
    val unidade: String
)

// ==========================================
// RESULTADO COMPLETO
// ==========================================

data class AnaliseHabito(
    val habito: Habito,
    val hoje: String,
    val metaSemanal: Int,
    val quantidades: Map<String, Double>,
    val datasConcluidas: Set<String>,
    val quantidadesAcumuladas: ResumoPeriodo,
    val conclusoes: ResumoPeriodo,
    val sequencias: ResumoSequencias,
    val recordes: RecordesHabito,
    val medias: MediasHabito,
    val comparacoes: ComparacoesHabito,
    val projecoes: ProjecoesHabito,
    val diasSemana: List<DesempenhoDiaSemana>,
    val retomadas: ResumoRetomadas,
    val sucesso: TaxaSucesso,
    val medalhas: List<MedalhaHabito>,
    val insights: List<String>,
    val semanasCompletas: Int
) {
    val quantitativo: Boolean
        get() = habito.tipo == "QUANTITATIVO"

    val flexivel: Boolean
        get() = metaSemanal < 7

    val unidade: String
        get() = if (quantitativo) {
            habito.unidade ?: "unidades"
        } else {
            "vezes"
        }

    val medalhasDesbloqueadas: Int
        get() = medalhas.count { it.desbloqueada }

    val proximaMedalha: MedalhaHabito?
        get() = medalhas.firstOrNull {
            !it.desbloqueada
        }
}

// ==========================================
// CALCULADORA PRINCIPAL
// ==========================================

object CalculadoraEstatisticas {

    private fun formato() =
        SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
            isLenient = false
        }

    fun dataHoje(): String =
        formato().format(Calendar.getInstance().time)

    private fun calendario(data: String): Calendar {

        val calendario = Calendar.getInstance()

        calendario.time = requireNotNull(
            formato().parse(data)
        )

        calendario.set(Calendar.HOUR_OF_DAY, 12)

        return calendario
    }

    private fun textoData(calendario: Calendar): String =
        formato().format(calendario.time)

    private fun somarDias(
        data: String,
        quantidade: Int
    ): String {

        val calendario = calendario(data)

        calendario.add(
            Calendar.DAY_OF_MONTH,
            quantidade
        )

        return textoData(calendario)
    }

    private fun diaSemana(data: String): Int {

        val calendario = calendario(data)

        return (
                calendario.get(Calendar.DAY_OF_WEEK) + 5
                ) % 7 + 1
    }

    private fun inicioSemana(data: String): String =
        somarDias(
            data,
            1 - diaSemana(data)
        )

    private fun inicioMes(data: String): String =
        data.substring(0, 7) + "-01"

    private fun inicioAno(data: String): String =
        data.substring(0, 4) + "-01-01"

    private fun datasEntre(
        inicio: String,
        fim: String
    ): List<String> {

        if (inicio > fim) return emptyList()

        val lista = mutableListOf<String>()

        val calendario = calendario(inicio)

        val formatador = formato()

        while (true) {

            val data = formatador.format(
                calendario.time
            )

            if (data > fim) break

            lista.add(data)

            calendario.add(
                Calendar.DAY_OF_MONTH,
                1
            )
        }

        return lista
    }

    private fun quantidadePeriodo(
        valores: Map<String, Double>,
        inicio: String,
        fim: String
    ): Double {

        return valores
            .filterKeys { it >= inicio && it <= fim }
            .values
            .sum()
    }

    private fun resumo(
        valores: Map<String, Double>,
        hoje: String
    ): ResumoPeriodo {

        return ResumoPeriodo(
            semana = quantidadePeriodo(
                valores,
                inicioSemana(hoje),
                hoje
            ),
            mes = quantidadePeriodo(
                valores,
                inicioMes(hoje),
                hoje
            ),
            ano = quantidadePeriodo(
                valores,
                inicioAno(hoje),
                hoje
            ),
            total = valores.values.sum()
        )
    }

    // ==========================================
    // CÁLCULO PRINCIPAL
    // ==========================================

    fun calcular(
        dados: HabitoComHistorico,
        hoje: String = dataHoje()
    ): AnaliseHabito {

        val habito = dados.habito

        val criacao = habito.dataCriacao
            .take(10)

        val metaSemanal = dados.dias
            .map { it.diaSemana }
            .filter { it in 1..7 }
            .distinct()
            .size
            .let { if (it == 0) 7 else it }

        val flexivel = metaSemanal < 7

        val quantitativo =
            habito.tipo == "QUANTITATIVO"

        val metaDiaria = if (quantitativo) {
            habito.meta
        } else {
            1.0
        }

        val quantidades = dados.registros
            .filter {
                it.data >= criacao &&
                        it.data <= hoje &&
                        it.quantidade.isFinite() &&
                        it.quantidade > 0.0
            }
            .associate {
                it.data to it.quantidade
            }
            .toSortedMap()

        val concluidas = quantidades
            .filterValues { it >= metaDiaria }
            .keys
            .toSet()

        val valoresConclusoes = concluidas
            .associateWith { 1.0 }

        val valores = if (quantitativo) {
            quantidades
        } else {
            valoresConclusoes
        }

        val todasDatas = datasEntre(
            criacao,
            hoje
        )

        val semanas = todasDatas.groupBy {
            inicioSemana(it)
        }

        val meses = todasDatas.groupBy {
            it.take(7)
        }

        val semanasRealizadas = semanas.mapValues {
                (_, datas) ->
            datas.count { it in concluidas }
        }

        val semanasCompletas = semanasRealizadas
            .count { it.value >= metaSemanal }

        val sequencias = calcularSequencias(
            datas = todasDatas,
            concluidas = concluidas,
            semanas = semanasRealizadas,
            flexivel = flexivel,
            metaSemanal = metaSemanal,
            hoje = hoje
        )

        val recordes = calcularRecordes(
            valores = valores,
            sequencia = sequencias.melhor
        )

        val diasAtivos = valores.size

        val total = valores.values.sum()

        val medias = MediasHabito(

            mediaDiaria =
                total / todasDatas.size.coerceAtLeast(1),

            mediaDiasAtivos =
                total / diasAtivos.coerceAtLeast(1),

            mediaSemanal =
                total / semanas.size.coerceAtLeast(1),

            mediaMensal =
                total / meses.size.coerceAtLeast(1),

            percentualMedioMeta =
                if (diasAtivos > 0 && metaDiaria > 0) {
                    total / diasAtivos / metaDiaria * 100.0
                } else {
                    0.0
                }
        )

        val comparacoes = calcularComparacoes(
            valores,
            hoje
        )

        val projecoes = calcularProjecoes(
            valores,
            hoje,
            criacao
        )

        val desempenho = calcularDiasSemana(
            todasDatas,
            concluidas
        )

        val sucesso = calcularSucesso(
            datas = todasDatas,
            concluidas = concluidas,
            semanas = semanasRealizadas,
            metaSemanal = metaSemanal,
            flexivel = flexivel,
            hoje = hoje
        )

        val retomadas = calcularRetomadas(
            datas = todasDatas,
            concluidas = concluidas,
            semanas = semanasRealizadas,
            metaSemanal = metaSemanal,
            flexivel = flexivel,
            hoje = hoje
        )

        val medalhas = calcularMedalhas(
            melhor = sequencias.melhor,
            atual = sequencias.atual,
            flexivel = flexivel
        )

        val insights = gerarInsights(
            desempenho = desempenho,
            comparacoes = comparacoes,
            sequencias = sequencias,
            semanasCompletas = semanasCompletas,
            quantidadeTotal = total,
            habito = habito,
            retomadas = retomadas
        )

        return AnaliseHabito(
            habito = habito,
            hoje = hoje,
            metaSemanal = metaSemanal,
            quantidades = quantidades,
            datasConcluidas = concluidas,
            quantidadesAcumuladas = resumo(
                valores,
                hoje
            ),
            conclusoes = resumo(
                valoresConclusoes,
                hoje
            ),
            sequencias = sequencias,
            recordes = recordes,
            medias = medias,
            comparacoes = comparacoes,
            projecoes = projecoes,
            diasSemana = desempenho,
            retomadas = retomadas,
            sucesso = sucesso,
            medalhas = medalhas,
            insights = insights,
            semanasCompletas = semanasCompletas
        )
    }

    // ==========================================
    // SEQUÊNCIAS
    // ==========================================

    private fun calcularSequencias(
        datas: List<String>,
        concluidas: Set<String>,
        semanas: Map<String, Int>,
        flexivel: Boolean,
        metaSemanal: Int,
        hoje: String
    ): ResumoSequencias {

        var atual = 0
        var melhor = 0

        if (flexivel) {

            val semanaAtual = inicioSemana(hoje)

            semanas.toSortedMap().forEach {
                    (inicio, realizados) ->

                if (realizados >= metaSemanal) {

                    atual++

                    melhor = maxOf(
                        melhor,
                        atual
                    )

                } else if (inicio < semanaAtual) {

                    atual = 0
                }
            }

        } else {

            datas.forEach { data ->

                if (data in concluidas) {

                    atual++

                    melhor = maxOf(
                        melhor,
                        atual
                    )

                } else if (data < hoje) {

                    atual = 0
                }
            }
        }

        return ResumoSequencias(
            atual = atual,
            melhor = melhor,
            unidade = if (flexivel) {
                "semanas"
            } else {
                "dias"
            }
        )
    }

    // ==========================================
    // RECORDES PESSOAIS
    // ==========================================

    private fun calcularRecordes(
        valores: Map<String, Double>,
        sequencia: Int
    ): RecordesHabito {

        val melhorDia = valores
            .maxByOrNull { it.value }

        val porSemana = valores.entries
            .groupBy {
                inicioSemana(it.key)
            }
            .mapValues {
                it.value.sumOf { registro ->
                    registro.value
                }
            }

        val porMes = valores.entries
            .groupBy {
                it.key.take(7)
            }
            .mapValues {
                it.value.sumOf { registro ->
                    registro.value
                }
            }

        val melhorSemana = porSemana
            .maxByOrNull { it.value }

        val melhorMes = porMes
            .maxByOrNull { it.value }

        return RecordesHabito(
            maiorQuantidadeDia =
                melhorDia?.value ?: 0.0,

            melhorDia =
                melhorDia?.key,

            maiorQuantidadeSemana =
                melhorSemana?.value ?: 0.0,

            melhorSemana =
                melhorSemana?.key,

            maiorQuantidadeMes =
                melhorMes?.value ?: 0.0,

            melhorMes =
                melhorMes?.key,

            maiorSequencia = sequencia
        )
    }

    // ==========================================
    // COMPARAÇÕES ENTRE PERÍODOS
    // ==========================================

    private fun calcularComparacoes(
        valores: Map<String, Double>,
        hoje: String
    ): ComparacoesHabito {

        val semanaAtual = inicioSemana(hoje)

        val semanaAnterior = somarDias(
            semanaAtual,
            -7
        )

        val fimSemanaAnterior = somarDias(
            hoje,
            -7
        )

        val mesAtual = inicioMes(hoje)

        val calendarioMes = calendario(hoje)

        calendarioMes.add(
            Calendar.MONTH,
            -1
        )

        val fimMesAnterior = textoData(
            calendarioMes
        )

        val mesAnterior = inicioMes(
            fimMesAnterior
        )

        val anoAtual = inicioAno(hoje)

        val calendarioAno = calendario(hoje)

        calendarioAno.add(
            Calendar.YEAR,
            -1
        )

        val fimAnoAnterior = textoData(
            calendarioAno
        )

        val anoAnterior = inicioAno(
            fimAnoAnterior
        )

        return ComparacoesHabito(

            semana = ComparacaoPeriodo(

                atual = quantidadePeriodo(
                    valores,
                    semanaAtual,
                    hoje
                ),

                anterior = quantidadePeriodo(
                    valores,
                    semanaAnterior,
                    fimSemanaAnterior
                )
            ),

            mes = ComparacaoPeriodo(

                atual = quantidadePeriodo(
                    valores,
                    mesAtual,
                    hoje
                ),

                anterior = quantidadePeriodo(
                    valores,
                    mesAnterior,
                    fimMesAnterior
                )
            ),

            ano = ComparacaoPeriodo(

                atual = quantidadePeriodo(
                    valores,
                    anoAtual,
                    hoje
                ),

                anterior = quantidadePeriodo(
                    valores,
                    anoAnterior,
                    fimAnoAnterior
                )
            )
        )
    }

    // ==========================================
    // PROJEÇÕES
    // ==========================================

    private fun calcularProjecoes(
        valores: Map<String, Double>,
        hoje: String,
        criacao: String
    ): ProjecoesHabito {

        val inicio = maxOf(
            criacao,
            somarDias(hoje, -29)
        )

        val diasObservados = datasEntre(
            inicio,
            hoje
        ).size

        val quantidade = quantidadePeriodo(
            valores,
            inicio,
            hoje
        )

        val media = quantidade /
                diasObservados.coerceAtLeast(1)

        val calendario = calendario(hoje)

        val diasRestantesMes =
            calendario.getActualMaximum(
                Calendar.DAY_OF_MONTH
            ) - calendario.get(Calendar.DAY_OF_MONTH)

        val diasRestantesAno =
            calendario.getActualMaximum(
                Calendar.DAY_OF_YEAR
            ) - calendario.get(Calendar.DAY_OF_YEAR)

        val atualMes = quantidadePeriodo(
            valores,
            inicioMes(hoje),
            hoje
        )

        val atualAno = quantidadePeriodo(
            valores,
            inicioAno(hoje),
            hoje
        )

        return ProjecoesHabito(

            mediaUltimos30Dias = media,

            previsaoMes =
                atualMes + media * diasRestantesMes,

            previsaoAno =
                atualAno + media * diasRestantesAno,

            diasObservados = diasObservados
        )
    }

    // ==========================================
    // DIAS DA SEMANA
    // ==========================================

    private fun calcularDiasSemana(
        datas: List<String>,
        concluidas: Set<String>
    ): List<DesempenhoDiaSemana> {

        val nomes = listOf(
            "Segunda",
            "Terça",
            "Quarta",
            "Quinta",
            "Sexta",
            "Sábado",
            "Domingo"
        )

        val agrupados = datas.groupBy {
            diaSemana(it)
        }

        return (1..7).map { dia ->

            val datasDia = agrupados[dia]
                ?: emptyList()

            DesempenhoDiaSemana(
                diaSemana = dia,
                nome = nomes[dia - 1],
                realizados = datasDia.count {
                    it in concluidas
                },
                oportunidades = datasDia.size
            )
        }
    }

    // ==========================================
    // TAXA DE SUCESSO
    // ==========================================

    private fun calcularSucesso(
        datas: List<String>,
        concluidas: Set<String>,
        semanas: Map<String, Int>,
        metaSemanal: Int,
        flexivel: Boolean,
        hoje: String
    ): TaxaSucesso {

        if (!flexivel) {

            val diasAvaliados = datas.filter {
                it < hoje || it in concluidas
            }

            return TaxaSucesso(
                realizados = diasAvaliados.count {
                    it in concluidas
                },
                previstos = diasAvaliados.size
            )
        }

        val semanaAtual = inicioSemana(hoje)

        val semanasAvaliadas = semanas.filter {
                (inicio, realizados) ->

            inicio < semanaAtual ||
                    realizados >= metaSemanal
        }

        val realizados = semanasAvaliadas
            .values
            .sumOf {
                minOf(it, metaSemanal)
            }

        return TaxaSucesso(
            realizados = realizados,
            previstos =
                semanasAvaliadas.size * metaSemanal
        )
    }

    // ==========================================
    // CAPACIDADE DE RETOMADA
    // ==========================================

    private fun calcularRetomadas(
        datas: List<String>,
        concluidas: Set<String>,
        semanas: Map<String, Int>,
        metaSemanal: Int,
        flexivel: Boolean,
        hoje: String
    ): ResumoRetomadas {

        val resultados = if (flexivel) {

            semanas.toSortedMap()
                .filter {
                    it.key < inicioSemana(hoje) ||
                            it.value >= metaSemanal
                }
                .map {
                    it.value >= metaSemanal
                }

        } else {

            datas.filter {
                it < hoje || it in concluidas
            }.map {
                it in concluidas
            }
        }

        var iniciou = false
        var pausaAtual = 0
        var maiorPausa = 0

        val pausasFinalizadas =
            mutableListOf<Int>()

        resultados.forEach { realizado ->

            if (realizado) {

                if (iniciou && pausaAtual > 0) {

                    pausasFinalizadas.add(
                        pausaAtual
                    )
                }

                iniciou = true
                pausaAtual = 0

            } else if (iniciou) {

                pausaAtual++

                maiorPausa = maxOf(
                    maiorPausa,
                    pausaAtual
                )
            }
        }

        return ResumoRetomadas(

            maiorPausa = maiorPausa,

            mediaRetomada =
                if (pausasFinalizadas.isNotEmpty()) {
                    pausasFinalizadas.average()
                } else {
                    0.0
                },

            quantidadeRetomadas =
                pausasFinalizadas.size,

            unidade = if (flexivel) {
                "semanas"
            } else {
                "dias"
            }
        )
    }

    // ==========================================
    // MEDALHAS
    // ==========================================

    private fun calcularMedalhas(
        melhor: Int,
        atual: Int,
        flexivel: Boolean
    ): List<MedalhaHabito> {

        val nomes = listOf(
            "Primeiro passo",
            "Criando raízes",
            "Florescendo",
            "Constância",
            "Dedicação",
            "Imparável",
            "Transformação"
        )

        val icones = listOf(
            "🌱",
            "🌿",
            "🌷",
            "⭐",
            "💎",
            "👑",
            "🦋"
        )

        val objetivos = if (flexivel) {

            listOf(
                1, 2, 4, 8, 12, 26, 52
            )

        } else {

            listOf(
                1, 7, 15, 30, 60, 100, 365
            )
        }

        return objetivos.mapIndexed {
                indice, objetivo ->

            val desbloqueada =
                melhor >= objetivo

            MedalhaHabito(
                nome = nomes[indice],
                icone = icones[indice],
                objetivo = objetivo,
                desbloqueada = desbloqueada,

                progresso = if (desbloqueada) {
                    1f
                } else {
                    (atual.toFloat() / objetivo)
                        .coerceIn(0f, 1f)
                },

                unidade = if (flexivel) {
                    "semanas"
                } else {
                    "dias"
                }
            )
        }
    }

    // ==========================================
    // MAPA DE CALOR ANUAL
    // ==========================================

    fun mapaCalor(
        analise: AnaliseHabito,
        ano: Int
    ): List<DiaMapaCalor> {

        val datas = datasEntre(
            "$ano-01-01",
            "$ano-12-31"
        )

        val criacao = analise.habito
            .dataCriacao.take(10)

        val meta = if (analise.quantitativo) {
            analise.habito.meta
        } else {
            1.0
        }

        return datas.map { data ->

            val quantidade =
                analise.quantidades[data] ?: 0.0

            val disponivel =
                data >= criacao &&
                        data <= analise.hoje

            val intensidade = when {

                !disponivel -> -1

                quantidade <= 0.0 -> 0

                quantidade < meta -> 1

                quantidade == meta -> 2

                else -> 3
            }

            DiaMapaCalor(
                data = data,
                quantidade = quantidade,
                intensidade = intensidade,
                disponivel = disponivel
            )
        }
    }

    // ==========================================
    // INSIGHTS PERSONALIZADOS
    // ==========================================

    private fun gerarInsights(
        desempenho: List<DesempenhoDiaSemana>,
        comparacoes: ComparacoesHabito,
        sequencias: ResumoSequencias,
        semanasCompletas: Int,
        quantidadeTotal: Double,
        habito: Habito,
        retomadas: ResumoRetomadas
    ): List<String> {

        val insights = mutableListOf<String>()

        val melhorDia = desempenho
            .filter {
                it.oportunidades >= 3 &&
                        it.realizados > 0
            }
            .maxByOrNull {
                it.percentual ?: 0.0
            }

        if (melhorDia != null) {

            insights.add(
                "Seu dia de maior frequência é " +
                        "${melhorDia.nome.lowercase()}, " +
                        "com ${melhorDia.percentual?.toInt()}% " +
                        "de conclusões."
            )
        }

        val variacaoMes =
            comparacoes.mes.variacao

        if (variacaoMes != null &&
            variacaoMes > 0.0
        ) {

            insights.add(
                "Seu resultado cresceu " +
                        "${variacaoMes.toInt()}% em relação " +
                        "ao mesmo período do mês anterior."
            )
        }

        if (sequencias.atual >= 3 &&
            sequencias.atual == sequencias.melhor
        ) {

            insights.add(
                "Você está vivendo sua melhor " +
                        "sequência de ${sequencias.atual} " +
                        "${sequencias.unidade}!"
            )
        }

        if (semanasCompletas >= 4) {

            insights.add(
                "Você já atingiu sua meta em " +
                        "$semanasCompletas semanas."
            )
        }

        if (habito.tipo == "QUANTITATIVO" &&
            quantidadeTotal > 0.0
        ) {

            val valorFormatado = String.format(
                Locale.forLanguageTag("pt-BR"),
                "%,.2f",
                quantidadeTotal
            ).removeSuffix(",00")

            insights.add(
                "Você já acumulou $valorFormatado " +
                        "${habito.unidade.orEmpty()} " +
                        "desde que começou."
            )
        }

        if (retomadas.quantidadeRetomadas >= 2) {

            insights.add(
                "Você já retomou esse hábito " +
                        "${retomadas.quantidadeRetomadas} vezes. " +
                        "Recomeçar também é uma conquista!"
            )
        }

        if (insights.isEmpty()) {

            insights.add(
                "Continue registrando seus hábitos " +
                        "para descobrir novos padrões."
            )
        }

        return insights
    }
}