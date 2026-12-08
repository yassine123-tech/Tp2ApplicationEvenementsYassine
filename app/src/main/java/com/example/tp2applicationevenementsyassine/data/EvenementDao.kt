package com.example.tp2applicationevenementsyassine.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EvenementDao {

    // Récupère tous les événements enregistrés dans la base de données.
    @Query("SELECT * FROM evenements ORDER BY nom ASC")
    fun obtenirTous(): Flow<List<EntiteEvenement>>

    // Récupère un événement à partir de son identifiant.
    @Query("SELECT * FROM evenements WHERE id = :id LIMIT 1")
    suspend fun obtenirParId(id: String): EntiteEvenement?

    // Récupère les événements actuellement enregistrés comme favoris.
    @Query("SELECT * FROM evenements WHERE favori = 1")
    suspend fun obtenirFavorisPourActualisation(): List<EntiteEvenement>

    // Retire localement le statut favori de tous les événements.
    @Query("UPDATE evenements SET favori = 0")
    suspend fun retirerTousLesFavoris()

    // Insère les événements ou remplace ceux qui possèdent déjà le même identifiant.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererTous(evenements: List<EntiteEvenement>)

    // Supprime tous les événements de la base de données.
    @Query("DELETE FROM evenements")
    suspend fun supprimerTous()

    // Active ou désactive le statut favori d'un événement.
    @Query(
        """
        UPDATE evenements
        SET favori = CASE WHEN favori = 1 THEN 0 ELSE 1 END
        WHERE id = :id
        """
    )
    suspend fun basculerFavori(id: String)
}