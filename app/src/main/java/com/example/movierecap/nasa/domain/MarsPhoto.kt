package com.example.movierecap.nasa.domain

import java.time.LocalDate

enum class Rover(val label: String, val mission: String, val maxSol: Int) {
    CURIOSITY("Curiosity", "msl", 5058),
    INSIGHT("InSight", "insight", 1436)
}
enum class DayMode { SOL, EARTH_DATE }

data class PhotoQuery(
    val rover: Rover = Rover.CURIOSITY,
    val mode: DayMode = DayMode.SOL,
    val day: String = "1000"
) {
    fun validationError(): String? = when {
        mode == DayMode.SOL && day.toIntOrNull()?.let { it in 0..rover.maxSol } != true ->
            "Pour ${rover.label}, saisissez un sol entier entre 0 et ${rover.maxSol}."
        mode == DayMode.EARTH_DATE && runCatching { LocalDate.parse(day) }.isFailure ->
            "Utilisez une date valide au format AAAA-MM-JJ."
        else -> null
    }
    val label: String get() = "${rover.label} · ${if (mode == DayMode.SOL) "Sol" else "Terre"} $day"
}

data class PhotoPage(val photos: List<MarsPhoto>, val hasMore: Boolean, val total: Int)

data class MarsPhoto(
    val id: Int,
    val imageUrl: String,
    val rover: String,
    val camera: String,
    val sol: Int? = null,
    val earthDate: String? = null,
    val launchDate: String? = null,
    val landingDate: String? = null,
    val status: String? = null,
    val title: String? = null,
    val description: String? = null,
    val credit: String? = null,
    val imageId: String? = null,
    val dateReceived: String? = null
)
