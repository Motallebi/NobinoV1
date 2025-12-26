package com.smcdeveloper.nobinoapp.ui.screens.product


import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil3.Image
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.data.model.prducts.KidsBannerPics
import com.smcdeveloper.nobinoapp.data.model.specialSerriesBanner

import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRow
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRowBySection2
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRowBySectionForKids
import com.smcdeveloper.nobinoapp.ui.component.ShimmerMovieRowPlaceholder
import com.smcdeveloper.nobinoapp.ui.screens.home.AnimatedImageSlider
import com.smcdeveloper.nobinoapp.ui.screens.home.NobinoSectionSlider3
import com.smcdeveloper.nobinoapp.ui.screens.home.SliderByMoveTag
import com.smcdeveloper.nobinoapp.ui.screens.home.SliderItemByTags
import com.smcdeveloper.nobinoapp.ui.screens.movie.MoviesBySection
import com.smcdeveloper.nobinoapp.ui.theme.kidsPageColor
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_14
import com.smcdeveloper.nobinoapp.util.AgeSelection
import com.smcdeveloper.nobinoapp.util.Constants.IMAGE_BASE_URL
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.HomeViewModel
import com.smcdeveloper.nobinoapp.viewmodel.KidsViewModel
import timber.log.Timber
import kotlin.concurrent.timer

