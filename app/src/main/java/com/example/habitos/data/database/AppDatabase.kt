package com.example.habitos.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.habitos.data.entity.Habito
import com.example.habitos.data.entity.HabitoDia
import com.example.habitos.data.entity.Registro
import com.example.habitos.data.dao.HabitoDao
import com.example.habitos.data.dao.HabitoDiaDao
import com.example.habitos.data.dao.RegistroDao

// Configuração do banco de dados
@Database(
    entities = [
        Habito::class,
        HabitoDia::class,
        Registro::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Disponibiliza os DAOs do banco
    abstract fun habitoDao(): HabitoDao
    abstract fun habitoDiaDao(): HabitoDiaDao
    abstract fun registroDao(): RegistroDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Retorna uma única instância do banco
        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "habitos.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}