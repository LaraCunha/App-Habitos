package com.example.habitos.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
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

        // Migração da versão 1 para a versão 2
        // Adiciona a frequência flexível sem apagar os dados
        private val MIGRACAO_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    ALTER TABLE habitos
                    ADD COLUMN flexivel INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )
            }
        }

        // Retorna uma única instância do banco
        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "habitos.db"
                )
                    .addMigrations(MIGRACAO_1_2)
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}