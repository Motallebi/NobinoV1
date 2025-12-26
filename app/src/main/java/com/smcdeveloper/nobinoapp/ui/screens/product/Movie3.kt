package com.smcdeveloper.nobinoapp.ui.screens.product



import android.util.Log
import androidx.compose.animation.core.copy
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.smcdeveloper.nobinoapp.data.model.home.HomeScreenSection
import com.smcdeveloper.nobinoapp.data.model.specialSerriesBanner
import com.smcdeveloper.nobinoapp.data.model.specialSerriesProduct
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRow
import com.smcdeveloper.nobinoapp.ui.component.ShimmerMovieRowPlaceholder
import com.smcdeveloper.nobinoapp.ui.screens.home.HomeBannerSlider
import com.smcdeveloper.nobinoapp.ui.screens.home.ShowError
import com.smcdeveloper.nobinoapp.ui.screens.home.ShowLoading
import com.smcdeveloper.nobinoapp.ui.screens.home.SliderByMoveTag
import com.smcdeveloper.nobinoapp.util.Constants.IMAGE_BASE_URL
import com.smcdeveloper.nobinoapp.viewmodel.HomeViewModel
import com.smcdeveloper.nobinoapp.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MovieScreenHomeOrginal(
    viewModel: HomeViewModel,
    navController: NavHostController,
    tags:List<Int>,
    onBannerItemClick: (link: String) -> Unit




)
{
    val sliderState by viewModel.slider2.collectAsState()
   val movieDataState by viewModel.movieDisplayData2.collectAsState()
    val homeScreenState by viewModel.homeScreenState.collectAsState()

    val productState by viewModel.product.collectAsState()
    val relatedProductsState by viewModel.relatedProducts.collectAsState()
    val bannerData by viewModel.bannerData.collectAsState()
  //  var showErrorDialog by remember { mutableStateOf(false) }



    val refreshScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val onRefresh = {
        isRefreshing = true
        refreshScope.launch {
            viewModel.fetchAllMovieData(tags)
            viewModel.resetBackground()
            isRefreshing=false

        }
    }
  //  val refreshState = rememberPullToRefreshState()



Log.d("MovieScreenHome", "MovieScreenHome Banner Category: ${homeScreenState.productCategory}")



















    LaunchedEffect(Unit) {
        //viewModel.fetchAllDataforKids(tags)
        viewModel.fetchAllMovieSection(tags)
        viewModel.fetchSpecialBannerData()



        viewModel.resetBackground()
    }

    LaunchedEffect(homeScreenState) {
        if (homeScreenState.productId != 0 && homeScreenState.productCategory.isNotBlank()) {



            if (homeScreenState.productCategory != "SERIES") {
                Log.d("MovieScreenHome", "navigation: ${homeScreenState.productCategory}")



                navController.navigate(
                    Screen.ProductDetails.withArgs(
                        homeScreenState.productId


                    )
                )


            } else  {


                navController.navigate(
                    Screen.SeriesDetailScreen.withArgs(
                        homeScreenState.productId
                    )

                )


            }


        }

        viewModel.onNavigationHandled()












    }






    // GetSlider()

     /* Box(
          modifier = Modifier
              .pullToRefresh(
                  isRefreshing=isRefreshing,
                  state = refreshState,
                  onRefresh = {
                      Log.d("MovieScreenHome", "MovieScreenHome: $isRefreshing")
                      isRefreshing=true
                      refreshScope.launch {
                          viewModel.fetchAllMovieData(tags)
                          viewModel.resetBackground()
                          isRefreshing=false

                      }



                  }



              )
              .fillMaxSize(),
           //   .background(Color.White),
          contentAlignment = Alignment.Center
      )
      {}
*/

    /*  PullToRefreshBox(
          isRefreshing = isRefreshing,
         // state = refreshState,
          onRefresh =
          {
              Log.d("MovieScreenHome", "MovieScreenHome: $isRefreshing")
              isRefreshing = true
              refreshScope.launch {
                  Log.d("MovieScreenHome", "MovieScreenHome: $isRefreshing")
                  viewModel.fetchAllMovieData(tags)
                  viewModel.resetBackground()
                  isRefreshing = false

              }
          },
          modifier = Modifier.fillMaxSize(),
         contentAlignment = Alignment.Center



      )*/














          LazyColumn(
              modifier = Modifier
                  .fillMaxSize()
                  .padding(vertical = 20.dp),
              //.background(Color.DarkGray)
              //   verticalArrangement = Arrangement.Center,
              //  horizontalAlignment = Alignment.CenterHorizontally,

              //  padding(horizontal = 30.dp),
              //  contentPadding = PaddingValues(10.dp)

          )
          {


              Log.d("TAG",
                  "Slider State: ${sliderState.toString()} " +
                          "Movie Data State: ${movieDataState.toString()} " +
                          "Product State: ${productState.toString()} " +
                          "Related Products State: ${relatedProductsState.toString()}"


              )






              when {
                  // Show loading state if either slider or movies are still loading
                          sliderState is NetworkResult.Loading ||
                        //  movieDataState is NetworkResult.Loading ||
                        //  productState is NetworkResult.Loading ||
                               //   relatedProductsState is NetworkResult.Loading
                          bannerData is NetworkResult.Loading
                          ->

                              {




                      item {
                         // ShowLoading()
                      }
                  }


                  // Show error state if either request fails
                          sliderState is NetworkResult.Error ||
                          movieDataState is NetworkResult.Error ||
                          productState is NetworkResult.Error ||
                          bannerData is NetworkResult.Error ||
                          relatedProductsState is NetworkResult.Error -> {


                      item {


                         ShowError(
                             sliderState.code?:0,





                         )
                      }
                  }

                  // Show UI when both slider and movie data are ready
                  sliderState is NetworkResult.Success &&
                          movieDataState is NetworkResult.Success &&
                          productState is NetworkResult.Success &&
                          bannerData is NetworkResult.Success &&
                          relatedProductsState is NetworkResult.Success -> {

                      val productState = (productState as NetworkResult.Success).data


                     val sliderData = (sliderState as NetworkResult.Success).data?.sliderData
                      val productData = (bannerData as NetworkResult.Success).data?.data
                      val bannerData = (bannerData as NetworkResult.Success).data?.data
                      Log.d("ProductViewModel", "MovieScreenHome: $productData")




                      val movies = (movieDataState as NetworkResult.Success).data ?: emptyList()

                      val relatedProducts =

                          if (relatedProductsState.message!="AGE" ) {
                              (relatedProductsState as NetworkResult.Success).data?.movieInfo?.items

                          }
                      else{

                          emptyList()
                      }







                      // Show the slider only once

                     /*item {
                         Log.d("ProductViewModel", "product size: ${productData?.size}")

                         LazyRow() {
                             items(productData!!.size)
                             { index->

                               //  Text(productData[index].id.toString())



                             }




                         }





                     }
*/


                      item {



                          if (productState != null) {

                              // AnimatedImageSlider(sliderData)
                              HomeBannerSlider (
                                  modifier = Modifier.clickable{













                                  }

                                  ,
                                  sliderList = bannerData,
                                 navController = navController,
                                 // isClickble = true,
                                onItemClick = onBannerItemClick


                              )


                          }

                       /*   SpecialSlider(
                              sliderList = productData,
                              navController = navController,


                          )*/























                      }





















                      // Show movies after the slider
                      movies.forEachIndexed { index, displayData ->
                          val data = displayData.movieCat

                          item {

                            //  ShowSectionHeader(navController = navController)



                              Row(
                                  modifier = Modifier
                                      .fillMaxWidth()
                                      //   .background(Color.Red)
                                     .padding(start = 5.dp),
                                  verticalAlignment = Alignment.CenterVertically,
                                  //   horizontalArrangement = Arrangement.Center

                              )


                              {
                                  // Text("test")
                               /*   NobinoSpecialRow(
                                      displayData.movieCat.title.toString(),
                                      navController = navController,
                                      displayData.movieCat,

                                      category = "",
                                      categoryName = displayData.movieCat.title.toString(),
                                      // modifier = Modifier
                                      //modifier = Modifier.padding(horizontal = 10.dp)
                                      // .fillMaxWidth()
                                  )*/


                              }


                          }


                          if (index == 3 && relatedProducts!!.isNotEmpty()) {


                              val size = relatedProducts.size
                             val lastTwoProducts= relatedProducts.takeLast(2)
                              val specialProductImages :List<String> = lastTwoProducts.map {product->
                                  product?.images?.firstOrNull{it?.imageType == "POSTER"}
                                      ?.src ?: ""



                              }
                              // 3. Safely get the product IDs and image paths for your `specialSerriesProduct` list.
                              val product1 = lastTwoProducts.getOrNull(0)
                              val product2 = lastTwoProducts.getOrNull(1)
                              val imagePath1 = specialProductImages.getOrNull(0) ?: ""
                              val imagePath2 = specialProductImages.getOrNull(1) ?: ""


                             val imagepath: String =  relatedProducts.get(size-1)?.images?.filter {
                                  it?.imageType == "POSTER"
                              }?.map {
                                  it?.src.toString()
                              }.toString()

                              val specialproducs = listOf(
                                  specialSerriesProduct(
                                      productImagesPath =imagePath1   ,
                                      productId = product1?.id.toString(),
                                      productTitle = product1?.name.toString()

                                  ),
                                  specialSerriesProduct(
                                      productImagesPath =   imagePath2,
                                      productId = product2?.id.toString(),
                                      productTitle = product2?.name.toString()

                                  )
                              )


                                val specialBanner = productState?.bannerData?.get(0)?.imagePath.toString()















                              item {

                                  //  val lazyListState = rememberLazyListState()


                                  /*
                                LazyRow(
                                  //  state = lazyListState,

                                    modifier = Modifier.fillMaxWidth()
                                        .padding(16.dp),
                                    contentPadding = PaddingValues(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)


                                )*/



                                //  NobinoSectionSlider3(displayData.movieItems, navController)











                                  //SliderItemByTags(displayData.movieItems,navController)
                                 // SliderByMoveTag(items = data , navController = navController)

                                //  MovieSection(index+1, navController, viewModel)
                                //  MovieSection(1, navController, viewModel)











                                  /* itemsIndexed(

                                        displayData.movieItems,


                                    )*/

                                  /* {

                                     index, datamovie ->





                                        datamovie?.let {
                                           SliderItemByTags(it,navController)
                                          //




                                        }
                                    }*/

                              }



                              val banner = specialSerriesBanner(
                                  products = specialproducs,
                                  mainBannerImagePath = specialBanner,

                                  numberOfImages = size)












                              item { SpecialRow(banner) {productId->

                                  navController.navigate(
                                      Screen.ProductDetails.withArgs(
                                          productId.toString()
                                      )
                                  )


                              }




                              }


                          }


                          // LazyRow for movie items
                          if (index != 3) {
                              item {
                                 /* NobinoSectionSlider3(
                                      movieList = displayData.movieItems,
                                      navController = navController,


                                      )*/

                                //  SliderByMoveTag(items = data , navController = navController)
                               //   MovieSection(index+1, navController, viewModel)



                              }

                          }

                          if(index==4)
                          {
                              item{

                                //  BannerSection(1, navController, viewModel)

                              }







                          }


                          if(index==6)
                          {
                              item{

                                //  BannerSection(2, navController, viewModel)

                              }







                          }



                          /*  item {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(16.dp),
                                contentPadding = PaddingValues(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)


                            ) {
                                items(displayData.movieItems) { datamovie ->



                                    datamovie?.let {
                                        SliderItemByTags(it,navController)
                                    }
                                }
                            }
                        }*/
                      }
                  }
              }
          }






@Composable
fun SwipeRefreshSection(viewModel: HomeViewModel)
{
    val refreshScope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }

    val refreshState = rememberPullRefreshState(refreshing = isRefreshing, onRefresh ={

         isRefreshing=true
         refreshScope.launch {
            viewModel.fetchAllMovieData(tags)
            viewModel.resetBackground()

        }










    })






}







}


