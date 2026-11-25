
package com.example.tp2applicationevenementsyassine.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.tp2applicationevenementsyassine.data.CriteresRecherche
import com.example.tp2applicationevenementsyassine.data.EntiteEvenement

@Composable
fun EcranCriteresRecherche(
    criteres: CriteresRecherche,
    surEnregistrer: (CriteresRecherche) -> Unit,
    surRetour: () -> Unit
) {
    var pays by remember(criteres) { mutableStateOf(criteres.pays) }
    var categorie by remember(criteres) { mutableStateOf(criteres.categorie) }
    var langue by remember(criteres) { mutableStateOf(criteres.langue) }
    var ville by remember(criteres) { mutableStateOf(criteres.ville) }
    var dateDebut by remember(criteres) { mutableStateOf(criteres.dateDebut) }
    var dateFin by remember(criteres) { mutableStateOf(criteres.dateFin) }
    var motCle by remember(criteres) { mutableStateOf(criteres.motCle) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Critères de recherche",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = pays,
            onValueChange = { pays = it },
            label = { Text("Pays (ex. CA)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = categorie,
            onValueChange = { categorie = it },
            label = { Text("Catégorie") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = langue,
            onValueChange = { langue = it },
            label = { Text("Langue (ex. fr ou en)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = ville,
            onValueChange = { ville = it },
            label = { Text("Ville") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dateDebut,
            onValueChange = { dateDebut = it },
            label = { Text("Date de début") },
            placeholder = { Text("2026-12-01T00:00:00Z") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dateFin,
            onValueChange = { dateFin = it },
            label = { Text("Date de fin") },
            placeholder = { Text("2026-12-31T23:59:59Z") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = motCle,
            onValueChange = { motCle = it },
            label = { Text("Mot-clé") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                surEnregistrer(
                    criteres.copy(
                        pays = pays,
                        categorie = categorie,
                        langue = langue,
                        ville = ville,
                        dateDebut = dateDebut,
                        dateFin = dateFin,
                        motCle = motCle
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enregistrer les critères")
        }

        TextButton(
            onClick = surRetour,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Retour")
        }
    }
}

@Composable
fun EcranListeEvenements(
    evenements: List<EntiteEvenement>,
    chargement: Boolean,
    erreur: String?,
    surActualiser: () -> Unit,
    surSelectionner: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Événements",
                style = MaterialTheme.typography.headlineMedium
            )

            Button(onClick = surActualiser) {
                Text("Actualiser")
            }
        }

        Spacer(Modifier.height(12.dp))

        if (chargement) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        if (erreur != null) {
            Text(
                text = erreur,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (!chargement && evenements.isEmpty()) {
            Text("Aucun événement disponible.")
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = evenements,
                key = { it.id }
            ) { evenement ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            surSelectionner(evenement.id)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = evenement.imageUrl,
                            contentDescription = evenement.nom,
                            modifier = Modifier.size(100.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = evenement.nom,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Date : ${evenement.date.orEmpty()}")
                            Text("Ville : ${evenement.ville.orEmpty()}")
                            Text("Salle : ${evenement.salle.orEmpty()}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EcranDetailsEvenement(
    evenement: EntiteEvenement,
    surRetour: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        TextButton(onClick = surRetour) {
            Text("Retour aux événements")
        }

        Text(
            text = evenement.nom,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        AsyncImage(
            model = evenement.imageUrl,
            contentDescription = evenement.nom,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text("Date : ${evenement.date.orEmpty()}")
        Text("Heure : ${evenement.heure.orEmpty()}")
        Text("Statut : ${evenement.statut.orEmpty()}")
        Text("Catégorie : ${evenement.categorie.orEmpty()}")
        Text("Genre : ${evenement.genre.orEmpty()}")
        Text("Salle : ${evenement.salle.orEmpty()}")
        Text("Adresse : ${evenement.adresse.orEmpty()}")
        Text("Ville : ${evenement.ville.orEmpty()}")
        Text("Pays : ${evenement.pays.orEmpty()}")

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Informations supplémentaires",
            style = MaterialTheme.typography.titleMedium
        )

        Text(evenement.informations.orEmpty())

        Text("Prix minimum : ${evenement.prixMinimum ?: "Non disponible"}")
        Text("Prix maximum : ${evenement.prixMaximum ?: "Non disponible"}")
        Text("Devise : ${evenement.devise.orEmpty()}")
        Text("Début des ventes : ${evenement.debutVente.orEmpty()}")

        Text("Billetterie : ${evenement.urlBilletterie.orEmpty()}")
    }
}
