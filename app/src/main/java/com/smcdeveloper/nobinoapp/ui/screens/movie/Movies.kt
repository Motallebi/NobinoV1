package com.smcdeveloper.nobinoapp.ui.screens.movie

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil3.compose.rememberAsyncImagePainter
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.Section
import com.smcdeveloper.nobinoapp.data.model.sliders.Slider
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRowBySection2
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRowBySection3
import com.smcdeveloper.nobinoapp.ui.component.ShimmerMovieRowPlaceholder
import com.smcdeveloper.nobinoapp.ui.screens.home.CustomSlider
import com.smcdeveloper.nobinoapp.ui.screens.home.NobinoSectionSlider3
import com.smcdeveloper.nobinoapp.ui.screens.home.SliderByMoveTag
import com.smcdeveloper.nobinoapp.ui.screens.home.SpecialPageSlider
import com.smcdeveloper.nobinoapp.ui.screens.product.MovieSection
import com.smcdeveloper.nobinoapp.ui.screens.series.SliderItemByTags


import com.smcdeveloper.nobinoapp.viewmodel.HomeViewModel
import com.smcdeveloper.nobinoapp.viewmodel.SeriesViewModel
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

@Composable
fun MovieScreen(navController: NavHostController) {


    // SectionTest()

    SectionListScreen(
        navController = navController,
        onMovieClick = {}
    )


}


@Composable
fun SectionListScreen(
    viewModel: SeriesViewModel = hiltViewModel(),
    onMovieClick: (Int) -> Unit, // Callback for navigating to movie details
    navController: NavHostController
) {
    val sectionsResult by viewModel.sections.collectAsState()
    val moviesByTagsResult by viewModel.moviesByTags.collectAsState()
    val sectionTagsMap = mutableMapOf<String, List<String>>() // Map to hold section id and its tags
    val sliderResult by viewModel.slider.collectAsState()


    // Log the state of sectionsResult and moviesByTagsResult
    Log.d("SectionListScreen", "sectionsResult: $sectionsResult")
    Log.d("SectionListScreen", "moviesByTagsResult: $moviesByTagsResult")
    Log.d("SectionListScreen", "sliderResult: $sliderResult")
    Log.d("SectionListScreen", "sectionTagsMap: $sectionTagsMap")


    // Fetch sections when the screen loads
    LaunchedEffect(Unit) {
        Log.d("SectionListScreen", "Fetching sections...")
        viewModel.fetchSections(id = 31) // Replace with your actual section ID
    }

    LaunchedEffect(Unit) {

        viewModel.getSlider("31")


    }


    // Fetch all movies once sections are loaded


    if (sectionsResult is NetworkResult.Success) {


        val sections = (sectionsResult as NetworkResult.Success).data.orEmpty()
        Log.d("SectionListScreen", "Sections fetched successfully: ${sections.size} sections")

        sections.forEach { section ->

            Log.d(
                "SectionListScreen",
                "Section data is : tags are: ${section.tags}  id is:  ${section.id} title is: ${section.title}"
            )
            sectionTagsMap[section.title] =
                section.tags // Assuming `section.id` uniquely identifies a section


        }






        LaunchedEffect(sections) {
            Log.d("SectionListScreen", "Fetching movies for all sections...")
            viewModel.fetchAllMovies(sections) // Fetch movies for all sections
        }
    }

    when {
        sectionsResult is NetworkResult.Loading || moviesByTagsResult is NetworkResult.Loading -> {
            Log.d(
                "SectionListScreen",
                "Loading state detected: Displaying global loading indicator"
            )
           CircularProgressIndicator(modifier = Modifier.fillMaxSize()) // Global loading indicator
        }

        sectionsResult is NetworkResult.Error -> {
            val errorMessage = (sectionsResult as NetworkResult.Error).message
            Log.e("SectionListScreen", "Error loading sections: $errorMessage")
            Text(
                text = "Error loading sections: ${(sectionsResult as NetworkResult.Error).message}",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.error
            )
        }

        moviesByTagsResult is NetworkResult.Error -> {
            Text(
                text = "Error loading movies: ${(moviesByTagsResult as NetworkResult.Error).message}",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.error
            )
        }

        sectionsResult is NetworkResult.Success && moviesByTagsResult is NetworkResult.Success
                && sliderResult is NetworkResult.Success

            -> {
            val moviesBySection = (moviesByTagsResult as NetworkResult.Success).data.orEmpty()
            Log.d("SectionListScreen", "Movies fetched successfully for all sections")

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 20.dp)
            ) {


                val sliderData = (sliderResult as? NetworkResult.Success)?.data?.sliderData
                Log.d("slider", "slider data is $sliderData")

                if (sliderData != null && sliderData.isNotEmpty()) {
                    item {


                        // Log.d("slider", "not null" + sliderState.data?.data.toString())

                        SpecialPageSlider(
                            modifier = Modifier,
                            sliderData,
                            navController = navController
                        )






                        // AnimatedImageSlider(sliderData)
                        Log.d("slider", "not null")


                    }
                }







                itemsIndexed(moviesBySection.entries.toList()) { index, entry ->
                    val sectionTitle = entry.key // The section title (key of the map)
                  //  val movies = entry.value.orEmpty().filterNotNull()
                    val sectionTags =
                        sectionTagsMap[sectionTitle].orEmpty() // Retrieve tags for this section
                  /*  Log.d(
                        "SectionListScreen",
                       // "Displaying section: $sectionTitle with ${movies.size} movies"
                    )*/

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                           // .background(Color.Red)
                            .padding(start =10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        //   horizontalArrangement = Arrangement.Center

                    )

                    {

                        NobinoSpecialRowBySection3(
                            title = sectionTitle,
                            navController = navController,
                            tags = sectionTags,
                            category = "MOVIE",
                          //  modifier = Modifier.fillMaxWidth()
                            // .padding(horizontal = 20.dp)
                        )

                    }
                    /* SectionItemWithMovies(
                         sectionTitle = sectionTitle,
                         movies = movies,
                         onMovieClick = onMovieClick,
                         navController = navController
                     )*/

                    ///Slider With Animation
                    /* SectionItemWithMoviesNewSlider(
                         sectionTitle = sectionTitle,
                         movies = movies,
                         onMovieClick = onMovieClick,
                         navController = navController
                     )*/

                   // SliderByMoveTag(items = movies, navController)

                  /*  sectionsResult.data.let { movies->
                        movies.let { data->
                            MoviesBySection(data[index],navController,viewModel)


                        }





                    }*/



                            MoviesBySection(sectionsResult.data!![index], navController, viewModel)













                }
            }
        }
    }
}







