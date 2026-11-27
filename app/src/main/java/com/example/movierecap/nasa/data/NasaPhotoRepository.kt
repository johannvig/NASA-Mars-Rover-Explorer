package com.example.movierecap.nasa.data

import com.example.movierecap.nasa.domain.*
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class NasaPhotoRepository(private val api: MarsApi) : PhotoRepository {
    override fun photos(query: PhotoQuery, page: Int): Flow<PhotoPage> = flow {
        require(query.validationError() == null)
        require(page >= 0)
        val dayCondition = if (query.mode == DayMode.SOL) "${query.day.toInt()}:sol:in"
            else "${query.day}:date_taken:gte"
        val endCondition = if (query.mode == DayMode.EARTH_DATE)
            "${LocalDate.parse(query.day).plusDays(1)}:date_taken:lt" else null
        val response = api.items(
            condition1 = "${query.rover.mission}:mission",
            condition2 = dayCondition, condition3 = endCondition, page = page
        )
        emit(PhotoPage(response.items.map { it.toPhoto() }, response.more, response.total))
    }.flowOn(Dispatchers.IO)

    override fun photo(id: Int): Flow<MarsPhoto?> = flow {
        require(id > 0)
        emit(api.items(condition1 = "$id:id").items.firstOrNull { it.id == id }?.toPhoto())
    }.flowOn(Dispatchers.IO)

    companion object {
        fun create() = NasaPhotoRepository(MarsClient.create())
    }
}
