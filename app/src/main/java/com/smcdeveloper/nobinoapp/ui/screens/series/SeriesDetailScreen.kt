package com.smcdeveloper.nobinoapp.ui.screens.series


import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.navOptions
import coil3.compose.AsyncImage
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.ProductModel
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.component.HtmlText
import com.smcdeveloper.nobinoapp.ui.component.ProductDetailShimmerPlaceholder
import com.smcdeveloper.nobinoapp.ui.screens.product.MovieInfoItem
import com.smcdeveloper.nobinoapp.ui.theme.iconColor
import com.smcdeveloper.nobinoapp.ui.theme.nobinoLarge
import com.smcdeveloper.nobinoapp.ui.theme.nobinoMedium
import com.smcdeveloper.nobinoapp.ui.theme.nobinoSmall
import com.smcdeveloper.nobinoapp.ui.theme.primaryDark
import com.smcdeveloper.nobinoapp.ui.theme.productDescription
import com.smcdeveloper.nobinoapp.ui.theme.roundedShape
import com.smcdeveloper.nobinoapp.ui.theme.sliderdots
import com.smcdeveloper.nobinoapp.util.Constants.DEFAULT_IMAGE_POSETR
import com.smcdeveloper.nobinoapp.util.Constants.USER_LOGIN_STATUS
import com.smcdeveloper.nobinoapp.util.DigitHelper
import com.smcdeveloper.nobinoapp.util.ImageType
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.LoginViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProductDetailsViewModel
import timber.log.Timber
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun SeriesDetailPage(
    navController: NavHostController,

    productId: Int,
   // loginViewModel: LoginViewModel,
    //dataStoreViewModel: DataStoreViewModel
)
{
    val dataStoreViewModel: DataStoreViewModel=hiltViewModel()
    val systemUiController = rememberSystemUiController()
    val   productDetailsViewModel: ProductDetailsViewModel = hiltViewModel()
    SideEffect {
        systemUiController.setStatusBarColor(Color.Transparent

        )









    }



    var selectedTabIndex by remember { mutableIntStateOf(0) }



    // Fetch product details when the page loads
    LaunchedEffect(productId) {
        Log.d("ProductDetailPage", "Fetching product details for ID: $productId")
        productDetailsViewModel.getProductDetails(productId)
    }

    // Fetch related movies when "Related Movies" tab is selected

    // Observe states
    val products by productDetailsViewModel.product.collectAsState()
    val relatedMovies by productDetailsViewModel.relatedMovies.collectAsState()
    val bookmarked by productDetailsViewModel.isBookmarked.collectAsState()
    //val isUserLogedIn = loginViewModel.isUserLogin.collectAsState()
     val isUserLogedIn by dataStoreViewModel.userLoginStatusFlow.collectAsState(initial = false)







    LaunchedEffect(selectedTabIndex) {
        if (selectedTabIndex == 0) {
            val tag = products.data?.data?.tags?.get(1)?.id



            Log.d("ProductDetailPage", "Fetching related movies for ID: $productId")
            Log.d("ProductDetailPage", "Fetching related movies for tag : $tag")

            productDetailsViewModel.getSeriesEpisodes(productId)



        }
        else if(selectedTabIndex==2)
        {
            Log.d("ProductDetailPage", "selected tab index : $selectedTabIndex ")

            val tagList= ArrayList<String>()

            products.data?.data?.tags?.forEachIndexed { index, tag ->



                tagList.add(tag.id)

            }

            Log.d("related","related tages are ${tagList.toString()}")





         //  productDetailsViewModel.getRelatedMovies(tagList.subList(1,2)
            productDetailsViewModel.getRelatedMovies(tagList[1] )









            relatedMovies.data?.movieInfo?.items?.forEach {

                Log.d("related","related series name is ${it?.name.toString()} cat is: ${it?.category.toString()}")


            }








        }





    }





    val episodes by productDetailsViewModel.episodes.collectAsState()


   // val episodes by productDetailsViewModel.




    // val episodes=relatedMovies


    Scaffold(
        modifier = Modifier.background(Color.DarkGray),
        backgroundColor = Color.Black


    )

    { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)
            .padding(bottom = 20.dp),
            contentAlignment = Alignment.Center



        ) {
            when (products) {
                is NetworkResult.Loading -> {
                    Log.d("ProductDetailPage", "Loading product details...")
                    ProductDetailShimmerPlaceholder()


                   /* Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(

                            color = Color.Red
                        )
                    }*/
                }
                is NetworkResult.Error -> {
                    Log.e(
                        "ProductDetailPage",
                        "Error loading product details: ${(products as NetworkResult.Error).message}"
                    )
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Error: ${(products as NetworkResult.Error).message}")
                    }
                }
                is NetworkResult.Success -> {
                    Log.d("ProductDetailPage", "Product details loaded successfully.")
                    Log.d("ProductDetailPage", products.data?.data.toString())
                    Log.d("ProductDetailPage","video link......"+ products.data?.data?.videoLink.toString())


                    val productImage= products.data?.data?.images?.let {

                        it.filter {image ->
                            image.imageType== ImageType.BANNER_MOBILE.name

                        }[0].src


                    }


                  /*  episodes.data?.movieInfo?.items?.forEach {movie->

                        Log.d("ProductDetailPage", "Product details add episode. ${movie?.id}" )
                        productDetailsViewModel.saveEpisodeIds(movie?.id!!)




                    }*/



                    val sessions= loadEpisodes(episodes)
                    products.data?.data?.let { productData ->





                        ShowSeriesProductDetailWithTabs(
                            productTitle = productData.name,
                            productEnglishTitle = productData.translatedName,
                            productImage = productImage ?:DEFAULT_IMAGE_POSETR,
                            productDescription = productData.longDescription,
                            productApproval = 200,
                            videoUrl = productData.videoLink,
                            navController = navController,
                            selectedTabIndex = selectedTabIndex,
                            onTabSelected = { index ->
                                Log.d("ProductDetailPage", "Tab selected: $index")
                                selectedTabIndex = index
                            },
                            episodes = episodes,
                            relatedMovies=relatedMovies,




                            productDetailsViewModel=productDetailsViewModel,
                            productId=productId,
                            sessions = sessions,
                            tags =productData.tags,
                            product = productData,
                            bookmark = bookmarked,
                            isUserLogedIn=isUserLogedIn

                        )



                    }
                }
            }
        }
    }
}

