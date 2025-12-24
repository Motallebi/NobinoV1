package com.smcdeveloper.nobinoapp.ui.screens.home

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieCat
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.ui.component.NobinoSpecialRow
import com.smcdeveloper.nobinoapp.util.MovieDisplayData
import com.smcdeveloper.nobinoapp.util.MovieSectionByTitle
import com.smcdeveloper.nobinoapp.viewmodel.HomeViewModel

@Composable
fun ShowSectionHeader(
     viewModel: HomeViewModel =hiltViewModel(),
     navController: NavHostController,





    )

{
    var isLoading by remember { mutableStateOf(false) }
    val movieDataState by viewModel.movieDisplayData2.collectAsState()
    var movieList by remember { mutableStateOf<List<MovieSectionByTitle>>(emptyList()) }


    when(movieDataState)
    {
        is NetworkResult.Success ->{
            isLoading=false
            val movies1 = (movieDataState as NetworkResult.Success).data ?: emptyList()
            val movies = movieDataState.data ?: emptyList()
            movieList = movies




        }
        is NetworkResult.Error ->{
            isLoading=false

        }
        is NetworkResult.Loading ->{
            isLoading=true


        }



    }

    if(isLoading)
    {

        ShowLoading()





    }

    else
    {

        movieList.forEachIndexed { index, movieDisplayData ->


            Row(
                modifier = Modifier.fillMaxWidth(),
                //.background(Color.Red),
                //   .padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                //   horizontalArrangement = Arrangement.Center

            )
            {
                NobinoSpecialRow(
                    movieDisplayData.movieCat.title.toString(),
                    navController = navController,
                    movieDisplayData.movieCat,

                    category = "",
                    categoryName = movieDisplayData.movieCat.title.toString(),
                    // modifier = Modifier
                    //modifier = Modifier.padding(horizontal = 10.dp)
                    // .fillMaxWidth()
                )


            }


        }








    }






















    }





