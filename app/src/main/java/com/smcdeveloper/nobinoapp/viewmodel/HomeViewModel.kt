package com.smcdeveloper.nobinoapp.viewmodel

import android.R.id.message
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.smcdeveloper.nobinoapp.data.model.home.HomeScreenSection
import com.smcdeveloper.nobinoapp.data.model.prducts.Delimiter
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieCat
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.SpecialBanner
import com.smcdeveloper.nobinoapp.data.model.search.Countries
import com.smcdeveloper.nobinoapp.data.model.sliders.Slider
import com.smcdeveloper.nobinoapp.data.model.sliders.SliderMain
import com.smcdeveloper.nobinoapp.data.model.sliders.SpecialPageSlider
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.HomeRepository
import com.smcdeveloper.nobinoapp.data.source.ProductBySpecialCategoryDataSource
import com.smcdeveloper.nobinoapp.ui.screens.home.HomeScreenState
import com.smcdeveloper.nobinoapp.util.MovieDisplayData
import com.smcdeveloper.nobinoapp.util.MovieSectionByTitle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: HomeRepository):ViewModel() {



    private var moviePager: Flow<PagingData<MovieResult.DataMovie.Item>>? =
        null // ✅ Cache the Flow, not the PagingData

    val slider1 = MutableStateFlow<NetworkResult<Slider>>(NetworkResult.Loading())
    val movieDisplayData1 =
        MutableStateFlow<NetworkResult<List<MovieDisplayData>?>>(NetworkResult.Loading())


    ////////////






    private val _apiError = MutableStateFlow(false)
    val apiError: StateFlow<Boolean> = _apiError




    private val _slider2 = MutableStateFlow<NetworkResult<Slider>>(NetworkResult.Loading())
    val slider2: StateFlow<NetworkResult<Slider>> get() = _slider2.asStateFlow()

    private val _delimiter = MutableStateFlow<NetworkResult<Delimiter>>(NetworkResult.Loading())
    val delimiter: StateFlow<NetworkResult<Delimiter>> get() = _delimiter.asStateFlow()


    private val _movieDisplayData3 =
        MutableStateFlow<NetworkResult<List<MovieDisplayData>?>>(NetworkResult.Loading())
    val movieDisplayData3: StateFlow<NetworkResult<List<MovieDisplayData>?>> get() = _movieDisplayData3.asStateFlow()



    private val _movieDisplayData2 =
        MutableStateFlow<NetworkResult<List<MovieSectionByTitle>?>>(NetworkResult.Loading())
    val movieDisplayData2: StateFlow<NetworkResult<List<MovieSectionByTitle>?>> get() = _movieDisplayData2.asStateFlow()







    private val _specialMainBanner = MutableStateFlow<NetworkResult<SpecialBanner>>(NetworkResult.Loading())
    val product: StateFlow<NetworkResult<SpecialBanner>> get() = _specialMainBanner

    private val _bannerData = MutableStateFlow<NetworkResult<SliderMain>>(NetworkResult.Loading())
    val bannerData: StateFlow<NetworkResult<SliderMain>> get() = _bannerData




    private val _relatedProducts =
        MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val relatedProducts: StateFlow<NetworkResult<MovieResult>> get() = _relatedProducts


    /////////


    private val _movies = MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val movies: StateFlow<NetworkResult<MovieResult>> get() = _movies.asStateFlow()


    private val _countries = MutableStateFlow<NetworkResult<Countries>>(NetworkResult.Loading())
    val contries: StateFlow<NetworkResult<Countries>> get() = _countries.asStateFlow()


    private val _moviesByTags = MutableStateFlow<NetworkResult<MovieCat>>(NetworkResult.Loading())
    val moviesByTags: StateFlow<NetworkResult<MovieCat>> get() = _moviesByTags.asStateFlow()

    private val _tags = MutableStateFlow<NetworkResult<MovieCat>>(NetworkResult.Loading())
    val Tags: StateFlow<NetworkResult<MovieCat>> get() = _tags.asStateFlow()


    private val _movieState =
        MutableStateFlow<NetworkResult<List<MovieResult.DataMovie.Item>>>(NetworkResult.Loading())
    val movieState: StateFlow<NetworkResult<List<MovieResult.DataMovie.Item>>> = _movieState

    private val _moviesByTag =
        MutableStateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesByTag: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> =
        _moviesByTag

    private val _tagsState = MutableStateFlow<NetworkResult<List<Int>>>(NetworkResult.Loading())
    val tagsState: StateFlow<NetworkResult<List<Int>>> = _tagsState
    // val moviesByTag: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> = _moviesByTag


    private val _movieDetails =
        MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val movieDetails: StateFlow<NetworkResult<MovieResult>> get() = _movieDetails.asStateFlow()


    val products = MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val productsListBySize = MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())


    private val _sliders = MutableStateFlow<NetworkResult<Slider>>(NetworkResult.Loading())
    val slider: StateFlow<NetworkResult<Slider>> get() = _sliders.asStateFlow()
    // val slider = MutableStateFlow<NetworkResult<Slider>>(NetworkResult.Loading())

    private val _moviesByParameter =
        MutableStateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesByParameter: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> =
        _moviesByParameter

    private val _tagsAndMovies =
        MutableStateFlow<Map<MovieCat.MovieCatData, NetworkResult<List<MovieResult.DataMovie.Item>>>>(
            emptyMap()
        )
    val tagsAndMovies: StateFlow<Map<MovieCat.MovieCatData, NetworkResult<List<MovieResult.DataMovie.Item>>>> =
        _tagsAndMovies

    //  private val _tagsAndMovies = MutableStateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    // val tagsAndMovies: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> = _tagsAndMovies


    private val _moviesState = MutableStateFlow<List<NetworkResult<MovieResult>>>(emptyList())
    val moviesState: StateFlow<List<NetworkResult<MovieResult>>> = _moviesState




    private val _movieResults = MutableStateFlow<List<NetworkResult<MovieResult>>>(emptyList())
    val movieResults: StateFlow<List<NetworkResult<MovieResult>>> = _movieResults


    // private val _movieDisplayData = MutableStateFlow<List<MovieDisplayData>>(emptyList())
    // val movieDisplayData: StateFlow<List<MovieDisplayData>> = _movieDisplayData


    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading


    private val _movieDisplayData = MutableStateFlow<List<MovieDisplayData>?>(null)
    val movieDisplayData: StateFlow<List<MovieDisplayData>?> = _movieDisplayData


    private val _isLoading1 = MutableStateFlow(false) // 🔴 Loading state
    val isLoading1: StateFlow<Boolean> = _isLoading1.asStateFlow()


    var productByCategoryList: Flow<PagingData<MovieResult>> = flow { emit(PagingData.empty()) }

    // StateFlow to dynamically change the categoryId
    private val currentCategoryId = MutableStateFlow<String?>(null)

    private val processedTags = mutableSetOf<MovieCat.MovieCatData>()


    private val _moviesFlow1 =
        MutableStateFlow<PagingData<MovieResult.DataMovie.Item>>(PagingData.empty())
    val moviesFlow1: StateFlow<PagingData<MovieResult.DataMovie.Item>> = _moviesFlow1.asStateFlow()
    private var hasFetchedData = false


    private val _homeScreenState = MutableStateFlow<HomeScreenState>(HomeScreenState("",1))
    val homeScreenState: StateFlow<HomeScreenState> get() = _homeScreenState.asStateFlow()