@Composable
fun ShowSeriesProductDetailWithTabs(
    product: ProductModel.MovieInfo,
    productTitle: String,
    productEnglishTitle: String,
    productImage: String,
    productDescription: String,
    productApproval: Int,
    videoUrl: String?,
    navController: NavHostController,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    episodes: NetworkResult<MovieResult>,
    relatedMovies: NetworkResult<MovieResult>,

    productDetailsViewModel: ProductDetailsViewModel,
    productId:Int,
    sessions: List<MovieResult.DataMovie.Item>,
    tags: List<ProductModel.MovieInfo.Tag>,
    bookmark: Boolean,
    isUserLogedIn:Boolean



)

{

   // val episodeList = loadEpisodes(relatedMovies)
   // val currentEpisode= sessions[0]



    LazyColumn(

        modifier = Modifier.background(Color.Black)
            .fillMaxSize()


    )

    {

        item {
            SeriesProductBanner(
                productImage = productImage,
                productTitle = productTitle,
                productEnglishTitle = productEnglishTitle,
                productApproval = productApproval,
                videoUrl = videoUrl,
                navController = navController,
              //  episode = currentEpisode,
                productId = productId,
                viewModel = productDetailsViewModel,
                isUserLogedIn=isUserLogedIn,
                bookmark = bookmark,
                tags = tags,
                category = product.category,
                categoryID = 1,




            )

            Spacer(modifier = Modifier.height(16.dp))

        }





        // Tabs


        item {
            val tabTitles = listOf(stringResource(R.string.Description), stringResource(R.string.other_episodes),stringResource(R.string.RelatedMovies))

            TabRow(selectedTabIndex = selectedTabIndex,
                backgroundColor = Color.Transparent,
                contentColor = Color.Red



            )
            {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selectedContentColor = Color.Red,
                        unselectedContentColor = Color.White,
                        selected = selectedTabIndex == index,
                        onClick = { onTabSelected(index) },
                        text = { Text(
                            text = title,
                            style = MaterialTheme.typography.nobinoMedium

                        ) }
                    )
                }
            }




            when (selectedTabIndex) {





                0 -> ProductDescription(description = productDescription, product =product,
                    navController



                )
                1 -> Episodes(
                    productDetailsViewModel = productDetailsViewModel,
                    productId = productId,


                    relatedMovies = episodes,
                    onSessionSelected = { sessionIndex  ->

                        productDetailsViewModel.getSeriesEpisodes4(productId,sessionIndex)


                    },
                    navController = navController,
                   sessions = sessions



                )
                2-> RelatedSeries(relatedMovies,navController)

            }







        }



        // Tab Content

    }
}


@Composable
fun SeriesProductBanner(
    productImage: String,
    productTitle: String,
    productEnglishTitle: String,
    productApproval: Int,
    videoUrl: String?,
    navController: NavHostController,
   // episode: MovieResult.DataMovie.Item?,
    viewModel: ProductDetailsViewModel,
   // dataStoreViewModel: DataStoreViewModel,
   productId:Int,
    bookmark: Boolean,
    isUserLogedIn:Boolean,
    tags: List<ProductModel.MovieInfo.Tag>,
    category:String,
    categoryID:Int


)

