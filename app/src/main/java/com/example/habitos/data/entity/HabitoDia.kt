package com.example.habitos.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "habito_dias",

    // Chave primária composta
    primaryKeys = ["id_habito", "dia_semana"],

    // Relacionamento com a tabela habitos
    foreignKeys = [
        ForeignKey(
            entity = Habito::class,
            parentColumns = ["id_habito"],
            childColumns = ["id_habito"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class HabitoDia(

    @ColumnInfo(name = "id_habito")
    val idHabito: Long,

    @ColumnInfo(name = "dia_semana")
    val diaSemana: Int
)