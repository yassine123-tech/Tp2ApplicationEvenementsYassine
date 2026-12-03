
package com.example.tp2applicationevenementsyassine.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EtatAuthentification(
    val chargement: Boolean = false,
    val utilisateurConnecte: Boolean = false,
    val erreur: String? = null,
    val message: String? = null
)

class AuthentificationViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _etat = MutableStateFlow(
        EtatAuthentification(
            utilisateurConnecte = auth.currentUser != null
        )
    )

    val etat: StateFlow<EtatAuthentification> = _etat.asStateFlow()

    fun connecter(courriel: String, motDePasse: String) {

        if (courriel.isBlank() || motDePasse.isBlank()) {
            _etat.value = EtatAuthentification(
                erreur = "Veuillez remplir tous les champs."
            )
            return
        }

        _etat.value = EtatAuthentification(chargement = true)

        auth.signInWithEmailAndPassword(
            courriel.trim(),
            motDePasse
        ).addOnCompleteListener { resultat ->

            if (resultat.isSuccessful) {
                _etat.value = EtatAuthentification(
                    utilisateurConnecte = true,
                    message = "Connexion réussie."
                )
            } else {
                _etat.value = EtatAuthentification(
                    erreur = resultat.exception?.localizedMessage
                        ?: "Courriel ou mot de passe incorrect."
                )
            }
        }
    }

    fun inscrire(courriel: String, motDePasse: String) {

        if (courriel.isBlank() || motDePasse.length < 6) {
            _etat.value = EtatAuthentification(
                erreur = "Entrez un courriel et un mot de passe d'au moins 6 caractères."
            )
            return
        }

        _etat.value = EtatAuthentification(chargement = true)

        auth.createUserWithEmailAndPassword(
            courriel.trim(),
            motDePasse
        ).addOnCompleteListener { resultat ->

            if (resultat.isSuccessful) {
                _etat.value = EtatAuthentification(
                    utilisateurConnecte = true,
                    message = "Compte créé avec succès."
                )
            } else {
                _etat.value = EtatAuthentification(
                    erreur = resultat.exception?.localizedMessage
                        ?: "Erreur lors de la création du compte."
                )
            }
        }
    }

    fun deconnecter() {
        auth.signOut()

        _etat.value = EtatAuthentification(
            utilisateurConnecte = false,
            message = "Déconnexion réussie."
        )
    }

    fun effacerMessages() {
        _etat.value = _etat.value.copy(
            erreur = null,
            message = null
        )
    }
}