{
    LaunchedEffect(Unit) {
        viewModel.getSeriesFirstEpisode(productId,0)

    }
  //
    var isVideoAvailable = !videoUrl.isNullOrEmpty()
  // val isVideoAvailable = !episode?.videoLink.isNullOrEmpty()
   // val loginStatus = dataStoreViewModel.userLoginStatusFlow.collectAsState()

   //val isUserLogin =loginStatus
    val firstEpisode by viewModel.firstEpisode.collectAsState()

    isVideoAvailable=true

//ConstrainLayout



    val constarins = ConstraintSet {

        val (
            mainContent,
            fab, productTitle,
            productEnglishTitle,
            playerButton,
            tags,
            imdbRating,


        ) = createRefsFor(
            "banner",
            "fab",
            "productTitle",
            "productEnglishTitle",
            "playerButton",
            "tags",
            "imdbRating"
        )



        constrain(mainContent)
        {
            //top.linkTo(parent.top, margin = 20.dp)
            // bottom.linkTo(parent.bottom)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            //   top.linkTo(parent.top, margin = 20.dp)


            //  width= androidx.constraintlayout.compose.Dimension.value(100.dp)
            // bottom.linkTo(parent.bottom)


        }

        constrain(tags)
        {
            top.linkTo(productEnglishTitle.bottom, margin = 20.dp)
            // bottom.linkTo(parent.bottom)
            start.linkTo(mainContent.start, margin = 20.dp)
            // end.linkTo(parent.end)


            //  width= androidx.constraintlayout.compose.Dimension.value(100.dp)
            // bottom.linkTo(parent.bottom)


        }


        constrain(imdbRating)
        {


            top.linkTo(productTitle.top)
            // end.linkTo(parent.end)

            // bottom.linkTo(productTitle.top)
            start.linkTo(productTitle.end,margin = 40.dp)


            // Constrain the end of the Text to the end of the parent
            //bottom.linkTo(productTitle.start)
        }















        constrain(productEnglishTitle)
        {
            top.linkTo(productTitle.bottom)
            // bottom.linkTo(parent.bottom)
            start.linkTo(productTitle.start)
            // end.linkTo(parent.end)


            //  width= androidx.constraintlayout.compose.Dimension.value(100.dp)
            // bottom.linkTo(parent.bottom)


        }











        constrain(fab)
        {

            // bottom.linkTo(mainContent.bottom)
            top.linkTo(mainContent.top, margin = 60.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)



            //  end.linkTo(playerButton.start)


        }


        constrain(productTitle)
        {
            top.linkTo(parent.top)
            bottom.linkTo(parent.bottom)
            start.linkTo(parent.start, margin = 20.dp)


        }






        constrain(playerButton)
        {
            // bottom.linkTo(tags.bottom)
            top.linkTo(tags.bottom, margin = 25.dp)

            // end.linkTo(mainContent.end)
            start.linkTo(mainContent.start, margin = 20.dp)
            bottom.linkTo(mainContent.bottom,margin = 20.dp)

            //   end.linkTo(minContent.end)
            // end.linkTo(parent.end)


        }


    }





















    ConstraintLayout(
        modifier = Modifier.fillMaxSize()
        //  .background(Color.Gray)
        ,

        constraintSet = constarins


    )


    {


        AsyncImage(
            model = "https://vod.nobino.ir/vod/$productImage",
            contentDescription = productTitle,
            modifier = Modifier.fillMaxSize()
                .layoutId("banner"),
            contentScale = ContentScale.FillBounds
        )



        FloatingActionButtons(
            modifier = Modifier
                .layoutId("fab"),
            navController,
            viewModel,
            productId,
            bookmark, isUserLogedIn
        )



        Text(

            text = productTitle,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                //  .padding(top = 20.dp)
                .layoutId("productTitle"),


            )
        Text(

            text = productEnglishTitle,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(top = 10.dp)
                .layoutId("productEnglishTitle")
        )


        //  Text("SAmple.. ${episode?.name}")
        //  episode?.id.toString()

        //   Log.d("episode","video Link ${episode.toString()}")


        val productTag = tags.filter {
            !it.invisible


        }


        if (productTag.isNotEmpty())
            if (productTag.size >= 2)
                com.smcdeveloper.nobinoapp.ui.screens.product.CategoryChipsRow(
                    modifier = Modifier.layoutId("tags"),
                    productTag[0].name,
                    productTag[1].name,
                    onTag1Click = {

                        navController.navigate(Screen.DemoScreen.route + "/?tags=${productTag[0].id}?categoryName=${productTag[0].name}?categoryId=${categoryID}?sourceRequest=${"OUT"}")


                    },
                    onTag2Click = {

                        navController.navigate(
                            Screen.DemoScreen.route + "/?tags=${productTag[1].id}?categoryName=${productTag[1].name}?categoryId=${categoryID}?sourceRequest=${"OUT"}"
                        )
                    }
                )















        Button(
            modifier = Modifier.layoutId("playerButton"),
            onClick = {
                if (isUserLogedIn) {
                    // viewModel.getSeriesFirstEpisode(12702,0)


                    /* if (episode != null) {
                            episode.id?.let {

                                Log.d("ProductBanner","episode.. $it")
                                viewModel.getSeriesFirstEpisode(12702,0)

                            }
                        }*/






                    when (firstEpisode) {
                        is NetworkResult.Success -> {

                            val episodeDetails = (firstEpisode as NetworkResult.Success).data


                            Log.d("ProductBanner", "Success" + firstEpisode.data.toString())
                            val link = episodeDetails?.data?.videoLink
                            Log.d("ProductBanner", "Success" + link)


                            if (link != null) {
                                val encodedUrl =
                                    URLEncoder.encode(link, StandardCharsets.UTF_8.toString())
                                Log.d(
                                    "ProductBanner",
                                    "Navigating to video player with URL: $encodedUrl"
                                )
                                //navController.navigate(Screen.VideoPlayerScreen.withArgs(encodedUrl))
                                navController.navigate(
                                    Screen.VideoPlayerScreen.withArgs(
                                        //link.toString(),
                                        encodedUrl,

                                        firstEpisode.data?.data?.id.toString()


                                    )


                                )


                            }


                        }

                        else -> {

                            Log.d("ProductBanner", "Failed")


                        }


                    }


                } else {


                    navController.navigate(Screen.SignUp.route)


                }


            },
            // enabled = isVideoAvailable && isUserLogin,
            colors = ButtonDefaults.buttonColors(
                contentColor = if ((isVideoAvailable && isUserLogedIn)) Color.Red else Color.Gray,
                containerColor = Color.Red


            ),
            shape = MaterialTheme.roundedShape.exlarge
        )


        {
            Icon(
                painterResource(R.drawable.play1), "",
                modifier = Modifier.size(32.dp),
                tint = Color.White


            )


            Text(
                text = if (isVideoAvailable && isUserLogedIn) stringResource(R.string.PlayFirstEpisode) else stringResource(
                    R.string.LoginFirst
                ),
                style = MaterialTheme.typography.nobinoLarge
            )
        }
    }

}


