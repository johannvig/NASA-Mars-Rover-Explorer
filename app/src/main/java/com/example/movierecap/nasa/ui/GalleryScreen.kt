package com.example.movierecap.nasa.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.movierecap.nasa.domain.MarsPhoto

@Composable
fun GalleryScreen(model: ExplorerViewModel, onEdit: () -> Unit, onPhoto: (MarsPhoto) -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    var camera by rememberSaveable(state.query, state.page) { mutableStateOf("") }
    val gridState = rememberLazyGridState()
    val cameras = state.photos.map { it.camera }.distinct()
    val photos = state.photos.filter { camera.isEmpty() || it.camera == camera }
    val pageCount = ((state.total.toLong() + 24) / 25).toInt()

    LaunchedEffect(state.query, state.page) {
        gridState.scrollToItem(0)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("Regards sur Mars", style = MaterialTheme.typography.headlineMedium)
        Text(state.query.label, color = MaterialTheme.colorScheme.primary)
        TextButton(onClick = onEdit) { Text("Modifier la recherche") }
        if (cameras.isNotEmpty()) {
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }, enabled = !state.loading) {
                    Text(if (camera.isEmpty()) "Caméras de cette page" else camera)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(text = { Text("Toutes les caméras") }, onClick = { camera = ""; expanded = false })
                    cameras.forEach { name ->
                        DropdownMenuItem(text = { Text(name) }, onClick = { camera = name; expanded = false })
                    }
                }
            }
        }
        Text("${photos.size} photo(s) sur cette page · ${state.total} au total",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(vertical = 12.dp))
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.error?.let { ErrorPanel(it, model::retry) }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            state = gridState,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(photos, key = { it.id }) { photo ->
                Card(Modifier.clickable(enabled = !state.loading) { onPhoto(photo) }) {
                    PhotoImage(photo, Modifier.fillMaxWidth().aspectRatio(1f))
                    Column(Modifier.padding(12.dp)) {
                        Text(photo.camera, style = MaterialTheme.typography.titleSmall)
                        Text(photo.sol?.let { "Sol $it" } ?: "Archive photographique",
                            style = MaterialTheme.typography.bodySmall)
                        photo.earthDate?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                if (!state.loading && state.error == null && state.photos.isEmpty()) {
                    Text("Aucune photo pour ce rover à cette date. Essayez un autre jour.")
                } else if (!state.loading && photos.isEmpty() && state.photos.isNotEmpty()) {
                    Text("Aucune photo avec ce filtre sur cette page.")
                }
            }
        }

        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = model::previousPage,
                enabled = state.page > 0 && !state.loading,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) { Text("Précédent") }
            Text(
                text = if (state.page >= 0 && pageCount > 0)
                    "${state.page + 1} / $pageCount" else "—",
                style = MaterialTheme.typography.labelLarge
            )
            Button(
                onClick = model::nextPage,
                enabled = state.page >= 0 && state.hasMore && !state.loading,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) { Text("Suivant") }
        }
    }
}
