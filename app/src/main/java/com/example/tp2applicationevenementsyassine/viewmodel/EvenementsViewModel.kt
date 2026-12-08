
package com.example.tp2applicationevenementsyassine.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp2applicationevenementsyassine.data.EvenementDatabase
import com.example.tp2applicationevenementsyassine.data.EvenementRepository
import com.example.tp2applicationevenementsyassine.data.InstanceRetrofit
import com.example.tp2applicationevenementsyassine.data.CriteresRecherche
import com.example.tp2applicationevenementsyassine.data.EntiteEvenement
import com.example.tp2applicationevenementsyassine.firebase.ProfilFirebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EtatEvenements(
    val evenements: List<EntiteEvenement> = emptyList(),
    val chargement: Boolean = false,
    val erreur: String? = null
)

class EvenementsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val dao = EvenementDatabase
        .obtenirInstance(application)
        .evenementDao()

    private val repository = EvenementRepository(
        dao = dao,
        api = InstanceRetrofit.api
    )

    private val profilFirebase = ProfilFirebase()

    private val _etat = MutableStateFlow(EtatEvenements())
    val etat: StateFlow<EtatEvenements> = _etat.asStateFlow()

    init {
        // Observe automatiquement les changements de la base de données locale.
        viewModelScope.launch {
            repository.obtenirEvenementsLocaux().collect { evenements ->
                _etat.value = _etat.value.copy(
                    evenements = evenements
                )
            }
        }
    }

    // Récupère les événements correspondant aux critères de recherche.
    fun actualiserEvenements(criteres: CriteresRecherche) {
        viewModelScope.launch {
            _etat.value = _etat.value.copy(
                chargement = true,
                erreur = null
            )

            try {
                repository.actualiserEvenements(criteres)

                _etat.value = _etat.value.copy(
                    chargement = false,
                    erreur = null
                )
            } catch (e: Exception) {
                _etat.value = _etat.value.copy(
                    chargement = false,
                    erreur = e.localizedMessage
                        ?: "Impossible de récupérer les événements."
                )
            }
        }
    }

    // Récupère les favoris Firestore et les synchronise avec Room.
    fun chargerFavorisFirestore() {
        profilFirebase.obtenirFavoris { favorisDistants, erreur ->

            if (favorisDistants == null) {
                _etat.value = _etat.value.copy(
                    erreur = erreur ?: "Impossible de récupérer les favoris."
                )
                return@obtenirFavoris
            }

            viewModelScope.launch {

                val favorisLocaux = dao.obtenirFavorisPourActualisation()

                if (favorisDistants.isEmpty() && favorisLocaux.isNotEmpty()) {

                    // Première synchronisation :
                    // conserve les favoris déjà présents dans Room
                    // et les enregistre dans Firestore.
                    favorisLocaux.forEach { favori ->
                        profilFirebase.sauvegarderFavori(favori) { succes, erreurSauvegarde ->
                            if (!succes) {
                                _etat.value = _etat.value.copy(
                                    erreur = erreurSauvegarde
                                        ?: "Impossible de sauvegarder un favori."
                                )
                            }
                        }
                    }

                } else {

                    // Les favoris Firestore deviennent la référence distante.
                    dao.retirerTousLesFavoris()

                    if (favorisDistants.isNotEmpty()) {
                        dao.insererTous(favorisDistants)
                    }
                }
            }
        }
    }

    // Modifie le statut favori localement et dans Firestore.
    fun basculerFavori(id: String) {
        viewModelScope.launch {
            try {
                repository.basculerFavori(id)

                val evenement = repository.obtenirEvenement(id)

                if (evenement != null) {

                    if (evenement.favori) {
                        profilFirebase.sauvegarderFavori(evenement) { succes, erreur ->
                            if (!succes) {
                                _etat.value = _etat.value.copy(
                                    erreur = erreur
                                        ?: "Impossible de sauvegarder le favori."
                                )
                            }
                        }
                    } else {
                        profilFirebase.supprimerFavori(id) { succes, erreur ->
                            if (!succes) {
                                _etat.value = _etat.value.copy(
                                    erreur = erreur
                                        ?: "Impossible de supprimer le favori."
                                )
                            }
                        }
                    }
                }

            } catch (e: Exception) {
                _etat.value = _etat.value.copy(
                    erreur = "Impossible de modifier le favori."
                )
            }
        }
    }
}
