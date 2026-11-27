package com.example.movierecap.nasa.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.movierecap.nasa.domain.MarsPhoto

@Composable
fun PhotoImage(photo: MarsPhoto, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Crop) {
    val context = LocalContext.current
    var attempt by remember(photo.imageUrl) { mutableIntStateOf(0) }
    val imageUrl = photo.imageUrl
    val request = remember(imageUrl, attempt) {
        ImageRequest.Builder(context)
            .data(if (attempt == 0) imageUrl else imageUrl + (if ("?" in imageUrl) "&" else "?") + "reload=$attempt")
            .listener(onError = { _, result ->
                android.util.Log.w("NasaImage", "Photo image unavailable", result.throwable)
            }).build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = "Photographie ${photo.camera} — ${photo.rover}",
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentScale = scale,
        loading = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(28.dp))
            }
        },
        error = {
            Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.BrokenImage, contentDescription = null)
                Text("Image indisponible", style = MaterialTheme.typography.labelSmall)
                TextButton(onClick = { attempt++ }) { Text("Réessayer") }
            }
        }
    )
}

@Composable
fun ErrorPanel(message: String, onRetry: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(message)
            Button(onClick = onRetry) { Text("Réessayer") }
        }
    }
}
