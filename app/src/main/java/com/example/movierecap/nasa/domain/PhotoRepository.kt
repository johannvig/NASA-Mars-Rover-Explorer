package com.example.movierecap.nasa.domain

import kotlinx.coroutines.flow.Flow

interface PhotoRepository {
    fun photos(query: PhotoQuery, page: Int): Flow<PhotoPage>
    fun photo(id: Int): Flow<MarsPhoto?>
}