@Composable
fun MovieScreenHome2(
    viewModel: MainViewModel,
    navController: NavHostController,
    tags:List<Int>,
    onBannerItemClick: (link: String) -> Unit




)

{
    LazyColumn() {

        item {
            MainSlider(navController, viewModel)



        }

        item{
            MovieSection(1, navController, viewModel)

        }

        item{
            MovieSection(2, navController, viewModel)

        }

        item{
            MovieSection(3, navController, viewModel)

        }


        item{
            MovieSection(4, navController, viewModel)

        }



        item{

            MovieSection(5, navController, viewModel)


        }


        item{

            MovieSection(6, navController, viewModel)


        }

        item {

            BannerSection(1, navController, viewModel)







        }

        item{

            MovieSection(7, navController, viewModel)


        }
        item{

            MovieSection(8, navController, viewModel)


        }

        item {

            BannerSection(2, navController, viewModel)








        }


        item{

            MovieSection(9, navController, viewModel)


        }























    }










}

@Composable
fun MovieScreenHome(
    viewModel: MainViewModel,
    navController: NavHostController,
    tags:List<Int>,
    onBannerItemClick: (link: String) -> Unit
) {
    // Build the screen layout once when the screen appears.
    LaunchedEffect(key1 = Unit) {
        viewModel.buildHomeScreenLayout()
    }

    val screenLayout by viewModel.screenLayout.collectAsState()

     LazyColumn() {
            items(
                screenLayout,
                key = { it.id } ,
                contentType = { it::class.java.simpleName }





            )
            { section ->
                // Use a 'when' block to render the correct stateful composable for each section type
                when (section) {
                    is HomeScreenSection.MainBanner -> {
                        // This composable will internally call viewModel.fetchMainBannerSliderData()
                        MainSlider(navController, viewModel)
                    }
                    is HomeScreenSection.MovieRow -> {
                        // This composable will internally call fetchSectionName & fetchSectionMovies
                        MovieSection(tagId = section.tagId, navController = navController, viewModel = viewModel)
                    }
                    is HomeScreenSection.StaticBanner -> {
                        // This composable will internally call viewModel.getBigDelimiter()
                        BannerSection(delimiterId = section.delimiterId, navController = navController, viewModel = viewModel)
                    }
                    is HomeScreenSection.SpecialSeriesSection->
                    {

                        SpecialSeriesSection(navController = navController, viewModel = viewModel)









                    }

                }
            }










     }



}



















