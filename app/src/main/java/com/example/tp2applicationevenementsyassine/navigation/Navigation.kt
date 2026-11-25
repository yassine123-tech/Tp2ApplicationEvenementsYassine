
package com.example.tp2applicationevenementsyassine.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.tp2applicationevenementsyassine.screens.EcranConnexion
import com.example.tp2applicationevenementsyassine.screens.EcranInscription
import com.example.tp2applicationevenementsyassine.screens.EcranAccueil
import com.example.tp2applicationevenementsyassine.screens.EcranCriteresRecherche
import com.example.tp2applicationevenementsyassine.screens.EcranListeEvenements
import com.example.tp2applicationevenementsyassine.screens.EcranDetailsEvenement

@Composable
fun Navigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "connexion"
    ) {

        composable("connexion") {
            EcranConnexion(
                onConnexionReussie = {
                    navController.navigate("accueil") {
                        popUpTo("connexion") {
                            inclusive = true
                        }
                    }
                },
                onInscription = {
                    navController.navigate("inscription")
                }
            )
        }

        composable("inscription") {
            EcranInscription(
                onInscriptionReussie = {
                    navController.navigate("accueil") {
                        popUpTo("connexion") {
                            inclusive = true
                        }
                    }
                },
                onRetourConnexion = {
                    navController.popBackStack()
                }
            )
        }

        composable("accueil") {
            EcranAccueil(
                onAfficherEvenements = {
                    navController.navigate("evenements")
                },
                onAfficherCriteres = {
                    navController.navigate("criteres")
                }
            )
        }

        composable("evenements") {
            EcranListeEvenements(
                onEvenementClique = { id ->
                    navController.navigate("details/$id")
                },
                onAfficherCriteres = {
                    navController.navigate("criteres")
                }
            )
        }

        composable("criteres") {
            EcranCriteresRecherche(
                onRetour = {
                    navController.popBackStack()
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

            val evenementId =
                backStackEntry.arguments?.getString("evenementId") ?: ""

            EcranDetailsEvenement(
                evenementId = evenementId,
                onRetour = {
                    navController.popBackStack()
                }
            )
        }
    }
}
