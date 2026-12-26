package com.example.habitos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.habitos.data.entity.HabitoDia

@Dao
interface HabitoDiaDao {

    // Cadastrar os dias da semana de um hábito
    @Insert
    suspend fun criar(dias: List<HabitoDia>)

    // Listar os dias relacionados a um hábito
    @Query("""
        SELECT * FROM habito_dias
        WHERE id_habito = :idHabito
        ORDER BY dia_semana
    """)
    suspend fun listarPorHabito(idHabito: Long): List<HabitoDia>

    // Remover os dias relacionados a um hábito
    @Query("""
        DELETE FROM habito_dias
        WHERE id_habito = :idHabito
    """)
    suspend fun excluirPorHabito(idHabito: Long)
}