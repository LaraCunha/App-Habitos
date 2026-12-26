package com.example.habitos.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.ColumnInfo
import androidx.room.Index

@Entity(
    tableName = "registros",

    // Relacionamento com a tabela habitos
    foreignKeys = [
        ForeignKey(
            entity = Habito::class,
            parentColumns = ["id_habito"],
            childColumns = ["id_habito"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    // Impede registros duplicados para o mesmo hábito e data
    indices = [
        Index(
            value = ["id_habito", "data"],
            unique = true
        )
    ]
)
data class Registro(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_registro")
    val idRegistro: Long = 0,

    @ColumnInfo(name = "id_habito")
    val idHabito: Long,

    // Formato: AAAA-MM-DD
    val data: String,

    // Quantidade realizada naquele dia
    val quantidade: Double = 0.0
)