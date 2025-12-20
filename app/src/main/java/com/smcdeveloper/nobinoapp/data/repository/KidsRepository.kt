package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.model.prducts.KidsBanner
import com.smcdeveloper.nobinoapp.data.model.prducts.KidsBannerPics
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieCat
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.ProductModel
import com.smcdeveloper.nobinoapp.data.model.prducts.SpecialBanner
import com.smcdeveloper.nobinoapp.data.model.sliders.Slider
import com.smcdeveloper.nobinoapp.data.remote.BaseApiResponse2
import com.smcdeveloper.nobinoapp.data.remote.HomeApiInterface
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.util.MovieDisplayData
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import javax.inject.Inject

class KidsRepository @Inject constructor(private val api:HomeApiInterface):BaseApiResponse2() {


    suspend fun fetchMovieDisplayDataForkids(tagIds: List<Int>): List<MovieDisplayData> =
        coroutineScope {
            Timber.d("fetchMovieDisplayData: Started with tagIds: $tagIds")

            tagIds.map { id ->
                async {
                    Timber.d("Processing tag ID: $id")
                    val movieCatResult = getMoviesTag(id)

                    if (movieCatResult is NetworkResult.Success) {
                        Timber.d("fetchMovieDisplayData: Success for tag ID: $id")

                        val movieCatData = movieCatResult.data?.movieCatData
                        Timber.d("MovieCatData for tag ID $id: $movieCatData")

                        val tags = movieCatData?.tags ?: emptyList()
                        Timber.d("Tags for tag ID $id: $tags")

                        // Fetch the first tag's MovieResult
                        val firstTag = tags.firstOrNull()
                        if (tags != null) {
                            val movieResult = fetchMoviesByTagForkids(tags)

                            if (movieResult is NetworkResult.Success) {
                                Timber.d(
                                    "fetchMoviesByTag2: Success for tag: $firstTag"
                                )

                                val dataMovie = movieResult.data?.movieInfo
                                val movieItems = dataMovie?.items ?: emptyList()

                                movieItems.forEach {
                                    Timber.d("Movie Item: ${it?.name}")
                                }

                                if (movieCatData != null && movieResult.data != null) {
                                    MovieDisplayData(
                                        movieCat = movieCatData,
                                        movieResult = movieResult.data,
                                        movieItems = movieResult.data.movieInfo?.items
                                            ?: emptyList()

                                        //  movieItems = movieItems
                                    )
                                } else {
                                    null
                                }
                            } else {
                                Timber.d(
                                    "fetchMoviesByTag2: Failed for tag: $firstTag"
                                )
                                null
                            }
                        } else {
                            Timber.d("No valid tags found for tag ID: $id")
                            null
                        }
                    } else {
                        Timber.d("fetchMovieDisplayData: Failed for tag ID: $id")
                        null // Handle errors or skip
                    }
                }
            }.awaitAll().filterNotNull() // Filter out null results
        }


    suspend fun getMoviesTag(id: Int): NetworkResult<MovieCat> =
        safeApiCall {
            api.fetchMovieTags(id)


        }














    suspend fun fetchMoviesByTagForkids(tag: List<String?>): NetworkResult<MovieResult> {
        //  val tagString = tag.substring(1, tag.length - 1) // Clean up tag format
        //Timber.d("SAFE API CALL----"+tagString)


        val result: NetworkResult<MovieResult>

        result = safeApiCall { api.getMoviesForKids(tags = tag) }

        result.data?.movieInfo?.items?.forEach {

            Timber.d("Movie Name is ${it?.name.toString()}")


        }


        //    Timber.d("SAFE API CALL-----${result.data?.movieInfo?.items.toString()}")


        //  return safeApiCall { api.getMovieTest(tags = tagString)
        return result
    }



    suspend fun getSpecialBannerData():NetworkResult<SpecialBanner> =










        safeApiCall {



            try {
                Timber.d("Fetching SERIES from API...") // Log before calling API
                val response =   api.getSpecialBanner("SERIES")
                Timber.d("SERIES fetched successfully: ${response.body()}") // Log success response
                Timber.d("SERIES fetched successfully: ${response.raw()}") // Log success response



                response
            } catch (e: Exception) {
                Timber.e(e, "Error fetching delimiter: ${e.message}") // Log error
                throw e // Ensure the error is still handled
            }




















        }


