package com.example.habitos.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

// Representa a tabela de hábitos no banco de dados
@Entity(tableName = "habitos")
data class Habito(

    // Chave primária com incremento automático
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_habito")
    val idHabito: Long = 0,

    val nome: String,

    // SIMPLES ou QUANTITATIVO
    val tipo: String,

    // Meta diária
    val meta: Double,

    // Ex.: páginas, minutos, copos
    val unidade: String?,

    val cor: String,

    val icone: String,

    @ColumnInfo(name = "data_criacao")
    val dataCriacao: String,

    // Define se a frequência semanal é flexível
    @ColumnInfo(
        name = "flexivel",
        defaultValue = "0"
    )
    val flexivel: Boolean = false
)