@Composable
fun KidsMovieScreen(
    viewModel: KidsViewModel,
    navController: NavHostController,
    tags: List<Int>,
    onEpisodeClicked: (String) -> Unit,
    // onBannerClicked:(String)-> Unit


) {
    val sliderState by viewModel.slider2.collectAsState()
    val movieDataState by viewModel.movieDisplayData2.collectAsState()
    //  val delimiterState by viewModel.delimiter.collectAsState()
    val kidsBanner by viewModel.kidsBanner.collectAsState()
    val kidsBannerPics by viewModel.kidsBannerPics.collectAsState()
    val dataStoreViewModel: DataStoreViewModel = hiltViewModel()

    val ageRang by dataStoreViewModel.userProfileAgedFlow.collectAsState()
    val kidsScreenState by viewModel.kidsScreenState.collectAsState()

    Timber.tag("ageRang1").d("ageRang is $ageRang")
    Timber.d("ageRang is2 $ageRang")










    LaunchedEffect(true) {
        viewModel.fetchAllDataforKids(tags)
    }



    LaunchedEffect(kidsScreenState) {
        if (kidsScreenState.productId != 0 && kidsScreenState.productCategory.isNotBlank()) {


            if (kidsScreenState.productCategory != "SERIES") {
                Timber.tag("MovieScreenHome").d("navigation: ${kidsScreenState.productCategory}")



                navController.navigate(
                    Screen.ProductDetails.withArgs(
                        kidsScreenState.productId


                    )
                )


            } else {


                navController.navigate(
                    Screen.SeriesDetailScreen.withArgs(
                        kidsScreenState.productId
                    )

                )


            }


        }

        viewModel.onNavigationHandled()


    }


    // GetSlider()


    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.kidsPageColor)


    )
    {

        Image(
            painter = painterResource(id = R.drawable.kids), // Replace with your drawable
            contentDescription = "Background",
            contentScale = ContentScale.Crop, // Ensures it covers the entire screen
            modifier = Modifier.fillMaxSize()
        )


        LazyColumn(modifier = Modifier.fillMaxSize()) {
            when {
                // Show loading state if either slider or movies are still loading
                sliderState is NetworkResult.Loading ||
                        movieDataState is NetworkResult.Loading ||
                        kidsBanner is NetworkResult.Loading ||
                        kidsBannerPics is NetworkResult.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.Red


                            )
                        }
                    }
                }

                // Show error state if either request fails
                sliderState is NetworkResult.Error ||
                        movieDataState is NetworkResult.Error ||
                        kidsBanner is NetworkResult.Error ||
                        kidsBannerPics is NetworkResult.Error -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Failed to load data. Please try again.", color = Color.Red)
                        }
                    }
                }

                // Show UI when both slider and movie data are ready
                sliderState is NetworkResult.Success &&
                        movieDataState is NetworkResult.Success &&
                        kidsBanner is NetworkResult.Success &&
                        kidsBannerPics is NetworkResult.Success -> {

                    Log.d("slider", "movie3" + sliderState.data?.sliderData.toString())
                    //   Log.d("slider2","movie3"+delimiterState.data?.imageData?.leftImageLink)


                    val sliderData = (sliderState as NetworkResult.Success).data?.sliderData

                    val movies = (movieDataState as NetworkResult.Success).data ?: emptyList()

                    val banerPics = (kidsBannerPics as NetworkResult.Success).data
                    val ageRangesList = listOf(
                        "OVER2YEARS",
                        "OVER3YEARS",
                        "OVER10YEARS",
                        "OVER13YEARS",
                        "OVER15YEARS"
                    )


                    // val relatedProducts = (relatedProductsState as NetworkResult.Success).data?.movieInfo?.items ?: emptyList()

                    // Show the slider only once


                    item {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                            // .background(Color.Gray)


                        )
                        {

                            Image(
                                painter = painterResource(R.drawable.kids_banner),
                                contentDescription = "Background",
                                contentScale = ContentScale.Crop,// Ensures it covers the entire screen
                                modifier = Modifier.fillMaxWidth()


                                //modifier = Modifier.size(height = 166.dp,width = 320.dp)


                            )

                            Row()
                            {
                                Box(
                                    modifier = Modifier
                                        .weight(0.3f)

                                        .fillMaxHeight()

                                        .clickable {

                                            val ageRanges = listOf(ageRangesList[4])
                                            // val ageRangesString = ageRanges.joinToString(separator = ",")
                                            if (ageRang == AgeSelection.AGE_18_ABOVE.value
                                                ||
                                                ageRang == AgeSelection.AGE_15_18.value


                                            ) {
                                                navController.navigate(
                                                    Screen.KidsByAge.route + "/${(ageRangesList[4])}/3"

                                                )
                                                {
                                                    popUpTo(Screen.KidsByAge.route)
                                                    {
                                                        inclusive = true
                                                    }


                                                }
                                            }


                                        }
                                    //   .background(Color.Red)

                                )
                                {
                                    // Text("---")


                                }

                                Box(
                                    modifier = Modifier
                                        .weight(0.3f)
                                        .fillMaxHeight()
                                        .clickable {


                                            val ageRanges = listOf("OVER10YEARS", "OVER13YEARS")
                                            val ageRangesString =
                                                ageRanges.joinToString(separator = ",")
                                            if (ageRang != AgeSelection.AGE_3_10.value) {

                                                navController.navigate(
                                                    Screen.KidsByAge.route + "/$ageRangesString/2"

                                                )
                                                {
                                                    popUpTo(Screen.KidsByAge.route)
                                                    {
                                                        inclusive = true
                                                    }


                                                }
                                            }


                                        }
                                    //  .background(Color.Green)

                                )
                                {
                                    // Text("---")


                                }



                                Box(
                                    modifier = Modifier
                                        .weight(0.3f)
                                        .fillMaxHeight()
                                        .clickable {

                                            val ageRanges =
                                                listOf(ageRangesList[0], ageRangesList[1])
                                            val ageRangesString =
                                                ageRanges.joinToString(separator = ",")
                                            navController.navigate(
                                                Screen.KidsByAge.route + "/$ageRangesString/1"

                                            )
                                            {
                                                popUpTo(Screen.KidsByAge.route)
                                                {
                                                    inclusive = true
                                                }


                                            }


                                        }
                                    // .background(Color.Blue)

                                )
                                {
                                    // Text("---")


                                }


                            }


                            /*   Image(
                                   painter = painterResource(R.drawable.kids_banner_915,),
                                   contentDescription = "Background",
                                   contentScale = ContentScale.FillHeight, // Ensures it covers the entire screen

                                   modifier = Modifier.size(height = 166.dp,width = 320.dp)
                                       .fillMaxWidth()



                               )*/

                            /* Image(
                                 painter = painterResource(R.drawable.kids_banner_38,),
                                 contentDescription = "Background",
                                 contentScale = ContentScale.FillHeight, // Ensures it covers the entire screen
                                 modifier = Modifier.size(height = 166.dp,width = 320.dp)



                             )*/


                        }


                    }


                    // Show movies after the slider
                    movies.forEachIndexed { index, displayData ->
                        item {
                            displayData.movieCat.tags?.let {
                                NobinoSpecialRowBySectionForKids(
                                    displayData.movieCat.title.toString(),
                                    navController = navController,
                                    tags = it.filterNotNull(),
                                    category = ""


                                )
                            }

                          /*  SliderByMoveTag(
                                items = displayData.movieItems,
                                navController = navController
                            )*/
                            KidsMovieSection(index+12, navController, viewModel)
                            //  MoviesBySection(sectionsResult.data!![index], navController, viewModel)


                            //  TagHeader(tag = displayData.movieCat.title ?: "Unknown Category")
                        }

                        if (index == 3) {

                            item {


                                banerPics?.let {
                                    ImageGridScreen(
                                        it,
                                        onItemClicked = onEpisodeClicked


                                    )


                                }


                            }


                            /*
                                                        val size= relatedProducts.size

                                                        val images= listOf(
                                                            productState.data?.bannerData?.get(0)?.imagePath.toString(),

                                                            relatedProducts.get(size-1)?.images?.get(0)?.src.toString(),
                                                            relatedProducts.get(size-2)?.images?.get(0)?.src.toString(),

                                                            )*/


                            /*   item {
                                   *//*LazyRow(modifier = Modifier.fillMaxWidth()
                                    .padding(16.dp),
                                    contentPadding = PaddingValues(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)



                                ) *//*


                              //  NobinoSectionSlider3(displayData.movieItems,navController)
                                SliderByMoveTag(items = displayData.movieItems, navController = navController)





                                *//*{
                                    items(displayData.movieItems) { datamovie ->
                                        datamovie?.let {
                                            SliderItemByTags(it,navController)
                                        }
                                    }
                                }*//*
                            }*/


                            //  item { SpecialRow(images.toList()) }


                        }


                        if (index == 4) {


                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                    // .background(Color.Gray)


                                )
                                {
                                    val imagePath =
                                        IMAGE_BASE_URL + kidsBanner.data?.get(0)?.data?.rightImagePath.toString()
                                    AsyncImage(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clickable {


                                                onEpisodeClicked(kidsBanner.data?.get(0)?.data!!.buttonLink!!)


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


                        if (index == 6) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                    // .background(Color.Gray)


                                )

                                {

                                    val imagePath =
                                        IMAGE_BASE_URL + kidsBanner.data?.get(1)?.data?.rightImagePath.toString()
                                    AsyncImage(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clickable {

                                                onEpisodeClicked(kidsBanner.data?.get(1)?.data!!.buttonLink!!)
                                            },
                                        model = imagePath,
                                        contentDescription = null,
                                        contentScale = ContentScale.FillWidth


                                    )
                                }

                            }


                        }


                        // LazyRow for movie items

                    }
                }
            }
        }


    }


}







