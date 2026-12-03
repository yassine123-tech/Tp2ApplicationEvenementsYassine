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
    val navController = rememberNavController()

    val context = LocalContext.current
    val application = context.applicationContext as Application

    val evenementsViewModel = remember {
        EvenementsViewModel(application)
    }

    val etatEvenements by evenementsViewModel.etat.collectAsState()

    val authentificationViewModel = remember {
        AuthentificationViewModel()
    }

    val etatAuthentification by authentificationViewModel.etat.collectAsState()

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

    var evenementSelectionne by remember {
        mutableStateOf<EntiteEvenement?>(null)
    }

    LaunchedEffect(etatAuthentification.utilisateurConnecte) {
        if (etatAuthentification.utilisateurConnecte) {
            navController.navigate("accueil") {
                popUpTo("connexion") {
                    inclusive = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "connexion"
    ) {

        composable("connexion") {
            EcranConnexion(
                surConnexion = { _, _ ->
                    navController.navigate("accueil") {
                        popUpTo("connexion") {
                            inclusive = true
                        }
                    }
                },
                surInscription = { navController.navigate("inscription") },
                erreur = null,
                chargement = false
            )
        }

        composable("inscription") {
            EcranInscription(
                surInscription = { courriel, motDePasse ->
                    authentificationViewModel.inscrire(
                        courriel,
                        motDePasse
                    )
                },
                surRetourConnexion = {
                    navController.popBackStack()
                },
                erreur = etatAuthentification.erreur,
                chargement = etatAuthentification.chargement
            )
        }

        composable("accueil") {
            EcranAccueil(
                surVoirEvenements = {
                    evenementsViewModel.actualiserEvenements(criteres)
                    navController.navigate("evenements")
                },
                surModifierCriteres = {
                    navController.navigate("criteres")
                },
                surDeconnexion = {
                    authentificationViewModel.deconnecter()

                    navController.navigate("connexion") {
                        popUpTo("accueil") {
                            inclusive = true
                        }
                    }
                },
                darkTheme = darkTheme,
                surBasculerTheme = surBasculerTheme
            )
        }

        composable("criteres") {
            EcranCriteresRecherche(
                criteres = criteres,
                surRechercher = { nouveauxCriteres ->
                    criteres = nouveauxCriteres
                    evenementsViewModel.actualiserEvenements(nouveauxCriteres)
                    navController.navigate("evenements")
                },
                surRetour = {
                    navController.popBackStack()
                }
            )
        }

        composable("evenements") {
            EcranListeEvenements(
                evenements = etatEvenements.evenements,
                chargement = etatEvenements.chargement,
                erreur = etatEvenements.erreur,
                surActualiser = {
                    evenementsViewModel.actualiserEvenements(criteres)
                },
                surSelectionner = { evenement ->
                    evenementSelectionne = evenement
                    navController.navigate("details/${evenement.id}")
                },
                surRetour = {
                    navController.popBackStack()
                },
                surBasculerFavori = { id ->
                    evenementsViewModel.basculerFavori(id)
                }
            )
        }

        composable(
            route = "details/{evenementId}",
            arguments = listOf(
                navArgument("evenementId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val evenementId = backStackEntry.arguments
                ?.getString("evenementId")

            val evenement = evenementSelectionne
                ?: etatEvenements.evenements.firstOrNull {
                    it.id == evenementId
                }

            if (evenement != null) {
                EcranDetailsEvenement(
                    evenement = evenement,
                    surRetour = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}