// IN: Movie3.kt

@Composable
fun MovieSection(
    tagId: Int, // It receives the ID it needs to fetch
    navController: NavHostController,
    viewModel: MainViewModel // Receive the shared ViewModel
) {
    // --- 1. TRIGGER DATA FETCH ---
    // This LaunchedEffect triggers the data fetching for THIS section's title AND movies.
    LaunchedEffect(key1 = tagId) {
        viewModel.fetchSectionNameBySectionId(tagId)
        viewModel.fetchSectionMoviesByTagID(tagId)
    }

    // --- 2. COLLECT ONLY THE STATE YOU NEED ---
    // Use `collectAsState` on flows that are specific to this section if possible.
    // Since your ViewModel holds maps, we collect the maps...
    val movieState by remember(tagId) { viewModel.getSectionState(tagId) }
        .collectAsState(initial = NetworkResult.Loading())

    val titleState by remember(tagId) { viewModel.getTitleState(tagId) }
        .collectAsState(initial = NetworkResult.Loading())

    // ...and then derive the specific state for this section.


    // --- 3. RENDER UI BASED ON STATE ---
    // Only show the title and content when the title has successfully loaded.
    if (titleState is NetworkResult.Success) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // A. The Section Header
            titleState.data?.movieCat?.let { movieCat ->
                NobinoSpecialRow(
                    movieCat = movieCat,
                    title = movieCat.title.orEmpty(),
                    navController = navController,
                    categoryName = titleState.data!!.movieCat.title.toString(),
                    category = ""
                    // Pass the whole data object
                    // ... other parameters for NobinoSpecialRow
                )
            }

            // B. The Movie Slider (with its own loading/success state)
            when (movieState) {
                is NetworkResult.Loading, null -> {
                    // While loading movies, show the shimmer placeholder.
                    ShimmerMovieRowPlaceholder()
                }
                is NetworkResult.Error -> {
                    // On error, show a message for just this row.
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("Failed to load this section.", color = Color.Gray)
                    }
                }
                is NetworkResult.Success -> {
                    // On success, show the actual movie slider.
                    val movies = movieState.data ?: emptyList()
                    if (movies.isNotEmpty()) {
                        SliderByMoveTag(
                            items = movies,
                            navController = navController,
                          //  onItemClick = { /* Handle click */ }
                        )
                    }
                }
            }
        }
    } else {
        // While the title is loading, you can show a placeholder for the whole section.
        // This includes a placeholder for the title bar and the movie row.
        Column(modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)) {
            // Title placeholder
            Spacer(modifier = Modifier
                .height(30.dp)
                .fillMaxWidth(0.5f)
                .padding(start = 16.dp)
                .background(
                    Color.Gray.copy(0.2f)
                ))
            Spacer(modifier = Modifier.height(16.dp))
            // Movie row placeholder
            ShimmerMovieRowPlaceholder()
        }
    }
}