@Composable
fun ProductDescription(
    description: String,
    product:ProductModel.MovieInfo,
    navController: NavHostController



) {
    Column(modifier = Modifier.padding(16.dp)) {


        HtmlText(description, textColor = Color.White)


      /*MovieInfoRow(


          year = product.productionYear.toString(),
          time = DigitHelper.formatMsToString   (((product.videos[0].duration)!! * 1000L) ),
          rating = product.imdbRating.toString(),
          country = product.countries[0].name






      )*/















        /* LazyRow(
             horizontalArrangement = Arrangement.spacedBy(8.dp),
             contentPadding = PaddingValues(horizontal = 8.dp)
         )
         {
             items(product.images) { screenshot ->
                 AsyncImage(
                     model ="https://vod.nobino.ir/vod/${screenshot.src}",
                     contentDescription = "Screenshot",
                     modifier = Modifier
                         .size(120.dp)
                         .clip(RoundedCornerShape(8.dp)),
                     contentScale = ContentScale.Crop
                 )
             }
         }*/


        // Spacer
        Spacer(modifier = Modifier.height(16.dp))

        // Circular Images with Labels (LazyRow or LazyGrid)

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        )
        {
            items(product.actors) { actor ->

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = "https://vod.nobino.ir/vod/${actor.imagePath}",
                        contentDescription = actor.name,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                            .clickable {

                                navController.navigate(Screen.Actors.withArgs(actor.id))

                                // navController.navigate(Screen.Actors.route)


                            },
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                   Text(
                        text = actor.name,
                        style = MaterialTheme.typography.nobinoMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White

                    )

                    Text(
                        text = "بازیگر",
                        style = MaterialTheme.typography.nobinoMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White

                    )







                }
            }


            items(product.directors) { director ->

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AsyncImage(
                        model = "https://vod.nobino.ir/vod/${director.imagePath}",
                        contentDescription = director.name,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                            .clickable {

                                navController.navigate(Screen.Actors.withArgs(director.id))

                                // navController.navigate(Screen.Actors.route)


                            },
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                   Text(
                        text = director.name,
                        style = MaterialTheme.typography.nobinoMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White

                    )

                  Text(
                        text = "کارگردان",
                        style = MaterialTheme.typography.nobinoMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White

                    )







                }
            }



        }


































    }
}

    /*@Composable
fun Episodes(relatedMovies: NetworkResult<MovieResult>) {
    when (relatedMovies) {
        is NetworkResult.Loading -> {
            Log.d("RelatedTab", "Loading related movies...")
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is NetworkResult.Error -> {
            Log.e("RelatedTab", "Error loading related movies: ${relatedMovies.message}")
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Error: ${relatedMovies.message}")
            }
        }
        is NetworkResult.Success -> {
            val movies = relatedMovies.data?.movieInfo?.items.orEmpty().filterNotNull()
            if (movies.isEmpty()) {
                Log.d("RelatedTab", "No related movies found.")
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No related movies available.")
                }
            } else {
                Log.d("RelatedTab", "Related movies loaded successfully.")
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(movies) { movie ->
                        RelatedMovieItem(movie)
                    }
                }
            }
        }
    }
}*/

    @Composable
    fun RelatedSeriesItem1(
        movie: MovieResult.DataMovie.Item,
        onItemClick: () -> Unit={}

    ) {

        val imageUrl = "https://vod.nobino.ir/vod/${movie.images?.firstOrNull()?.src}"
        Log.d("related", "image url is" + imageUrl)

        movie.images?.firstOrNull()?.src.toString()


        Column(
            modifier = Modifier
                .padding(8.dp)
                .background(Color.LightGray, RoundedCornerShape(8.dp))
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = "https://vod.nobino.ir/vod/${movie.images?.firstOrNull()?.src}",
                contentDescription = movie.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clickable { onItemClick() }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = movie.name ?: "Untitled",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Log.d("RelatedMovieItem", "Displayed movie: ${movie.name}")
        }

    }



@Composable
fun RelatedSeriesItem(
    movie: MovieResult.DataMovie.Item,
    onItemClick: () -> Unit={},



    ) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            .clickable{
                onItemClick()

            }
            //.background(Color.DarkGray, RoundedCornerShape(16.dp))
            .size(96.dp,140.dp)
            .clip(RoundedCornerShape(8.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    )




    {

        val imagePath = movie.images?.filter {
            it?.imageType== "POSTER"


        }?.get(0)?.src ?:DEFAULT_IMAGE_POSETR


        AsyncImage(
            model = "https://vod.nobino.ir/vod/${imagePath}",
            contentDescription = movie.name,
            contentScale = ContentScale.FillBounds ,
            modifier = Modifier
                .size(96.dp,120.dp)
                .clip(RoundedCornerShape(8.dp))


        )



        Box(modifier = Modifier.fillMaxSize()
            .clickable {


            },

          //  .background(Color.Green),
            contentAlignment = Alignment.BottomCenter



        )
        {

            androidx.compose.material3.Text(
                color = Color.White,
                text = movie.name ?: "Untitled",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )




        }







        Spacer(modifier = Modifier.height(8.dp))




    }
}











    @Composable
    fun RelatedSeries(relatedMovies: NetworkResult<MovieResult>,
          navController: NavHostController,
         onItemClick: () -> Unit={},


    ) {

        when (relatedMovies) {
            is NetworkResult.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is NetworkResult.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Error: ${relatedMovies.message}")
                }
            }

            is NetworkResult.Success -> {

                Log.d("related", "related tab success")

                val movies = relatedMovies.data?.movieInfo?.items.orEmpty().filterNotNull()
                if (movies.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "No related movies available.")
                    }
                } else {

                    Column() {





                            LazyRow(modifier = Modifier.padding(vertical = 30.dp)) {

                                items(movies) { movie ->

                                RelatedSeriesItem(
                                        movie,
                                        onItemClick = {
                                            Log.d("related1", "related tab id.....")

                                            navController.navigate(Screen.SeriesDetailScreen.withArgs(
                                                //link.toString(),

                                                  movie.id.toString()



                                            ), navOptions = navOptions {
                                               popUpTo(Screen.Series.route)
                                                launchSingleTop = true

                                            })



                                        }


                                    )


                                }

                            }




                        /* Row()
                     {

                         LazyRow {

                             items(movies) { movie ->
                                 RelatedMovieItem(movie)
                             }

                         }



                     }
         */


                    }


                    /* LazyVerticalGrid(
                     columns = GridCells.Fixed(2),
                     contentPadding = PaddingValues(8.dp)
                 ) {
                     items(movies) { movie ->
                         RelatedMovieItem(movie)
                     }
                 }*/
                }
            }
        }


    }




