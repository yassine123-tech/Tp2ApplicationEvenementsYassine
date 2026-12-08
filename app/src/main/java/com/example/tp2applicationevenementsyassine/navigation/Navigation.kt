
package com.example.tp2applicationevenementsyassine.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.tp2applicationevenementsyassine.data.CriteresRecherche
import com.example.tp2applicationevenementsyassine.data.EntiteEvenement

import com.example.tp2applicationevenementsyassine.firebase.ProfilFirebase

import com.example.tp2applicationevenementsyassine.screens.EcranAccueil
import com.example.tp2applicationevenementsyassine.screens.EcranConnexion
import com.example.tp2applicationevenementsyassine.screens.EcranInscription
import com.example.tp2applicationevenementsyassine.screens.EcranCriteresRecherche
import com.example.tp2applicationevenementsyassine.screens.EcranListeEvenements
import com.example.tp2applicationevenementsyassine.screens.EcranDetailsEvenement

import com.example.tp2applicationevenementsyassine.viewmodel.AuthentificationViewModel
import com.example.tp2applicationevenementsyassine.viewmodel.EvenementsViewModel

@Composable
fun Navigation(
    darkTheme: Boolean,
    surBasculerTheme: () -> Unit
) {

    // ------------------------------------------------------------
    // 1. INITIALISATION DE LA NAVIGATION
    // ------------------------------------------------------------

    // Contrôleur responsable de la navigation entre les différents écrans.
    val navController = rememberNavController()

    // Récupération du contexte Android.
    val context = LocalContext.current

    // Récupération de l'application Android.
    // Le ViewModel des événements utilise cette instance Application.
    val application = context.applicationContext as Application


    // ------------------------------------------------------------
    // 2. INITIALISATION DU VIEWMODEL DES ÉVÉNEMENTS
    // ------------------------------------------------------------

    // Création du ViewModel une seule fois pendant la composition.
    val evenementsViewModel = remember {
        EvenementsViewModel(application)
    }

    // Observation de l'état des événements.
    // Les changements déclenchent automatiquement une recomposition.
    val etatEvenements by evenementsViewModel.etat.collectAsState()


    // ------------------------------------------------------------
    // 3. INITIALISATION DE L'AUTHENTIFICATION FIREBASE
    // ------------------------------------------------------------

    // Création du ViewModel responsable de la connexion,
    // de l'inscription et de la déconnexion des utilisateurs.
    val authentificationViewModel = remember {
        AuthentificationViewModel()
    }

    // Récupération de l'état actuel de l'authentification.
    // Cet état contient notamment l'utilisateur connecté,
    // les erreurs éventuelles et l'état de chargement.
    val etatAuthentification by authentificationViewModel.etat.collectAsState()


    // ------------------------------------------------------------
    // 4. INITIALISATION DE FIRESTORE
    // ------------------------------------------------------------

    // Cette classe permet de sauvegarder et de récupérer
    // les informations du profil et les critères de recherche.
    val profilFirebase = remember {
        ProfilFirebase()
    }


    // ------------------------------------------------------------
    // 5. ÉTAT DES CRITÈRES DE RECHERCHE
    // ------------------------------------------------------------

    // Les critères sont conservés dans un état Compose.
    // Ils sont initialisés avec des valeurs par défaut.
    //
    // Après une connexion, les critères enregistrés dans Firestore
    // remplaceront ces valeurs si un document existe.
    var criteres by remember {
        mutableStateOf(
            CriteresRecherche(
                pays = "CA",
                categorie = "",
                langue = "fr",
                ville = "",
                dateDebut = "",
                dateFin = "",
                motCle = ""
            )
        )
    }


    // ------------------------------------------------------------
    // 6. ÉTAT DE L'ÉVÉNEMENT SÉLECTIONNÉ
    // ------------------------------------------------------------

    // Permet de conserver temporairement l'événement sélectionné
    // lorsque l'utilisateur ouvre son écran de détails.
    var evenementSelectionne by remember {
        mutableStateOf<EntiteEvenement?>(null)
    }


    // ------------------------------------------------------------
    // 7. SURVEILLANCE DE L'AUTHENTIFICATION
    // ------------------------------------------------------------

    // LaunchedEffect surveille les changements de l'état
    // utilisateurConnecte.
    //
    // Lorsqu'une connexion réussit :
    // 1. Les critères de recherche sont récupérés depuis Firestore.
    // 2. Les critères récupérés remplacent les critères par défaut.
    // 3. L'utilisateur est redirigé vers l'écran d'accueil.
    LaunchedEffect(etatAuthentification.utilisateurConnecte) {

        if (etatAuthentification.utilisateurConnecte) {

            // Récupération des critères de recherche depuis Firestore.
            profilFirebase.obtenirCriteres { criteresRecuperes, erreur ->

                if (criteresRecuperes != null) {
                    criteres = criteresRecuperes
                }
            }

            // Récupération des favoris depuis Firestore et synchronisation avec Room.
            evenementsViewModel.chargerFavorisFirestore()

            // Redirection vers l'accueil après la connexion.
            navController.navigate("accueil") {
                popUpTo("connexion") {
                    inclusive = true
                }
            }
        }
    }


    // ------------------------------------------------------------
    // 8. CONFIGURATION DES ÉCRANS ET DES ROUTES
    // ------------------------------------------------------------

    NavHost(
        navController = navController,
        startDestination = "connexion"
    ) {


        // --------------------------------------------------------
        // ÉCRAN DE CONNEXION
        // --------------------------------------------------------

        composable("connexion") {

            EcranConnexion(

                // Transmet les identifiants saisis au ViewModel.
                // Le ViewModel effectue la connexion avec Firebase Authentication.
                surConnexion = { courriel, motDePasse ->

                    authentificationViewModel.connecter(
                        courriel,
                        motDePasse
                    )
                },

                // Navigation vers l'écran d'inscription.
                surInscription = {
                    navController.navigate("inscription")
                },

                // Affichage des erreurs de connexion.
                erreur = etatAuthentification.erreur,

                // Indique si une connexion est en cours.
                chargement = etatAuthentification.chargement
            )
        }


        // --------------------------------------------------------
        // ÉCRAN D'INSCRIPTION
        // --------------------------------------------------------

        composable("inscription") {

            EcranInscription(

                // Transmet le courriel et le mot de passe
                // au ViewModel pour créer un compte Firebase.
                surInscription = { courriel, motDePasse ->

                    authentificationViewModel.inscrire(
                        courriel,
                        motDePasse
                    )
                },

                // Retour à l'écran de connexion.
                surRetourConnexion = {
                    navController.popBackStack()
                },

                // Affichage des erreurs d'inscription.
                erreur = etatAuthentification.erreur,

                // Indique si l'inscription est en cours.
                chargement = etatAuthentification.chargement
            )
        }


        // --------------------------------------------------------
        // ÉCRAN D'ACCUEIL
        // --------------------------------------------------------

        composable("accueil") {

            EcranAccueil(

                // Lorsque l'utilisateur souhaite voir les événements,
                // on lance la recherche avec les critères actuellement conservés.
                surVoirEvenements = {

                    evenementsViewModel.actualiserEvenements(criteres)

                    navController.navigate("evenements")
                },

                // Navigation vers l'écran de modification des critères.
                surModifierCriteres = {
                    navController.navigate("criteres")
                },

                // Déconnexion de l'utilisateur.
                surDeconnexion = {

                    // Fermeture de la session Firebase Authentication.
                    authentificationViewModel.deconnecter()

                    // Retour à l'écran de connexion.
                    // L'écran d'accueil est retiré de la pile.
                    navController.navigate("connexion") {
                        popUpTo("accueil") {
                            inclusive = true
                        }
                    }
                },

                // Transmet le thème actuel à l'écran d'accueil.
                darkTheme = darkTheme,

                // Permet de basculer entre le thème clair et sombre.
                surBasculerTheme = surBasculerTheme
            )
        }


        // --------------------------------------------------------
        // ÉCRAN DES CRITÈRES DE RECHERCHE
        // --------------------------------------------------------

        composable("criteres") {

            EcranCriteresRecherche(

                // Affiche les critères actuellement enregistrés dans l'état Compose.
                criteres = criteres,

                // Cette fonction est appelée lorsque l'utilisateur
                // valide ses nouveaux critères de recherche.
                surRechercher = { nouveauxCriteres ->

                    // Mise à jour immédiate des critères dans l'état Compose.
                    criteres = nouveauxCriteres

                    // Sauvegarde des critères dans Firestore.
                    // Le document est associé à l'UID de l'utilisateur connecté.
                    profilFirebase.sauvegarderProfilEtCriteres(nouveauxCriteres) {
                            succes, erreur ->

                        // On lance la recherche uniquement si
                        // la sauvegarde dans Firestore a réussi.
                        if (succes) {

                            // Actualisation de la liste des événements
                            // avec les nouveaux critères.
                            evenementsViewModel.actualiserEvenements(
                                nouveauxCriteres
                            )

                            // Navigation vers la liste des événements.
                            navController.navigate("evenements")
                        }
                    }
                },

                // Retour à l'écran précédent sans modifier les critères.
                surRetour = {
                    navController.popBackStack()
                }
            )
        }


        // --------------------------------------------------------
        // ÉCRAN DE LA LISTE DES ÉVÉNEMENTS
        // --------------------------------------------------------

        composable("evenements") {

            EcranListeEvenements(

                // Liste des événements récupérés depuis l'API.
                evenements = etatEvenements.evenements,

                // État de chargement de la recherche.
                chargement = etatEvenements.chargement,

                // Message d'erreur éventuel.
                erreur = etatEvenements.erreur,

                // Permet de relancer la recherche avec les critères actuels.
                surActualiser = {
                    evenementsViewModel.actualiserEvenements(criteres)
                },

                // Lorsqu'un événement est sélectionné :
                // on le conserve et on ouvre son écran de détails.
                surSelectionner = { evenement ->

                    evenementSelectionne = evenement

                    navController.navigate("details/${evenement.id}")
                },

                // Retour à l'écran précédent.
                surRetour = {
                    navController.popBackStack()
                },

                // Permet d'ajouter ou de retirer un événement des favoris.
                surBasculerFavori = { id ->

                    evenementsViewModel.basculerFavori(id)
                }
            )
        }


        // --------------------------------------------------------
        // ÉCRAN DES DÉTAILS D'UN ÉVÉNEMENT
        // --------------------------------------------------------

        composable(
            route = "details/{evenementId}",

            // Déclaration de l'argument evenementId.
            // Il est transmis sous forme de chaîne de caractères.
            arguments = listOf(
                navArgument("evenementId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            // Récupération de l'identifiant de l'événement
            // transmis dans la route de navigation.
            val evenementId = backStackEntry.arguments
                ?.getString("evenementId")

            // On utilise d'abord l'événement déjà sélectionné.
            // Si celui-ci n'est pas disponible, on cherche l'événement
            // dans la liste actuellement chargée.
            val evenement = evenementSelectionne
                ?: etatEvenements.evenements.firstOrNull {
                    it.id == evenementId
                }

            // On affiche l'écran de détails uniquement
            // si l'événement a été retrouvé.
            if (evenement != null) {

                EcranDetailsEvenement(

                    // Événement à afficher.
                    evenement = evenement,

                    // Retour à la liste des événements.
                    surRetour = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
