package com.smcdeveloper.nobinoapp.viewmodel

import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.ViewModel
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.model.home.HomeScreenSection
import com.smcdeveloper.nobinoapp.data.model.prducts.Delimiter
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.sliders.SliderMain
import com.smcdeveloper.nobinoapp.data.model.specialSerriesBanner
import com.smcdeveloper.nobinoapp.data.model.specialSerriesProduct
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.HomeRepository
import com.smcdeveloper.nobinoapp.util.MovieSectionByTitle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class MainViewModel @Inject constructor(private val repository: HomeRepository) : ViewModel() {

    private val _mainBannerState =
        MutableStateFlow<NetworkResult<SliderMain>>(NetworkResult.Loading())
    val mainBannerState: StateFlow<NetworkResult<SliderMain>> = _mainBannerState.asStateFlow()

    // State map for the titles of each movie section. Key: tagId (Int)
    private val _sectionTitles =
        MutableStateFlow<Map<Int, NetworkResult<MovieSectionByTitle>>>(emptyMap())
    val sectionTitles: StateFlow<Map<Int, NetworkResult<MovieSectionByTitle>>> =
        _sectionTitles.asStateFlow()


    // State map for the movie lists of each section. Key: tagId (Int)
    private val _moviesByTagId3 =
        MutableStateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesByTagId3: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> =
        _moviesByTagId3.asStateFlow()

    // State map for the static banner images. Key: delimiterId (Int)
    private val _delimiterBanners = MutableStateFlow<Map<Int, NetworkResult<Delimiter>>>(emptyMap())
    val delimiterBanners: StateFlow<Map<Int, NetworkResult<Delimiter>>> =
        _delimiterBanners.asStateFlow()


    private val _screenLayout = MutableStateFlow<List<HomeScreenSection>>(emptyList())
    val screenLayout: StateFlow<List<HomeScreenSection>> = _screenLayout.asStateFlow()

    private val _specialSeriesState =
        MutableStateFlow<NetworkResult<specialSerriesBanner>>(NetworkResult.Loading())
    val specialSeriesState: StateFlow<NetworkResult<specialSerriesBanner>> =
        _specialSeriesState.asStateFlow()


    fun fetchMainBannerSliderData() {
        if (_mainBannerState.value !is NetworkResult.Loading) return
        viewModelScope.launch {
            try {
                // Call the suspend function and assign the result directly.
                _mainBannerState.value = repository.getMainPageBanner()
            } catch (e: Exception) {
                _mainBannerState.value = NetworkResult.Error(e.message.toString())
            }
        }
    }


    fun fetchSectionNameBySectionId(tagId: Int) {
        if (_sectionTitles.value[tagId] != null) return
        _sectionTitles.update { it + (tagId to NetworkResult.Loading()) }
        viewModelScope.launch {
            val data = repository.fetchSectionTitleById(tagId)


            _sectionTitles.update { it + (tagId to NetworkResult.Success(data)) }
        }
    }

    fun fetchSectionMoviesByTagID(tagId: Int) {
        if (_moviesByTagId3.value[tagId] is NetworkResult.Loading || _moviesByTagId3.value[tagId] is NetworkResult.Success) return
        _moviesByTagId3.update { it + (tagId to NetworkResult.Loading()) }
        viewModelScope.launch {
            repository.fetchMoviesByCategory(tagId)
                .catch { e -> _moviesByTagId3.update { it + (tagId to NetworkResult.Error(message = "Error")) } }
                .collect { result -> _moviesByTagId3.update { it + (tagId to result) } }
        }
    }


    fun getBigDelimiter(delimiterId: Int) {
        if (_delimiterBanners.value[delimiterId] != null) return
        _delimiterBanners.update { it + (delimiterId to NetworkResult.Loading()) }
        viewModelScope.launch {
            val data = repository.getBigDelimiter(delimiterId)

            _delimiterBanners.update { it + (delimiterId to data) }
        }
    }


    fun buildHomeScreenLayout() {
        // This defines the structure of your home screen.
        // You can fetch this from an API or define it locally.
        _screenLayout.value = listOf(
            HomeScreenSection.MainBanner(),
            HomeScreenSection.MovieRow(id = "movie_row_1", tagId = 1),
            HomeScreenSection.MovieRow(id = "movie_row_2", tagId = 2),
            HomeScreenSection.MovieRow(id = "movie_row_3", tagId = 3),
            HomeScreenSection.SpecialSeriesSection(id = "special_series", seriesId = 4),
            HomeScreenSection.MovieRow(id = "movie_row_4", tagId = 4),


            HomeScreenSection.StaticBanner(id = "delimiter_1", delimiterId = 1),
            HomeScreenSection.MovieRow(id = "movie_row_5", tagId = 5),
            HomeScreenSection.MovieRow(id = "movie_row_6", tagId = 6),
            HomeScreenSection.StaticBanner(id = "delimiter_2", delimiterId = 2),
            HomeScreenSection.MovieRow(id = "movie_row_7", tagId = 7),
            HomeScreenSection.MovieRow(id = "movie_row_8", tagId = 8),
            HomeScreenSection.MovieRow(id = "movie_row_9", tagId = 9),
        )
    }


    // IN: MainViewModel.kt

    fun fetchSpecialSeriesData() {// 1. Check if we are already loading or have data. Prevents unnecessary re-fetching.
        //if (_specialSeriesState.value !is NetworkResult.Loading) return

        // 2. As you correctly pointed out, all async logic must be in viewModelScope.
        viewModelScope.launch {
            // Set the initial loading state for the UI
            _specialSeriesState.value = NetworkResult.Loading()
            try {
                // --- Step A: Get the special banner data ---
                val productResponse =
                    repository.getSpecialBannerData() // Assuming this is a suspend function

                if (productResponse is NetworkResult.Success) {
                    // --- Step B: Safely get the ID from the first banner item ---
                    // Use .firstOrNull() to prevent crashing on an empty list.
                    val firstBannerItem = productResponse.data?.bannerData?.firstOrNull()
                    val productId = firstBannerItem?.product?.id

                    if (productId != null) {
                        // --- Step C: Pass the ID to get related episodes ---
                        val relatedEpisodesResponse = repository.getRelatedEpisode(productId)

                        if (relatedEpisodesResponse is NetworkResult.Success) {
                            // --- Step D: Extract the last two episodes and create the final data ---
                            val episodes = relatedEpisodesResponse.data?.movieInfo?.items
                            val lastTwoEpisodes = episodes?.takeLast(2)

                            // Use .mapNotNull to safely create the list, skipping any items with null data.
                            val specialProducts = lastTwoEpisodes?.mapNotNull { episode ->
                                val posterSrc =
                                    episode?.images?.firstOrNull { it?.imageType == "POSTER" }?.src
                                if (posterSrc != null && episode.id != null) {
                                    specialSerriesProduct(
                                        productImagesPath = posterSrc,
                                        productId = episode.id.toString(),
                                        productTitle = episode.name.toString()

                                    )
                                } else {
                                    null // This item will be skipped
                                }
                            } ?: emptyList()

                            // --- Final Step: Update the state with the successful result ---
                            // You need a data class to hold this final data structure.
                            // For now, let's assume `specialSerriesBanner` can be created from this.
                            val bannerData = specialSerriesBanner(
                                products = specialProducts,
                                mainBannerImagePath = productResponse.data.bannerData[0].imagePath,
                                numberOfImages = episodes?.size ?: 0
                            )
                            _specialSeriesState.value = NetworkResult.Success(bannerData)

                        } else {
                            // Handle error in fetching related episodes
                            val errorMsg =
                                (relatedEpisodesResponse as? NetworkResult.Error)?.message
                                    ?: "Failed to get related episodes"
                            _specialSeriesState.value = NetworkResult.Error(errorMsg)
                        }
                    } else {
                        // Handle case where there is no product ID in the banner
                        _specialSeriesState.value =
                            NetworkResult.Error("No product ID found in special banner.")
                    }
                } else {
                    // Handle error in fetching the special banner itself
                    val errorMsg = (productResponse as? NetworkResult.Error)?.message
                        ?: "Failed to get special banner"
                    _specialSeriesState.value = NetworkResult.Error(errorMsg)
                }
            } catch (e: Exception) {
                Timber.e(e, "A crash occurred in fetchSpecialSeriesSection")
                _specialSeriesState.value =
                    NetworkResult.Error(e.message ?: "An unknown error occurred.")
            }
        }
    }




    fun getSectionState(tagId: Int): Flow<NetworkResult<List<MovieResult.DataMovie.Item>>> {
        return moviesByTagId3 // Or whatever you've named the movies map
            .map { it[tagId] ?: NetworkResult.Loading() }
            .distinctUntilChanged()
    }

    /**
     * Creates a new, efficient Flow that only emits updates for a specific section's title.
     */
    fun getTitleState(tagId: Int): Flow<NetworkResult<MovieSectionByTitle>> {
        return sectionTitles
            .map { it[tagId] ?: NetworkResult.Loading() }
            .distinctUntilChanged()
    }


    fun getDelimiterBannerState(delimiterId: Int): Flow<NetworkResult<Delimiter>> {
        return delimiterBanners // Your StateFlow map for static banners
            .map { it[delimiterId] ?: NetworkResult.Loading() }
            .distinctUntilChanged()
    }

    /**
     * Creates an efficient Flow that only emits updates for the Special Series section.
     * Since there's only one, we don't need a key, but returning the flow directly
     * and using distinctUntilChanged is still the best practice.
     */
    fun getSpecialSeriesState(): Flow<NetworkResult<specialSerriesBanner>> {
        return specialSeriesState
    }

    fun getMainBannerState(): Flow<NetworkResult<SliderMain>> {
        return mainBannerState
    }
















}




















