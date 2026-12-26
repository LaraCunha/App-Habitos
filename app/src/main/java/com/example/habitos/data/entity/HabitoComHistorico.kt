package com.example.habitos.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class HabitoComHistorico(

    // Dados principais do hábito
    @Embedded
    val habito: Habito,

    // Dias da semana relacionados
    @Relation(
        parentColumn = "id_habito",
        entityColumn = "id_habito"
    )
    val dias: List<HabitoDia>,

    // Histórico de registros relacionados
    @Relation(
        parentColumn = "id_habito",
        entityColumn = "id_habito"
    )
    val registros: List<Registro>
)