package com.smcdeveloper.nobinoapp.ui.screens.product

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRowBySection3
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRowWithText
import com.smcdeveloper.nobinoapp.ui.theme.kidsPageColor
import com.smcdeveloper.nobinoapp.viewmodel.KidsSectionViewModel
import kotlin.text.append


@Composable
fun KidsAgeSection(
    navController: NavHostController,
    //viewModel: KidsSectionViewModel,
     ageRange:List<String>,
     age:String


) {

    val viewModel: KidsSectionViewModel = hiltViewModel()

    val kidsMovieData = viewModel.kidsProductFlow.collectAsLazyPagingItems()
    val isLoading = kidsMovieData.loadState.refresh is LoadState.Loading
    Log.d("KidsAgeSection",ageRange.toString())



    val stableKey = remember(ageRange) {
        ageRange.joinToString(",")
    }


    val title = when(age)
    {
        "3"-> "کودکان 15 سال به بالا"
        "2"-> "کودکان 10-15 سال"
        "1"-> "کودکان 3-10 سال"
        else->{

        }







    }







    LaunchedEffect(stableKey)
    {
        viewModel.updateFilters(
            tag = "46afb95f-b982-4042-a9aa-f6991c37ff25",
            category = listOf(""),
            age = ageRange


        )

    }






       Box(
           modifier = Modifier.fillMaxSize()
               .background(MaterialTheme.colorScheme.kidsPageColor)
               .padding(bottom = 16.dp),


           contentAlignment = Alignment.Center



       )
       {

           if (isLoading) {

               CircularProgressIndicator(
                   color = Color.Red



               )


           }

           Row(modifier = Modifier.fillMaxSize()
               .padding(horizontal = 16.dp, vertical = 8.dp)
           )




           {
               NobinoSpecialRowWithText(title = title.toString(), navController = navController)

           }

           Spacer(modifier = Modifier.height(16.dp))

           ShowAgeSectionData(
               kidsMovieData,
               onMovieClick = {


                       movie->
                   Log.d("category", "Clicked movie: ${movie.name}")

                   val movieId= movie.id
                   Log.d("category", "Clicked movie: $movieId")

                   if(movie.category.toString() == "SERIES" )
                   {
                       Log.d("Catis","cat is .... ${movie.category.toString()}")




                       navController.navigate(Screen.SeriesDetailScreen.withArgs("$movieId"))
                   }
                   else if(movie.category.toString() == "MOVIE")
                   {
                       Log.d("Catis","cat is .... MOVIE Or Other")
                       Log.d("Catis","cat is .... ${movie.category.toString()}")
                       Log.d("Catis","cat is .... MovieId$movieId")
                       navController.navigate(Screen.ProductDetails.withArgs("$movieId"))


                   }























               }


           )











       }













    // bottom of the list when loading the next page.


// ShowAgeSectionData()


}


@Composable
fun ShowAgeSectionData(
    data: LazyPagingItems<MovieResult.DataMovie.Item>,
    modifier: Modifier = Modifier,
    onMovieClick: (MovieResult.DataMovie.Item) -> Unit


) {

    LazyVerticalGrid(

        columns = GridCells.Fixed(2), // Adjust to your desired grid layout
        modifier = modifier
            .fillMaxSize()
            .padding(top = 32.dp)
        ,
        contentPadding = PaddingValues(16.dp),

        verticalArrangement = Arrangement.spacedBy(32.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)



    ) {
        items(
            count = data.itemCount,
            key = data.itemKey { it.id!! }
        )
        { index ->

            when ( data[index]?.category) {
                "MOVIES" -> {
                    data[index]?.let {
                        MovieCard(
                            movie = it,
                            onClick = {
                                data[index]?.let { movie -> onMovieClick(movie) }

                                //  Log.d("category clicked..",products.get(index)?.name.toString())


                            }
                        )
                        //   Log.d("category","Movies")

                    }
                }

                "SERIES" -> {
                    data[index]?.let {
                        SeriesCard(
                            info = it,
                            onClick = { data[index]?.let { movie -> onMovieClick(movie) } })
                        Log.d("category", "Movies")
                        Log.d("category", "Movies")


                    }


                }

                else -> {

                    data[index]?.let {
                        MovieCard(
                            movie = it,
                            onClick = { data[index]?.let { movie -> onMovieClick(movie) } }
                        )
                        Log.d("category", "others")

                    }
                }

            }

        }





        if (data.loadState.append is LoadState.Loading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }


    }


}

















