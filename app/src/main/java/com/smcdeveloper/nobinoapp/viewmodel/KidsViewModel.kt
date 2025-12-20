package com.smcdeveloper.nobinoapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.model.prducts.KidsBanner
import com.smcdeveloper.nobinoapp.data.model.prducts.KidsBannerPics
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.Section
import com.smcdeveloper.nobinoapp.data.model.sliders.Slider
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.KidsRepository
import com.smcdeveloper.nobinoapp.ui.screens.home.HomeScreenState
import com.smcdeveloper.nobinoapp.ui.screens.product.KidsScreenState
import com.smcdeveloper.nobinoapp.util.MovieDisplayData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlin.collections.filterNotNull
import kotlin.collections.orEmpty
import kotlin.collections.plus

@HiltViewModel
class KidsViewModel @Inject constructor(private val repository: KidsRepository):ViewModel() {


    private val _kidsBanner = MutableStateFlow<NetworkResult<List<KidsBanner?>>>(NetworkResult.Loading())
    val kidsBanner: StateFlow<NetworkResult<List<KidsBanner?>>> get() = _kidsBanner

    private val _slider2 = MutableStateFlow<NetworkResult<Slider>>(NetworkResult.Loading())
    val slider2: StateFlow<NetworkResult<Slider>> get() = _slider2.asStateFlow()


    private val _kidsBannerPics = MutableStateFlow<NetworkResult<KidsBannerPics>>(NetworkResult.Loading())
    val kidsBannerPics: StateFlow<NetworkResult<KidsBannerPics>> get() = _kidsBannerPics.asStateFlow()

    private val _kidsScreenState = MutableStateFlow<KidsScreenState>(KidsScreenState("",1))
    val kidsScreenState: StateFlow<KidsScreenState> get() = _kidsScreenState.asStateFlow()















    private val _movieDisplayData2 =
        MutableStateFlow<NetworkResult<List<MovieDisplayData>?>>(NetworkResult.Loading())
    val movieDisplayData2: StateFlow<NetworkResult<List<MovieDisplayData>?>> get() = _movieDisplayData2.asStateFlow()

    private val _relatedProducts =
        MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val relatedProducts: StateFlow<NetworkResult<MovieResult>> get() = _relatedProducts


    private val _moviesBySectionName =
        MutableStateFlow<Map<String, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesBySectionName: StateFlow<Map<String, NetworkResult<List<MovieResult.DataMovie.Item>>>> = _moviesBySectionName.asStateFlow()



    private val _moviesByTagId =
        MutableStateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesByTagId: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> =
        _moviesByTagId









    fun fetchAllDataforKids(tagIds: List<Int>) {


        viewModelScope.launch {


            try {

                // Run both API calls in parallel
                val sliderFlow = async { repository.getSlider() } // Returns NetworkResult<Slider>
                val bannerFlow = async { repository.fetchKidsBanners(3,4) }


                val bannerPics = async { repository.getKidsBannerPics() }


                val moviesFlow = async {


                    val data =
                        repository.fetchMovieDisplayDataForkids(
                            tagIds
                        ) // Returns List<MovieDisplayData>
                    NetworkResult.Success(data) as NetworkResult<List<MovieDisplayData>?> // Explicitly match required type


                }

                // Wait for both responses
                val sliderResponse = sliderFlow.await()
                val moviesResponse = moviesFlow.await()
                val bannerResponse = bannerFlow.await()
                val bannerPicsResponse = bannerPics.await()

                _slider2.emit(sliderResponse)
                _movieDisplayData2.emit(moviesResponse)
                _kidsBanner.emit(bannerResponse) // Pass error state
                _kidsBannerPics.emit(bannerPicsResponse)

            }

            catch (e: Exception) {
                Timber.e("Error fetching data: ${e.message}")
            }






            // Emit values after both responses are received

            //  _delimiter.emit(delimiterResponse)
        }


    }




    fun getKidsProductCategoryById(link: String) {
        Timber.d("success click")
        // --- STEP 1: EXTRACT THE ID FROM THE URL ---
        // This is the simplest and most reliable way to get the number at the end.
        val extractedId = link.substringAfterLast('/').toIntOrNull()
        Timber.d("success click ${extractedId}")

        // If the ID could not be extracted (e.g., the URL is malformed), do nothing.
        if (extractedId == null) {
            // Optionally, you can update the state with an error here.
            _kidsScreenState.update { it.copy(error = "Invalid link format: $link") }
            return
        }




        viewModelScope.launch {
            val result = repository.getKidsMovieDetails(extractedId)

            if (result is NetworkResult.Success) {
                Timber.d("success click")
                Timber.d("success ${result.data?.data.toString()}")


                val productCategory = result.data?.data?.category.toString()
                val productId= result.data?.data?.id



                _kidsScreenState.update { state ->
                    Timber.d("category is $productCategory ")
                    state.copy(productCategory = productCategory.toString(), productId =productId!! )


                }


            } else if (result is NetworkResult.Error) {


                _kidsScreenState.update { state ->

                    state.copy(error = result.message.toString())
                }

            }


        }

    }




    fun onNavigationHandled(){

        _kidsScreenState.update {
            it.copy(productId = 0, productCategory = "")
        }



    }


    fun fetchSectionMoviesByTagID(tagId: Int) {
        // Indicate loading for the current tag

        val currentState = _moviesByTagId.value[tagId]
        if (currentState is NetworkResult.Loading || currentState is NetworkResult.Success) {
            Timber.d("Skipping fetch for tagId $tagId, data already present or loading.")
            Log.d("sectionmovie", "Result for tagId $tagId")


            return
        }







        _moviesByTagId.update { currentMap ->
            currentMap + (tagId to NetworkResult.Loading())
        }

        repository.fetchMoviesByCategory(tagId)
            .onEach {
                    result ->
                Log.d("sectionmovie", "Result for tagId ${result.data.toString()}")
                _moviesByTagId.update { currentMap ->

                    currentMap + (tagId to result)
                }

                // Update the map with the result for the tag


                // Timber.d("Result for tagId $tagId: ${data.javaClass.simpleName}")
                // Log.d("sectionmovie", "Result for tagId $tagId: ${data.}")



            }.launchIn(viewModelScope)
    }































    }