@Composable
fun NewTab()
{

}







    /*
@Composable
fun Episodes(
    relatedMovies: NetworkResult<MovieResult>,
    onSessionSelected: (Int) -> Unit // Callback for fetching new session data

) {
    when (relatedMovies) {
        is NetworkResult.Loading -> {
            Log.d("EpisodesTab", "Loading episodes...")
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is NetworkResult.Error -> {
            Log.e("EpisodesTab", "Error loading episodes: ${relatedMovies.message}")
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Error: ${relatedMovies.message}")
            }
        }
        is NetworkResult.Success -> {
            val sessions = relatedMovies.data?.movieInfo?.items.orEmpty().filterNotNull()
            if (sessions.isEmpty()) {
                Log.d("EpisodesTab", "No sessions found.")
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No sessions available.")
                }
            } else
            {
                EpisodesWithDropdown(sessions = sessions, onSessionSelected = onSessionSelected)
            }
        }
    }
}
*/



@Composable
fun loadEpisodes1(
    relatedMovies: NetworkResult<MovieResult>,
):List<MovieResult.DataMovie.Item>








{
    var sessions = emptyList<MovieResult.DataMovie.Item>()

    when(relatedMovies)
    {
        is NetworkResult.Loading -> {
            // Show a loading indicator while data is being fetched
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is NetworkResult.Error -> {
            // Display an error message if there is an error
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Error: ${relatedMovies.message}")
            }
        }


        is NetworkResult.Success ->
        {

            sessions = relatedMovies.data?.movieInfo?.items.orEmpty().filterNotNull()






        }







    }




    return sessions




}


@Composable
fun loadEpisodes(
    relatedMovies: NetworkResult<MovieResult>
): List<MovieResult.DataMovie.Item>


{
    var sessions by remember { mutableStateOf(emptyList<MovieResult.DataMovie.Item>()) }

    when (relatedMovies) {
        is NetworkResult.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is NetworkResult.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Error: ${relatedMovies.message}")
            }
        }

        is NetworkResult.Success -> {
            Log.d("related","success....")
            sessions = relatedMovies.data?.movieInfo?.items.orEmpty().filterNotNull()
        }
    }

    return sessions // ✅ The UI will reactively update when sessions changes
}



















    @Composable
    fun Episodes1(
        relatedMovies: NetworkResult<MovieResult>, // Current state of episodes/movies
        onSessionSelected: (Int) -> Unit,// Callback when a session is selected
        productDetailsViewModel: ProductDetailsViewModel,
        productId: Int,
        navController: NavHostController

    ) {
        when (relatedMovies) {
            is NetworkResult.Loading -> {
                // Show a loading indicator while data is being fetched
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is NetworkResult.Error -> {
                // Display an error message if there is an error
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Error: ${relatedMovies.message}")
                }
            }

            is NetworkResult.Success -> {
                // Process and display the list of sessions and episodes
                val sessions = relatedMovies.data?.movieInfo?.items.orEmpty().filterNotNull()



                if (sessions.isEmpty()) {
                    // Show a message if no sessions are found
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No sessions available.")
                    }
                } else {
                    // Display sessions with a dropdown and list of episodes

                    /*
                CustomComboBoxRTL1(
                 relatedMovies = sessions,
                    onSessionSelected=onSessionSelected




                )*/



                    EpisodesWithDropdown3(
                        productId = productId,
                        sessions = sessions,
                        viewModel = productDetailsViewModel,
                        navController = navController

                        // onSessionSelected = onSessionSelected
                    )


                }
            }
        }
    }






