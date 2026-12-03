package com.example.tp2applicationevenementsyassine.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evenements")
data class EntiteEvenement(
    @PrimaryKey
    val id: String,

    val nom: String,
    val imageUrl: String?,
    val date: String?,
    val heure: String?,
    val statut: String?,
    val categorie: String?,
    val genre: String?,
    val salle: String?,
    val adresse: String?,
    val ville: String?,
    val pays: String?,
    val prixMinimum: Double?,
    val prixMaximum: Double?,
    val devise: String?,
    val debutVente: String?,
    val informations: String?,
    val urlBilletterie: String?,

    // Indique si l'événement est ajouté aux favoris.
    val favori: Boolean = false
)