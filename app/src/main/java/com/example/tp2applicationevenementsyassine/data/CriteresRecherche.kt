package com.example.tp2applicationevenementsyassine.data

data class CriteresRecherche(
    val pays: String = "CA",
    val categorie: String = "",
    val langue: String = "fr",
    val ville: String = "",
    val dateDebut: String = "",
    val dateFin: String = "",
    val motCle: String = ""
)