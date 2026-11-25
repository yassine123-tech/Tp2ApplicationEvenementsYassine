package com.example.tp2applicationevenementsyassine.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EntiteEvenement::class],
    version = 1,
    exportSchema = false
)
abstract class EvenementDatabase : RoomDatabase() {

    abstract fun evenementDao(): EvenementDao

    companion object {

        @Volatile
        private var INSTANCE: EvenementDatabase? = null

        fun obtenirInstance(context: Context): EvenementDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EvenementDatabase::class.java,
                    "evenements_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}