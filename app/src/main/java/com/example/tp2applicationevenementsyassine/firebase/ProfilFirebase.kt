
package com.example.tp2applicationevenementsyassine.firebase

import com.example.tp2applicationevenementsyassine.data.CriteresRecherche
import com.example.tp2applicationevenementsyassine.data.EntiteEvenement
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfilFirebase {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // ------------------------------------------------------------
    // PROFIL ET CRITÈRES DE RECHERCHE
    // ------------------------------------------------------------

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

    // ------------------------------------------------------------
    // FAVORIS
    // ------------------------------------------------------------

    // Enregistre un événement dans les favoris de l'utilisateur.
    fun sauvegarderFavori(
        evenement: EntiteEvenement,
        surResultat: (Boolean, String?) -> Unit
    ) {
        val utilisateur = auth.currentUser

        if (utilisateur == null) {
            surResultat(false, "Aucun utilisateur connecté.")
            return
        }

        val favori = hashMapOf(
            "id" to evenement.id,
            "nom" to evenement.nom,
            "imageUrl" to evenement.imageUrl,
            "date" to evenement.date,
            "heure" to evenement.heure,
            "statut" to evenement.statut,
            "categorie" to evenement.categorie,
            "genre" to evenement.genre,
            "salle" to evenement.salle,
            "adresse" to evenement.adresse,
            "ville" to evenement.ville,
            "pays" to evenement.pays,
            "prixMinimum" to evenement.prixMinimum,
            "prixMaximum" to evenement.prixMaximum,
            "devise" to evenement.devise,
            "debutVente" to evenement.debutVente,
            "informations" to evenement.informations,
            "urlBilletterie" to evenement.urlBilletterie,
            "favori" to true
        )

        firestore.collection("utilisateurs")
            .document(utilisateur.uid)
            .collection("favoris")
            .document(evenement.id)
            .set(favori)
            .addOnSuccessListener {
                surResultat(true, null)
            }
            .addOnFailureListener { erreur ->
                surResultat(
                    false,
                    erreur.localizedMessage ?: "Erreur de sauvegarde du favori."
                )
            }
    }

    // Supprime un événement des favoris de l'utilisateur.
    fun supprimerFavori(
        evenementId: String,
        surResultat: (Boolean, String?) -> Unit
    ) {
        val utilisateur = auth.currentUser

        if (utilisateur == null) {
            surResultat(false, "Aucun utilisateur connecté.")
            return
        }

        firestore.collection("utilisateurs")
            .document(utilisateur.uid)
            .collection("favoris")
            .document(evenementId)
            .delete()
            .addOnSuccessListener {
                surResultat(true, null)
            }
            .addOnFailureListener { erreur ->
                surResultat(
                    false,
                    erreur.localizedMessage ?: "Erreur de suppression du favori."
                )
            }
    }

    // Récupère tous les favoris enregistrés dans Firestore.
    fun obtenirFavoris(
        surResultat: (List<EntiteEvenement>?, String?) -> Unit
    ) {
        val utilisateur = auth.currentUser

        if (utilisateur == null) {
            surResultat(null, "Aucun utilisateur connecté.")
            return
        }

        firestore.collection("utilisateurs")
            .document(utilisateur.uid)
            .collection("favoris")
            .get()
            .addOnSuccessListener { documents ->

                val favoris = documents.documents.mapNotNull { document ->

                    val id = document.getString("id") ?: document.id
                    val nom = document.getString("nom") ?: return@mapNotNull null

                    EntiteEvenement(
                        id = id,
                        nom = nom,
                        imageUrl = document.getString("imageUrl"),
                        date = document.getString("date"),
                        heure = document.getString("heure"),
                        statut = document.getString("statut"),
                        categorie = document.getString("categorie"),
                        genre = document.getString("genre"),
                        salle = document.getString("salle"),
                        adresse = document.getString("adresse"),
                        ville = document.getString("ville"),
                        pays = document.getString("pays"),
                        prixMinimum = (document.get("prixMinimum") as? Number)?.toDouble(),
                        prixMaximum = (document.get("prixMaximum") as? Number)?.toDouble(),
                        devise = document.getString("devise"),
                        debutVente = document.getString("debutVente"),
                        informations = document.getString("informations"),
                        urlBilletterie = document.getString("urlBilletterie"),
                        favori = true
                    )
                }

                surResultat(favoris, null)
            }
            .addOnFailureListener { erreur ->
                surResultat(
                    null,
                    erreur.localizedMessage ?: "Erreur de récupération des favoris."
                )
            }
    }
}
