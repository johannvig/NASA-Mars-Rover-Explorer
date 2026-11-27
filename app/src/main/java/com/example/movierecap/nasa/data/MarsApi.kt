package com.example.movierecap.nasa.data

import com.example.movierecap.nasa.domain.MarsPhoto
import com.example.movierecap.nasa.domain.Rover
import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface MarsApi {
    @GET("v1/raw_image_items/")
    suspend fun items(
        @Query("condition_1") condition1: String,
        @Query("condition_2") condition2: String? = null,
        @Query("condition_3") condition3: String? = null,
        @Query("page") page: Int = 0,
        @Query("per_page") perPage: Int = 25,
        @Query("order") order: String = "id asc"
    ): RawImagesResponse
}

data class RawImagesResponse(
    val items: List<RawImageDto>,
    val more: Boolean,
    val total: Int
)

data class RawImageDto(
    val id: Int,
    val sol: Int?,
    val mission: String?,
    val instrument: String?,
    val url: String?,
    @SerializedName("https_url") val httpsUrl: String?,
    @SerializedName("date_taken") val dateTaken: String?,
    @SerializedName("date_received") val dateReceived: String?,
    val title: String?,
    val description: String?,
    @SerializedName("image_credit") val credit: String?,
    @SerializedName("imageid") val imageId: String?
) {
    fun toPhoto(): MarsPhoto {
        val imageUrl = httpsUrl?.takeIf { it.isNotBlank() } ?: requireNotNull(url)
        return MarsPhoto(
            id = id, imageUrl = imageUrl.replaceFirst("http://", "https://"),
            rover = Rover.entries.firstOrNull { it.mission == mission }?.label
                ?: mission.orEmpty(),
            camera = instrument ?: "Caméra non renseignée",
            sol = sol, earthDate = dateTaken?.take(10), dateReceived = dateReceived,
            title = title, description = description, credit = credit, imageId = imageId
        )
    }
}
