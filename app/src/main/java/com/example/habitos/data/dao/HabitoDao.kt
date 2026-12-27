package com.example.habitos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.entity.HabitoComHistorico
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitoDao {

    // Cadastrar hábito
    @Insert
    suspend fun criar(habito: Habito): Long

    // Listar todos os hábitos
    @Query("""
        SELECT *
        FROM habitos
        ORDER BY nome
    """)
    fun listar(): Flow<List<Habito>>

    // Buscar hábito pelo ID
    @Query("""
        SELECT *
        FROM habitos
        WHERE id_habito = :id
    """)
    suspend fun buscarPorId(id: Long): Habito?

    // Todos os hábitos podem ser registrados
    // em qualquer dia válido da semana
    @Query("""
        SELECT *
        FROM habitos
        WHERE :diaSemana BETWEEN 1 AND 7
        ORDER BY nome
    """)
    fun listarPorDia(
        diaSemana: Int
    ): Flow<List<Habito>>

    // Atualizar hábito
    @Update
    suspend fun atualizar(habito: Habito)

    // Excluir hábito
    @Delete
    suspend fun excluir(habito: Habito)

    // Listar hábitos com dias e histórico completo
    @Transaction
    @Query("""
        SELECT *
        FROM habitos
        ORDER BY nome
    """)
    fun listarComHistorico(): Flow<List<HabitoComHistorico>>
}