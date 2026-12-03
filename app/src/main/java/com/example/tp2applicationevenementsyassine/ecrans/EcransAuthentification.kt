
package com.example.tp2applicationevenementsyassine.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun EcranConnexion(
    surConnexion: (String, String) -> Unit,
    surInscription: () -> Unit,
    erreur: String? = null,
    chargement: Boolean = false
) {
    var courriel by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Connexion",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = courriel,
            onValueChange = { courriel = it },
            label = { Text("Adresse courriel") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !chargement
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = motDePasse,
            onValueChange = { motDePasse = it },
            label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !chargement
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                surConnexion(courriel, motDePasse)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = courriel.isNotBlank() &&
                    motDePasse.isNotBlank() &&
                    !chargement
        ) {
            Text("Se connecter")
        }

        if (chargement) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        if (erreur != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = erreur,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = surInscription,
            enabled = !chargement
        ) {
            Text("Créer un compte")
        }
    }
}

@Composable
fun EcranInscription(
    surInscription: (String, String) -> Unit,
    surRetourConnexion: () -> Unit,
    erreur: String? = null,
    chargement: Boolean = false
) {
    var courriel by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Créer un compte",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = courriel,
            onValueChange = { courriel = it },
            label = { Text("Adresse courriel") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !chargement
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = motDePasse,
            onValueChange = { motDePasse = it },
            label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !chargement
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmation,
            onValueChange = { confirmation = it },
            label = { Text("Confirmer le mot de passe") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !chargement
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                surInscription(courriel, motDePasse)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = courriel.isNotBlank() &&
                    motDePasse.length >= 6 &&
                    motDePasse == confirmation &&
                    !chargement
        ) {
            Text("S'inscrire")
        }

        if (chargement) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        if (erreur != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = erreur,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = surRetourConnexion,
            enabled = !chargement
        ) {
            Text("Retour à la connexion")
        }
    }
}
