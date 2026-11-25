
package com.example.tp2applicationevenementsyassine.firebase

import com.example.tp2applicationevenementsyassine.data.CriteresRecherche
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfilFirebase {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun sauvegarderProfilEtCriteres(
        criteres: CriteresRecherche,
        surResultat: (Boolean, String?) -> Unit
    ) {
        val utilisateur = auth.currentUser

        if (utilisateur == null) {
            surResultat(false, "Aucun utilisateur connecté.")
            return
        }

        val profil = hashMapOf(
            "uid" to utilisateur.uid,
            "courriel" to utilisateur.email,
            "pays" to criteres.pays,
            "categorie" to criteres.categorie,
            "langue" to criteres.langue,
            "ville" to criteres.ville,
            "dateDebut" to criteres.dateDebut,
            "dateFin" to criteres.dateFin,
            "motCle" to criteres.motCle
        )

        firestore.collection("utilisateurs")
            .document(utilisateur.uid)
            .set(profil)
            .addOnSuccessListener {
                surResultat(true, "Profil et critères sauvegardés.")
            }
            .addOnFailureListener { erreur ->
                surResultat(
                    false,
                    erreur.localizedMessage ?: "Erreur de sauvegarde."
                )
            }
    }

    fun obtenirCriteres(
        surResultat: (CriteresRecherche?, String?) -> Unit
    ) {
        val utilisateur = auth.currentUser

        if (utilisateur == null) {
            surResultat(null, "Aucun utilisateur connecté.")
            return
        }

        firestore.collection("utilisateurs")
            .document(utilisateur.uid)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    surResultat(CriteresRecherche(), null)
                    return@addOnSuccessListener
                }

                val criteres = CriteresRecherche(
                    pays = document.getString("pays") ?: "CA",
                    categorie = document.getString("categorie") ?: "",
                    langue = document.getString("langue") ?: "fr",
                    ville = document.getString("ville") ?: "",
                    dateDebut = document.getString("dateDebut") ?: "",
                    dateFin = document.getString("dateFin") ?: "",
                    motCle = document.getString("motCle") ?: ""
                )

                surResultat(criteres, null)
            }
            .addOnFailureListener { erreur ->
                surResultat(
                    null,
                    erreur.localizedMessage ?: "Erreur de lecture."
                )
            }
    }
}
