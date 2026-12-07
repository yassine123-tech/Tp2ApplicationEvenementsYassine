package com.example.tp2applicationevenementsyassine.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.tp2applicationevenementsyassine.R

// ------------------------------------------------------------
// ÉCRAN DE CONNEXION
// ------------------------------------------------------------

// Permet à l'utilisateur de se connecter à son compte.
// L'adresse courriel et le mot de passe sont transmis
// à la fonction surConnexion pour effectuer l'authentification.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranConnexion(
    surConnexion: (String, String) -> Unit,
    surInscription: () -> Unit,
    erreur: String? = null,
    chargement: Boolean = false
) {

    // Conserve l'adresse courriel saisie par l'utilisateur.
    // remember permet de conserver cette valeur pendant les recompositions.
    var courriel by remember {
        mutableStateOf("")
    }

    // Conserve le mot de passe saisi par l'utilisateur.
    var motDePasse by remember {
        mutableStateOf("")
    }

    // Vérifie si l'adresse courriel respecte le format attendu.
    // trim() supprime les espaces inutiles au début et à la fin.
    val courrielValide =
        Patterns.EMAIL_ADDRESS.matcher(courriel.trim()).matches()

    // Scaffold organise l'écran avec ses deux barres de navigation.
    Scaffold(

        // Configure la barre supérieure de la page de connexion.
        topBar = {
            BarreSuperieure(
                titre = stringResource(R.string.connexion)
            )
        },

        // Configure la barre inférieure.
        // Le bouton permet d'accéder à l'écran d'inscription.
        bottomBar = {
            BarreInferieure(
                actions = listOf(
                    stringResource(R.string.creer_compte) to surInscription
                )
            )
        }

    ) { padding ->

        // Contient le formulaire de connexion.
        Column(
            modifier = Modifier
                .fillMaxSize()

                // Prend en compte l'espace occupé par les deux barres.
                .padding(padding)

                // Permet de faire défiler le formulaire si nécessaire.
                .verticalScroll(rememberScrollState())

                // Ajoute un espacement intérieur.
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Affiche le titre de la page.
            Text(
                text = stringResource(R.string.connexion),
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Champ de saisie de l'adresse courriel.
            OutlinedTextField(
                value = courriel,

                // Met à jour la variable lorsque l'utilisateur écrit.
                onValueChange = {
                    courriel = it
                },

                label = {
                    Text(stringResource(R.string.adresse_courriel))
                },

                modifier = Modifier.fillMaxWidth(),

                // Empêche la saisie de plusieurs lignes.
                singleLine = true,

                // Désactive le champ pendant l'authentification.
                enabled = !chargement,

                // Signale une erreur lorsque le courriel saisi est invalide.
                isError = courriel.isNotBlank() && !courrielValide,

                // Affiche un message sous le champ si le format est incorrect.
                supportingText = {
                    if (courriel.isNotBlank() && !courrielValide) {
                        Text(stringResource(R.string.courriel_invalide))
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Champ de saisie du mot de passe.
            OutlinedTextField(
                value = motDePasse,

                // Met à jour le mot de passe à chaque modification.
                onValueChange = {
                    motDePasse = it
                },

                label = {
                    Text(stringResource(R.string.mot_de_passe))
                },

                // Masque les caractères du mot de passe.
                visualTransformation = PasswordVisualTransformation(),

                modifier = Modifier.fillMaxWidth(),
                singleLine = true,

                // Empêche la modification pendant le chargement.
                enabled = !chargement
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Lance la connexion lorsque les informations sont valides.
            Button(
                onClick = {

                    // Supprime les espaces inutiles du courriel
                    // avant de transmettre les informations.
                    surConnexion(courriel.trim(), motDePasse)
                },

                modifier = Modifier.fillMaxWidth(),

                // Le bouton est désactivé si :
                // - le courriel est invalide ;
                // - le mot de passe est vide ;
                // - une opération de connexion est en cours.
                enabled = courrielValide &&
                        motDePasse.isNotBlank() &&
                        !chargement
            ) {
                Text(stringResource(R.string.se_connecter))
            }

            // Affiche un indicateur pendant la connexion.
            if (chargement) {

                Spacer(modifier = Modifier.height(16.dp))

                CircularProgressIndicator()

                Spacer(modifier = Modifier.height(8.dp))

                Text(stringResource(R.string.chargement_authentification))
            }

            // Affiche le message d'erreur transmis par la logique
            // d'authentification lorsque la connexion échoue.
            if (erreur != null) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = erreur,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Permet également d'accéder à l'inscription depuis le formulaire.
            TextButton(
                onClick = surInscription,

                // Désactive le bouton pendant une opération en cours.
                enabled = !chargement
            ) {
                Text(stringResource(R.string.creer_compte))
            }
        }
    }
}

// ------------------------------------------------------------
// ÉCRAN D'INSCRIPTION
// ------------------------------------------------------------

// Permet de créer un nouveau compte.
// L'utilisateur doit fournir une adresse courriel,
// un mot de passe et une confirmation du mot de passe.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranInscription(
    surInscription: (String, String) -> Unit,
    surRetourConnexion: () -> Unit,
    erreur: String? = null,
    chargement: Boolean = false
) {

    // Conserve l'adresse courriel saisie.
    var courriel by remember {
        mutableStateOf("")
    }

    // Conserve le mot de passe choisi.
    var motDePasse by remember {
        mutableStateOf("")
    }

    // Conserve la confirmation du mot de passe.
    var confirmation by remember {
        mutableStateOf("")
    }

    // Vérifie le format de l'adresse courriel.
    val courrielValide =
        Patterns.EMAIL_ADDRESS.matcher(courriel.trim()).matches()

    // Vérifie que le mot de passe contient au moins six caractères.
    val motDePasseValide = motDePasse.length >= 6

    // Vérifie que la confirmation correspond au mot de passe.
    // La confirmation ne doit pas être vide.
    val confirmationValide =
        motDePasse == confirmation && confirmation.isNotEmpty()

    // Organise l'écran avec une barre supérieure et une barre inférieure.
    Scaffold(

        // Affiche le titre de la page dans la barre supérieure.
        topBar = {
            BarreSuperieure(
                titre = stringResource(R.string.creer_compte)
            )
        },

        // Permet de retourner à l'écran de connexion.
        bottomBar = {
            BarreInferieure(
                actions = listOf(
                    stringResource(R.string.retour_connexion) to surRetourConnexion
                )
            )
        }

    ) { padding ->

        // Contient tous les champs du formulaire d'inscription.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)

                // Permet de faire défiler le formulaire sur les petits écrans.
                .verticalScroll(rememberScrollState())
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Affiche le titre de l'inscription.
            Text(
                text = stringResource(R.string.creer_compte),
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Champ de saisie du courriel.
            OutlinedTextField(
                value = courriel,

                // Met à jour le courriel lorsque l'utilisateur écrit.
                onValueChange = {
                    courriel = it
                },

                label = {
                    Text(stringResource(R.string.adresse_courriel))
                },

                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !chargement,

                // Signale une erreur si le format du courriel est incorrect.
                isError = courriel.isNotBlank() && !courrielValide,

                // Affiche un message explicatif en cas d'erreur.
                supportingText = {
                    if (courriel.isNotBlank() && !courrielValide) {
                        Text(stringResource(R.string.courriel_invalide))
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Champ de saisie du mot de passe.
            OutlinedTextField(
                value = motDePasse,

                // Met à jour le mot de passe.
                onValueChange = {
                    motDePasse = it
                },

                label = {
                    Text(stringResource(R.string.mot_de_passe))
                },

                // Masque les caractères saisis.
                visualTransformation = PasswordVisualTransformation(),

                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !chargement,

                // Signale une erreur si le mot de passe contient moins de six caractères.
                isError = motDePasse.isNotEmpty() && !motDePasseValide,

                supportingText = {
                    if (motDePasse.isNotEmpty() && !motDePasseValide) {
                        Text(stringResource(R.string.mot_de_passe_court))
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Champ permettant de confirmer le mot de passe.
            OutlinedTextField(
                value = confirmation,

                // Met à jour la confirmation.
                onValueChange = {
                    confirmation = it
                },

                label = {
                    Text(stringResource(R.string.confirmer_mot_de_passe))
                },

                // Masque également la confirmation.
                visualTransformation = PasswordVisualTransformation(),

                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !chargement,

                // Signale une erreur si les deux mots de passe sont différents.
                isError = confirmation.isNotEmpty() && !confirmationValide,

                supportingText = {
                    if (confirmation.isNotEmpty() && !confirmationValide) {
                        Text(stringResource(R.string.mots_de_passe_differents))
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Lance l'inscription lorsque tous les champs sont valides.
            Button(
                onClick = {

                    // Transmet le courriel et le mot de passe
                    // à la fonction chargée de créer le compte.
                    surInscription(courriel.trim(), motDePasse)
                },

                modifier = Modifier.fillMaxWidth(),

                // Le bouton est activé uniquement si :
                // - le courriel est valide ;
                // - le mot de passe contient au moins six caractères ;
                // - la confirmation correspond au mot de passe ;
                // - aucune inscription n'est déjà en cours.
                enabled = courrielValide &&
                        motDePasseValide &&
                        confirmationValide &&
                        !chargement
            ) {
                Text(stringResource(R.string.sinscrire))
            }

            // Affiche un indicateur pendant la création du compte.
            if (chargement) {

                Spacer(modifier = Modifier.height(16.dp))

                CircularProgressIndicator()

                Spacer(modifier = Modifier.height(8.dp))

                Text(stringResource(R.string.chargement_authentification))
            }

            // Affiche le message d'erreur transmis par Firebase
            // ou par la logique de gestion de l'inscription.
            if (erreur != null) {

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = erreur,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Permet de retourner à l'écran de connexion.
            TextButton(
                onClick = surRetourConnexion,
                enabled = !chargement
            ) {
                Text(stringResource(R.string.retour_connexion))
            }
        }
    }
}