@Composable
fun KidsMovieSection(
    tagId: Int, // It receives the ID it needs to fetch
    navController: NavHostController,
    viewModel: KidsViewModel // Receive the shared ViewModel
) {
    // This triggers the data fetch for THIS section when it first appears
    LaunchedEffect(tagId) {
        viewModel.fetchSectionMoviesByTagID(tagId)
    }

    // It collects the entire map from the ViewModel...
    val moviesByTagState = viewModel.moviesByTagId.collectAsState()

    // ...but it only cares about the state for its own tagId.
    val movieState = moviesByTagState.value[tagId]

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
                SliderByMoveTag( // Assuming you have this "dumb" composable
                    items = movies,
                    navController = navController,
                    // onItemClick = { /* You would pass a click handler from the parent */ }
                )
            }
        }
    }
}

















@Composable
fun SpecialRow(
    banner: specialSerriesBanner,
    onEpisodeClicked: (String) -> Unit,


) {
    if (banner.numberOfImages < 3) return // Ensure at least 3 images are provided

    Column(
        modifier = Modifier
            .fillMaxWidth()
            //.padding(8.dp)
    )
    {
        // Large Image on Top
        Row(modifier = Modifier.fillMaxWidth()
            .padding(bottom = 16.dp)
        ){
        Image(
            painter = rememberAsyncImagePainter(model = IMAGE_BASE_URL + banner.mainBannerImagePath),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f) // Adjust as needed
                .padding(bottom = 4.dp)
        )
    }

        // Two Smaller Images Below in a Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        )
        {
            for (i in 0..1) {

                Column(
                    modifier = Modifier.weight(1f)
                       .padding(bottom =16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally


                )
                {
                    Image(
                        painter = rememberAsyncImagePainter(model = IMAGE_BASE_URL + banner.products[i].productImagesPath),
                        contentDescription = null,
                        modifier = Modifier
                            .weight(1f) // Equal width for both images
                            .aspectRatio(16f / 9f) // Same aspect ratio as the top image
                            .padding(4.dp)
                            .clickable {

                                onEpisodeClicked(banner.products[i].productId)


                            }
                    )
                    Spacer(modifier = Modifier.height(64.dp))
                      Text(banner.products[i].productTitle,
                          style = MaterialTheme.typography.nobinoVazir_14

                      )



                }
            }
        }
    }
}


