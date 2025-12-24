package com.smcdeveloper.nobinoapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.datastore.DataStoreRepository
import com.smcdeveloper.nobinoapp.data.model.advertise.Advertise
import com.smcdeveloper.nobinoapp.data.model.prducts.UserInteractionRequest
import com.smcdeveloper.nobinoapp.data.model.prducts.UserInteractionResponse
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.ProductModel
import com.smcdeveloper.nobinoapp.data.model.prducts.UserViolation
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.ProductDetailsRepository
import com.smcdeveloper.nobinoapp.util.Constants.USER_LOGIN_STATUS
import com.smcdeveloper.nobinoapp.util.Constants.USER_TOKEN
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.USER_TOKEN_KEY
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    private val repository: ProductDetailsRepository,
    private val dataStoreRepository: DataStoreRepository
) : ViewModel() {

    private val _product = MutableStateFlow<NetworkResult<ProductModel>>(NetworkResult.Loading())
    val product: StateFlow<NetworkResult<ProductModel>> get() = _product.asStateFlow()

    private val _relatedMovies =
        MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val relatedMovies: StateFlow<NetworkResult<MovieResult>> get() = _relatedMovies.asStateFlow()

    private val _episodes = MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val episodes: StateFlow<NetworkResult<MovieResult>> get() = _episodes.asStateFlow()

    private val _lastSessionepisodes =
        MutableStateFlow<NetworkResult<MovieResult>>(NetworkResult.Loading())
    val lastSessionepisodes: StateFlow<NetworkResult<MovieResult>> get() = _lastSessionepisodes.asStateFlow()


    private val _productAdv = MutableStateFlow<NetworkResult<Advertise>>(NetworkResult.Loading())
    val productAdv: StateFlow<NetworkResult<Advertise>> = _productAdv.asStateFlow()
    val _episodeIds = MutableStateFlow<List<Int>>(emptyList())
    val episodeIds: StateFlow<List<Int>> = _episodeIds.asStateFlow()


    private val _episodes1 =
        MutableStateFlow<NetworkResult<List<MovieResult.DataMovie.Item>>>(NetworkResult.Loading())
    val episodes1: StateFlow<NetworkResult<List<MovieResult.DataMovie.Item>>> get() = _episodes1.asStateFlow()


    private val _userInteraction =
        MutableStateFlow<NetworkResult<UserInteractionResponse>>(NetworkResult.Loading())
    val userInteraction: StateFlow<NetworkResult<UserInteractionResponse>> get() = _userInteraction.asStateFlow()

    private val _userInteractionState =
        MutableStateFlow<UserInteractionState>(UserInteractionState())
    val userInteractionState: StateFlow<UserInteractionState> get() = _userInteractionState.asStateFlow()


    val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked.asStateFlow()


    private val _firstEpisode =
        MutableStateFlow<NetworkResult<ProductModel>>(NetworkResult.Loading())
    val firstEpisode: StateFlow<NetworkResult<ProductModel>> get() = _firstEpisode.asStateFlow()

    private val _isUserLoging = MutableStateFlow(false)
    val isUserLoging: StateFlow<Boolean> = _isUserLoging.asStateFlow()

    private val _likeStatus = MutableStateFlow(LikeStatus.NEUTRAL)
    val likeStatus: StateFlow<LikeStatus> = _likeStatus.asStateFlow()


    data class UserInteractionState(
        val isBookmarked: Boolean = false,
      //  val isLikeClicked: Boolean = false,
       // val isDislikeClicked: Boolean = false,
       // val isLikeSelected: Boolean = false,
       // val isDislikeSelected: Boolean = false,
        val showUserReportDialog: Boolean = false,
        val isSubmittingReport: Boolean = false,
        val reportText: String = "",
        val reportTextResult: String? = ""

    )

    enum class LikeStatus {
        LIKED, DISLIKED, NEUTRAL
    }


    fun getProductAdv(productId: Int) {
        viewModelScope.launch {


            _productAdv.value = NetworkResult.Loading()

            _productAdv.value = repository.getProductAdv(productId)


        }

    }


    fun sendUserReport(report: UserViolation) {
        if (_userInteractionState.value.isSubmittingReport) return
        viewModelScope.launch {
            _userInteractionState.update { it.copy(isSubmittingReport = true) }


            val result = repository.sendReport(report)

            when (result) {
                is NetworkResult.Error -> {

                    _userInteractionState.update {
                        it.copy(

                            reportTextResult = result.message.toString(),
                            isSubmittingReport = false,
                            //  reportText = ""


                        )


                    }

                }

                is NetworkResult.Loading -> {
                    _userInteractionState.update { it.copy(isSubmittingReport = true) }


                }

                is NetworkResult.Success -> {
                    _userInteractionState.update {
                        it.copy(

                            reportTextResult = "گزارش با موفقیت ارسال شد",
                            isSubmittingReport = false,
                            showUserReportDialog = false,
                            reportText = ""


                        )


                    }


                }
            }


        }

    }


    fun clearApiMessage() {
        _userInteractionState.update { it.copy(reportTextResult = null) }
    }


    fun saveEpisodeIds(episodeId: Int) {
        val currentList = _episodeIds.value.toMutableList()
        currentList.add(episodeId)
        _episodeIds.value = currentList

    }

    fun getEpisodeIds(): List<Int> {
        return _episodeIds.value


    }


    fun ChangeUserLogin() {
        _isUserLoging.value = true


    }


    // Fetch product details
    fun getProductDetails(productId: Int) {
        viewModelScope.launch {
            Timber.d("product id is:...${productId}")
            val token = dataStoreRepository.getString(USER_TOKEN_KEY).toString()


            //val results = repository.getProductDetails(productId,"Bearer "+token)
            Timber.d("product id is:...${productId}")
            Timber.d("product id is:...${token}")
            _product.value = NetworkResult.Loading()
            // delay(5000)


            if (USER_TOKEN_KEY.isNotBlank() && USER_LOGIN_STATUS) {

                _product.value = repository.getProductDetails(productId, auth = "Bearer " + token)
                _product.value.data?.data?.let { productData ->
                    val initialLikeStatus = when {
                        productData.liked -> LikeStatus.LIKED
                        productData.disliked -> LikeStatus.DISLIKED
                        else -> LikeStatus.NEUTRAL
                    }
                    _likeStatus.value = initialLikeStatus
                }



                _isBookmarked.value = _product.value.data?.data?.bookmarked!!
                _userInteractionState.update {
                    it.copy(
                      //  isLikeClicked = _product.value.data!!.data.liked,
                       //// isDislikeClicked = _product.value.data!!.data.disliked,
                        isBookmarked = _product.value.data?.data?.bookmarked!!

                    )


                }


            }

            else {

                _product.value = repository.getProductDetails(productId)
                _isBookmarked.value = _product.value.data?.data?.bookmarked!!

                _product.value.data?.data?.let { productData ->
                    val initialLikeStatus = when {
                        productData.liked -> LikeStatus.LIKED
                        productData.disliked -> LikeStatus.DISLIKED
                        else -> LikeStatus.NEUTRAL
                    }
                    _likeStatus.value = initialLikeStatus
                }







                _userInteractionState.update {
                    it.copy(
                        //    isLikeClicked = _product.value.data!!.data.liked,
                        //   isDislikeClicked = _product.value.data!!.data.disliked,
                        //    isLikeSelected = !_userInteractionState.value.isLikeSelected,
                        //  isDislikeSelected = !_userInteractionState.value.isDislikeSelected
                    )
                }
            }


            //_product.value = repository.getProductDetails(productId, auth = "")
        }
    }

    fun onLikeDislikeClicked1(
        productId: Int,
        buttonClicked: LikeStatus,
        //  userInteractionRequest: UserInteractionRequest


    ) {
        val currentStatus = _likeStatus.value

        // Determine the new state. If the user clicks the same button again, it becomes neutral.
        val newStatus = if (currentStatus == buttonClicked) LikeStatus.NEUTRAL else buttonClicked

        // --- Optimistic UI Update ---
        // Update the UI state immediately for a responsive feel.
        _likeStatus.value = newStatus

        // --- Trigger the API Call ---
        viewModelScope.launch {
            try {
                val apiAction = when (newStatus) {
                    LikeStatus.LIKED -> "LIKE"
                    LikeStatus.DISLIKED -> "DISLIKE"
                    LikeStatus.NEUTRAL -> {
                        "NEUTRAL"
                         if (currentStatus == LikeStatus.LIKED) "LIKE" else "DISLIKE" // Your API might need "UNLIKE" or "UNDISLIKE"
                    }

                }


                val token = dataStoreRepository.getString(USER_TOKEN_KEY).toString()
                val authHeader = if (token.isNotBlank()) "Bearer $token" else ""

                // This assumes your repository function handles both adding and removing interactions
                if (apiAction == "NEUTRAL") {
                    repository.removeUserInteraction(
                        UserInteractionRequest(productId = productId, type = apiAction),
                        auth = authHeader
                    )
                    Timber.d("Successfully updated like status to %s", apiAction)
                }
                else  {


                    repository.saveUserInteraction(
                        UserInteractionRequest(productId = productId, type = apiAction),
                        auth = authHeader
                    )
                    Timber.d("Successfully updated like status to %s", apiAction)


                }




            }
            catch (e: Exception) {
                // If the API call fails, revert the UI to the original state
                _likeStatus.value = currentStatus
                Timber.e(e, "Failed to update like status.")
                // You could also show a Snackbar error message here
            }
        }
    }



    fun onLikeDislikeClicked(productId: Int, buttonClicked: LikeStatus) {
        val currentStatus = _likeStatus.value

        // 1. Determine the new state for the UI
        val newStatus = if (currentStatus == buttonClicked) {
            // If the user clicks the currently active button, it becomes neutral.
            LikeStatus.NEUTRAL
        } else {
            // Otherwise, the button they clicked becomes the new active state.
            buttonClicked
        }

        // 2. --- OPTIMISTIC UI UPDATE ---
        // Update the UI immediately for a responsive feel.
        _likeStatus.value = newStatus

        // 3. --- TRIGGER THE CORRECT API CALL ---
        viewModelScope.launch {
            try {
                val token = dataStoreRepository.getString(USER_TOKEN_KEY).toString()
                val authHeader = if (token.isNotBlank() && USER_LOGIN_STATUS) "Bearer $token" else ""

                // This 'when' block now handles all cases cleanly.
                when {
                    // Case 1: The user is LIKING or DISLIKING something for the first time (or switching).
                    (newStatus == LikeStatus.LIKED || newStatus == LikeStatus.DISLIKED) -> {
                        val apiAction = if (newStatus == LikeStatus.LIKED) "LIKE" else "DISLIKE"
                        Timber.d("Calling saveUserInteraction with type: %s", apiAction)
                        repository.saveUserInteraction(
                            UserInteractionRequest(productId = productId, type = apiAction),
                            auth = authHeader
                        )
                    }

                    // Case 2: The user is un-doing a previous LIKE.
                    (newStatus == LikeStatus.NEUTRAL && currentStatus == LikeStatus.LIKED) -> {
                        Timber.d("Calling removeUserInteraction with type: LIKE")
                        repository.removeUserInteraction(
                            UserInteractionRequest(productId = productId, type = "LIKE"), // The type to remove is "LIKE"
                            auth = authHeader
                        )
                    }

                    // Case 3: The user is un-doing a previous DISLIKE.
                    (newStatus == LikeStatus.NEUTRAL && currentStatus == LikeStatus.DISLIKED) -> {
                        Timber.d("Calling removeUserInteraction with type: DISLIKE")
                        repository.removeUserInteraction(
                            UserInteractionRequest(productId = productId, type = "DISLIKE"), // The type to remove is "DISLIKE"
                            auth = authHeader
                        )
                    }
                }
            } catch (e: Exception) {
                // If any API call fails, revert the UI to the original state to keep it consistent.
                _likeStatus.value = currentStatus
                Timber.e(e, "Failed to update like/dislike status.")
                // Here you could also trigger a Snackbar to show an error message to the user.
            }
        }
    }


    fun onBookmarkClicked(productId: Int) {
        val currentBookmarkStatus = _isBookmarked.value
        val newBookmarkStatus = !currentBookmarkStatus

        // Optimistic UI Update: Change the icon immediately
        _isBookmarked.value = newBookmarkStatus

        viewModelScope.launch {
            try {
                val token = dataStoreRepository.getString(USER_TOKEN_KEY).orEmpty()
                val authHeader = if (token.isNotBlank()) "Bearer $token" else ""

                if (newBookmarkStatus) {
                    // Adding a bookmark
                    repository.saveUserInteraction(UserInteractionRequest(productId, "BOOKMARK"), authHeader)
                } else {
                    // Removing a bookmark
                    repository.removeUserInteraction(UserInteractionRequest(productId, "BOOKMARK"), authHeader)
                }
            } catch (e: Exception) {
                // If API call fails, revert the UI to the original state
                _isBookmarked.value = currentBookmarkStatus
                Timber.e(e, "Failed to update bookmark status.")
                // Here you could also trigger a Snackbar to show an error message
            }
        }
    }















    fun saveUserInteraction(
        userInteractionRequest: UserInteractionRequest,
        auth: String = "",

        ) {

        Timber.d("user interaction is called")






        viewModelScope.launch {


            val result = repository.saveUserInteraction(userInteractionRequest, auth)








            when (result) {
                is NetworkResult.Error -> {


                }

                is NetworkResult.Loading -> TODO()
                is NetworkResult.Success -> {


                    //val oldLikeState = _userInteractionState.value.isLikeClicked
                  //  val oldDisLikeState = _userInteractionState.value.isDislikeClicked
                //    val oldBookmarkState = _userInteractionState.value.isBookmarked



                    _userInteractionState.update { state ->
                        state.copy(
                          //  isBookmarked = result.data?.data?.bookmarked!!,
                           // isDislikeClicked = result.data.data.disliked!!,
                           // isLikeClicked = result.data.data.liked!!,
                          //  isLikeSelected = !_userInteractionState.value.isLikeSelected,
                          //  isDislikeSelected = !_userInteractionState.value.isDislikeSelected
                        )
                    }
                    _isBookmarked.value = result.data?.data?.bookmarked!!


                }
            }






            _userInteraction.value = result


        }


    }


    fun removeUserInteraction(userInteractionRequest: UserInteractionRequest, auth: String) {
        viewModelScope.launch {

            val result1 = repository.removeUserInteraction(
                userInteractionRequest = UserInteractionRequest(12965, type = "BOOKMARK"),
                auth = auth


            )

            val result = repository.removeUserInteraction(userInteractionRequest, auth)
            when (result) {
                is NetworkResult.Error -> TODO()
                is NetworkResult.Loading -> TODO()
                is NetworkResult.Success -> {

                    _userInteractionState.update { state ->
                        state.copy(
                            isBookmarked = result.data?.data?.bookmarked!!,
                           // isDislikeClicked = result.data.data.disliked!!,
                          //  isLikeClicked = result.data.data.liked!!,
                         //   isLikeSelected = !_userInteractionState.value.isLikeSelected,
                          //  isDislikeSelected = !_userInteractionState.value.isDislikeSelected
                        )
                    }


                }
            }





            Timber.d("result is ${result.data.toString()}")
            Timber.d(auth)


            _userInteraction.value = result
            _isBookmarked.value = result.data?.data?.bookmarked!!


        }


    }


    // Fetch related movies
    fun getRelatedMovies(tags: String) {
        Timber.d(
            "Fetching related movies. Product ID: , Tags: $tags"
        )
        viewModelScope.launch {
            _relatedMovies.value = NetworkResult.Loading()
            Timber.d("Related movies loading state set.")

            val result = repository.fetchRelatedMovies(tags)
            _relatedMovies.value = result

            when (result) {
                is NetworkResult.Success -> {
                    Timber.d(
                        "Related movies fetched successfully: ${result.data}"
                    )
                }

                is NetworkResult.Error -> {
                    Timber.e(
                        "Error fetching related movies: ${result.message}"
                    )
                }

                is NetworkResult.Loading -> {
                    Timber.d("Related movies are still loading.")
                }
            }
        }
    }


    fun getRelatedMovies(tags: List<String>) {
        Timber.d(
            "Fetching related movies. Product ID: , Tags: $tags"
        )
        viewModelScope.launch {
            _relatedMovies.value = NetworkResult.Loading()
            Timber.d("Related movies loading state set.")

            val result = repository.fetchRelatedMovies(tags)
            _relatedMovies.value = result

            when (result) {
                is NetworkResult.Success -> {
                    Timber.d(
                        "Related movies fetched successfully: ${result.data}"


                    )
                    result.data?.movieInfo?.items?.forEach {
                        Timber.d(
                            "Related movies fetched successfully: ${it?.id}"


                        )

                    }


                }

                is NetworkResult.Error -> {
                    Timber.e(
                        "Error fetching related movies: ${result.message}"
                    )
                }

                is NetworkResult.Loading -> {
                    Timber.d("Related movies are still loading.")
                }
            }
        }
    }


    fun getSeriesEpisodes(seriesId: Int) {

        viewModelScope.launch {
            Timber.d("product id is$seriesId")
            //  seriesListBySize.emit(repository.getSeriesProductBysize())
            _episodes.value = NetworkResult.Loading()

            val result = repository.getSeriesEpisodes(seriesId)
            // result.data.movieInfo.items.get(0).id

            Timber.d("total episodes" + result.data?.movieInfo?.total.toString())
            // Timber.d("total episodes"+result.data.movieInfo.i)

            result.data?.movieInfo?.items?.forEach { movie ->
                Timber.d("series..." + movie?.name.toString())


            }



            _episodes.value = result

        }
    }


    fun getSeriesEpisodes2(seriesId: Int, seriesNum: Int) {
        viewModelScope.launch {
            try {
                Timber.d("Product ID is $seriesId")
                _episodes.value = NetworkResult.Loading()

                // First API call to get series episodes
                val result = repository.getSeriesEpisodes(seriesId)

                Timber.d("Total episodes: ${result.data?.movieInfo?.total}")

                // Extract the ID from the first result

                val firstItemId = result.data?.movieInfo?.items?.get(seriesNum)?.id
                if (firstItemId == null) {
                    Timber.e("No items found in series")
                    _episodes.value = NetworkResult.Error("No items found in series")
                    return@launch
                }

                Timber.d("First item ID: $firstItemId")

                // Second API call using the extracted ID
                val movieResult = repository.getSeriesEpisodes(firstItemId)
                Timber.d("Movie result retrieved successfully")


                // Process the result as needed
                movieResult.data?.movieInfo?.items?.forEach { movie ->
                    Timber.d("Movie: ${movie?.name}")
                }

                // Set the result of the second API call to the state
                _episodes.value = movieResult
            } catch (e: Exception) {
                Timber.e("Error: ${e.message}")
                _episodes.value = NetworkResult.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun getSeriesEpisodes3(seriesId: Int) {
        viewModelScope.launch {
            try {
                Timber.d("Product ID is $seriesId")
                _episodes.value = NetworkResult.Loading()

                // First API call to fetch the initial series details
                val result = repository.getSeriesEpisodes(seriesId)
                val items = result.data?.movieInfo?.items

                if (items.isNullOrEmpty()) {
                    Timber.e("No items found in series")
                    _episodes.value = NetworkResult.Error("No items found in series")
                    return@launch
                }

                Timber.d("Total episodes: ${result.data.movieInfo.total}")

                // Process each item and fetch MovieResult details
                val allMovieResults = items.mapNotNull { item ->
                    val itemId = item?.id
                    if (itemId != null) {
                        try {
                            Timber.d("Fetching details for item ID: $itemId")
                            repository.getSeriesEpisodes(itemId) // API call returning single MovieResult
                        } catch (e: Exception) {
                            Timber.e("Error fetching details for item ID: $itemId, ${e.message}")
                            null // Skip failed API calls
                        }
                    } else {
                        null // Skip items with null IDs
                    }
                }

                // Update state with the list of MovieResult objects
                // _relatedSeries.value = NetworkResult.Success(allMovieResults)

            } catch (e: Exception) {
                Timber.e("Error: ${e.message}")
                _episodes.value = NetworkResult.Error(e.message ?: "Unknown error")
            }
        }
    }


    fun getSeriesLastSessionEpisodes(productId: Int) {
        viewModelScope.launch {

            _lastSessionepisodes.value = NetworkResult.Loading()

            val result = repository.getSeriesEpisodes(productId)
            val totalItemSize = result.data?.movieInfo?.items?.size ?: 1

            val item = result.data?.movieInfo?.items?.get(totalItemSize - 1)
            val relatedId = item?.id

            if (relatedId != null) {

                val data = repository.getSeriesEpisodes(relatedId)
                if (data.code == 403) {
                    _lastSessionepisodes.value = NetworkResult.Error(data.message.toString())
                    return@launch

                }
                data.data?.movieInfo?.items?.forEach {
                    Timber.d("Session ${it?.name.toString()}")
                }

                _lastSessionepisodes.value = NetworkResult.Success(data.data)


            }


        }


    }


    fun getSeriesEpisodes4(seriesId: Int, seriesNum: Int) {
        viewModelScope.launch {
            try {
                Timber.d("Product ID is $seriesId")
                _episodes1.value = NetworkResult.Loading()

                // First API call to get series episodes
                val result = repository.getSeriesEpisodes(seriesId)
                val totalItemSize = result.data?.movieInfo?.items?.size ?: 1







                Timber.d("Total episodes: ${result.data?.movieInfo?.total}")

                Timber.d("series is: ${seriesId} series num ${seriesNum}")


                // Extract the session ID
                val firstItemId = result.data?.movieInfo?.items?.getOrNull(seriesNum)?.id
                if (firstItemId == null) {
                    Timber.e("No items found in series")
                    _episodes1.value = NetworkResult.Error("No items found in series")
                    return@launch
                }

                Timber.d("First item ID: $firstItemId")

                // Second API call to get episodes
                val movieResult = repository.getSeriesEpisodes(firstItemId)
                val currentEpisodes =
                    Timber.d("Movie result retrieved successfully")

                val episodeList = movieResult.data?.movieInfo?.items?.filterNotNull().orEmpty()


                // ✅ Store only the list of episodes, not the whole response
                _episodes1.value = NetworkResult.Success(episodeList)


            } catch (e: Exception) {
                Timber.e("Error: ${e.message}")
                _episodes1.value = NetworkResult.Error(e.message ?: "Unknown error")
            }
        }
    }


    fun getSeriesEpisodes5(seriesId: Int, sessionNum: Int) {
        viewModelScope.launch {
            try {
                Timber.d("Product ID is $seriesId")
                _episodes1.value = NetworkResult.Loading()

                // First API call to get series episodes
                val result = repository.getSeriesEpisodes(seriesId)
                val totalItemSize = result.data?.movieInfo?.items?.size ?: 1


                val item = result.data?.movieInfo?.items?.get(sessionNum)
                val relatedId = item?.id

                val data = repository.getSeriesEpisodes(relatedId!!)










                Timber.d("Total episodes: ${result.data?.movieInfo?.total}")

                //  Timber.d("series is: ${seriesId} series num ${seriesNum}")


                // Extract the session ID
                // val firstItemId = result.data?.movieInfo?.items?.getOrNull(seriesNum)?.id
                if (relatedId == null) {
                    Timber.e("No items found in series")
                    _episodes1.value = NetworkResult.Error("No items found in series")
                    return@launch
                }

                Timber.d("First item ID: $relatedId")

                // Second API call to get episodes
                val movieResult = repository.getSeriesEpisodes(relatedId)
                val currentEpisodes =
                    Timber.d("Movie result retrieved successfully")

                //   val episodeList = movieResult.data?.movieInfo?.items?.filterNotNull().orEmpty()


                // ✅ Store only the list of episodes, not the whole response
                //   _episodes1.value = NetworkResult.Success(episodeList)
                _lastSessionepisodes.value = NetworkResult.Success(movieResult.data)


            } catch (e: Exception) {
                Timber.e("Error: ${e.message}")
                _episodes1.value = NetworkResult.Error(e.message ?: "Unknown error")
            }
        }
    }


    fun getSeriesFirtsEpisodes1(seriesId: Int, seriesNum: Int) {
        viewModelScope.launch {
            try {
                Timber.d("Product ID is $seriesId")
                _firstEpisode.value = NetworkResult.Loading()

                // First API call to get series episodes
                val result = repository.getSeriesEpisodes(seriesId)
                Timber.d("Total episodes: ${result.data?.movieInfo?.total}")

                Timber.d("series is: ${seriesId} series num ${seriesNum}")


                // Extract the session ID
                val firstItemId = result.data?.movieInfo?.items?.getOrNull(seriesNum)?.id
                if (firstItemId == null) {
                    Timber.e("No items found in series")
                    _firstEpisode.value = NetworkResult.Error("No items found in series")
                    return@launch
                }

                Timber.d("First item ID: $firstItemId")

                // Second API call to get episodes
                val movieResult = repository.getSeriesEpisodes(firstItemId)
                Timber.d("Movie result retrieved successfully")

                val firstEpisodeData = movieResult.data?.movieInfo?.items?.filterNotNull().orEmpty()


                // ✅ Store only the list of episodes, not the whole response
                val episodeId = firstEpisodeData[0].id
                Timber.d(_firstEpisode.value.data.toString())
                Timber.d(USER_TOKEN_KEY)


                val episodeResult = repository.getProductDetails(episodeId!!, "Bearer $USER_TOKEN")
                _firstEpisode.value = episodeResult


            } catch (e: Exception) {
                Timber.e("Error: ${e.message}")
                _firstEpisode.value = NetworkResult.Error(e.message ?: "Unknown error")
            }
        }
    }


    fun showUserReportDialog() {

        _userInteractionState.value = _userInteractionState.value.copy(showUserReportDialog = true)


    }

    fun hideUserReportDialog() {
        if (!_userInteractionState.value.isSubmittingReport)

            _userInteractionState.update {
                it.copy(showUserReportDialog = false)


            }

    }


    fun updateUserReportText(reportText: String) {
        _userInteractionState.update {
            it.copy(reportText = reportText)

        }


    }

    fun submitUserReport(productId: Int, reportText: String) {

        val report = UserViolation(productId, type = "PRODUCT", reason = reportText)

        sendUserReport(report)



        Log.d("report", "user report is called ${productId}")
        Log.d("report", "user report is called  ${_userInteractionState.value.reportTextResult}")

        Timber.tag("report").d("product id is$productId")
        Timber.tag("report").d("user report is ${_userInteractionState.value.reportTextResult}")


    }


    fun getSeriesFirstEpisode(seriesId: Int, seriesNum: Int) {
        viewModelScope.launch {
            try {
                Timber.d("Product ID is $seriesId")

                // ✅ Show loading state
                _firstEpisode.value = NetworkResult.Loading()

                // 🔹 First API call (async)
                val seriesResultDeferred = async { repository.getSeriesEpisodes(seriesId) }
                val result = seriesResultDeferred.await()
                Timber.d("Total episodes: ${result.data?.movieInfo?.total}")

                // Extract session ID
                val firstItemId = result.data?.movieInfo?.items?.getOrNull(seriesNum)?.id
                if (firstItemId == null) {
                    Timber.e("No items found in series")
                    _firstEpisode.value = NetworkResult.Error("No items found in series")
                    return@launch
                }

                // 🔹 Second API call (async)
                val movieResultDeferred = async { repository.getSeriesEpisodes(firstItemId) }
                val movieResult = movieResultDeferred.await()
                Timber.d("Movie result retrieved successfully")

                val firstEpisodeData = movieResult.data?.movieInfo?.items?.filterNotNull().orEmpty()
                if (firstEpisodeData.isEmpty()) {
                    Timber.e("No episodes found")
                    _firstEpisode.value = NetworkResult.Error("No episodes found")
                    return@launch
                }

                val episodeId = firstEpisodeData[0].id
                Timber.d("Episode ID: $episodeId")

                // 🔹 Third API call (async)
                val episodeResultDeferred = async {
                    repository.getProductDetails(episodeId!!, "Bearer $USER_TOKEN")
                }
                val episodeResult = episodeResultDeferred.await()

                // ✅ Store final result (Success state)
                _firstEpisode.value = episodeResult

            } catch (e: Exception) {
                Timber.e("Error: ${e.message}")
                _firstEpisode.value = NetworkResult.Error(e.message ?: "Unknown error")
            }
        }
    }
}


/* // Fetch related movies
 fun getRelatedMovies(productId: Int, tags: String = "") {
     viewModelScope.launch {
         _relatedMovies.value = NetworkResult.Loading()
         _relatedMovies.value = repository.fetchRelatedMovies(productId, tags)
     }
 }
}*/