@Composable
fun MoviesBySection(
    section: Section.Data, // It receives the ID it needs to fetch
    navController: NavHostController,
    viewModel: SeriesViewModel // Receive the shared ViewModel
) {
    // This triggers the data fetch for THIS section when it first appears
    LaunchedEffect(section) {
        viewModel.fetchMoviesForSection(section)
    }

    // It collects the entire map from the ViewModel...
    val moviesByTagState = viewModel.moviesBySectionName.collectAsState()

    // ...but it only cares about the state for its own tagId.
    val movieState = moviesByTagState.value[section.title]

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
fun SectionItemWithMovies(
    sectionTitle: String,
    movies: List<MovieResult.DataMovie.Item?>?,
    onMovieClick: (Int) -> Unit,
    navController: NavHostController
) {
    Column(modifier = Modifier.padding(16.dp)) {
        // Section Title
        // Text(text = sectionTitle, style = MaterialTheme.typography.titleSmall)

        Spacer(modifier = Modifier.height(8.dp))

        // Movies LazyRow
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)


        ) {


            items(movies.orEmpty().filterNotNull()) { movie ->
                // MovieItem(movie = movie, onClick = { onMovieClick(movie.id ?: 0) })
                // SliderItemByTags(movie, navController = navController)
                // NobinoSectionSlider3()

            }


        }
    }
}


@Composable
fun SectionItemWithMoviesNewSlider(
    sectionTitle: String,
    movies: List<MovieResult.DataMovie.Item?>?,
    onMovieClick: (Int) -> Unit,
    navController: NavHostController
) {
    Column(modifier = Modifier.padding(16.dp)) {
        // Section Title
        // Text(text = sectionTitle, style = MaterialTheme.typography.titleSmall)

        Spacer(modifier = Modifier.height(8.dp))

        // Movies LazyRow
        NobinoSectionSlider3(movies!!, navController)


    }
}


@Composable
fun AnimatedImageSlider(
    slider: List<Slider.Sliderinfo?>?,
    // viewModel:HomeViewModel= hiltViewModel()

) {


    //  val sliderState by viewModel.slider.collectAsState()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 5 })

    // slider?.get(pagerState.currentPage)?.imageHorizontalPath.toString()

    LaunchedEffect(Unit) {
        // viewModel.getSlider()

        while (true) {
            delay(3000) // Wait for 3 seconds before moving to the next page
            val nextPage = (pagerState.currentPage + 1) % 15
            pagerState.animateScrollToPage(nextPage)
        }

    }




    Column(modifier = Modifier.fillMaxSize()) {
        // HorizontalPager from Compose Foundation


        HorizontalPager(
            pageSize = PageSize.Fill,
            state = pagerState,
            modifier = Modifier
                .height(300.dp)
                //.weight(1f)
                .fillMaxWidth()
        ) { page ->
            // Calculate the offset from the center for scaling effect.
            // Note: currentPageOffsetFraction is an experimental extension property.
            val pageOffset =
                ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .absoluteValue
                    .coerceIn(0f, 1f)
            // Interpolate between 0.85f (off-center) and 1f (center)
            val scale = lerp(0.7f, 1.2f, 1f - pageOffset)


            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .fillMaxWidth()
                    .aspectRatio(0.8f) // Adjust aspect ratio as needed.
            ) {

                val data = slider?.get(page)?.imageHorizontalPath.toString()
                val imagePath = "https://vod.nobino.ir/vod/" + data

                Log.d("slider", "slider data is $data")

                Image(
                    painter = rememberAsyncImagePainter(model = imagePath),
                    contentDescription = null,
                    contentScale = ContentScale.Inside,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        // Dot indicators below the pager

        if (slider != null) {
            SliderWithIndicator(
                numberOfPages = slider.size,
                selectedPage = pagerState.currentPage,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

    }


    // Create a PagerState using the official pager


}

// --- Dot Indicator Composable ---
@Composable
fun SliderWithIndicator(
    numberOfPages: Int,
    selectedPage: Int,
    modifier: Modifier = Modifier,
    selectedColor: Color = Color.Blue,
    unselectedColor: Color = Color.LightGray,
    unselectedSize: Dp = 8.dp,
    selectedSize: Dp = 25.dp,
    space: Dp = 4.dp,
    animationDuration: Int = 300
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(space),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        repeat(numberOfPages) { index ->
            val isSelected = index == selectedPage

            val dotWidth by animateDpAsState(
                targetValue = if (isSelected) selectedSize else unselectedSize,
                animationSpec = tween(durationMillis = animationDuration)
            )
            val dotColor by animateColorAsState(
                targetValue = if (isSelected) selectedColor else unselectedColor,
                animationSpec = tween(durationMillis = animationDuration)
            )
            Box(
                modifier = Modifier
                    .height(unselectedSize)
                    .width(dotWidth)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}



























