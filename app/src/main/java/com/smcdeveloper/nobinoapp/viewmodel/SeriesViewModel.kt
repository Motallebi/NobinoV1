package com.smcdeveloper.nobinoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.Section
import com.smcdeveloper.nobinoapp.data.model.sliders.SpecialPageSlider
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SeriesViewModel @Inject constructor(
    private val repository: SeriesRepository
) : ViewModel() {

    // Holds the state of sections (e.g., titles with tags)
    private val _sections =
        MutableStateFlow<NetworkResult<List<Section.Data>>>(NetworkResult.Loading())
    val sections: StateFlow<NetworkResult<List<Section.Data>>> = _sections


    // Holds the movies grouped by section tags
    private val _moviesByTags =
        MutableStateFlow<NetworkResult<Map<String, List<MovieResult.DataMovie.Item>>>>(NetworkResult.Loading())
    val moviesByTags: StateFlow<NetworkResult<Map<String,List<MovieResult.DataMovie.Item>>>> = _moviesByTags

    private val _moviesBySectionName =
        MutableStateFlow<Map<String, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesBySectionName: StateFlow<Map<String, NetworkResult<List<MovieResult.DataMovie.Item>>>> = _moviesBySectionName.asStateFlow()




    private val _series = MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val series: StateFlow<NetworkResult<MovieResult>> get() = _series.asStateFlow()

    private val _slider= MutableStateFlow<NetworkResult<SpecialPageSlider>>(NetworkResult.Loading())
    val slider: StateFlow<NetworkResult<SpecialPageSlider>> get() = _slider.asStateFlow()

    private val _isLoading = MutableStateFlow(false) // 🔴 Loading state
    val isLoading1: StateFlow<Boolean> = _isLoading.asStateFlow()






    /**
     * Fetch sections and update the `_sections` state.
     */


    fun fetchSectionTest(id: Int) {
        _sections.value = NetworkResult.Loading() // Set

        val result = repository.fetchSectionNames(id)


    }











    fun fetchMoviesForTags(tagsList: List<List<String>>) {
        viewModelScope.launch {
            _moviesByTags.value = NetworkResult.Loading() // Set loading state
            try {
                val moviesByTagsMap = mutableMapOf<String, List<MovieResult.DataMovie.Item>>()

                // Fetch movies for each tag set asynchronously
                tagsList.forEach { tags ->
                    val result = repository.fetchMoviesByTag(tags).first()
                    when (result) {
                        is NetworkResult.Success -> {
                            val items = result.data?.movieInfo?.items.orEmpty().filterNotNull()
                            moviesByTagsMap[tags.joinToString(",")] = items
                        }

                        is NetworkResult.Error -> {
                            Timber.e("Error fetching movies for tags: $tags")
                        }

                        else -> Unit // Handle Loading or unexpected states if necessary
                    }
                }

                _moviesByTags.value = NetworkResult.Success(moviesByTagsMap)
                Timber.d(
                    "Movies fetched successfully for ${tagsList.size} tag groups."
                )
            } catch (e: Exception) {
                _moviesByTags.value = NetworkResult.Error("Failed to fetch movies: ${e.message}")
                Timber.e("Error fetching movies: ${e.message}")
            }
        }
    }


    fun fetchSections(id: Int) {
        viewModelScope.launch {
            Timber.d("Fetching sections for ID: $id")
            repository.fetchSectionNames(id).collect { result ->
                when (result) {
                    is NetworkResult.Loading -> {
                        Timber.d("Loading sections...")
                        _sections.value = NetworkResult.Loading()
                    }
                    is NetworkResult.Success -> {
                        Timber.d("Fetched sections successfully: ${result.data?.size} sections")
                        _sections.value = NetworkResult.Success(result.data.orEmpty())
                    }
                    is NetworkResult.Error -> {
                        Timber.e("Error fetching sections: ${result.message}")
                        _sections.value = NetworkResult.Error(result.message ?: "Failed to fetch sections")
                    }
                }
            }
        }
    }





    fun fetchSections2(id: Int) {
            viewModelScope.launch {
                Timber.d("Fetching sections for ID: $id")
                _sections.value = NetworkResult.Loading() // Set loading state

                val result = repository.fetchSectionNames(id).first()
                when (result) {
                    is NetworkResult.Success -> {
                        Timber.d(
                            "Fetched sections successfully: ${result.data?.size} sections"
                        )
                        _sections.value = NetworkResult.Success(result.data.orEmpty())
                    }

                    is NetworkResult.Error -> {
                        Timber.e("Error fetching sections: ${result.message}")
                        _sections.value =
                            NetworkResult.Error(result.message ?: "Failed to fetch sections")
                    }

                    is NetworkResult.Loading -> {

                        Timber.d("Loading.........")

                    }
                }
            }
        }

        /**
         * Fetch movies for all sections and group them by tags.
         */


        fun fetchAllMovies(sections: List<Section.Data>, size: String = "10", category: String = "") {
            viewModelScope.launch {
                Timber.d("Starting to fetch movies for ${sections.size} sections")
                _moviesByTags.value = NetworkResult.Loading() // Set loading state

                val moviesBySection = mutableListOf<Pair<String, List<MovieResult.DataMovie.Item>>>()

                try {
                    // Perform all API calls asynchronously
                    val deferredResults = sections.map { section ->
                        async {
                            val sectionTitle = section.title
                            val tags = section.tags

                            if (tags.isEmpty()) {
                                Timber.e("Tags are empty for section: $sectionTitle. Skipping...")
                                sectionTitle to emptyList<MovieResult.DataMovie.Item>()
                            } else {
                                Timber.d("Fetching movies for section: $sectionTitle with tags: $tags")
                                var items: List<MovieResult.DataMovie.Item> = emptyList()

                                repository.fetchMoviesByTag(tags = tags).collect { result ->
                                    when (result) {
                                        is NetworkResult.Loading -> {
                                            Timber.d("Loading movies for section: $sectionTitle...")
                                        }
                                        is NetworkResult.Success -> {
                                            items = result.data?.movieInfo?.items.orEmpty().filterNotNull()
                                            Timber.d(
                                                "Successfully fetched movies for section: $sectionTitle. Movies count: ${items.size}"

                                            )

                                            Timber.d(
                                                "Successfully fetched movies for section: $sectionTitle. Movies are: ${items.toString()}"

                                            )
                                        }
                                        is NetworkResult.Error -> {
                                            Timber.e(
                                                "Error fetching movies for section: $sectionTitle. Message: ${result.message}"
                                            )
                                        }
                                    }
                                }

                                sectionTitle to items
                            }
                        }







                    }

                    // Await all results
                    val results = deferredResults.awaitAll()
                    Timber.d("All movie fetch operations completed. Processing results...")

                    // Add all results to the list
                    moviesBySection.addAll(results)

                    // Convert to Map and emit the final state
                    _moviesByTags.value = NetworkResult.Success(moviesBySection.toMap())
                    Timber.d("Movies grouped by sections successfully. Total sections: ${moviesBySection.size}")

                } catch (e: Exception) {
                    Timber.e("Unexpected error during movie fetch: ${e.message}")
                    _moviesByTags.value = NetworkResult.Error("Failed to fetch movies for sections.")
                }
            }
        }







    fun getSeriestBySize() {

            viewModelScope.launch {
                //  seriesListBySize.emit(repository.getSeriesProductBysize())
                _series.value = NetworkResult.Loading()
                val result = repository.getSeriesProductBysize()
                _series.value = result

            }
        }





    fun getSlider(sliderId:String) {

        viewModelScope.launch {
            _slider.value = NetworkResult.Loading()
            val result = repository.getSlider(sliderId)
            _slider.value = result
            _isLoading.value = false


        }


    }


    fun fetchMoviesForSection(section:Section.Data) {
        if (section.tags.isEmpty()) return

        val sectionTitle = section.title  // Create a unique key for this set of tags

        // If we are already loading or have successfully loaded data, don't fetch again.
        val currentState = _moviesBySectionName.value[sectionTitle]
        if (currentState is NetworkResult.Loading || currentState is NetworkResult.Success) {
            Timber.d("Skipping fetch for tags: $sectionTitle, data already present or loading.")
            return
        }



        // Set loading state for this specific tag group
        _moviesBySectionName.update { currentMap ->
            currentMap + (sectionTitle to NetworkResult.Loading())
        }
        Timber.d("🚀 Fetching movies for tags: $sectionTitle")

        repository.fetchMoviesByTag(section.tags)
            .onEach { result ->
                // Update the map with the final result (Success or Error)
                var items: List<MovieResult.DataMovie.Item> = emptyList()

                repository.fetchMoviesByTag(tags = section.tags).collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            Timber.d("Loading movies for section: $sectionTitle...")
                        }
                        is NetworkResult.Success -> {
                            items = result.data?.movieInfo?.items.orEmpty().filterNotNull()
                            Timber.d(
                                "Successfully fetched movies for section: $sectionTitle. Movies count: ${items.size}"

                            )

                            Timber.d(
                                "Successfully fetched movies for section: $sectionTitle. Movies are: ${items.toString()}"

                            )

                            _moviesBySectionName.update { currentMap ->
                                currentMap + (sectionTitle to NetworkResult.Success(items))
                            }




                        }
                        is NetworkResult.Error -> {
                            Timber.e(
                                "Error fetching movies for section: $sectionTitle. Message: ${result.message}"
                            )
                        }
                    }
                }
               // Timber.d("✅ Result for tags $tagsKey: ${result.javaClass.simpleName}")
            }
            .launchIn(viewModelScope)
    }











}


