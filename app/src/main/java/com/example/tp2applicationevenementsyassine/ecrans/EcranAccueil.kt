
package com.example.tp2applicationevenementsyassine.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EcranAccueil(
    surVoirEvenements: () -> Unit,
    surModifierCriteres: () -> Unit,
    surDeconnexion: () -> Unit,
    darkTheme: Boolean,
    surBasculerTheme: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Bienvenue !",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = surVoirEvenements,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voir les événements")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = surModifierCriteres,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mes critères de recherche")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = surBasculerTheme,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (darkTheme) {
                    "Activer le mode clair"
                } else {
                    "Activer le mode sombre"
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = surDeconnexion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Déconnexion")
        }
    }
}
