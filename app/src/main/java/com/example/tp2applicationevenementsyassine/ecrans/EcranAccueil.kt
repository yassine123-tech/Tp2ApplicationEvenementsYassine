package com.example.tp2applicationevenementsyassine.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tp2applicationevenementsyassine.R

// ------------------------------------------------------------
// BARRE DE NAVIGATION SUPÉRIEURE
// ------------------------------------------------------------

// Cette fonction crée une barre supérieure réutilisable.
// Elle permet d'afficher le titre de la page et, facultativement,
// un bouton d'action situé à droite.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarreSuperieure(
    titre: String,
    texteAction: String? = null,
    surAction: (() -> Unit)? = null
) {
    TopAppBar(
        // Affiche le titre de la page dans la barre supérieure.
        title = {
            Text(titre)
        },

        // Affiche un bouton à droite uniquement si une action
        // et un texte ont été transmis à la fonction.
        actions = {
            if (texteAction != null && surAction != null) {
                TextButton(
                    onClick = surAction
                ) {
                    Text(texteAction)
                }
            }
        }
    )
}

// ------------------------------------------------------------
// BARRE DE NAVIGATION INFÉRIEURE
// ------------------------------------------------------------

// Cette fonction crée une barre inférieure réutilisable.
// Elle reçoit une liste contenant le texte de chaque bouton
// ainsi que la fonction à exécuter lorsque celui-ci est sélectionné.
@Composable
fun BarreInferieure(
    actions: List<Pair<String, () -> Unit>>
) {
    BottomAppBar {
        Row(
            modifier = Modifier.fillMaxWidth(),

            // Répartit les boutons horizontalement dans la barre.
            horizontalArrangement = Arrangement.SpaceEvenly,

            // Centre verticalement les boutons.
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Parcourt toutes les actions reçues.
            actions.forEach { (texte, action) ->

                // Crée un bouton pour chaque action.
                TextButton(
                    onClick = action
                ) {
                    Text(texte)
                }
            }
        }
    }
}

// ------------------------------------------------------------
// ÉCRAN D'ACCUEIL
// ------------------------------------------------------------

// Écran principal de l'application.
// Permet à l'utilisateur d'accéder aux événements,
// de modifier ses critères, de changer le thème et de se déconnecter.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranAccueil(
    surVoirEvenements: () -> Unit,
    surModifierCriteres: () -> Unit,
    surDeconnexion: () -> Unit,
    darkTheme: Boolean,
    surBasculerTheme: () -> Unit
) {

    // Scaffold organise les différentes parties de l'écran.
    // Il permet notamment de placer une barre supérieure,
    // un contenu principal et une barre inférieure.
    Scaffold(

        // Configure la barre supérieure de l'écran d'accueil.
        topBar = {
            BarreSuperieure(
                titre = stringResource(R.string.welcome),

                // Le bouton de droite permet de se déconnecter.
                texteAction = stringResource(R.string.logout),
                surAction = surDeconnexion
            )
        },

        // Configure la barre inférieure de navigation.
        bottomBar = {
            BarreInferieure(
                actions = listOf(

                    // Permet d'accéder à la liste des événements.
                    stringResource(R.string.search_events) to surVoirEvenements,

                    // Permet d'accéder aux critères de recherche.
                    stringResource(R.string.my_search_criteria) to surModifierCriteres
                )
            )
        }

    ) { padding ->

        // Contient les éléments principaux de l'écran.
        Column(
            modifier = Modifier
                .fillMaxSize()

                // Applique la couleur de fond du thème actuel.
                .background(MaterialTheme.colorScheme.background)

                // Évite que le contenu passe sous les barres du Scaffold.
                .padding(padding)

                // Ajoute un espace intérieur autour des éléments.
                .padding(24.dp),

            // Centre horizontalement les éléments.
            horizontalAlignment = Alignment.CenterHorizontally,

            // Centre verticalement les éléments.
            verticalArrangement = Arrangement.Center
        ) {

            // Affiche le message de bienvenue.
            Text(
                text = stringResource(R.string.welcome),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Permet d'accéder à la liste des événements.
            Button(
                onClick = surVoirEvenements,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.search_events))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Permet d'accéder à la configuration des critères.
            Button(
                onClick = surModifierCriteres,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.my_search_criteria))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Permet de passer du thème clair au thème sombre
            // ou du thème sombre au thème clair.
            OutlinedButton(
                onClick = surBasculerTheme,
                modifier = Modifier.fillMaxWidth()
            ) {

                // Le texte change selon le thème actuellement activé.
                Text(
                    if (darkTheme) {
                        stringResource(R.string.enable_light_mode)
                    } else {
                        stringResource(R.string.enable_dark_mode)
                    }
                )
            }
        }
    }
}