package com.example.habitos.data.repository

import androidx.room.withTransaction
import com.example.habitos.data.database.AppDatabase
import com.example.habitos.data.entity.Registro
import kotlinx.coroutines.flow.Flow

class RegistroRepository(private val banco: AppDatabase) {

    private val registroDao = banco.registroDao()
    private val habitoDao = banco.habitoDao()

    // Listar registros de uma data
    fun listarPorData(data: String) =
        registroDao.listarPorData(data)

    // Listar histórico de um hábito
    fun listarPorHabito(idHabito: Long) =
        registroDao.listarPorHabito(idHabito)

    // Listar registros de determinado período
    // Utilizado pelo calendário
    fun listarPorPeriodo(
        inicio: String,
        fim: String
    ): Flow<List<Registro>> {

        return registroDao.listarPorPeriodo(inicio, fim)
    }

    // Salvar progresso diário
    suspend fun salvarProgresso(
        idHabito: Long,
        data: String,
        quantidade: Double
    ) {

        require(quantidade.isFinite() && quantidade >= 0) {
            "A quantidade não pode ser negativa ou inválida."
        }

        banco.withTransaction {

            val habito = habitoDao.buscarPorId(idHabito)
                ?: throw IllegalArgumentException("Hábito não encontrado.")

            // Validar hábitos simples
            if (habito.tipo == "SIMPLES") {

                require(quantidade == 0.0 || quantidade == 1.0) {
                    "Quantidade inválida para um hábito simples."
                }
            }

            // Criar ou atualizar o progresso
            registroDao.salvarProgresso(
                idHabito = idHabito,
                data = data,
                quantidade = quantidade
            )
        }
    }
}