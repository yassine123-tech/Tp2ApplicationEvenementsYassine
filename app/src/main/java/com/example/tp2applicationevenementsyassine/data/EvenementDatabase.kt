package com.example.tp2applicationevenementsyassine.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [EntiteEvenement::class],
    version = 2,
    exportSchema = false
)
abstract class EvenementDatabase : RoomDatabase() {

    abstract fun evenementDao(): EvenementDao

    companion object {

        @Volatile
        private var INSTANCE: EvenementDatabase? = null

        // Migration qui ajoute la colonne des favoris aux événements existants.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE evenements ADD COLUMN favori INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun obtenirInstance(context: Context): EvenementDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EvenementDatabase::class.java,
                    "evenements_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}