package com.example.tp2applicationevenementsyassine.data

import com.example.tp2applicationevenementsyassine.BuildConfig
import kotlinx.coroutines.flow.Flow

class EvenementRepository(
    private val dao: EvenementDao,
    private val api: TicketMasterApi
) {

    // Récupère les événements enregistrés localement.
    fun obtenirEvenementsLocaux(): Flow<List<EntiteEvenement>> {
        return dao.obtenirTous()
    }

    // Récupère un événement à partir de son identifiant.
    suspend fun obtenirEvenement(id: String): EntiteEvenement? {
        return dao.obtenirParId(id)
    }

    // Active ou désactive le statut favori d'un événement.
    suspend fun basculerFavori(id: String) {
        dao.basculerFavori(id)
    }

    // Récupère les événements depuis l'API Ticketmaster et actualise la base locale.
    suspend fun actualiserEvenements(
        criteres: CriteresRecherche
    ) {
        require(BuildConfig.TICKETMASTER_API_KEY.isNotBlank()) {
            "La clé API Ticketmaster est manquante."
        }

        val reponse = api.obtenirEvenements(
            apiKey = BuildConfig.TICKETMASTER_API_KEY,
            countryCode = criteres.pays,
            classificationName = criteres.categorie.ifBlank { null },
            locale = criteres.langue.ifBlank { null },
            city = criteres.ville.ifBlank { null },
            startDateTime = criteres.dateDebut.ifBlank { null },
            endDateTime = criteres.dateFin.ifBlank { null },
            keyword = criteres.motCle.ifBlank { null },
            size = 50,
            page = 0
        )

        val evenements = reponse.embedded?.events.orEmpty()
            .mapNotNull { convertirEvenement(it) }

        // Conserve les favoris avant de remplacer les événements.
        val anciensFavoris = dao.obtenirFavorisPourActualisation()
        val favorisParId = anciensFavoris.associateBy { it.id }

        // Les événements récupérés conservent leur statut favori.
        val nouveauxEvenements = evenements.map { evenement ->
            evenement.copy(
                favori = favorisParId.containsKey(evenement.id)
            )
        }

        // Conserve également les favoris absents des nouveaux résultats de recherche.
        val favorisAbsents = anciensFavoris.filter { ancienFavori ->
            nouveauxEvenements.none { it.id == ancienFavori.id }
        }

        dao.supprimerTous()

        val evenementsAEnregistrer = nouveauxEvenements + favorisAbsents

        if (evenementsAEnregistrer.isNotEmpty()) {
            dao.insererTous(evenementsAEnregistrer)
        }
    }

    // Convertit un événement reçu de Ticketmaster en entité Room.
    private fun convertirEvenement(
        evenement: EvenementApi
    ): EntiteEvenement? {

        val id = evenement.id ?: return null

        val lieu = evenement.embedded?.venues?.firstOrNull()
        val classification = evenement.classifications?.firstOrNull()
        val prix = evenement.priceRanges?.firstOrNull()
        val debut = evenement.dates?.start

        val image = evenement.images
            ?.filter { it.url != null }
            ?.maxByOrNull { it.width ?: 0 }
            ?.url

        return EntiteEvenement(
            id = id,
            nom = evenement.name ?: "Événement sans nom",
            imageUrl = image,
            date = debut?.localDate,
            heure = debut?.localTime,
            statut = evenement.dates?.status?.code,
            categorie = classification?.segment?.name,
            genre = classification?.genre?.name,
            salle = lieu?.name,
            adresse = lieu?.address?.line1,
            ville = lieu?.city?.name,
            pays = lieu?.country?.name,
            prixMinimum = prix?.min,
            prixMaximum = prix?.max,
            devise = prix?.currency,
            debutVente = evenement.sales?.public?.startDateTime,
            informations = listOfNotNull(
                evenement.info,
                evenement.pleaseNote
            ).joinToString("\n").ifBlank { null },
            urlBilletterie = evenement.url
        )
    }
}