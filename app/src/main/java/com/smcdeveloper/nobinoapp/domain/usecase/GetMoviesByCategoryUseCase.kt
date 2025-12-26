package com.smcdeveloper.nobinoapp.domain.usecase

import com.smcdeveloper.nobinoapp.domain.model.Movie
import com.smcdeveloper.nobinoapp.domain.repository.HomeRepository
import javax.inject.Inject

class GetMoviesByCategoryUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(category: String): Result<List<Movie>> {
        return repository.getMoviesByCategory(category)
    }
}