@Composable
fun MovieSection1(
    tagId: Int, // It receives the ID it needs to fetch
    navController: NavHostController,
    viewModel: HomeViewModel // Receive the shared ViewModel
) {
    // This triggers the data fetch for THIS section when it first appears
    LaunchedEffect(tagId) {
        viewModel.fetchSectionMoviesByTagID1(tagId)
        viewModel.fetchSectionNameBySectionId1(tagId)
    }

    // It collects the entire map from the ViewModel...
    val moviesByTagState = viewModel.moviesByTagId3.collectAsState()
    val sectionTitleState = viewModel.sectionTitles.collectAsState()

    // ...but it only cares about the state for its own tagId.
    val movieState = moviesByTagState.value[tagId]
    val titleState = sectionTitleState.value[tagId]


    // It decides what to show based on its own state
    when (movieState) {
        is NetworkResult.Loading, null -> {
            // While loading or before the first fetch, show the shimmer
            ShimmerMovieRowPlaceholder() // Assuming you have this from previous answers
        }

        is NetworkResult.Error -> {
            // On error, show an error message for just this row
            // (You can create a UI for this)
        }

        is NetworkResult.Success -> {
            // On success, show the actual movie slider
            val movies = movieState.data ?: emptyList()
            if (movies.isNotEmpty()) {


                SliderByMoveTag(
                    // Assuming you have this "dumb" composable
                    items = movies,
                    navController = navController,
                    // onItemClick = { /* You would pass a click handler from the parent */ }
                )
            }
        }
    }


      /*  NobinoSpecialRow(
            sectionTitleState.value.data?.movieCat?.title.toString(),
            navController = navController,
            sectionTitleState.value.data!!.movieCat,

            category = "",
            categoryName = sectionTitleState.value.data?.movieCat?.title.toString(),
            // modifier = Modifier
            //modifier = Modifier.padding(horizontal = 10.dp)
            // .fillMaxWidth()
        )*/


}




