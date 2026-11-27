package com.example.movierecap.nasa.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.movierecap.nasa.domain.*

@Composable
fun SearchScreen(onSearch: (PhotoQuery) -> Unit) {
    var roverName by rememberSaveable { mutableStateOf(Rover.CURIOSITY.name) }
    var modeName by rememberSaveable { mutableStateOf(DayMode.SOL.name) }
    var sol by rememberSaveable { mutableStateOf("1000") }
    var date by rememberSaveable { mutableStateOf("2015-05-30") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val mode = DayMode.valueOf(modeName)
    val selectedRover = Rover.entries.firstOrNull { it.name == roverName } ?: Rover.CURIOSITY
    val query = PhotoQuery(selectedRover, mode, if (mode == DayMode.SOL) sol.trim() else date.trim())
    val error = query.validationError()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Icon(Icons.Default.RocketLaunch, contentDescription = null,
            modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
        Text("Un autre monde.\nUn nouveau regard.", style = MaterialTheme.typography.headlineLarge)
        Text("Explorez les images des rovers martiens, une journée à la fois.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("01 / CHOISIR UNE MISSION", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)
        Column {
            Rover.entries.forEach { rover ->
                FilterChip(
                    selected = selectedRover == rover, onClick = { roverName = rover.name },
                    label = { Text(rover.label) }, modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Text("02 / CHOISIR UN JOUR", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == DayMode.SOL, onClick = { modeName = DayMode.SOL.name },
                label = { Text("Sol martien") })
            FilterChip(selected = mode == DayMode.EARTH_DATE, onClick = { modeName = DayMode.EARTH_DATE.name },
                label = { Text("Date terrestre") })
        }
        OutlinedTextField(
            value = if (mode == DayMode.SOL) sol else date,
            onValueChange = { if (mode == DayMode.SOL) sol = it else date = it },
            label = { Text(if (mode == DayMode.SOL) "Sol (0 à ${selectedRover.maxSol})" else "Date (AAAA-MM-JJ)") },
            supportingText = {
                Text(
                    if (submitted && error != null) error
                    else if (mode == DayMode.SOL) "${selectedRover.label} : de 0 à ${selectedRover.maxSol} inclus."
                    else "Saisissez une date terrestre au format AAAA-MM-JJ."
                )
            },
            isError = submitted && error != null,
            keyboardOptions = KeyboardOptions(keyboardType = if (mode == DayMode.SOL) KeyboardType.Number else KeyboardType.Text),
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { submitted = true; if (error == null) onSearch(query) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) { Text("Rechercher les photos") }
        Text("Données et photographies : NASA / JPL-Caltech",
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