    fun fetchMoviesByCategory(
        tagId: Int,
        size: Int = 10,
        offset: Int = 10
    )
            : Flow<NetworkResult<List<MovieResult.DataMovie.Item>>> =
        flow {
            emit(NetworkResult.Loading())

            // First API Call: Fetch Category Tag
            val categoryResult = safeApiCall { api.fetchMovieTags(tagId) }



            when (categoryResult) {
                is NetworkResult.Success -> {
                    val firstTag =
                        categoryResult.data?.movieCatData?.tags?.filterNotNull()

                    Timber.d("tag is$firstTag")


                    if (!firstTag.isNullOrEmpty()) {
                        // Second API Call: Fetch Movies By Tag
                        val movieResult = safeApiCall {
                            /*api.getMoviesByQueryParams(

                                size = size,
                                category = "",
                                tags = firstTag,
                                offset = offset,
                              ///  token = "Bearer $USER_TOKEN",
                            //    profileId = "10000840"



                            )*/


                            api.getMoviesForKids(
                                tags = firstTag

                            )










                        }
                        when (movieResult) {
                            is NetworkResult.Success -> {
                                emit(
                                    NetworkResult.Success(
                                        movieResult.data?.movieInfo?.items?.filterNotNull()
                                            ?: emptyList()
                                    )
                                )
                            }

                            is NetworkResult.Error -> emit(NetworkResult.Error(movieResult.message.toString()))
                            is NetworkResult.Loading -> {}

                        }
                    } else {
                        emit(NetworkResult.Error("No valid tags found in the category response"))
                    }
                }

                is NetworkResult.Error -> emit(NetworkResult.Error(categoryResult.message.toString()))
                is NetworkResult.Loading -> {

                }


            }
        }






















    suspend fun getSlider(): NetworkResult<Slider> =

        safeApiCall {

            api.getSliderById("31")


        }




    suspend fun getKidsBanners(id:Int): NetworkResult<KidsBanner> =

        safeApiCall {

            try {
                Timber.d("Fetching delimiter from API...") // Log before calling API
                val response = api.getKidsBanners(id)


                Timber.d("Delimiter fetched successfully: ${response.body()}") // Log success response
                Timber.d("Delimiter fetched successfully: ${response.raw()}") // Log success response



                response
            } catch (e: Exception) {
                Timber.e(e, "Error fetching delimiter: ${e.message}") // Log error
                throw e // Ensure the error is still handled
            }


        }

    suspend fun getKidsBannerPics(): NetworkResult<KidsBannerPics> =

        safeApiCall {

            try {
                Timber.d("Fetching delimiter from API...") // Log before calling API
                val response = api.getKidsPics()


                Timber.d("Delimiter fetched successfully: ${response.body()}") // Log success response
                Timber.d("Delimiter fetched successfully: ${response.raw()}") // Log success response



                response
            } catch (e: Exception) {
                Timber.e(e, "Error fetching delimiter: ${e.message}") // Log error
                throw e // Ensure the error is still handled
            }


        }






    suspend fun fetchKidsBanners(id1: Int, id2: Int): NetworkResult<List<KidsBanner?>> = coroutineScope {
        val results = listOf(id1, id2).map { id ->
            async {
                runCatching {
                    Timber.d("Fetching kids banner for ID: $id")
                    val response = getKidsBanners(id)
                    Timber.d("Response for ID $id: $response")
                    response
                }.getOrElse {
                    Timber.e(it, "Failed to fetch kids banner for ID: $id")
                    NetworkResult.Error("Failed to fetch data for ID $id")
                }
            }
        }.awaitAll() // Wait for both calls to complete

        val successResults = results.filterIsInstance<NetworkResult.Success<KidsBanner>>() // Keep only successful results

        return@coroutineScope if (successResults.isNotEmpty()) {
            NetworkResult.Success(successResults.map { it.data }) // Merge successful responses
        }

        else {
            NetworkResult.Error("Both API calls failed")
        }
    }



    suspend fun getKidsMovieDetails(id: Int): NetworkResult<ProductModel> =
        safeApiCall {
            api.fetchMovieDetails(id)
        }













    suspend fun getRelatedEpisode(seriesId:Int):NetworkResult<MovieResult> =
        safeApiCall {

            api.getSeriesEpisodes(seriesId)




        }










}