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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.tp2applicationevenementsyassine.R
import com.example.tp2applicationevenementsyassine.data.CriteresRecherche
import com.example.tp2applicationevenementsyassine.data.EntiteEvenement
import kotlinx.coroutines.launch

// ------------------------------------------------------------
// ÉCRAN DES CRITÈRES DE RECHERCHE
// ------------------------------------------------------------

// Permet à l'utilisateur de configurer les paramètres
// utilisés pour rechercher des événements dans l'application.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranCriteresRecherche(
    criteres: CriteresRecherche,
    surRechercher: (CriteresRecherche) -> Unit,
    surRetour: () -> Unit
) {

    // Initialise les champs avec les critères déjà enregistrés.
    // remember conserve les valeurs pendant les recompositions.
    var pays by remember { mutableStateOf(criteres.pays) }
    var categorie by remember { mutableStateOf(criteres.categorie) }
    var langue by remember { mutableStateOf(criteres.langue) }
    var ville by remember { mutableStateOf(criteres.ville) }
    var dateDebut by remember { mutableStateOf(criteres.dateDebut) }
    var dateFin by remember { mutableStateOf(criteres.dateFin) }
    var motCle by remember { mutableStateOf(criteres.motCle) }

    // Construit un nouvel objet contenant les critères modifiés.
    // copy() permet de conserver les autres propriétés éventuelles
    // de l'objet original.
    fun obtenirCriteresModifies() = criteres.copy(
        pays = pays,
        categorie = categorie,
        langue = langue,
        ville = ville,
        dateDebut = dateDebut,
        dateFin = dateFin,
        motCle = motCle
    )

    // Organise l'écran avec ses deux barres de navigation.
    Scaffold(

        // Barre supérieure avec le titre de la page.
        topBar = {
            BarreSuperieure(
                titre = stringResource(R.string.criteres_recherche)
            )
        },

        // Barre inférieure contenant les actions principales.
        bottomBar = {
            BarreInferieure(
                actions = listOf(

                    // Lance la recherche avec les critères modifiés.
                    stringResource(R.string.rechercher) to {
                        surRechercher(obtenirCriteresModifies())
                    },

                    // Retourne à l'écran précédent.
                    stringResource(R.string.retour) to surRetour
                )
            )
        }

    ) { padding ->

        // Surface représente le conteneur principal de l'écran.
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {

            // Contient les champs de configuration des critères.
            Column(
                modifier = Modifier
                    .fillMaxSize()

                    // Permet de faire défiler les critères verticalement.
                    .verticalScroll(rememberScrollState())

                    // Ajoute une marge intérieure.
                    .padding(16.dp),

                // Définit l'espacement entre les champs.
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Affiche le titre de la section.
                Text(
                    text = stringResource(R.string.criteres_recherche),
                    style = MaterialTheme.typography.headlineMedium
                )

                // Champ contenant le code ISO du pays.
                OutlinedTextField(
                    value = pays,
                    onValueChange = { pays = it },
                    label = {
                        Text(stringResource(R.string.pays_code_iso))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Champ permettant de choisir une catégorie d'événement.
                OutlinedTextField(
                    value = categorie,
                    onValueChange = { categorie = it },
                    label = {
                        Text(stringResource(R.string.categorie))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Champ permettant de préciser la langue recherchée.
                OutlinedTextField(
                    value = langue,
                    onValueChange = { langue = it },
                    label = {
                        Text(stringResource(R.string.langue))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Champ permettant de préciser la ville.
                OutlinedTextField(
                    value = ville,
                    onValueChange = { ville = it },
                    label = {
                        Text(stringResource(R.string.ville))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Champ contenant la date minimale de recherche.
                OutlinedTextField(
                    value = dateDebut,
                    onValueChange = { dateDebut = it },
                    label = {
                        Text(stringResource(R.string.date_debut))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Champ contenant la date maximale de recherche.
                OutlinedTextField(
                    value = dateFin,
                    onValueChange = { dateFin = it },
                    label = {
                        Text(stringResource(R.string.date_fin))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Champ permettant de préciser un mot-clé.
                OutlinedTextField(
                    value = motCle,
                    onValueChange = { motCle = it },
                    label = {
                        Text(stringResource(R.string.mot_cle))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Bouton permettant de lancer la recherche.
                Button(
                    onClick = {
                        surRechercher(obtenirCriteresModifies())
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.rechercher))
                }

                // Permet de retourner à l'écran précédent
                // sans lancer une nouvelle recherche.
                OutlinedButton(
                    onClick = surRetour,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.retour))
                }
            }
        }
    }
}

// ------------------------------------------------------------
// ÉCRAN DE LA LISTE DES ÉVÉNEMENTS
// ------------------------------------------------------------

// Affiche les événements récupérés depuis l'API Ticketmaster.
// Permet de rechercher, filtrer, trier et gérer les favoris.
@OptIn(ExperimentalMaterial3Api::class)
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

    // Conserve le texte saisi dans la barre de recherche.
    var recherche by remember {
        mutableStateOf("")
    }

    // Indique si l'utilisateur souhaite afficher uniquement ses favoris.
    var afficherFavoris by remember {
        mutableStateOf(false)
    }

    // Détermine l'ordre de tri des événements.
    // true : dates croissantes.
    // false : dates décroissantes.
    var triCroissant by remember {
        mutableStateOf(true)
    }

    // Conserve l'état du Snackbar utilisé pour afficher les notifications.
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // Permet de lancer des opérations asynchrones avec les coroutines.
    val coroutineScope = rememberCoroutineScope()

    // Crée un générateur sonore utilisé pour confirmer les actions sur les favoris.
    val toneGenerator = remember {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
    }

    // Libère la ressource audio lorsque l'écran est détruit.
    // Cela évite de conserver inutilement le générateur sonore.
    DisposableEffect(Unit) {
        onDispose {
            toneGenerator.release()
        }
    }

    // Récupère les messages traduits utilisés pour les notifications.
    val messageAjoutFavori = stringResource(R.string.ajout_favoris)
    val messageRetraitFavori = stringResource(R.string.retrait_favoris)
    val texteAnnuler = stringResource(R.string.annuler)

    // Filtre les événements selon le texte de recherche
    // et selon le choix d'afficher uniquement les favoris.
    val evenementsFiltres = evenements

        // Première étape : filtrage des événements.
        .filter { evenement ->

            // Vérifie si le texte recherché correspond :
            // - au nom de l'événement ;
            // - à sa ville ;
            // - à sa catégorie ;
            // - au nom de sa salle.
            val correspondRecherche =
                evenement.nom.contains(recherche, ignoreCase = true) ||
                        evenement.ville.orEmpty().contains(recherche, ignoreCase = true) ||
                        evenement.categorie.orEmpty().contains(recherche, ignoreCase = true) ||
                        evenement.salle.orEmpty().contains(recherche, ignoreCase = true)

            // Si le filtre des favoris est désactivé,
            // tous les événements peuvent être affichés.
            // Sinon, seuls les événements favoris sont conservés.
            val correspondFavoris =
                !afficherFavoris || evenement.favori

            // L'événement doit respecter les deux conditions.
            correspondRecherche && correspondFavoris
        }

        // Deuxième étape : tri des événements selon leur date.
        .sortedWith(
            if (triCroissant) {

                // Classe les dates de la plus ancienne à la plus récente.
                compareBy {
                    it.date ?: "9999-99-99"
                }

            } else {

                // Classe les dates de la plus récente à la plus ancienne.
                compareByDescending {
                    it.date ?: "0000-00-00"
                }
            }
        )

    // Organise l'écran avec une barre supérieure,
    // une barre inférieure et une zone de notifications.
    Scaffold(

        // Affiche le titre de la page en haut.
        topBar = {
            BarreSuperieure(
                titre = stringResource(R.string.evenements)
            )
        },

        // Barre inférieure contenant les actions de navigation.
        bottomBar = {
            BarreInferieure(
                actions = listOf(

                    // Retourne à l'écran précédent.
                    stringResource(R.string.retour) to surRetour,

                    // Actualise la liste des événements.
                    stringResource(R.string.actualiser) to surActualiser
                )
            )
        },

        // Permet d'afficher les notifications et les actions d'annulation.
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        }

    ) { padding ->

        // Conteneur principal de la liste des événements.
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                // Titre de la liste.
                Text(
                    text = stringResource(R.string.evenements),
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Champ permettant de rechercher un événement.
                OutlinedTextField(
                    value = recherche,

                    // Met à jour le texte utilisé pour filtrer les événements.
                    onValueChange = {
                        recherche = it
                    },

                    label = {
                        Text(stringResource(R.string.rechercher_evenement))
                    },

                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Ligne contenant les boutons de filtrage et de tri.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // Active ou désactive le filtre des favoris.
                    OutlinedButton(
                        onClick = {
                            afficherFavoris = !afficherFavoris
                        },
                        modifier = Modifier.weight(1f)
                    ) {

                        // Le texte du bouton change selon le filtre actif.
                        Text(
                            if (afficherFavoris) {
                                stringResource(R.string.afficher_tous)
                            } else {
                                stringResource(R.string.favoris_seulement)
                            }
                        )
                    }

                    // Inverse l'ordre de tri des événements.
                    OutlinedButton(
                        onClick = {
                            triCroissant = !triCroissant
                        },
                        modifier = Modifier.weight(1f)
                    ) {

                        // Indique le sens du tri actuellement sélectionné.
                        Text(
                            if (triCroissant) {
                                stringResource(R.string.date_croissante)
                            } else {
                                stringResource(R.string.date_decroissante)
                            }
                        )
                    }
                }

                // Affiche un indicateur pendant le chargement des événements.
                // AnimatedVisibility permet d'animer son apparition et sa disparition.
                AnimatedVisibility(
                    visible = chargement
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {

                        CircularProgressIndicator()

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(stringResource(R.string.chargement_evenements))
                    }
                }

                // Affiche le message d'erreur transmis par la logique de recherche.
                if (erreur != null) {
                    Text(
                        text = erreur,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                // Informe l'utilisateur lorsqu'aucun événement
                // ne correspond aux critères de filtrage.
                if (!chargement && evenementsFiltres.isEmpty()) {
                    Text(
                        text = stringResource(R.string.aucun_evenement),
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // LazyColumn affiche les événements progressivement.
                // Elle évite de charger toutes les cartes simultanément.
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // Parcourt la liste des événements filtrés.
                    items(
                        items = evenementsFiltres,

                        // Utilise l'identifiant de chaque événement
                        // pour identifier chaque élément de la liste.
                        key = {
                            it.id
                        }
                    ) { evenement ->

                        // Affiche une carte pour chaque événement.
                        CarteEvenement(
                            evenement = evenement,

                            // Ouvre les détails de l'événement sélectionné.
                            surSelectionner = {
                                surSelectionner(evenement)
                            },

                            // Gère l'ajout ou le retrait des favoris.
                            surBasculerFavori = {

                                // Conserve l'état précédent du favori.
                                // Cette information permet de savoir
                                // quel message afficher dans le Snackbar.
                                val etaitFavori = evenement.favori

                                // Joue un son de confirmation.
                                toneGenerator.startTone(
                                    ToneGenerator.TONE_PROP_ACK,
                                    120
                                )

                                // Transmet l'identifiant à la fonction
                                // chargée de modifier le favori.
                                surBasculerFavori(evenement.id)

                                // Lance une coroutine pour afficher la notification.
                                coroutineScope.launch {

                                    // Affiche un message avec une possibilité d'annulation.
                                    val resultat = snackbarHostState.showSnackbar(
                                        message = if (etaitFavori) {
                                            messageRetraitFavori
                                        } else {
                                            messageAjoutFavori
                                        },

                                        // Texte du bouton permettant d'annuler l'action.
                                        actionLabel = texteAnnuler,

                                        // Affiche une possibilité de fermeture.
                                        withDismissAction = true
                                    )

                                    // Si l'utilisateur appuie sur Annuler,
                                    // l'état du favori est inversé une seconde fois.
                                    if (resultat == SnackbarResult.ActionPerformed) {

                                        // Joue un son de confirmation.
                                        toneGenerator.startTone(
                                            ToneGenerator.TONE_PROP_ACK,
                                            120
                                        )

                                        // Annule la modification précédente du favori.
                                        surBasculerFavori(evenement.id)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------
// CARTE D'UN ÉVÉNEMENT
// ------------------------------------------------------------

// Représente un événement dans la liste.
// Affiche son image, ses informations principales
// et un bouton permettant de gérer son statut favori.
@Composable
private fun CarteEvenement(
    evenement: EntiteEvenement,
    surSelectionner: () -> Unit,
    surBasculerFavori: () -> Unit
) {

    // Anime la taille de l'étoile lorsqu'un événement
    // est ajouté ou retiré des favoris.
    val echelle by animateFloatAsState(
        targetValue = if (evenement.favori) 1.15f else 1f,
        label = "animationFavori"
    )

    // Card représente visuellement un événement.
    Card(
        modifier = Modifier
            .fillMaxWidth()

            // Anime les changements de taille du contenu.
            .animateContentSize()

            // Permet d'ouvrir les détails en cliquant sur la carte.
            .clickable(onClick = surSelectionner)
    ) {

        // Organise les informations de la carte horizontalement.
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Charge et affiche l'image de l'événement.
            AsyncImage(
                model = evenement.imageUrl,

                // Fournit une description accessible de l'image.
                contentDescription = stringResource(
                    R.string.description_image_evenement,
                    evenement.nom
                ),

                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Affiche les principales informations de l'événement.
            Column(
                modifier = Modifier.weight(1f)
            ) {

                // Affiche le nom de l'événement.
                Text(
                    text = evenement.nom,
                    style = MaterialTheme.typography.titleMedium
                )

                // Affiche la date ou un texte de remplacement.
                Text(
                    stringResource(
                        R.string.date_evenement,
                        evenement.date ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche la ville ou un texte de remplacement.
                Text(
                    stringResource(
                        R.string.ville_evenement,
                        evenement.ville ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche la salle ou un texte de remplacement.
                Text(
                    stringResource(
                        R.string.salle_evenement,
                        evenement.salle ?: stringResource(R.string.non_precise)
                    )
                )
            }

            // Bouton permettant d'ajouter ou de retirer l'événement des favoris.
            TextButton(
                onClick = surBasculerFavori,

                // Applique l'animation à l'étoile.
                modifier = Modifier.scale(echelle)
            ) {

                // Affiche une étoile pleine si l'événement est favori,
                // sinon affiche une étoile vide.
                Text(
                    text = if (evenement.favori) "★" else "☆",

                    style = MaterialTheme.typography.headlineMedium,

                    // Change la couleur selon le statut favori.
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

// ------------------------------------------------------------
// ÉCRAN DES DÉTAILS D'UN ÉVÉNEMENT
// ------------------------------------------------------------

// Affiche les informations détaillées de l'événement sélectionné.
// Permet également d'ouvrir son emplacement dans Google Maps
// et sa page officielle de billetterie.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranDetailsEvenement(
    evenement: EntiteEvenement,
    surRetour: () -> Unit
) {

    // Récupère le contexte Android.
    // Il est nécessaire pour lancer des applications externes avec Intent.
    val context = LocalContext.current

    // Construit une adresse complète à partir des informations disponibles.
    // listOfNotNull ignore automatiquement les valeurs nulles.
    val adresseComplete = listOfNotNull(
        evenement.salle,
        evenement.adresse,
        evenement.ville,
        evenement.pays
    ).joinToString(", ")

    // Organise l'écran avec une barre supérieure
    // et une barre inférieure.
    Scaffold(

        // Barre supérieure affichant le titre de la page.
        topBar = {
            BarreSuperieure(
                titre = stringResource(R.string.evenements)
            )
        },

        // Barre inférieure permettant de retourner à la liste.
        bottomBar = {
            BarreInferieure(
                actions = listOf(
                    stringResource(R.string.retour) to surRetour
                )
            )
        }

    ) { padding ->

        // Surface représente le conteneur principal de la page.
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {

            // Contient toutes les informations de l'événement.
            Column(
                modifier = Modifier
                    .fillMaxSize()

                    // Permet de faire défiler les informations verticalement.
                    .verticalScroll(rememberScrollState())

                    .padding(16.dp),

                // Définit l'espacement entre les informations.
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // Permet de retourner à la liste des événements.
                TextButton(
                    onClick = surRetour
                ) {
                    Text(stringResource(R.string.retour))
                }

                // Affiche le nom de l'événement.
                Text(
                    text = evenement.nom,
                    style = MaterialTheme.typography.headlineMedium
                )

                // Affiche l'image principale de l'événement.
                AsyncImage(
                    model = evenement.imageUrl,

                    // Fournit une description accessible de l'image.
                    contentDescription = stringResource(
                        R.string.description_image_evenement,
                        evenement.nom
                    ),

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )

                // Affiche la date de l'événement.
                // Une valeur de remplacement est utilisée si elle est absente.
                Text(
                    stringResource(
                        R.string.date_evenement,
                        evenement.date ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche l'heure de l'événement.
                Text(
                    stringResource(
                        R.string.heure_evenement,
                        evenement.heure ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche le statut de l'événement.
                Text(
                    stringResource(
                        R.string.statut_evenement,
                        evenement.statut ?: stringResource(R.string.non_precise)
                    )
                )

                // Affiche la catégorie de l'événement.
                Text(
                    stringResource(
                        R.string.categorie_evenement,
                        evenement.categorie ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche le genre de l'événement.
                Text(
                    stringResource(
                        R.string.genre_evenement,
                        evenement.genre ?: stringResource(R.string.non_precise)
                    )
                )

                // Affiche le nom de la salle.
                Text(
                    stringResource(
                        R.string.salle_evenement,
                        evenement.salle ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche l'adresse de l'événement.
                Text(
                    stringResource(
                        R.string.adresse_evenement,
                        evenement.adresse ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche la ville de l'événement.
                Text(
                    stringResource(
                        R.string.ville_evenement,
                        evenement.ville ?: stringResource(R.string.non_precisee)
                    )
                )

                // Affiche le pays de l'événement.
                Text(
                    stringResource(
                        R.string.pays_evenement,
                        evenement.pays ?: stringResource(R.string.non_precise)
                    )
                )

                // Affiche le prix minimum lorsqu'il est disponible.
                // Si le prix est absent, affiche une valeur de remplacement.
                Text(
                    stringResource(
                        R.string.prix_minimum,
                        evenement.prixMinimum?.toString()
                            ?: stringResource(R.string.non_precise),
                        evenement.devise.orEmpty()
                    )
                )

                // Affiche le prix maximum lorsqu'il est disponible.
                Text(
                    stringResource(
                        R.string.prix_maximum,
                        evenement.prixMaximum?.toString()
                            ?: stringResource(R.string.non_precise),
                        evenement.devise.orEmpty()
                    )
                )

                // Affiche la date de début des ventes de billets.
                Text(
                    stringResource(
                        R.string.debut_ventes,
                        evenement.debutVente ?: stringResource(R.string.non_precise)
                    )
                )

                // Affiche les informations complémentaires uniquement
                // lorsqu'elles sont disponibles.
                evenement.informations?.let {

                    Text(
                        stringResource(
                            R.string.informations_evenement,
                            it
                        )
                    )
                }

                // Affiche un bouton Google Maps uniquement
                // si une adresse complète est disponible.
                if (adresseComplete.isNotBlank()) {

                    Button(
                        onClick = {

                            // Crée une adresse géographique à partir
                            // des informations de l'événement.
                            val uri = Uri.parse(
                                "geo:0,0?q=${Uri.encode(adresseComplete)}"
                            )

                            // Prépare une intention Android pour ouvrir une application
                            // capable de traiter une adresse géographique.
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                uri
                            )

                            // Lance l'application externe.
                            context.startActivity(intent)
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.afficher_google_maps))
                    }
                }

                // Affiche le bouton de billetterie uniquement
                // si l'événement possède une adresse URL.
                evenement.urlBilletterie?.let { url ->

                    Button(
                        onClick = {

                            // Crée une intention Android pour ouvrir
                            // le lien officiel de billetterie.
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(url)
                            )

                            // Ouvre le lien avec une application compatible.
                            context.startActivity(intent)
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.acheter_billets))
                    }
                }
            }
        }
    }
}