package com.example.habitos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.habitos.data.entity.Registro
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDao {

    @Insert
    suspend fun criar(registro: Registro): Long

    @Query("""
        SELECT * FROM registros
        WHERE id_habito = :idHabito
        AND data = :data
    """)
    suspend fun buscar(
        idHabito: Long,
        data: String
    ): Registro?

    @Query("""
        SELECT * FROM registros
        WHERE id_habito = :idHabito
        ORDER BY data DESC
    """)
    fun listarPorHabito(idHabito: Long): Flow<List<Registro>>

    @Query("""
        SELECT * FROM registros
        WHERE data = :data
    """)
    fun listarPorData(data: String): Flow<List<Registro>>

    // NOVA CONSULTA PARA O CALENDÁRIO
    @Query("""
        SELECT * FROM registros
        WHERE data BETWEEN :inicio AND :fim
        ORDER BY data ASC
    """)
    fun listarPorPeriodo(
        inicio: String,
        fim: String
    ): Flow<List<Registro>>

    @Query("""
        UPDATE registros
        SET quantidade = :quantidade
        WHERE id_habito = :idHabito
        AND data = :data
    """)
    suspend fun atualizarQuantidade(
        idHabito: Long,
        data: String,
        quantidade: Double
    ): Int

    @Transaction
    suspend fun salvarProgresso(
        idHabito: Long,
        data: String,
        quantidade: Double
    ) {

        val atualizados = atualizarQuantidade(
            idHabito, data, quantidade
        )

        if (atualizados == 0) {
            criar(
                Registro(
                    idHabito = idHabito,
                    data = data,
                    quantidade = quantidade
                )
            )
        }
    }

    @Query("""
        DELETE FROM registros
        WHERE id_habito = :idHabito
        AND data = :data
    """)
    suspend fun excluir(
        idHabito: Long,
        data: String
    )
}