@Composable
fun ImageCard1(imagePath: String, modifier: Modifier) {
    Card(
        modifier = modifier
            .aspectRatio(1.6f) // Keep aspect ratio for card shape
            .clip(RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(8.dp),
        // colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    )
    {
        AsyncImage(
            model = IMAGE_BASE_URL + imagePath,
            // painter = painterResource(id = imageRes),
            contentDescription = "Grid Image",


            )
    }
}


@Composable
fun ImageCard(
    imagePath: String,
    modifier: Modifier,
    // onEpisodeClicked:()-> Unit


) {


    AsyncImage(
        model = IMAGE_BASE_URL + imagePath,
        // painter = painterResource(id = imageRes),
        contentDescription = "Grid Image",

        contentScale = ContentScale.Crop,
        modifier = modifier.aspectRatio(1.6f)

    )

}


@Composable
fun ImageGridScreen(
    bannerPics: KidsBannerPics,
    onItemClicked: (String) -> Unit


) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFD1C5A1)) // Beige background
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    )
    {

        val size = bannerPics.bannerData?.size


        for (i in 1..size!! step 2) {
            Log.d("size", "i is $i")
            Log.d("size", "i+1 is ${i + 1}")
            Log.d("size", "i-1 is ${i - 1}")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            )

            {


                ImageCard(
                    bannerPics.bannerData[i - 1]?.imagePath.toString(),
                    Modifier
                        .weight(1f)
                        .clickable {
                            bannerPics.bannerData[i - 1]?.link?.let { onItemClicked(it) }


                        }


                )

                // Check if there's a second image in the pair
                if (i < size) {
                    ImageCard(
                        bannerPics.bannerData[i]?.imagePath.toString(),
                        Modifier
                            .weight(1f)
                            .clickable {
                                bannerPics.bannerData[i]?.link?.let { onItemClicked(it) }


                            }


                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f)) // Keep grid balanced
                }
            }
        }


    }


}









