package com.example.habitos.data.repository

import androidx.room.withTransaction
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.entity.HabitoDia

class HabitoRepository(private val banco: AppDatabase) {

    private val habitoDao = banco.habitoDao()
    private val habitoDiaDao = banco.habitoDiaDao()

    // Listar todos os hábitos
    fun listar() = habitoDao.listar()

    // Listar hábitos de determinado dia
    fun listarPorDia(diaSemana: Int) =
        habitoDao.listarPorDia(diaSemana)

    // Listar hábitos com frequência e histórico completo
    fun listarComHistorico() =
        habitoDao.listarComHistorico()

    // Buscar hábito pelo ID
    suspend fun buscarPorId(id: Long) =
        habitoDao.buscarPorId(id)

    // Buscar os dias da semana de um hábito
    suspend fun listarDias(idHabito: Long) =
        habitoDiaDao.listarPorHabito(idHabito)

    // Cadastrar hábito e seus dias da semana
    suspend fun criar(habito: Habito, dias: List<Int>): Long {

        val habitoValidado = validarHabito(habito)
        val diasValidados = validarDias(dias)

        return banco.withTransaction {

            val id = habitoDao.criar(
                habitoValidado.copy(idHabito = 0)
            )

            val relacionamentos = diasValidados.map { dia ->
                HabitoDia(
                    idHabito = id,
                    diaSemana = dia
                )
            }

            habitoDiaDao.criar(relacionamentos)

            id
        }
    }

    // Atualizar hábito e seus dias da semana
    suspend fun atualizar(habito: Habito, dias: List<Int>) {

        val habitoValidado = validarHabito(habito)
        val diasValidados = validarDias(dias)

        banco.withTransaction {

            val existente = habitoDao.buscarPorId(habito.idHabito)
                ?: throw IllegalArgumentException("Hábito não encontrado.")

            habitoDao.atualizar(
                habitoValidado.copy(
                    dataCriacao = existente.dataCriacao
                )
            )

            habitoDiaDao.excluirPorHabito(habito.idHabito)

            val relacionamentos = diasValidados.map { dia ->
                HabitoDia(
                    idHabito = habito.idHabito,
                    diaSemana = dia
                )
            }

            habitoDiaDao.criar(relacionamentos)
        }
    }

    // Excluir hábito
    suspend fun excluir(habito: Habito) {
        habitoDao.excluir(habito)
    }

    // Validar os dados do hábito
    private fun validarHabito(habito: Habito): Habito {

        require(habito.nome.isNotBlank()) {
            "O nome do hábito é obrigatório."
        }

        require(habito.tipo in listOf("SIMPLES", "QUANTITATIVO")) {
            "Tipo de hábito inválido."
        }

        if (habito.tipo == "SIMPLES") {

            return habito.copy(
                nome = habito.nome.trim(),
                meta = 1.0,
                unidade = null
            )
        }

        require(habito.meta.isFinite() && habito.meta > 0) {
            "A meta precisa ser maior que zero."
        }

        require(!habito.unidade.isNullOrBlank()) {
            "Informe uma unidade para a meta."
        }

        return habito.copy(
            nome = habito.nome.trim(),
            unidade = habito.unidade?.trim()
        )
    }

    // Validar a frequência semanal
    private fun validarDias(dias: List<Int>): List<Int> {

        require(dias.isNotEmpty()) {
            "Selecione pelo menos um dia da semana."
        }

        require(dias.all { it in 1..7 }) {
            "Dia da semana inválido."
        }

        return dias.distinct()
    }
}