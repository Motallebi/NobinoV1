package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.mapper.toDomain
import com.smcdeveloper.nobinoapp.data.remote.HomeApiInterface
import com.smcdeveloper.nobinoapp.domain.model.Movie
import com.smcdeveloper.nobinoapp.domain.model.Slider
import com.smcdeveloper.nobinoapp.domain.repository.HomeRepository
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val api: HomeApiInterface
) : HomeRepository {

    override suspend fun getSlider(): Result<List<Slider>> {
        return try {
            val response = api.getSlider()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()
                if(body?.success == true) {
                     Result.success(body.toDomain())
                } else {
                    Result.failure(Exception(body?.message ?: "Unknown error"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMoviesByCategory(category: String): Result<List<Movie>> {
         return try {
            val response = api.getMoviesByQueryParams(category = category)
             if (response.isSuccessful && response.body() != null) {
                 val body = response.body()
                 val movies = body?.movieInfo?.items?.mapNotNull { it?.toDomain() } ?: emptyList()
                 Result.success(movies)
             } else {
                 Result.failure(Exception(response.message()))
             }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