@Composable
fun Episodes(
    relatedMovies: NetworkResult<MovieResult>, // Current state of episodes/movies
    onSessionSelected: (Int) -> Unit,// Callback when a session is selected
    productDetailsViewModel: ProductDetailsViewModel,
    productId: Int,
    navController: NavHostController,
    sessions: List<MovieResult.DataMovie.Item>


) {


  //  val sessions = loadEpisodes(relatedMovies)


       LaunchedEffect(Unit) {

           productDetailsViewModel.getSeriesLastSessionEpisodes(productId)


       }




    if (sessions.isEmpty()) {
        // Show a message if no sessions are found
        Box(
            modifier = Modifier.fillMaxSize(),
            //    .background(Color.Green),

            contentAlignment = Alignment.Center

        )

        {
            Text(text = "No sessions available.")
        }
    } else {


       val currentEpisodes by productDetailsViewModel.lastSessionepisodes.collectAsState()

        when(currentEpisodes){

            is NetworkResult.Success ->{

                EpisodesWithDropdown3(
                    productId = productId,
                    sessions = sessions,
                    viewModel = productDetailsViewModel,
                    navController = navController

                    // onSessionSelected = onSessionSelected
                )

              //  currentEpisodes.data?.let{ ShowEpisodes(it,navController) }




            }

            is NetworkResult.Loading ->{}

            is NetworkResult.Error ->{}






        }




       sessions.forEach  {
          Log.d("SessionData", "Session ${it.name.toString()}")
      }














        // Display sessions with a dropdown and list of episodes

        /*
            CustomComboBoxRTL1(
             relatedMovies = sessions,
                onSessionSelected=onSessionSelected




            )*/






    }


}








    @Composable
    fun EpisodesWithDropdown(
        sessions: List<MovieResult.DataMovie.Item>, // List of sessions
        onSessionSelected: (Int) -> Unit, // Callback when a session is selected
        navController: NavHostController
    ) {
        var selectedSessionIndex by remember { mutableStateOf(0) } // Tracks the selected session index

        Column(modifier = Modifier.fillMaxSize()) {
            // Dropdown for selecting sessions
            SessionDropdownMenu(
                sessions = sessions,
                selectedSession = selectedSessionIndex,
                onSessionSelected = { index ->
                    selectedSessionIndex = index // Update the selected session index
                    onSessionSelected(index) // Notify the parent with the selected index
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // LazyColumn for displaying episodes of the selected session
            Column(
                modifier = Modifier.fillMaxSize(),
                // contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            )
            {
                //
                // val selectedSession = sessions[selectedSessionIndex]
                sessions.forEach { episode ->

                    //EpisodeItem(episode) // Display each episode

                }
            }
        }
    }


    @Composable
    fun EpisodesWithDropdown2(
        productId: Int, // Product ID needed for API call
        sessions: List<MovieResult.DataMovie.Item>, // List of sessions
        viewModel: ProductDetailsViewModel // ViewModel reference
    ) {
        var selectedSessionIndex by remember { mutableStateOf(0) } // Tracks the selected session index

        // ✅ Observe episodes from ViewModel
        val episodes by viewModel.episodes1.collectAsState()

        episodes.data?.forEach {
            Log.d("episode", "episodes ${it.name}")

        }

        Log.d("episode", "episodes ")




        Column(modifier = Modifier.fillMaxSize()) {
            // Dropdown for selecting sessions
            SessionDropdownMenu(
                sessions = sessions,
                selectedSession = selectedSessionIndex,
                onSessionSelected = { index ->
                    selectedSessionIndex = index // Update selected session
                    viewModel.getSeriesEpisodes4(productId, index) // Fetch episodes
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ✅ Show episodes for the selected session
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            )
            {

                episodes.data?.forEach { episode ->


                    //  EpisodeItem(episode, navController = )


                }


            }
        }
    }


    @Composable
    fun EpisodesWithDropdown3(


        productId: Int, // Product ID needed for API call
        sessions: List<MovieResult.DataMovie.Item>, // List of sessions
        viewModel: ProductDetailsViewModel, // ViewModel reference
        navController: NavHostController
    )

    {
        var selectedSessionIndex by remember { mutableStateOf(0) } // Tracks the selected session index

        // ✅ Observe episodes from ViewModel
      // val episodes by viewModel.episodes1.collectAsState()
       val episodes by viewModel.lastSessionepisodes.collectAsState()

       /* episodes.data?.forEach {
            Log.d("episode", "episodes ${it.name}")

        }*/

        Log.d("episode", "episodes ")




        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize(0.5f))
            {

                CustomComboBoxRTL1(
                    relatedMovies = sessions,
                    selectedSessionIndex = selectedSessionIndex,
                    onSessionSelected = { index ->
                        selectedSessionIndex = index // Update selected session

                       // if(sessions.size!=index)
                        viewModel.getSeriesEpisodes5(productId, index) // Fetch episodes
                    }
                )

            }
            // Dropdown for selecting sessions


            Spacer(modifier = Modifier.height(16.dp))

            // ✅ Show episodes for the selected session
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(horizontal = 20.dp)
                ,
                verticalArrangement = Arrangement.spacedBy(8.dp)

            )
            {
                episodes.data?.movieInfo?.items?.forEach {

                    EpisodeItem(it!!,navController)

                }



              /*  episodes.data?.forEach { episode ->


                    EpisodeItem(episode, navController)


                }*/


            }
        }
    }




@Composable
fun ShowEpisodes(episodes:MovieResult,navController: NavHostController)
{
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    )
    {

        episodes.movieInfo?.items?.forEach { episode ->


            if (episode != null) {
                EpisodeItem(episode, navController)
            }


        }


    }








}




    @Composable
    fun EpisodesWithDropdown1(
        sessions: List<MovieResult.DataMovie.Item>, // List of sessions
        onSessionSelected: (Int) -> Unit // Callback when a session is selected


    ) {
        var selectedSessionIndex by remember { mutableStateOf(0) } // Tracks the selected session index

        Column(modifier = Modifier.fillMaxSize()) {
            // Dropdown for selecting sessions
            CustomComboBoxRTL1(
                relatedMovies = sessions,
                selectedSessionIndex = selectedSessionIndex,
                onSessionSelected = { index ->
                    selectedSessionIndex = index // Update the selected session index
                    onSessionSelected(index) // Notify the parent with the selected index
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // LazyColumn for displaying episodes of the selected session
            Column(
                modifier = Modifier.fillMaxSize(),
                // contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                //
                // val selectedSession = sessions[selectedSessionIndex]
                sessions.forEach { episode ->

                    //  EpisodeItem(episode) // Display each episode

                }
            }
        }
    }


    @Composable
    fun SessionDropdownMenu(
        sessions: List<MovieResult.DataMovie.Item>, // List of all sessions
        selectedSession: Int, // Currently selected session index
        onSessionSelected: (Int) -> Unit // Callback to notify the selected session index


    ) {
        var expanded by remember { mutableStateOf(false) } // Tracks dropdown expanded state
        val sessions1 = remember {
            sessions.filter {
                it.category.toString().equals("SEASON")
            }
        } // Replace isSession

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Red, shape = RoundedCornerShape(8.dp))
                .clickable { expanded = true }
                .padding(12.dp),
            contentAlignment = Alignment.Center
        )


        {
            // Display the name of the selected session
            Text(
                text = sessions.getOrNull(selectedSession)?.name ?: "Select a Session",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            // Dropdown menu items
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            )

            {
                sessions1.forEachIndexed { index, session ->
                    DropdownMenuItem(

                        onClick = {
                            expanded = false // Close the dropdown
                            onSessionSelected(index) // Pass the selected index
                        },
                        content = {
                            Text(session.name ?: "Session ${index + 1}")


                        }

                    )
                }
            }
        }
    }


    /*
@Composable
fun EpisodesWithDropdown(
    sessions: List<MovieResult.DataMovie.Item>, // List of all sessions
    selectedSession: Int, // Currently selected session index
    onSessionSelected: (Int) -> Unit
) {
    var selectedSession by remember { mutableStateOf(sessions.firstOrNull()) } // Selected session state

    Column(modifier = Modifier.fillMaxSize()) {
        // Dropdown Menu for selecting sessions
        SessionDropdownMenu(
            sessions = sessions,
            selectedSession = selectedSession,
            onSessionSelected = { session ->

                onSessionSelected(session?: return@SessionDropdownMenu)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // LazyColumn for displaying episodes of the selected session
        selectedSession?.let { session ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {


                sessions.forEach { episode ->
                    item {
                        EpisodeItem(episode)
                    }
                }
            }
        }
    }
}
*/


    /*
@Composable
fun SessionDropdownMenu(
    sessions: List<MovieResult.DataMovie.Item>,
    selectedSession: MovieResult.DataMovie.Item?,
   // onSessionSelected: (MovieResult.DataMovie.Item) -> Unit
    onSessionSelected: (Int) -> Unit // Pass the index of the selected session
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Red, shape = RoundedCornerShape(8.dp))
            .clickable { expanded = true }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = selectedSession?.name ?: "Select Session",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            sessions.forEachIndexed { index,session ->
                DropdownMenuItem(

                    onClick = {
                        expanded = false
                        onSessionSelected(index)
                    },
                    content = {
                         Text(session.name ?: "Session ${session.id}")


                    },
                )
            }
        }
    }
}*/

    @Composable
    fun EpisodeItem(
        episode: MovieResult.DataMovie.Item,
        navController: NavHostController
    ) {
        Timber.d("EpisodeItem: ${episode.name}")


        androidx.compose.material3.Card  (
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.sliderdots, shape = RoundedCornerShape(8.dp))
                .padding( 4.dp)
                .clickable {

                    navController.navigate(Screen.ProductDetails.withArgs(episode.id.toString()))


                },


            //
        )

        {

            Row(modifier = Modifier.fillMaxSize()
                .padding(top = 10.dp, start = 4.dp)
             //   .background(Color.Green),
               // verticalAlignment = Alignment.CenterVertically


            )
            {

                Box(
                    modifier = Modifier

                        .height(101.dp)

                        .width(76.dp)
                        .clip(RoundedCornerShape(8.dp))
                      // .background(Color.Red)
                       // .padding(20.dp)



                )
                {
                    AsyncImage(



                        model = if(episode.images?.get(0)?.src!!.isNotEmpty()) "https://vod.nobino.ir/vod/${episode.images.get(0)?.src}" else DEFAULT_IMAGE_POSETR,
                        contentDescription = episode.name,
                        contentScale = ContentScale.FillHeight,
                        modifier = Modifier
                            // .size(64.dp,100.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        clipToBounds = true


                    )

                }

                Spacer(modifier = Modifier.width(16.dp))

                Column (modifier =
                Modifier
                   // .background(Color.Red)
                    .fillMaxSize()
                 //   .padding(10.dp)

                ) {






                    val input =  episode.name ?: "Untitled Episode"
                    val regex = Regex("فصل.*")

                    val match = regex.find(input)
                    val result = match?.value


                    Text(
                        text = result ?: input,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.productDescription

                    )


                    HtmlText(
                        html = episode.shortDescription ?: "No description available",
                        textColor = MaterialTheme.colorScheme.productDescription


                    )






                    /* Text(
                         text = episode.shortDescription ?: "No description available",
                         fontSize = 12.sp,
                         color = Color.Gray,
                         maxLines = 2,
                         overflow = TextOverflow.Ellipsis
                     )*/
                }




            }















            /*Text(
                text = "${episode.ages} mins",
                fontSize = 12.sp,
                color = Color.Gray
            )*/
        }
    }


    @Composable
    fun CustomComboBoxRTL(

        option: List<MovieResult.DataMovie.Item>,
        // sessions: List<MovieResult.DataMovie.Item>, // List of sessions
        onSessionSelected: (Int) -> Unit // Callback when a session is selecte


    ) {


        var expanded by remember { mutableStateOf(false) }
        // var selectedOption by remember { mutableStateOf("") }
        var selectedSession by remember { mutableStateOf("") }
        val sessions = remember {
            option.filter {

                it.category.equals("SEASON")

            }
        }




        sessions.forEach {
            Log.d("selected", "options.." + it.name)

        }








        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)
        {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                var boxWidth by remember { mutableStateOf(0) }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Red, shape = RoundedCornerShape(16.dp))
                        .onGloballyPositioned { coordinates ->
                            boxWidth = coordinates.size.width
                        }
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown Icon",
                            tint = Color.White
                        )
                        androidx.compose.material3.Text(
                            text = if (selectedSession.isEmpty()) "Select an option" else selectedSession,
                            color = Color.White
                        )
                    }
                }





























                androidx.compose.material3.DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .width(with(LocalDensity.current) { boxWidth.toDp() })
                        .background(Color.Red, shape = RoundedCornerShape(16.dp))
                        .align(Alignment.TopEnd),
                    offset = DpOffset(x = 0.dp, y = 0.dp)
                ) {
                    sessions.forEachIndexed { index, session ->
                        androidx.compose.material3.DropdownMenuItem(
                            {
                                androidx.compose.material3.Text(
                                    text = session.name.toString(),
                                    color = Color.White,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 8.dp),
                                    textAlign = TextAlign.End
                                )
                            },
                            onClick = {


                                selectedSession = session.name.toString()

                                Log.d("selected", "selected option is  $selectedSession")


                                expanded = false
                                onSessionSelected(index) // Pass the selected index


                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        )
                        {

                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }


                    }
                }
            }

        }


    }


    @Composable
    fun CustomComboBoxRTL1(
        relatedMovies: List<MovieResult.DataMovie.Item>, // Raw API data
        onSessionSelected: (Int) -> Unit,
        selectedSessionIndex: Int, // Currently selected session index


    ) {
        var expanded by remember { mutableStateOf(false) }
        var selectedSession by remember { mutableStateOf("") }


        var boxWidth by remember { mutableStateOf(0) }

        // var selectedSessionIndex by remember { mutableStateOf(0) } // Tracks the selected session index


        // ✅ Filter only sessions from relatedMovies (first API call)
        val sessions = remember {
            relatedMovies.filter {
                it.category.toString().equals("SEASON")
            }
        } // Replace isSession with your session identifier

        // val  sessions=relatedMovies


        sessions.forEach {


        }






        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Red, shape = RoundedCornerShape(16.dp))
                        .onGloballyPositioned { coordinates -> boxWidth = coordinates.size.width }
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown Icon",
                            tint = Color.White
                        )
                        Text(
                            text = if (selectedSession.isEmpty()) "انتخاب فصل" else selectedSession,
                            color = Color.White,
                            style = MaterialTheme.typography.nobinoMedium
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .width(with(LocalDensity.current) { boxWidth.toDp() })
                        .background(Color.Red, shape = RoundedCornerShape(4.dp))
                )
                {
                    sessions.forEachIndexed { index, session ->
                        DropdownMenuItem(
                            content = {

                               Text(
                                    //text = session .name.toString(),
                                    text = " فصل   ${index + 1} ",

                                    color = Color.White,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 8.dp),
                                    textAlign = TextAlign.End
                                )
                            },


                            onClick = {
                                //selectedSession = session.name.toString()
                                selectedSession = " فصل  ${index + 1} "


                                expanded = false



                                onSessionSelected(index)

                                // session.id?.let { onSessionSelected(it) } // Send session ID to fetch episodes
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }


@Composable
fun MovieInfoItem(icon: ImageVector?, text: String, showSpacer: Boolean = true) {
    Row(
        modifier = Modifier
            .padding(start = 5.dp),
        // .background(Color.Blue)
        // .fillMaxHeight(),
        //  .width(70.dp),


        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,

        )

    {
        icon?.let {
            androidx.compose.material3.Icon(
                imageVector = it,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.padding(5.dp)
            )
        }

        Text(
            text = text,
            style = MaterialTheme.typography.nobinoSmall,
            modifier = Modifier.padding(5.dp)

        )
        if (showSpacer) {
            Spacer(
                modifier = Modifier
                    .height(50.dp)
                    .background(Color.White)
                    .width(1.dp)
                    .padding(horizontal = 8.dp)
            )
        }


    }
}



@Composable
fun MovieInfoRow(
    year: String,
    country: String,
    rating: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            // .padding(horizontal = 8.dp)
            .background(color = primaryDark, shape = RoundedCornerShape(8.dp))
            .border(1.dp, Color.Black, shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        // horizontalArrangement = Arrangement.SpaceEvenly
    )
    {

        MovieInfoItem(null, DigitHelper.digitByLocate(time))  // Duration
        MovieInfoItem(Icons.Default.ThumbUp, DigitHelper.digitByLocate("$rating%"))  // Rating
        MovieInfoItem(Icons.Default.Public, country)  // Country
        MovieInfoItem(Icons.Default.DateRange, DigitHelper.digitByLocate(year), false)  // Year


    }


}