@Composable
fun BannerSection(
    delimiterId: Int, // It receives the ID it needs to fetch
    navController: NavHostController,
    viewModel: MainViewModel // Receive the shared ViewModel
) {
    // This triggers the data fetch for THIS section when it first appears
    LaunchedEffect(delimiterId) {
        viewModel.getBigDelimiter(delimiterId)
    }

    // It collects the entire map from the ViewModel...

    val bannerState by remember(delimiterId) { viewModel.getDelimiterBannerState(delimiterId) }
        .collectAsState(initial = NetworkResult.Loading())





    val delimiterState by viewModel.delimiterBanners.collectAsState()
   // val bannerState = delimiterState[delimiterId]

    // ...but it only cares about the state for its own tagId.
   // val movieState = delimiterState.value[]

    // It decides what to show based on its own state






    when ( bannerState) {
        is NetworkResult.Loading, null -> {
            // While loading or before the first fetch, show the shimmer
            //ShimmerMovieRowPlaceholder() // Assuming you have this from previous answers
        }
        is NetworkResult.Error -> {
            // On error, show an error message for just this row
            // (You can create a UI for this)
        }
        is NetworkResult.Success -> {
            // On success, show the actual movie slider
            val banner = bannerState.data?.imageData?.rightImagePath


            val imagePath =
                IMAGE_BASE_URL + banner
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable {


                        //  onEpisodeClicked(kidsBanner.data?.get(0)?.data!!.buttonLink!!)


                    }
                // .padding(horizontal = 16.dp)
                ,
                model = imagePath,
                contentDescription = null,
                contentScale = ContentScale.FillWidth


            )


        }













        }
    }

@Composable
fun MainSlider(

    navController: NavHostController,
    viewModel: MainViewModel

)

{
    LaunchedEffect(Unit) {

        viewModel.fetchMainBannerSliderData()



    }
    val sliderState by viewModel.getMainBannerState()
        .collectAsState(initial = NetworkResult.Loading())


    when(sliderState) {
        is NetworkResult.Loading -> {
            ShowLoading()
        }

        is NetworkResult.Error -> {
            ShowError(sliderState.code ?: 0)
        }

        is NetworkResult.Success -> {

            HomeBannerSlider (
                modifier = Modifier.clickable{













                }

                ,
                sliderList = sliderState.data?.data,
                navController = navController,
                // isClickble = true,
                onItemClick = {}


            )





        }


    }



}




@Composable
fun SpecialSeriesSection(
    navController: NavHostController,
    viewModel: MainViewModel) {
    // 1. Trigger the data fetch for this specific section when it appears
    LaunchedEffect(key1 = Unit) {
        viewModel.fetchSpecialSeriesData()
    }
    val specialSeriesState by viewModel.getSpecialSeriesState()
        .collectAsState(initial = NetworkResult.Loading())

    // 2. Collect the state for this section


    // 3. Render the UI based on the state
    when (val result = specialSeriesState) {
        is NetworkResult.Loading,  -> {
            // Show a shimmer placeholder for this specific section
          //  ShimmerForSpecialSeries() // You would create this shimmer composable
        }
        is NetworkResult.Error -> {
            // Optionally show an error message for just this section
            Text("Failed to load special series: ${result.message}", modifier = Modifier.padding(16.dp))
        }
        is NetworkResult.Success -> {
            // On success, show the actual banner UI
            result.data?.let { banner ->
                SpecialRow(banner) { productId ->
                    navController.navigate(Screen.ProductDetails.withArgs(productId))
                }
            }
        }
    }
}





