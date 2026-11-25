package com.example.tp2applicationevenementsyassine.data
import com.example.tp2applicationevenementsyassine.BuildConfig
import kotlinx.coroutines.flow.Flow

class EvenementRepository(
    private val dao: EvenementDao,
    private val api: TicketMasterApi
) {

    fun obtenirEvenementsLocaux(): Flow<List<EntiteEvenement>> {
        return dao.obtenirTous()
    }

    suspend fun obtenirEvenement(id: String): EntiteEvenement? {
        return dao.obtenirParId(id)
    }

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

        dao.supprimerTous()

        if (evenements.isNotEmpty()) {
            dao.insererTous(evenements)
        }
    }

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
            nom = evenement.name ?: "Évènement sans nom",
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