package com.example.movierecap.nasa

import com.example.movierecap.nasa.data.*
import com.example.movierecap.nasa.domain.*
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MarsRepositoryTest {
    private val sample = """
        {"items":[{"id":259238,"sol":1000,"mission":"msl","instrument":"CHEMCAM_RMI",
        "url":"http://example.com/old.jpg","https_url":"https://example.com/photo.jpg",
        "date_taken":"2015-05-30T13:20:51.000Z","date_received":"2015-05-30T18:34:21.000Z",
        "imageid":"CR0_486263086","title":"Sol 1000: ChemCam","description":"A rock on Mars.",
        "image_credit":"NASA/JPL-Caltech/LANL"}],"more":true,"total":870}
    """.trimIndent()
    private fun sampleResponse() = Gson().fromJson(sample, RawImagesResponse::class.java)

    @Test fun solMustBeAnIntegerWithinTheMissionRange() {
        Rover.entries.forEach { rover ->
            listOf("-1", "", "1.5", "999999999999").forEach { day ->
                assertNotNull(PhotoQuery(rover = rover, day = day).validationError())
            }
            assertNull(PhotoQuery(rover = rover, day = "0").validationError())
        }
        assertNull(PhotoQuery(rover = Rover.INSIGHT, day = "1436").validationError())
        assertNotNull(PhotoQuery(rover = Rover.INSIGHT, day = "1437").validationError())
        assertNull(PhotoQuery(rover = Rover.CURIOSITY, day = "1437").validationError())
        assertNull(PhotoQuery(rover = Rover.CURIOSITY, day = "5058").validationError())
        assertNotNull(PhotoQuery(rover = Rover.CURIOSITY, day = "5059").validationError())
    }

    @Test fun earthDateMustBeARealIsoDate() {
        assertNotNull(PhotoQuery(mode = DayMode.EARTH_DATE, day = "2025-02-30").validationError())
        assertNotNull(PhotoQuery(mode = DayMode.EARTH_DATE, day = "30/05/2015").validationError())
        assertNull(PhotoQuery(mode = DayMode.EARTH_DATE, day = "2024-02-29").validationError())
    }

    @Test fun rawImageJsonMapsDatesCameraCreditsAndSecureImage() {
        val response = sampleResponse()
        val photo = response.items.single().toPhoto()
        assertEquals(259238, photo.id)
        assertEquals("https://example.com/photo.jpg", photo.imageUrl)
        assertEquals("Curiosity", photo.rover)
        assertEquals("CHEMCAM_RMI", photo.camera)
        assertEquals("2015-05-30", photo.earthDate)
        assertEquals("NASA/JPL-Caltech/LANL", photo.credit)
        assertEquals("A rock on Mars.", photo.description)
    }

    @Test fun solSearchUsesMissionConditionAndZeroBasedPage() = runBlocking {
        val api = RecordingApi(sampleResponse())
        val page = NasaPhotoRepository(api).photos(PhotoQuery(), 0).first()
        assertEquals(listOf("msl:mission", "1000:sol:in", null, 0, 25, "id asc"), api.request)
        // Le serveur peut annoncer une suite même si la page contient moins de 25 éléments.
        assertTrue(page.hasMore)
        assertEquals(870, page.total)
    }

    @Test fun dateSearchUsesAnExclusiveNextDayBoundAndCorrectMission() = runBlocking {
        val api = RecordingApi()
        NasaPhotoRepository(api).photos(
            PhotoQuery(rover = Rover.INSIGHT, mode = DayMode.EARTH_DATE, day = "2024-02-29"), 2
        ).first()
        assertEquals(listOf("insight:mission", "2024-02-29:date_taken:gte",
            "2024-03-01:date_taken:lt", 2, 25, "id asc"), api.request)
    }

    @Test fun detailUsesIdConditionAndHandlesMissingPhotos() = runBlocking {
        val api = RecordingApi(sampleResponse())
        val repository = NasaPhotoRepository(api)
        assertEquals(259238, repository.photo(259238).first()?.id)
        assertEquals("259238:id", api.request?.first())
        api.response = RawImagesResponse(emptyList(), false, 0)
        assertNull(repository.photo(259238).first())
    }

    @Test fun retrofitBuildsTheExpectedPublicUrlWithoutApiKey() = runBlocking {
        var requestUrl: HttpUrl? = null
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            requestUrl = chain.request().url
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK")
                .body("""{"items":[],"more":false,"total":0}""".toResponseBody("application/json".toMediaType()))
                .build()
        }.build()
        val api = Retrofit.Builder().baseUrl(MarsClient.BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(MarsApi::class.java)
        api.items("msl:mission", "1000:sol:in")
        assertEquals("mars.nasa.gov", requestUrl?.host)
        assertEquals("/api/v1/raw_image_items/", requestUrl?.encodedPath)
        assertEquals("msl:mission", requestUrl?.queryParameter("condition_1"))
        assertEquals("1000:sol:in", requestUrl?.queryParameter("condition_2"))
        assertEquals("0", requestUrl?.queryParameter("page"))
        assertEquals("25", requestUrl?.queryParameter("per_page"))
        assertEquals("id asc", requestUrl?.queryParameter("order"))
        assertNull(requestUrl?.queryParameter("api_key"))
    }

    private class RecordingApi(var response: RawImagesResponse = RawImagesResponse(emptyList(), false, 0)) : MarsApi {
        var request: List<Any?>? = null
        override suspend fun items(condition1: String, condition2: String?, condition3: String?,
            page: Int, perPage: Int, order: String): RawImagesResponse {
            request = listOf(condition1, condition2, condition3, page, perPage, order)
            return response
        }
    }
}