////////

    private val _moviesByTagId =
        MutableStateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesByTagId: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> =
        _moviesByTagId



    // --- State for Paged Movie Data ---

    // 1. A private StateFlow to hold the current category ID. This acts as the trigger.
    private val _categoryIdFlow = MutableStateFlow<String?>(null)

    /**
     * 2. The single, stable Flow of paged data that the UI will collect.
     * It uses `flatMapLatest` to automatically switch to a new Pager
     * whenever the categoryId changes.
     */

    private val _sectionTitle =
        MutableStateFlow<NetworkResult<MovieSectionByTitle?>>(NetworkResult.Loading())
      val sectionTitle: StateFlow<NetworkResult<MovieSectionByTitle?>> = _sectionTitle.asStateFlow()


    ///////NewLayout Creation

    private val _screenLayout = MutableStateFlow<List<HomeScreenSection>>(emptyList())
    val screenLayout: StateFlow<List<HomeScreenSection>> = _screenLayout.asStateFlow()



    // State for the main banner data.
    private val _mainBannerState = MutableStateFlow<NetworkResult<SliderMain>>(NetworkResult.Loading())
    val mainBannerState: StateFlow<NetworkResult<SliderMain>> = _mainBannerState.asStateFlow()

    // State map for the titles of each movie section. Key: tagId (Int)
    private val _sectionTitles = MutableStateFlow<Map<Int, NetworkResult<MovieSectionByTitle>>>(emptyMap())
    val sectionTitles: StateFlow<Map<Int, NetworkResult<MovieSectionByTitle>>> = _sectionTitles.asStateFlow()


    // State map for the movie lists of each section. Key: tagId (Int)
    private val _moviesByTagId3 = MutableStateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>>(emptyMap())
    val moviesByTagId3: StateFlow<Map<Int, NetworkResult<List<MovieResult.DataMovie.Item>>>> = _moviesByTagId3.asStateFlow()

    // State map for the static banner images. Key: delimiterId (Int)
    private val _delimiterBanners = MutableStateFlow<Map<Int, NetworkResult<Delimiter>>>(emptyMap())
    val delimiterBanners: StateFlow<Map<Int, NetworkResult<Delimiter>>> = _delimiterBanners.asStateFlow()


    fun fetchMainBannerSliderData() {
        if (_mainBannerState.value !is NetworkResult.Loading) return
        _mainBannerState.value = NetworkResult.Loading()
        // As you correctly pointed out, we wrap the call in viewModelScope.
        viewModelScope.launch {
           val data= repository.getMainPageBanner()

                 _mainBannerState.value = data
        }
    }


    fun fetchSectionNameBySectionId1(tagId: Int) {
        if (_sectionTitles.value[tagId] != null) return
        _sectionTitles.update { it + (tagId to NetworkResult.Loading()) }
        viewModelScope.launch {
           val data= repository.fetchSectionTitleById(tagId)


                 _sectionTitles.update {it+(tagId to NetworkResult.Success(data))}
        }
    }

    fun fetchSectionMoviesByTagID1(tagId: Int) {
        if (_moviesByTagId3.value[tagId] is NetworkResult.Loading || _moviesByTagId3.value[tagId] is NetworkResult.Success) return
        _moviesByTagId3.update { it + (tagId to NetworkResult.Loading()) }
        viewModelScope.launch {
            repository.fetchMoviesByCategory(tagId)
                .catch { e -> _moviesByTagId3.update { it + (tagId to NetworkResult.Error(message = "Error")) } }
                .collect { result -> _moviesByTagId3.update { it + (tagId to result) } }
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

////////////////











    // Expose the Flow of PagingData
    val moviesFlow: Flow<PagingData<MovieResult.DataMovie.Item>> = currentCategoryId
        .flatMapLatest { categoryId ->
            if (categoryId != null) {
                Pager(
                    config = PagingConfig(
                        pageSize = 20,
                        enablePlaceholders = false
                    ),
                    pagingSourceFactory = {
                        ProductBySpecialCategoryDataSource(
                            repository,
                            categoryId,
                            ""
                        )
                    }
                ).flow.cachedIn(viewModelScope)
            } else {
                // Return an empty flow if no category is selected
                kotlinx.coroutines.flow.emptyFlow()
            }
        }


    fun fetchMovieDisplayData(tagIds: List<Int>) {
        viewModelScope.launch {
            _isLoading.value = true
            val data = repository.fetchMovieDisplayData(tagIds)
            _movieDisplayData.value = data
            _isLoading.value = false
        }
    }


    fun fetchCountries() {
        viewModelScope.launch {
            _isLoading.value = true
            val data = repository.getCountries()
            _countries.value = data
            _isLoading.value = false
        }
    }


    // Function to update the categoryId
    fun setCategoryId(categoryId: String) {
        currentCategoryId.value = categoryId
        if (_categoryIdFlow.value != categoryId) {
            _categoryIdFlow.value = categoryId
        }

    }


    fun fetchMoviesForTags(tags: List<String>) {
        viewModelScope.launch {
            val results = repository.fetchAllMoviesResults(tags)
            _moviesState.value = results
        }
    }

    fun fetchMoviesForTagIds(tagIds: List<Int>) {
        viewModelScope.launch {
            _movieResults.value = repository.fetchMoviesForTags(tagIds)
        }
    }


    fun getProductBySize() {

        viewModelScope.launch {
            productsListBySize.emit(repository.getMoveListBySize(""))


        }
    }


    // Fetch tag and its corresponding movies
    @OptIn(ExperimentalCoroutinesApi::class)
    fun fetchMoviesForTagGroup(tagId: Int) {
        // Fetch the tag first
        repository.fetchTagById(tagId)
            .flatMapConcat { tagResult ->
                if (tagResult is NetworkResult.Success) {

                    val tag = tagResult.data?.movieCatData?.title.toString()
                    val tag2 = tagResult.data?.movieCatData?.tags?.get(0).toString()

                    Timber.d("fetchMoviesForTagGroup: ${tag}")
                    Timber.d("fetchMoviesForTagGroup: ${tag2}")

                    // Fetch movies for this tag
                    repository.fetchMoviesByTag(tag2).map { moviesResult ->
                        tag2 to moviesResult
                    }
                        .onEach { (tag, result) ->

                            if (!tag.isNullOrEmpty()) {

                                val movieCatData: MovieCat.MovieCatData = MovieCat.MovieCatData(
                                    title = tagResult.data?.movieCatData?.title.toString(), // Assuming `tite` is the field you want to populate with the tag name
                                    tags = listOf(tag2), // Example: adding the tag to a list of tags
                                    count = 0, // Populate with appropriate values if available
                                    id = tagResult.data?.movieCatData?.id // Populate with appropriate values if available
                                )


                                /* val nonNullId = tagResult.data?.movieCatData?.id ?: -1 // Provide a default value for null IDs
                                if (!_tagsAndMovies.value.containsKey(nonNullId)) {

                                    Timber.d("State updated with tag: $tag")
                                }

                                else {
                                    Timber.d("Tag already exists: $tag")

                                }
*/









                                _tagsAndMovies.value =
                                    _tagsAndMovies.value + (movieCatData to result)

                            }


                        }


                } else {

                        flowOf(tagId.toString() to tagResult as NetworkResult<List<MovieResult.DataMovie.Item>>)

                }
            }

            .launchIn(viewModelScope)
    }


    fun getProduct() {


        viewModelScope.launch {
            products.emit(repository.getProducts())


        }


    }


    fun fetchMovieDetails(id: Int) {
        viewModelScope.launch {
            _movieDetails.value = NetworkResult.Loading()
            val result = repository.getMovieDetails(id)
           // _movieDetails.value = result
        }


    }

    fun getProductCategoryById(link: String) {
        Timber.d("success click")
        // --- STEP 1: EXTRACT THE ID FROM THE URL ---
        // This is the simplest and most reliable way to get the number at the end.
        val extractedId = link.substringAfterLast('/').toIntOrNull()
        Timber.d("success click ${extractedId}")

        // If the ID could not be extracted (e.g., the URL is malformed), do nothing.
        if (extractedId == null) {
            // Optionally, you can update the state with an error here.
            _homeScreenState.update { it.copy(error = "Invalid link format: $link") }
            return
        }




        viewModelScope.launch {
            val result = repository.getMovieDetails(extractedId)

            if (result is NetworkResult.Success) {
                Timber.d("success click")
                Timber.d("success ${result.data?.data.toString()}")


                val productCategory = result.data?.data?.category.toString()
                val productId= result.data?.data?.id



                _homeScreenState.update { state ->
                    Timber.d("category is $productCategory ")
                    state.copy(productCategory = productCategory.toString(), productId =productId!! )


                }


            } else if (result is NetworkResult.Error) {


                _homeScreenState.update { state ->

                    state.copy(error = result.message.toString())
                }

            }


        }

    }




 fun onNavigationHandled(){

     _homeScreenState.update {
         it.copy(productId = 0, productCategory = "")
     }



 }






















    fun getSlider() {

        viewModelScope.launch {
            _sliders.value = NetworkResult.Loading()
            val result = repository.getSlider()
            _sliders.value = result
            _isLoading.value = false


        }


    }


    fun getBigDelimiter(id: Int) {

        viewModelScope.launch {
            _delimiter.value = NetworkResult.Loading()

            val result = repository.getBigDelimiter(id)
            _delimiter.value = result
            _isLoading.value = false


        }




    }


    fun getAllDataFromServer(tagIds: List<Int>) {

        viewModelScope.launch {

            val sliderFlow = async { repository.getSlider() } // Returns NetworkResult<Slider>
            val moviesFlow =
                async { repository.fetchMovieDisplayData(tagIds).let { NetworkResult.Success(it) } }


            // Wait for both responses
            val sliderResponse = sliderFlow.await()
            val moviesResponse = moviesFlow.await()

            // Emit values after both responses are received
            slider1.emit(sliderResponse)
            // movieDisplayData1.emit(moviesResponse)


            launch {

                slider1.emit(repository.getSlider())


            }



            launch {

                val data = repository.fetchMovieDisplayData(tagIds = tagIds)
                //_movieDisplayData.value=data
                //  movieDisplayData1.emit(data)


            }


        }


    }


    fun fetchAllData(tagIds: List<Int>) {


        viewModelScope.launch {


            try {

                // Run both API calls in parallel
                val sliderFlow = async { repository.getSlider() } // Returns NetworkResult<Slider>
             //   val delimiterFlow = async { repository.getDelimiter() }
                val productFlow = async { repository.getSpecialBannerData() }


                val moviesFlow = async {


                    val data =
                        repository.fetchMovieDisplayData(tagIds) // Returns List<MovieDisplayData>
                    NetworkResult.Success(data) as NetworkResult<List<MovieDisplayData>?> // Explicitly match required type


                }

                // Wait for both responses
                val sliderResponse = sliderFlow.await()
                val moviesResponse = moviesFlow.await()
               // val delimiterResponse = delimiterFlow.await()
                val productResponse = productFlow.await()

                _slider2.emit(sliderResponse)
               // _movieDisplayData2.emit(moviesResponse)


                // If product is fetched successfully, fetch related products using productId
                if (productResponse is NetworkResult.Success) {







                    _specialMainBanner.emit(productResponse)


                    val id = productResponse.data?.bannerData?.get(0)?.product?.id


                    val relatedProductsResponse = id?.let { repository.getRelatedEpisode(it) }

                    if (relatedProductsResponse != null) {
                        _relatedProducts.emit(relatedProductsResponse)

                    }
                } else {
                    _specialMainBanner.emit(productResponse) // Pass error state

                }
            }

            catch (e: Exception) {

                Timber.e("Error fetching data: ${e.message}")

                _specialMainBanner.value= NetworkResult.Error("API_ERROR")




                _apiError.emit(true)


            }


            // Emit values after both responses are received

            //  _delimiter.emit(delimiterResponse)
        }


    }






    fun fetchAllMovieData(tagIds: List<Int>) {

        if (hasFetchedData) {
            Timber.d("Data already fetched. Skipping API call.")
            return
        }

        hasFetchedData = true

        fetchAllDataforKids(tagIds)




    }


    fun fetchSpecialBannerData()
    {

        viewModelScope.launch {

            _bannerData.value= NetworkResult.Loading()
            try{

                val data = repository.getMainPageBanner()


                Timber.d("response banner data "+data.data.toString())

                _bannerData.value= data

            }
            catch(e:Exception) {
                _bannerData.value= NetworkResult.Error(e.message.toString(),  )

            }




        }








    }









    fun fetchAllDataforKids(tagIds: List<Int>) {


        viewModelScope.launch {


            try {

                // Run both API calls in parallel
                val sliderFlow = async { repository.getSlider() } // Returns NetworkResult<Slider>
                //   val delimiterFlow = async { repository.getDelimiter() }
                val productFlow = async { repository.getSpecialBannerData() }


                val moviesFlow = async {


                    val data =
                        repository.fetchMovieDisplayDataForKids(
                            tagIds) // Returns List<MovieDisplayData>
                    NetworkResult.Success(data) as NetworkResult<List<MovieDisplayData>?> // Explicitly match required type


                }

                // Wait for both responses
                val sliderResponse = sliderFlow.await()
                val moviesResponse = moviesFlow.await()
                // val delimiterResponse = delimiterFlow.await()
                val productResponse = productFlow.await()

                Timber.d("response "+productResponse.toString())
                Timber.d("response "+productResponse.data?.bannerData)


                _slider2.emit(sliderResponse)

                _movieDisplayData3.emit(moviesResponse)


                // If product is fetched successfully, fetch related products using productId
                if (productResponse is NetworkResult.Success && productResponse.data?.bannerData?.size!=0 ) {
                    Timber.d("response banner "+productResponse.data?.bannerData.toString())


                    _specialMainBanner.emit(productResponse)

                    val id = productResponse.data?.bannerData?.get(0)?.product?.id


                    val relatedProductsResponse = id?.let { repository.getRelatedEpisode(it) }

                    if (relatedProductsResponse != null) {
                        _relatedProducts.emit(relatedProductsResponse)
                    }
                }
                else if(productResponse.data?.bannerData?.size==0 )
                {
                    _specialMainBanner.emit(NetworkResult.Success(data = null,message = "AGE"))// Pass error state
                    _relatedProducts.emit(NetworkResult.Success(data = null,message = "AGE"))


                }


                else {
                    _specialMainBanner.emit(NetworkResult.Error("API_ERROR")) // Pass error state
                    _relatedProducts.value=NetworkResult.Error("API_ERROR")

                }
            }

            catch (e: Exception) {
                Timber.e("Error fetching data: ${e.message}")

                _specialMainBanner.value= NetworkResult.Error("API_ERROR")



            }


            // Emit values after both responses are received

            //  _delimiter.emit(delimiterResponse)
        }


    }




    fun fetchAllMovieSection1(tagIds: List<Int>) {


        viewModelScope.launch {


            try {

                // Run both API calls in parallel
                val sliderFlow = async { repository.getSlider() } // Returns NetworkResult<Slider>
                //   val delimiterFlow = async { repository.getDelimiter() }
                val productFlow = async { repository.getSpecialBannerData() }


                val moviesFlow = async {


                    val data =
                        repository.fetchMovieTitleSection(
                            tagIds) // Returns List<MovieDisplayData>
                    NetworkResult.Success(data) as NetworkResult<List<MovieSectionByTitle>?> // Explicitly match required type


                }

                // Wait for both responses
                val sliderResponse = sliderFlow.await()
                val moviesResponse = moviesFlow.await()
                // val delimiterResponse = delimiterFlow.await()
                val productResponse = productFlow.await()

                Timber.d("response "+productResponse.toString())
                Timber.d("response "+productResponse.data?.bannerData)


                _slider2.emit(sliderResponse)

                _movieDisplayData2.emit(moviesResponse)


                // If product is fetched successfully, fetch related products using productId
                if (productResponse is NetworkResult.Success && productResponse.data?.bannerData?.size!=0 ) {
                    Timber.d("response banner "+productResponse.data?.bannerData.toString())


                    _specialMainBanner.emit(productResponse)

                    val id = productResponse.data?.bannerData?.get(0)?.product?.id


                    val relatedProductsResponse = id?.let { repository.getRelatedEpisode(it) }

                    if (relatedProductsResponse != null) {
                        _relatedProducts.emit(relatedProductsResponse)
                    }
                }
                else if(productResponse.data?.bannerData?.size==0 )
                {
                    _specialMainBanner.emit(NetworkResult.Success(data = null,message = "AGE"))// Pass error state
                    _relatedProducts.emit(NetworkResult.Success(data = null,message = "AGE"))


                }


                else {
                    _specialMainBanner.emit(NetworkResult.Error("API_ERROR")) // Pass error state
                    _relatedProducts.value=NetworkResult.Error("API_ERROR")

                }
            }

            catch (e: Exception) {
                Timber.e("Error fetching data: ${e.message}")

                _specialMainBanner.value= NetworkResult.Error("API_ERROR")



            }


            // Emit values after both responses are received

            //  _delimiter.emit(delimiterResponse)
        }


    }



    fun fetchMianBannerSliderData()
    {

        viewModelScope.launch {
            val  mainSliderData =repository.getMainPageBanner()


            _bannerData.emit(mainSliderData)

        }


    }


















    fun fetchSpecialMainBannerData()
    {
        viewModelScope.launch {
          val bannerData=  repository.getSpecialBannerData()
            _specialMainBanner.emit(bannerData)

        }











    }













    fun fetchAllMovieSection(tagIds: List<Int>)
    {
        viewModelScope.launch {
            val data = repository.fetchMovieTitleSection(tagIds) // Returns List<MovieDisplayData>
             // Explicitly match required type

             _movieDisplayData2.emit(NetworkResult.Success(data))









        }




    }

    fun fetchSectionNameBySectionId(sectionId:Int)
    {
        viewModelScope.launch {

            val data=repository.fetchSectionTitleById(sectionId)
            _sectionTitle.value=NetworkResult.Success(data)








        }




    }









    /////////
































    fun getMoviesByTags() {


        viewModelScope.launch {


            flow {
                // First API call
                val firstResponse = repository.getMoviesTag(1)
                _tags.value = firstResponse
                emit(firstResponse)
            }
                .map { firstData ->
                    // Extract parameters from the first API response
                    val paramA = firstData.data?.movieCatData?.tags?.get(0).toString()
                    val title = firstData.data?.movieCatData?.title


                    // val paramB = firstData.paramB

                    // Second API call using extracted parameters
                    repository.getMoveListBySize(paramA)
                }
                .catch { error ->
                    Timber.d("We have Error.......")
                    // Handle any errors
                    _moviesByTags.value = NetworkResult.Loading()
                }


        }


    }


    //todo it should be completed
    fun fetchMovies(tagId: Int) {


        repository.fetchMoviesByCategory(tagId)
            .onEach { result ->

                _movieState.value = result

                Timber.d(".......FETCH......")
                Timber.d(".......FETCH......" + _movieState.value.data.toString())


            }
            .launchIn(viewModelScope)
    }

    fun fetchMoviesByTag(tagId: Int) {
        _moviesByTag.value += (tagId to NetworkResult.Loading())

        repository.fetchMoviesByCategory(tagId)
            .onEach { result ->

                _moviesByTag.value += (tagId to result)

                Timber.d(".......FETCH......")
                Timber.d(".......FETCH......" + _moviesByTag.value.toString())


            }
            .launchIn(viewModelScope)
    }


    fun fetchMoviesForTags() {
        (1..3).forEach { tag ->
            Timber.d("00000000000000000")
            fetchMoviesForTag(tag)
        }
    }

    private fun fetchMoviesForTag(tag: Int) {
        // Indicate loading for the current tag
        _moviesByTag.value += (tag to NetworkResult.Loading())

        repository.fetchMoviesByCategory(tag)
            .onEach { result ->
                // Update the map with the result for the tag
                _moviesByTag.value += (tag to result)
            }
            .launchIn(viewModelScope)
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





    /*  fun fetchTags() {
        repository.fetchTags()
            .onEach { tagsResult ->
                _tagsState.value = tagsResult
            }
            .launchIn(viewModelScope)
    }*/


    fun fetchMoviesForParameters() {
        (1..10).forEach { param ->
            fetchMovies1(param)
        }
    }

    private fun fetchMovies1(param: Int) {


        _moviesByParameter.value += (param to NetworkResult.Loading())

        repository.fetchMoviesByCategory(param)
            .onEach { result ->
                // Update the map with the result for the parameter
                _moviesByParameter.value += (param to result)
            }
            .launchIn(viewModelScope)
    }


    // Fetch tag and its corresponding movies
    @OptIn(ExperimentalCoroutinesApi::class)
    fun fetchMoviesForTagGroup1(tagId: Int) {
        repository.fetchTagById(tagId)

            .flatMapConcat { tagResult ->
                if (tagResult is NetworkResult.Success) {
                    Timber.d("fetch by tagGroup Success-----")

                    val tag = MovieCat.MovieCatData(
                        title = tagResult.data?.movieCatData?.title,
                        tags = listOf(tagResult.data?.movieCatData?.tags.toString()),
                        count = 0,
                        id = tagId
                    )
                    repository.fetchMoviesByTag(tagResult.data?.movieCatData?.tags?.get(0) ?: "")
                        .map { moviesResult ->
                            tag to moviesResult
                        }
                } else {
                    Timber.d("fetch by tagGroup Error-----")
                    flowOf(
                        MovieCat.MovieCatData(
                            title = "Unknown",
                            tags = listOf(),
                            count = 0,
                            id = tagId
                        ) to tagResult as NetworkResult<List<MovieResult.DataMovie.Item>>
                    )
                }
            }
            .onEach { (tag, result) ->


                //   _tagsAndMovies.value = _tagsAndMovies.value + (tag to result)
            }
            .launchIn(viewModelScope)
    }


    fun getMoviesByCategory1(
        tag: String,
        categoryName: String,
        countries: String,
        name: String,
        size: Int
    ) {
        Timber.d("getMoviesByCategory() called with tag: $tag")

        viewModelScope.launch {
            _isLoading1.value = true // ✅ Start loading before delay
            Timber.d("Loading started...")

            delay(2000) // ⏳ Simulate loading delay

            Pager(
                config = PagingConfig(
                    pageSize = 20,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    Timber.d("Creating new MoviePagingSource with tag: $tag")
                    ProductBySpecialCategoryDataSource(repository, tag, categoryName, countries, name)
                }
            ).flow
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    _moviesFlow1.value = pagingData // ✅ Emit data to UI
                    _isLoading1.value = false // ✅ Stop loading when data is received
                    Timber.d("Data loaded successfully.")
                }
        }
    }




































    fun getMoviesByCategory(tag: String,categoryName:String,countries:String,name:String,size:Int): Flow<PagingData<MovieResult.DataMovie.Item>> {
        Timber.d("getmovie......")
        Timber.d("tag is......${tag.toString()}")

        return Pager(
            config = PagingConfig(
                pageSize =28, // Page size
                initialLoadSize = 28,
                enablePlaceholders = false
            ),


            pagingSourceFactory = {

                Timber.d("Creating new MoviePagingSource with categoryId: ${tag.toString()}")

                ProductBySpecialCategoryDataSource(
                    repository,
                    tagName =tag,
                    categoryName= categoryName,
                    countries =countries, name = name,
                    )


            }
        ).flow.cachedIn(viewModelScope)
    }



    @OptIn(ExperimentalCoroutinesApi::class)
    val moviesPageFlow: Flow<PagingData<MovieResult.DataMovie.Item>> = _categoryIdFlow
        .flatMapLatest { categoryId ->
            if (categoryId.isNullOrBlank()) {
                // If there's no category, return an empty flow to show nothing.
                flowOf(PagingData.empty())
            } else {
                // Otherwise, create and return the Pager's flow for the new category.
                Pager(
                    config = PagingConfig(
                        pageSize = 28,
                        initialLoadSize = 28,
                        enablePlaceholders = false
                    ),
                    pagingSourceFactory = {
                        Timber.d("Creating new PagingSource for categoryId: $categoryId")
                        ProductBySpecialCategoryDataSource(
                            repository,
                            tagName = categoryId,
                            categoryName = "",
                            countries = "",
                            name = "",
                          //  size = 20
                        )
                    }
                ).flow
            }
        }
        .cachedIn(viewModelScope) // Cache the results within the ViewModel's lifecycle.









    private val _backgroundImageUrl = MutableStateFlow<String?>(null) // Holds image URL
    val backgroundImageUrl: StateFlow<String?> = _backgroundImageUrl.asStateFlow()

    fun updateBackground(url: String?) {
        _backgroundImageUrl.value = url



    }


    fun resetBackground() {
        _backgroundImageUrl.value = null // Reset background when returning to home
    }















    fun getMoviesByCategory3(
        tag: String,
        categoryName: String,
        countries: String,
        name: String,
        size: Int
    ): Flow<PagingData<MovieResult.DataMovie.Item>> {
        if (moviePager != null) {
            return moviePager!! // ✅ Prevents re-triggering the Pager unnecessarily
        }

        Timber.d("🎬 Fetching movies for tag=$tag")

         moviePager = Pager(
            config = PagingConfig(
                pageSize = size,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                Timber.d("📡 Creating new PagingSource for tag=$tag")
                ProductBySpecialCategoryDataSource(repository, tag, categoryName, countries, name,)
            }
        ).flow
            .cachedIn(viewModelScope)

       return moviePager!!  // ✅ Cache the data


    }






























    fun fetchMoviesByTags(tagIds: List<Int>) {
        tagIds
            .asFlow() // Convert list of tag IDs to a flow
            .flatMapConcat { tagId ->
                repository.fetchTagById(tagId)
                .flatMapConcat { tagResult ->
                    if (tagResult is NetworkResult.Success) {
                        Timber.d("fetch by tagGroup Success-----")

                        val tag = MovieCat.MovieCatData(
                            title = tagResult.data?.movieCatData?.title,
                            tags = listOf(tagResult.data?.movieCatData?.tags.toString()),
                            count = 0,
                            id = tagId
                        )

                        repository.fetchMoviesByTag(tagResult.data?.movieCatData?.tags?.get(0) ?: "")
                            .map { moviesResult ->
                                tag to moviesResult
                            }
                    } else {
                        Timber.d("fetch by tagGroup Error-----")
                        flowOf(
                            MovieCat.MovieCatData(
                                title = "Unknown",
                                tags = listOf(),
                                count = 0,
                                id = tagId
                            ) to tagResult as NetworkResult<List<MovieResult.DataMovie.Item>>
                        )
                    }
                }
            }
            .onEach { (tag, result) ->


                /*val nonNullId = tag.id ?: -1 // Provide a default value for null IDs
                if (!_tagsAndMovies.value.containsKey(nonNullId)) {
                    _tagsAndMovies.value = _tagsAndMovies.value + (nonNullId to result)
                    Timber.d("State updated with tag: $tag")
                }

                else {
                    Timber.d("Tag already exists: $tag")

                }*/







                _tagsAndMovies.value = _tagsAndMovies.value + (tag to result)
            }
            .catch { e ->
                Timber.e("Error fetching movies: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun processTagsAndMovies(tagsAndMoviesState: Map<MovieCat.MovieCatData, NetworkResult<List<MovieResult.DataMovie.Item>>>) {
        Timber.d("----processTagsAndMovies----")
        tagsAndMoviesState.forEach { (tag, result) ->
            // Only process if the tag hasn't been processed yet
            if (tag !in processedTags) {
                processedTags.add(tag) // Mark the tag as processed

                // Process the tag and its result
                when (result) {
                    is NetworkResult.Success -> {
                        // Handle success case
                        Timber.d("Processing tag: ${tag.title}, movies: ${result.data}")
                    }
                    is NetworkResult.Error -> {
                        // Handle error case
                        Timber.e("Error processing tag: ${tag.title}, error: ${result.message}")
                    }
                    is NetworkResult.Loading -> {
                        Timber.d("----processTagsAndMovies----Loading")
                        // Handle loading state if necessary
                        Timber.d("Loading movies for tag: ${tag.title}")
                    }
                }
            }
        }
    }



    private val processedTagIds = mutableSetOf<Int>()

    fun fetchMoviesByTags1(tagIds: List<Int>) {
        tagIds
            .asFlow()
            .filter { tagId -> // Skip already processed tags

                val shouldProcess = !processedTagIds.contains(tagId)
                Timber.d("Tag ID: $tagId, Should Process: $shouldProcess")
                if (shouldProcess) processedTagIds.add(tagId)
                shouldProcess







                if (processedTagIds.contains(tagId)) {
                    Timber.d("Skipping already processed tagId: $tagId")
                    false
                } else {
                    processedTagIds.add(tagId)
                    true
                }
            }



            .flatMapConcat { tagId ->
                repository.fetchTagById(tagId)
                    .flatMapConcat { tagResult ->
                        if (tagResult is NetworkResult.Success) {
                            val tag = MovieCat.MovieCatData(
                                title = tagResult.data?.movieCatData?.title ?: "Unknown",
                                tags = tagResult.data?.movieCatData?.tags?.mapNotNull { it } ?: emptyList(),
                                count = tagResult.data?.movieCatData?.count ?: 0,
                                id = tagId
                            )
                            val firstTag = tagResult.data?.movieCatData?.tags?.getOrNull(0)
                            Timber.d("tags new..${firstTag}")
                            if (!firstTag.isNullOrEmpty()) {
                                repository.fetchMoviesByTag(firstTag)
                                    .map { moviesResult ->
                                        tag to moviesResult
                                    }
                            } else {

                                flowOf(tag to NetworkResult.Error<List<MovieResult.DataMovie.Item>>(
                                    Exception("No valid tag").toString()
                                )
                                )
                            }
                        } else {
                            flowOf(
                                MovieCat.MovieCatData(
                                    title = "Unknown",
                                    tags = emptyList(),
                                    count = 0,
                                    id = tagId
                                )
                                        to tagResult as NetworkResult<List<MovieResult.DataMovie.Item>>

                            )

                        }
                    }
            }
            .onEach { (tag, result) ->
                Timber.d("888888888"+tag.title.toString())

                /*val nonNullId = tag.id ?: -1 // Provide a default value for null IDs
                if (!_tagsAndMovies.value.containsKey(nonNullId)) {
                    _tagsAndMovies.value = _tagsAndMovies.value + (nonNullId to result)
                    Timber.d("State updated with tag: $tag")
                }

                else {
                    Timber.d("Tag already exists: $tag")

                }*/






                _tagsAndMovies.value = _tagsAndMovies.value + (tag to result)


              /*  if (!_tagsAndMovies.value.containsKey(tag)) {
                  //  Timber.d("999999999"+tag.title.toString())
                    Timber.d("Updating state for tag: ${tag.title}, result: $result")
                    _tagsAndMovies.value = _tagsAndMovies.value + (tag to result)*/




                }

            .catch { e ->
                Timber.e("Error fetching movies: ${e.message}")
            }
            .launchIn(viewModelScope)
    }

    fun fetchMoviesByTags2(tagIds: List<Int>) {
        tagIds
            .asFlow()
            .filter { tagId ->
                val shouldProcess = !processedTagIds.contains(tagId)
                if (shouldProcess) processedTagIds.add(tagId)
                Timber.d("Tag ID: $tagId, Should Process: $shouldProcess")
                shouldProcess
            }
            .flatMapConcat { tagId ->
                repository.fetchTagById(tagId)
                    .flatMapConcat { tagResult ->
                        if (tagResult is NetworkResult.Success) {
                            val tag = MovieCat.MovieCatData(
                                title = tagResult.data?.movieCatData?.title ?: "Unknown",
                                tags = tagResult.data?.movieCatData?.tags?.mapNotNull { it } ?: emptyList(),
                                count = tagResult.data?.movieCatData?.count ?: 0,
                                id = tagId
                            )
                            val firstTag = tagResult.data?.movieCatData?.tags?.getOrNull(0)
                            if (!firstTag.isNullOrEmpty()) {
                                repository.fetchMoviesByTag(firstTag)
                                    .map { moviesResult ->
                                        tag to moviesResult
                                    }
                            } else {
                                flowOf(tag to NetworkResult.Error<List<MovieResult.DataMovie.Item>>(
                                    Exception("No valid tag").toString()
                                ))
                            }
                        } else {
                            flowOf(
                                MovieCat.MovieCatData(
                                    title = "Unknown",
                                    tags = emptyList(),
                                    count = 0,
                                    id = tagId
                                ) to tagResult as NetworkResult<List<MovieResult.DataMovie.Item>>
                            )
                        }
                    }
            }
            .onEach { (tag, result) ->
                Timber.d("Updating state for tag: ${tag.title}, Result: $result")
                //_tagsAndMovies.value = _tagsAndMovies.value + (tag to result)
                /* val nonNullId = tag.id ?: -1 // Provide a default value for null IDs
                if (!_tagsAndMovies.value.containsKey(nonNullId)) {
                    _tagsAndMovies.value = _tagsAndMovies.value + (nonNullId to result)
                }

            }*/
                _tagsAndMovies.value = _tagsAndMovies.value + (tag to result)

            } .catch { e ->
                Timber.e("Error fetching movies: ${e.message}")
            }
            .launchIn(viewModelScope)
    }


    fun getMoviesByCategory2(
        tag: String,
        categoryName: String,
        countries: String,
        name: String,
        size: Int
    ): Flow<PagingData<MovieResult.DataMovie.Item>> {
        Timber.d("getMoviesByCategory() called with tag: $tag")

        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                Timber.d("Creating new MoviePagingSource with tag: $tag")
                ProductBySpecialCategoryDataSource(repository, tag, categoryName, countries, name)
            }
        ).flow
            .onStart {
                _isLoading1.value = true  // ✅ Show loading state immediately
                Timber.d("Loading started...")

                viewModelScope.launch {
                    delay(2000) // ✅ Simulate a small delay without blocking the flow
                    _isLoading1.value = false // ✅ Hide loading after delay
                    Timber.d("Simulated delay finished. Loading state updated.")
                }
            }
            .catch { e ->
                _isLoading1.value = false // ❌ Hide loading on error
                Timber.e("Error fetching movies: ${e.message}", e)
            }
            .cachedIn(viewModelScope)
    }
























}























 /*fun getProductsBySpecialTag(tag:String) {
    Timber.e("Route.........")

     productByCategoryList = Pager(

         PagingConfig(pageSize = 10),


     )

     {
         ProductBySpecialCategoryDataSource(repository, tag, 1)


     }.flow.cachedIn(viewModelScope)


 }*/













