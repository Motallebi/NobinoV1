package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.model.Category
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.Section
import com.smcdeveloper.nobinoapp.data.model.sliders.SpecialPageSlider
import com.smcdeveloper.nobinoapp.data.remote.BaseApiResponse2
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.remote.SeriesInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import timber.log.Timber
import javax.inject.Inject

class SeriesRepository @Inject constructor(private val api:SeriesInterface):BaseApiResponse2() {

    suspend fun getSeriesProductBysize(): NetworkResult<MovieResult> =

        safeApiCall {

            val category = Category.SERIES
            api.getSeries(size = "3", category = category.displayName)


        }

    suspend fun getSeriesDetails(id: Int): NetworkResult<MovieResult> =
        safeApiCall {
            api.fetchSeriesDetails(id)
        }


    suspend fun getSeriesSectionNames(id: Int) {
        val result = safeApiCall {
            api.getSectionNames(id)

        }


    }


    suspend fun fetchMoviesByTag2(tags: List<String>): NetworkResult<MovieResult> {

        val result = safeApiCall {
            api.getSeries(tags = tags)
        }
        return result


    }





    suspend fun getSlider(sliderId:String): NetworkResult<SpecialPageSlider> =

        safeApiCall {

            api.getSpecialSliderById(sliderId)


        }












    fun fetchSectionNames(id: Int): Flow<NetworkResult<List<Section.Data>>> = flow {
        Timber.d("Fetching sections for ID: $id") // Log the start of the process
        emit(NetworkResult.Loading()) // Emit loading state

        val result = safeApiCall {
            Timber.d("Making API call to fetch sections for ID: $id")
            api.getSectionNames(id) // API call
        }

        if (result is NetworkResult.Success) {
            val sectionData = result.data?.sectionData.orEmpty() // Extract sectionData list


            Timber.d("section data" + result.data?.sectionData.toString())
            Timber.d("section data" + result.data?.toString())


            Timber.d(
                "Successfully fetched sections: ${sectionData.size} sections retrieved"
            )
            emit(NetworkResult.Success(sectionData)) // Emit success
        } else if (result is NetworkResult.Error) {
            Timber.e("Error fetching sections: ${result.message}")
            emit(NetworkResult.Error(result.message ?: "Failed to fetch sections")) // Emit error
        }
    }.onStart {
        Timber.d("Flow started for fetching sections")
    }.onCompletion {
        Timber.d("Flow completed for fetching sections")
    }














    fun fetchMoviesByTag(tags: List<String>): Flow<NetworkResult<MovieResult>> = flow {
        Timber.d("Fetching movies for tags: $tags")
        emit(NetworkResult.Loading()) // Emit loading state

        val result = safeApiCall {
            Timber.d("Making API call with tags: $tags")
            val tag1="32dcb9a6-0b99-42c1-a2a0-f2dd20dbc7fa"
            val tags3= listOf("30980d7f-1a0c-4d23-a465-2a9c59b8bd6b",
            "8b6b91ff-046b-40f6-b834-e5bbe175ec65")

            api.getSeries(tags =tags)
        }

        when (result) {
            is NetworkResult.Success -> {

                val movieResult = result.data
                Timber.d("number of results"+movieResult?.movieInfo?.size.toString())
                Timber.d("number of results"+movieResult?.movieInfo?.toString())
                if (movieResult != null) {
                    Timber.d("Movies fetched successfully. MovieResult: $movieResult")
                    emit(NetworkResult.Success((movieResult)))
                } else {
                    Timber.e("MovieResult is null")
                    emit(NetworkResult.Error("No movie results found"))
                }
            }
            is NetworkResult.Error -> {
                Timber.e("Error fetching movies: ${result.message}")
                emit(NetworkResult.Error(result.message ?: "Error fetching movies"))
            }

            is NetworkResult.Loading -> TODO()
        }
    }.onStart {
        Timber.d("Flow started")
    }.onCompletion {
        Timber.d("Flow completed")
    }




















    fun fetchMoviesByTag3(tags: List<String>): Flow<NetworkResult<List<MovieResult.DataMovie.Item>>> = flow {
        Timber.d("fetchMoviesByTag called: $tags") // Log the start of the process
        Timber.d("Fetching movies for tags: $tags") // Log the start of the process
        emit(NetworkResult.Loading()) // Emit loading state
        Timber.d("Loading state emitted")

        val result = safeApiCall {
            Timber.d("Making API call with tags: $tags") // Log before API call
            api.getSeries(tags = tags) // API call
        }

        when (result) {
            is NetworkResult.Success -> {
                Timber.d("Raw response: ${result.data}") // Log the raw response
                val items = result.data?.movieInfo?.items.orEmpty().filterNotNull()
                Timber.d("Parsed items: ${items.size} movies retrieved") // Log the parsed items
                emit(NetworkResult.Success(items)) // Emit success
            }

            is NetworkResult.Error -> {
                Timber.e("Error fetching movies: ${result.message}") // Log the error message
                emit(NetworkResult.Error(result.message ?: "Failed to fetch movies")) // Emit error
            }

            else -> {
                Timber.e("Unexpected result type: $result")
            }
        } as Unit
    }.onStart {
        Timber.d("Flow started for fetching movies") // Log flow start
    }.onCompletion {
        Timber.d("Flow completed for fetching movies") // Log flow completion
    }

















}













































































