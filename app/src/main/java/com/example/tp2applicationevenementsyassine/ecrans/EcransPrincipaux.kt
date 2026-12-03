
package com.example.tp2applicationevenementsyassine.screens

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.tp2applicationevenementsyassine.data.CriteresRecherche
import com.example.tp2applicationevenementsyassine.data.EntiteEvenement

@Composable
fun EcranCriteresRecherche(
    criteres: CriteresRecherche,
    surRechercher: (CriteresRecherche) -> Unit,
    surRetour: () -> Unit
) {
    var pays by remember { mutableStateOf(criteres.pays) }
    var categorie by remember { mutableStateOf(criteres.categorie) }
    var langue by remember { mutableStateOf(criteres.langue) }
    var ville by remember { mutableStateOf(criteres.ville) }
    var dateDebut by remember { mutableStateOf(criteres.dateDebut) }
    var dateFin by remember { mutableStateOf(criteres.dateFin) }
    var motCle by remember { mutableStateOf(criteres.motCle) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Critères de recherche",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = pays,
                onValueChange = { pays = it },
                label = { Text("Pays (code ISO)") },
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
                label = { Text("Langue") },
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
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dateFin,
                onValueChange = { dateFin = it },
                label = { Text("Date de fin") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = motCle,
                onValueChange = { motCle = it },
                label = { Text("Mot-clé") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    surRechercher(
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
                Text("Rechercher")
            }

            OutlinedButton(
                onClick = surRetour,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Retour")
            }
        }
    }
}

@Composable
fun EcranListeEvenements(
    evenements: List<EntiteEvenement>,
    chargement: Boolean,
    erreur: String?,
    surActualiser: () -> Unit,
    surSelectionner: (EntiteEvenement) -> Unit,
    surRetour: () -> Unit,
    surBasculerFavori: (String) -> Unit
) {
    var recherche by remember { mutableStateOf("") }
    var afficherFavoris by remember { mutableStateOf(false) }
    var triCroissant by remember { mutableStateOf(true) }

    val toneGenerator = remember {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
    }

    DisposableEffect(Unit) {
        onDispose {
            toneGenerator.release()
        }
    }

    val evenementsFiltres = evenements
        .filter { evenement ->
            val correspondRecherche =
                evenement.nom.contains(recherche, ignoreCase = true) ||
                        evenement.ville.orEmpty().contains(recherche, ignoreCase = true) ||
                        evenement.categorie.orEmpty().contains(recherche, ignoreCase = true) ||
                        evenement.salle.orEmpty().contains(recherche, ignoreCase = true)

            val correspondFavoris = !afficherFavoris || evenement.favori

            correspondRecherche && correspondFavoris
        }
        .sortedWith(
            if (triCroissant) {
                compareBy { it.date ?: "9999-99-99" }
            } else {
                compareByDescending { it.date ?: "0000-00-00" }
            }
        )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Événements",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = recherche,
                onValueChange = { recherche = it },
                label = { Text("Rechercher un événement") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { afficherFavoris = !afficherFavoris },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (afficherFavoris) "Afficher tous"
                        else "Favoris seulement"
                    )
                }

                OutlinedButton(
                    onClick = { triCroissant = !triCroissant },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (triCroissant) "Date croissante"
                        else "Date décroissante"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = surRetour) {
                    Text("Retour")
                }

                TextButton(
                    onClick = surActualiser,
                    enabled = !chargement
                ) {
                    Text("Actualiser")
                }
            }

            AnimatedVisibility(visible = chargement) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(8.dp)
                )
            }

            if (erreur != null) {
                Text(
                    text = erreur,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            if (!chargement && evenementsFiltres.isEmpty()) {
                Text(
                    text = "Aucun événement trouvé.",
                    modifier = Modifier.padding(16.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = evenementsFiltres,
                    key = { it.id }
                ) { evenement ->
                    CarteEvenement(
                        evenement = evenement,
                        surSelectionner = {
                            surSelectionner(evenement)
                        },
                        surBasculerFavori = {
                            toneGenerator.startTone(
                                ToneGenerator.TONE_PROP_ACK,
                                120
                            )
                            surBasculerFavori(evenement.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CarteEvenement(
    evenement: EntiteEvenement,
    surSelectionner: () -> Unit,
    surBasculerFavori: () -> Unit
) {
    val echelle by animateFloatAsState(
        targetValue = if (evenement.favori) 1.15f else 1f,
        label = "animationFavori"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = surSelectionner)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = evenement.imageUrl,
                contentDescription = "Image de ${evenement.nom}",
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = evenement.nom,
                    style = MaterialTheme.typography.titleMedium
                )

                Text("Date : ${evenement.date ?: "Non précisée"}")
                Text("Ville : ${evenement.ville ?: "Non précisée"}")
                Text("Lieu : ${evenement.salle ?: "Non précisé"}")
            }

            TextButton(
                onClick = surBasculerFavori,
                modifier = Modifier.scale(echelle)
            ) {
                Text(
                    if (evenement.favori) "★" else "☆",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (evenement.favori) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

@Composable
fun EcranDetailsEvenement(
    evenement: EntiteEvenement,
    surRetour: () -> Unit
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TextButton(onClick = surRetour) {
                Text("Retour")
            }

            Text(
                text = evenement.nom,
                style = MaterialTheme.typography.headlineMedium
            )

            AsyncImage(
                model = evenement.imageUrl,
                contentDescription = "Image de ${evenement.nom}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            Text("Date : ${evenement.date ?: "Non précisée"}")
            Text("Heure : ${evenement.heure ?: "Non précisée"}")
            Text("Statut : ${evenement.statut ?: "Non précisé"}")
            Text("Catégorie : ${evenement.categorie ?: "Non précisée"}")
            Text("Genre : ${evenement.genre ?: "Non précisé"}")
            Text("Salle : ${evenement.salle ?: "Non précisée"}")
            Text("Adresse : ${evenement.adresse ?: "Non précisée"}")
            Text("Ville : ${evenement.ville ?: "Non précisée"}")
            Text("Pays : ${evenement.pays ?: "Non précisé"}")

            Text(
                "Prix minimum : ${
                    evenement.prixMinimum?.toString() ?: "Non précisé"
                } ${evenement.devise.orEmpty()}"
            )

            Text(
                "Prix maximum : ${
                    evenement.prixMaximum?.toString() ?: "Non précisé"
                } ${evenement.devise.orEmpty()}"
            )

            Text("Début des ventes : ${evenement.debutVente ?: "Non précisé"}")

            evenement.informations?.let {
                Text("Informations : $it")
            }

            val adresseComplete = listOfNotNull(
                evenement.salle,
                evenement.adresse,
                evenement.ville,
                evenement.pays
            ).joinToString(", ")

            if (adresseComplete.isNotBlank()) {
                Button(
                    onClick = {
                        val uri = Uri.parse(
                            "geo:0,0?q=${Uri.encode(adresseComplete)}"
                        )

                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            uri
                        )

                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Afficher le lieu sur Google Maps")
                }
            }

            evenement.urlBilletterie?.let { url ->
                Button(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(url)
                        )

                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Acheter des billets")
                }
            }
        }
    }
}
