package com.example.movierecap.nasa.ui

import android.content.Intent
import android.net.Uri
import androidx.core.text.HtmlCompat
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DetailScreen(model: ExplorerViewModel, onSearch: () -> Unit) {
    val photo by model.selected.collectAsStateWithLifecycle()
    val loading by model.detailLoading.collectAsStateWithLifecycle()
    val error by model.detailError.collectAsStateWithLifecycle()
    val current = photo
    val context = LocalContext.current
    if (current == null) {
        Column(Modifier.padding(24.dp)) {
            Text("Cette photo n’est plus disponible.")
            Button(onClick = onSearch) { Text("Nouvelle recherche") }
        }
        return
    }
    var zoom by rememberSaveable(current.id) { mutableFloatStateOf(1f) }
    var linkError by remember { mutableStateOf(false) }
    val transform = rememberTransformableState { scale, _, _ -> zoom = (zoom * scale).coerceIn(1f, 4f) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(current.rover, style = MaterialTheme.typography.headlineLarge)
        Text(current.camera, color = MaterialTheme.colorScheme.primary)
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { ErrorPanel(it, model::retryDetail) }
        current.title?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
        Box(Modifier.fillMaxWidth().height(340.dp).clipToBounds().transformable(transform)) {
            PhotoImage(current,
                Modifier.fillMaxSize().graphicsLayer(scaleX = zoom, scaleY = zoom),
                ContentScale.Fit)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { zoom = if (zoom == 1f) 2f else 1f }) {
                Text(if (zoom == 1f) "Zoom ×2" else "Réinitialiser le zoom")
            }
        }
        Text("Pincez la photo pour zoomer (×1 à ×4).", style = MaterialTheme.typography.bodySmall)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Journal de mission", style = MaterialTheme.typography.titleLarge)
                InfoRow("Rover / source", current.rover)
                InfoRow("Caméra / référence", current.camera)
                InfoRow("Sol martien", current.sol?.toString() ?: "Non renseigné")
                InfoRow("Date terrestre", current.earthDate ?: "Non renseignée")
                current.launchDate?.let { InfoRow("Lancement", it) }
                current.landingDate?.let { InfoRow("Atterrissage", it) }
                current.status?.let { InfoRow("Statut de la mission", it) }
                InfoRow("Identifiant photo", current.id.toString())
                current.imageId?.let { InfoRow("Référence de l’image", it) }
                current.dateReceived?.let { InfoRow("Réception sur Terre (UTC)", it) }
            }
        }
        current.description?.let {
            Text(HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY).toString())
        }
        Button(onClick = {
            linkError = runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(current.imageUrl)))
            }.isFailure
        }, modifier = Modifier.fillMaxWidth()) { Text("Ouvrir l’image originale") }
        if (linkError) Text("Aucune application disponible pour ouvrir ce lien.")
        Text("Crédit : ${current.credit ?: "NASA / JPL-Caltech"}", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
