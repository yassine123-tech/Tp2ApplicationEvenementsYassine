package com.example.tp2applicationevenementsyassine.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EvenementDao {

    @Query("SELECT * FROM evenements ORDER BY nom ASC")
    fun obtenirTous(): Flow<List<EntiteEvenement>>

    @Query("SELECT * FROM evenements WHERE id = :id LIMIT 1")
    suspend fun obtenirParId(id: String): EntiteEvenement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererTous(evenements: List<EntiteEvenement>)

    @Query("DELETE FROM evenements")
    suspend fun supprimerTous()
}