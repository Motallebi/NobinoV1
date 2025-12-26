package com.smcdeveloper.nobinoapp.domain.repository

import com.smcdeveloper.nobinoapp.domain.model.Movie
import com.smcdeveloper.nobinoapp.domain.model.Slider
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    suspend fun getSlider(): Result<List<Slider>>
    suspend fun getMoviesByCategory(category: String): Result<List<Movie>>
    // Add other methods as needed, starting small
}
