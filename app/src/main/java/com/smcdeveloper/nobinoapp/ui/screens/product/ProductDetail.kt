package com.smcdeveloper.nobinoapp.ui.screens.product

import android.annotation.SuppressLint
import android.text.method.LinkMovementMethod
import android.util.Log
import android.widget.TextView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogProperties
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.core.text.HtmlCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.ProductModel
import com.smcdeveloper.nobinoapp.data.model.prducts.UserInteractionRequest
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.component.NobinoGradientCardWithImdb
import com.smcdeveloper.nobinoapp.ui.component.ProductDetailShimmerPlaceholder
import com.smcdeveloper.nobinoapp.ui.component.ShimmerBrush
import com.smcdeveloper.nobinoapp.ui.theme.ageSelectedButton
import com.smcdeveloper.nobinoapp.ui.theme.nobinoLarge
import com.smcdeveloper.nobinoapp.ui.theme.nobinoMedium
import com.smcdeveloper.nobinoapp.ui.theme.nobinoSmall
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_14
import com.smcdeveloper.nobinoapp.ui.theme.primaryDark
import com.smcdeveloper.nobinoapp.ui.theme.roundedShape
import com.smcdeveloper.nobinoapp.util.Constants.DEFAULT_IMAGE_POSETR
import com.smcdeveloper.nobinoapp.util.Constants.USER_TOKEN
import com.smcdeveloper.nobinoapp.util.DigitHelper
import com.smcdeveloper.nobinoapp.util.ImageType
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProductDetailsViewModel
import timber.log.Timber
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ProductDetailPage(
    navController: NavHostController,


    productId: Int,

    //loginViewModel: LoginViewModel


)
{
    val dataStoreViewModel: DataStoreViewModel = hiltViewModel()
    val productDetailsViewModel: ProductDetailsViewModel = hiltViewModel()

    val systemUiController = rememberSystemUiController()
    val snackbarHostState = remember { SnackbarHostState() }





    SideEffect {
        systemUiController.setStatusBarColor(
            Color.Transparent

        )


    }


    var selectedTabIndex by remember { mutableStateOf(0) }
    val scrollState = rememberScrollState()

    // Fetch product details when the page loads
    LaunchedEffect(productId) {
        Log.d("ProductDetailPage", "Fetching product details for ID: $productId")
        productDetailsViewModel.getProductDetails(productId)
    }

    // Fetch related movies when "Related Movies" tab is selected
    val products by productDetailsViewModel.product.collectAsState()
    val relatedMovies by productDetailsViewModel.relatedMovies.collectAsState()
  //  val bookmarked by productDetailsViewModel.isBookmarked.collectAsState()
    //val isUserLogedIn = loginViewModel.isUserLogin.collectAsState()
    val isUserLogedIn = dataStoreViewModel.userLoginStatusFlow.collectAsState()
    val userInteraction by productDetailsViewModel.userInteraction.collectAsState()
    val userInteractionState by productDetailsViewModel.userInteractionState.collectAsState()
    var showUserReportDialog by remember { mutableStateOf(false) }
    val likeStatus by productDetailsViewModel.likeStatus.collectAsState()

    Timber.d("ProductDetailPage Fetching product details for ID: ${likeStatus.name}")













    LaunchedEffect(selectedTabIndex) {
        if (selectedTabIndex == 1) {
            val tag = products.data?.data?.tags?.get(1)?.id
            val tagList = products.data?.data?.tags
            val newTagString = tagList?.filter {
                it.id != "32dcb9a6-0b99-42c1-a2a0-f2dd20dbc7fa"


            }

            val newTagString1 = tagList?.filter {
                it.id != "32dcb9a6-0b99-42c1-a2a0-f2dd20dbc7fa"


            }?.map {
                it.id

            }?.subList(0, 2)


            val tagsForApi: List<String> = listOf(newTagString!![0].id, newTagString[1].id)









            Log.d("ProductDetailPage", "Fetching related movies for tag: $tag")
            Log.d("ProductDetailPage", "Fetching related movies for taglist: $newTagString1")

            productDetailsViewModel.getRelatedMovies(tags = newTagString1!!)


        }
    }


    LaunchedEffect(userInteractionState.reportTextResult) {
        Timber.d("User Interaction: ${userInteractionState.reportTextResult}")
        userInteractionState.reportTextResult?.let { message ->
            // Show the snackbar with the message from the ViewModel
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            // IMPORTANT: Tell the ViewModel the message has been shown so it doesn't show again.
            productDetailsViewModel.clearApiMessage()
        }
    }





    /*  val context = LocalContext.current
      SideEffect {
          (context as? Activity)?.let {
              WindowCompat.setDecorFitsSystemWindows(it.window, false)
          }
      }*/






    Scaffold(
        modifier = Modifier.fillMaxSize(),


           snackbarHost = {
               if(!userInteractionState.reportTextResult.isNullOrEmpty())
               SnackbarHost(hostState = snackbarHostState)

           }




    )


    {

        if (userInteractionState.showUserReportDialog) {
            ReportDialog(
                text = userInteractionState.reportText, // Use the correct state property
                feedbackMessage = userInteractionState.reportTextResult,
                isLoading = userInteractionState.isSubmittingReport,
                onDismissRequest = {
                    productDetailsViewModel.hideUserReportDialog()
                },
                onTextChanged = {
                    productDetailsViewModel.updateUserReportText(it)
                },
                onSubmitted = { reportText ->
                    productDetailsViewModel.submitUserReport(
                        productId, reportText = reportText
                    )
                }
            )
        }













        Box(
            modifier = Modifier
                .padding(bottom = 20.dp)
                .fillMaxSize()
               // .background(Color.Gray)


        )

        {


            when (products) {
                is NetworkResult.Loading -> {
                    /*val transition = rememberInfiniteTransition(label = "shimmer")
                    val translateAnim by transition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1200f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ), label = "shimmer_anim"
                    )
                    val brush = ShimmerBrush(targetValue = translateAnim)
                    BrushPainter(brush)*/



                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize(),
                               // .background(brush = brush),

                        contentAlignment = Alignment.Center
                    ) {


                          ProductDetailShimmerPlaceholder()









                       /* CircularProgressIndicator(
                            color = Color.Red,

                        )*/
                    }
                }

                is NetworkResult.Error -> {


                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Error: ${(products as NetworkResult.Error).message}")


                    }
                }

                is NetworkResult.Success -> {

                    val productData =
                        (products as NetworkResult.Success<ProductModel>).data?.data
                    val productImage = productData?.images?.let {
                        it.filter { name ->
                            name.imageType == ImageType.BANNER_MOBILE.name
                        }[0].src


                    }














                    productData?.let { product ->
                    ShowOtherProductDetailWithTabs(
                    productTitle = product.name,
                    productEnglishTitle = product.translatedName,
                    productImage = productImage ?: DEFAULT_IMAGE_POSETR,
                    productDescription = product.longDescription,
                    productApproval = 200,
                    videoUrl = product.videoLink,
                    navController = navController,
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = { index -> selectedTabIndex = index },
                    relatedMovies = relatedMovies,
                    product = product, // Pass the entire ProductModel object
                    productId = productId,
                    viewModel = productDetailsViewModel,
                  //  bookmark = bookmarked,
                    tags = product.tags,
                    isUserLogedIn = isUserLogedIn.value,
                    isLiked = product.liked,
                    isDisliked = product.disliked,
                    likeStatus = likeStatus,

                    onLikeClick = {
                        productDetailsViewModel.onLikeDislikeClicked(
                            productId,
                            ProductDetailsViewModel.LikeStatus.LIKED
                        )
                    },

                    /*if (!userInteractionState.isLikeSelected || userInteractionState.isDislikeClicked) {
                    Timber.d("User Interaction: ${it.productId} ${it.type}")
                    productDetailsViewModel.saveUserInteraction(

                    it


                    )

                    } else {

                    productDetailsViewModel.removeUserInteraction(

                    it,
                    ""


                    )


                    }


                    },*/
                    onDislikeClick =
                    {
                        productDetailsViewModel.onLikeDislikeClicked(productId, ProductDetailsViewModel.LikeStatus.DISLIKED)


                   /* if (!userInteractionState.isDislikeSelected || userInteractionState.isLikeClicked) {
                    productDetailsViewModel.saveUserInteraction(

                    userInteractionRequest = it,
                    ""


                    )

                    } else {

                    productDetailsViewModel.removeUserInteraction(


                    userInteractionRequest = it,
                    ""

                    )

                    }
*/

                    },

                    state = userInteractionState,
                    onReportIconClick = {
                    productDetailsViewModel.showUserReportDialog()

                    },
                    onSubmitReport = {

                    productDetailsViewModel.submitUserReport(
                        product.id, reportText = it



                    )
                    productDetailsViewModel.hideUserReportDialog()




                    }

                    // Timber.d("User Interaction: ${it.productId} ${it.type}")

                    )


                    }

                }
            }
        }
            ////endbox





        }





}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowOtherProductDetailWithTabs(
    productTitle: String,
    productEnglishTitle: String,
    productImage: String,
    productDescription: String,
    productApproval: Int,
    videoUrl: String?,
    navController: NavHostController,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    relatedMovies: NetworkResult<MovieResult>,
    product: ProductModel.MovieInfo,
    viewModel: ProductDetailsViewModel,
    productId: Int,
  //  bookmark: Boolean,
    tags: List<ProductModel.MovieInfo.Tag>,
    isUserLogedIn: Boolean,
    onLikeClick: (userInteractionRequest: UserInteractionRequest) -> Unit,
    onDislikeClick: (userInteractionRequest: UserInteractionRequest) -> Unit,
    isLiked: Boolean = false,
    isDisliked: Boolean = false,
    state: ProductDetailsViewModel.UserInteractionState,
    onReportIconClick: () -> Unit,
    onSubmitReport: (report:String) -> Unit,
    likeStatus: ProductDetailsViewModel.LikeStatus,
    popularityRate:Int=0





    ) {
    val scrollState = rememberScrollState() // Remember scroll state

    LazyColumn(

        modifier = Modifier.fillMaxSize()
        //.background(Color.Blue)


    )


    {

        ///Product Banner
       /* item {
            if (state.showUserReportDialog) {
                ReportDialog(
                    text = state.reportText,
                    feedbackMessage = state.reportTextResult,
                    onDismissRequest = {
                        viewModel.hideUserReportDialog()
                    },


                    onTextChanged = {
                        viewModel.updateUserReportText(it)


                    },
                    onSubmitted = onSubmitReport,



                )


            }
        }*/




   item {
       ProductBanner(
           productImage = productImage,
           productTitle = productTitle,
           productEnglishTitle = productEnglishTitle,
           productApproval = productApproval,
           videoUrl = videoUrl,
           navController = navController,
           viewModel = viewModel,
           productId = productId,
          // bookmark = bookmark,
           tags = tags,
           isUserLogedIn = isUserLogedIn,
           category = product.category,
           categoryID = 1,
           imdbRating = product.imdbRating.toString(),
           onLikeClick = onLikeClick,
           onDislikeClick = onDislikeClick,
           isLiked = isLiked,
           isDisliked = isDisliked,
           state = state,
           onReportClick = onReportIconClick,
           likeStatus = likeStatus,
           popularityRate = popularityRate


       )
   }

        /* val constarins = ConstraintSet{

             val minContent = createRefFor("minContent")
             constrain(minContent)
             {
                 top.linkTo(parent.top)
                // bottom.linkTo(parent.bottom)



             }



             val playerButton = createRefFor("playerButton")
             constrain(playerButton)
             {
                // bottom.linkTo(minContent.bottom)
                 start.linkTo(minContent.start)
                 end.linkTo(minContent.end)
                 // end.linkTo(parent.end)



             }







         }



         ConstraintLayout(
             constraintSet = constarins
             ,
             modifier = Modifier.fillMaxSize()


         )
         {
             Box(
                 modifier = Modifier.height(600.dp)
                     .fillMaxWidth()
                     .background(Color.Red)
                     .layoutId("minContent")

             )
             {
                 Text(
                     text = "Sample",
                     Modifier.layoutId("playerButton")



                 )



             }





         }*/


        //  Spacer(modifier = Modifier.height(16.dp))


        /*  if (videoUrl.isNullOrEmpty()) {
              Text(
                  text = "Video is not available for this product.",
                  color = Color.Red,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(16.dp)
              )
          }*/
        item {
            val tabTitles =
                listOf(stringResource(R.string.Description), stringResource(R.string.RelatedMovies))

            TabRow(
                selectedTabIndex = selectedTabIndex,
                backgroundColor = primaryDark,
                contentColor = Color.Red,


                )

            {


                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { onTabSelected(index) },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.nobinoMedium,
                                color = if (selectedTabIndex == index) Color.Red else Color.White

                            )


                        },
                        //   selectedContentColor = Color.Red,
                        //  unselectedContentColor = Color.White


                    )
                }


            }


            // Tabs

            /* TabRow(
             selectedTabIndex = selectedTabIndex,
             backgroundColor = Color.Black,
             contentColor = Color.Red,
             //backgroundColor = Color.Transparent,


             // divider = {},


         )


         {}*/

            // Tab Content
            when (selectedTabIndex) {
                2 -> ProductDescription(description = productDescription)
                1 -> RelatedTab(
                    relatedMovies = relatedMovies,
                    productId,
                    navController = navController
                )

                0 -> ProductDescriptionWithExtras(product = product, navController = navController)


            }
        }
    }
}

@Composable
fun ProductDescription(description: String) {
    Column(
        modifier =
            Modifier
                .padding(5.dp)
                .background(Color.LightGray)


    ) {

        Text(
            text = "Description",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )


        Text(
            text = description,
            style = MaterialTheme.typography.nobinoMedium,
            textAlign = TextAlign.Start
        )
    }
}


@Composable
fun ProductDescriptionWithExtras(
    product: ProductModel.MovieInfo,

    navController: NavHostController
    // description: String,
    // List of (Label, IconResId)
    //screenshots: List<String>, // List of screenshot URLs
    // circularImages: List<Pair<String, String>> // List of (Actor Name, Image URL)
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        // Description Text
        /* item {
             Text(
                 text = product.longDescription,
                 style = MaterialTheme.typography.body1,
                 textAlign = TextAlign.Start
             )
         }*/



        HtmlText(
            product.longDescription,
            textColor = Color.White


        )







        val firstVideo = product.videos.firstOrNull()
        val durationInSeconds = firstVideo?.duration
        val formattedTime = if (durationInSeconds != null) {
            DigitHelper.formatMsToString(durationInSeconds * 1000L)
        } else {
            // Provide a sensible default if there is no video or duration.
            "00:00"
        }



        MovieInfoRow(


            year = product.productionYear.toString(),
           // time = DigitHelper.formatMsToString(((product.videos[0].duration).let { it?.times(1000L) ?: 0 } )),
            time = formattedTime,
            rating = product.popularityRate.toString(),
            country = product.countries[0].name


        )


    }


    // Spacer
    Spacer(modifier = Modifier.height(16.dp))

    // Row with icons and labels

    /* Row(
         modifier = Modifier.fillMaxWidth(),
         horizontalArrangement = Arrangement.SpaceEvenly,
         verticalAlignment = Alignment.CenterVertically
     ) {
         product.actors.forEach { actor ->
             Column(horizontalAlignment = Alignment.CenterHorizontally) {

                 Spacer(modifier = Modifier.height(4.dp))
                 Text(
                     text = actor.name,
                     style = MaterialTheme.typography.nobinoMedium,
                     textAlign = TextAlign.Center
                 )
             }
         }
     }*/


    // Spacer
    Spacer(modifier = Modifier.height(16.dp))

    // Screenshots (LazyRow)

    /* LazyRow(
         horizontalArrangement = Arrangement.spacedBy(8.dp),
         contentPadding = PaddingValues(horizontal = 8.dp)
     )
     {
         product.actors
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
                    style = MaterialTheme.typography.nobinoSmall,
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
                    style = MaterialTheme.typography.nobinoSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White

                )


            }
        }


    }

}


@Composable
fun RelatedTab(
    relatedMovies: NetworkResult<MovieResult>, productId: Int, isSeries: Boolean = false,
    navController: NavHostController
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
            val movies = relatedMovies.data?.movieInfo?.items?.filter {
                it?.id != productId

            }
            if (movies!!.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No related movies available.")
                }
            } else {

                Column() {


                    Row()
                    {

                        LazyRow(modifier = Modifier.padding(vertical = 30.dp)) {

                            items(movies) { movie ->


                                if (movie != null) {
                                    RelatedMovieItem(
                                        movie,
                                        onItemClick = {
                                            navController.navigate(
                                                Screen.ProductDetails.withArgs(

                                                    movie.id.toString()
                                                )
                                            )


                                        })
                                }

                            }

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
fun RelatedMovieItem(
    movie: MovieResult.DataMovie.Item,
    onItemClick: () -> Unit


    ) {
    Column(
        modifier = Modifier
            .padding(8.dp)
            //.background(Color.DarkGray, RoundedCornerShape(16.dp))
            .size(96.dp, 140.dp)
            .clip(RoundedCornerShape(8.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    )


    {

        val imagePath= movie.images?.filter {

            it?.imageType=="POSTER"


        }?.filterNotNull()?.first()?.src

        AsyncImage(
            model = "https://vod.nobino.ir/vod/$imagePath",
            contentDescription = movie.name,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .size(96.dp, 120.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable {

                    onItemClick()

                }


        )



        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable {
                    onItemClick()

                },
            //.background(Color.Green),
            contentAlignment = Alignment.BottomCenter


        )
        {

            Text(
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
fun HtmlText(html: String, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            TextView(context).apply {
                text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
                movementMethod = LinkMovementMethod.getInstance() // Enables clickable links
            }
        },
        update = { textView ->
            textView.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
        },
        modifier = modifier
    )
}


@Composable
fun HtmlText(html: String, modifier: Modifier = Modifier, textColor: Color = Color.Black) {
    AndroidView(
        factory = { context ->
            TextView(context).apply {
                text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
                movementMethod = LinkMovementMethod.getInstance() // Enables clickable links
                setTextColor(textColor.toArgb())


            }
        },
        update = { textView ->
            textView.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY)
        },
        modifier = modifier
    )
}


@Composable
fun MovieInfoRow(
    year: String,
    country: String,
    rating: String,
    time: String?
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

        MovieInfoItem(null, DigitHelper.digitByLocate(time ?: "0")  )// Duration
        MovieInfoItem(Icons.Default.ThumbUp, DigitHelper.digitByLocate("$rating%"))  // Rating
        MovieInfoItem(Icons.Default.Public, country)  // Country
        MovieInfoItem(Icons.Default.DateRange, DigitHelper.digitByLocate(year), false)  // Year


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
            Icon(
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
fun CategoryChip(
    text: String = "",
    onTagClick: () -> Unit


) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp)) // Rounded shape
            .background(Color.DarkGray) // Background color
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onTagClick() }
    )
    {
        Text(
            text = text,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun CategoryChipsRow(
    modifier: Modifier,
    title1: String = "",
    title2: String = "",
    onTag1Click: () -> Unit,
    onTag2Click: () -> Unit

) {
    Row(
        modifier = modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CategoryChip(title1)
        {
            onTag1Click()
        }// Crime
        CategoryChip(title2)
        {
            onTag2Click()

        }// Action
    }
}


@Composable
fun ProductBanner(
    productImage: String,
    productTitle: String,
    productEnglishTitle: String,
    productApproval: Int,
    videoUrl: String?,
    navController: NavHostController,
    viewModel: ProductDetailsViewModel,
    //  episode: MovieResult.DataMovie.Item
    productId: Int,
   // bookmark: Boolean,
    tags: List<ProductModel.MovieInfo.Tag>,
    isUserLogedIn: Boolean,
    category: String,
    categoryID: Int,
    imdbRating: String = "",
    onLikeClick: (userInteractionRequest: UserInteractionRequest) -> Unit,
    onDislikeClick: (userInteractionRequest: UserInteractionRequest) -> Unit,
    state: ProductDetailsViewModel.UserInteractionState,
    isLiked: Boolean = false,
    isDisliked: Boolean = false,
    onReportClick: () -> Unit,
    likeStatus: ProductDetailsViewModel.LikeStatus,
    popularityRate:Int=0



) {












    val constarins = ConstraintSet {

        val (
            mainContent,
            fab, productTitle,
            productEnglishTitle,
            playerButton,
            tags,
            imdbRating,
            like_dislike


        ) = createRefsFor(
            "banner",
            "fab",
            "productTitle",
            "productEnglishTitle",
            "playerButton",
            "tags",
            "imdbRating",
            "like_dislike"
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
            top.linkTo(like_dislike.bottom, margin = 15.dp)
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
            start.linkTo(productTitle.end, margin = 40.dp)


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

        constrain(like_dislike)
        {
            top.linkTo(
                productEnglishTitle.bottom,
                margin = 15.dp

            )
            // bottom.linkTo(parent.bottom)
            start.linkTo(productTitle.start)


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
            top.linkTo(
                mainContent.top,
                //   margin = 40.dp


            )
            bottom.linkTo(
                mainContent.bottom,

                //  margin = 70.dp


            )
            start.linkTo(parent.start, margin = 20.dp)
            verticalBias = 0.35f
            // end.linkTo(parent.end)


        }






        constrain(playerButton)
        {
            // bottom.linkTo(tags.bottom)
            top.linkTo(tags.bottom, margin = 25.dp)

            // end.linkTo(mainContent.end)
            start.linkTo(mainContent.start, margin = 20.dp)
            bottom.linkTo(mainContent.bottom, margin = 20.dp)

            //   end.linkTo(minContent.end)
            // end.linkTo(parent.end)


        }


    }


    val isVideoAvailable = !videoUrl.isNullOrEmpty()
    val isUserLogin = isUserLogedIn

    //Log.d("banner", "Bookmarked is $bookmark")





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
            modifier =
                Modifier

                    .fillMaxSize()
                    .layoutId("banner"),
            contentScale = ContentScale.FillBounds,
            placeholder = run {
                val transition = rememberInfiniteTransition(label = "shimmer")
                val translateAnim by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1200f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ), label = "shimmer_anim"
                )
                val brush = ShimmerBrush(targetValue = translateAnim)
                BrushPainter(brush)
            }


        )
        FloatingActionButtons(
            modifier = Modifier
                .layoutId("fab")
            //.background(Color.Cyan)
            //  .fillMaxWidth(0.5f)
            ,
            navController, viewModel,
            productId,
           // bookmark,
            isUserLogedIn
        )

        if (imdbRating != "0.0" && imdbRating != "null") {

            NobinoGradientCardWithImdb(
                modifier = Modifier.layoutId("imdbRating"),

                text = imdbRating
            )
        }
        /*
          Text(
              "hi there....",
              style = MaterialTheme.typography.nobinoMedium,
              modifier = Modifier
                  .layoutId("rating")
                //  .size(height = 120.dp,width = 160.dp)
                  .background(Color.Yellow)
          )*/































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


        ShowLikeRow(
            modifier =
                Modifier.layoutId("like_dislike"),


            onLikeClick = {
                if (isUserLogedIn) {
                    Timber.d("onLikeClick")
                    val userInteractionRequest = UserInteractionRequest(
                        productId = productId,
                        type = "LIKE"

                    )



                    onLikeClick(userInteractionRequest)

                } else {


                    navController.navigate(Screen.SignUp.route)


                }


            },
            onDislikeClick = {

                if (isUserLogedIn) {


                    val userInteractionRequest = UserInteractionRequest(
                        productId = productId,
                        type = "DISLIKE"

                    )
                    onDislikeClick(userInteractionRequest)
                } else {
                    navController.navigate(Screen.SignUp.route)

                }


            },
            state = state,
            isLiked = isLiked,
            isDisliked = isDisliked,
            onReportClick = onReportClick,
            likeStatus = likeStatus


        )


        val productTag = tags.filter {
            !it.invisible


        }




        if (productTag.isNotEmpty())
            if (productTag.size >= 2)
                CategoryChipsRow(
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


        // CategoryChipsRow(productTag[0].name,"")


        // Text("SAmple.. ${episode.name}")


        //   Spacer(modifier = Modifier.height(100.dp))

        Button(
            modifier = Modifier.layoutId("playerButton"),
            //  modifier = Modifier.width(150.dp),
            onClick = {
                if ((isVideoAvailable && isUserLogin) || isUserLogedIn) {

                    val encodedUrl =
                        URLEncoder.encode(videoUrl, StandardCharsets.UTF_8.toString())
                    Log.d("ProductBanner", "Navigating to video player with URL: $encodedUrl")

                    navController.navigate(
                        Screen.VideoPlayerScreen.withArgs(
                            encodedUrl,
                            productId.toString()


                        )
                    )

                    // navController.navigate(Screen.VideoPlayerScreen.route+"/$encodedUrl+/$productId")
                } else {


                    navController.navigate(Screen.SignUp.route)


                }


            },
            // enabled = isVideoAvailable && isUserLogin,
            colors = ButtonDefaults.buttonColors(


                contentColor = if ((isVideoAvailable && isUserLogin) || isUserLogedIn) Color.Red else Color.Gray,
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
                text = if ((isVideoAvailable && isUserLogin) || isUserLogedIn) stringResource(R.string.PlayMovie) else stringResource(
                    R.string.LoginFirst
                ),
                style = MaterialTheme.typography.nobinoLarge
            )
        }
    }


}


@Composable
fun FloatingActionButtons(
    modifier: Modifier,
    navController: NavHostController,
    viewModel: ProductDetailsViewModel,
    productId: Int,
  //  bookmark: Boolean,
    isUserLogedIn: Boolean
) {


    // val bookmarkState = remember {  mutableStateOf(false)}
    val bookmarkStat by viewModel.isBookmarked.collectAsState()

    Log.d("bookmark ", "bookmark state $bookmarkStat")














    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    )

    {
        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        )
        {
            TransparentBookmarkIconButton(
                isBookmark = bookmarkStat,
                icon = painterResource(R.drawable.bookmark),



                contentDescription = "Bookmark",
                onClick = {

                    // 3. The onClick is now a single, clean call to the ViewModel's "smart" handler.
                    //    All the complex logic (save vs. remove) is now inside the ViewModel.
                    if (isUserLogedIn) {
                        viewModel.onBookmarkClicked(productId)
                    }
                    else {
                        navController.navigate(Screen.SignUp.route)
                    }

















                    /* Handle bookmark action */


                },


            )


            // Share button
            TransparentIconButton(
                icon = painterResource(R.drawable.share),
                contentDescription = "Share",
                onClick = { /* Handle share action */ }
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Bookmark button

        }




        // Back button
        TransparentIconButton(
            icon = painterResource(R.drawable.left),
            contentDescription = "Back",
            onClick = { navController.navigateUp() },

            )


    }
}


@Composable
fun TransparentBookmarkIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    isBookmark: Boolean = false
) {
   // var isSelected by remember { mutableStateOf(false) }




    //Log.d("stat", "Loading ... Bookmark:$isBookmark Selected $isSelected")

    IconButton(
        onClick = {
           // isSelected = !isSelected // ✅ Toggle selection state


            onClick()
            //Log.d("stat", "Bookmark:$isBookmark Selected $isSelected")
        },
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f)) // ✅ Semi-transparent background
    )
    {
        Icon(


            painter = icon,
            contentDescription = contentDescription,
            tint = if (isBookmark) Color.Red else Color.White, // ✅ Change icon color when selected
            modifier = Modifier.size(24.dp)
        )
    }
}


@Composable
fun TransparentIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,

    ) {
    var isSelected by remember { mutableStateOf(false) }



    IconButton(
        onClick = {
            isSelected = !isSelected // ✅ Toggle selection state
            onClick()

        },
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f)) // ✅ Semi-transparent background
    )
    {
        Icon(


            painter = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) Color.Red else Color.White, // ✅ Change icon color when selected
            modifier = Modifier.size(24.dp)
        )
    }
}


@Composable
fun TransparentLikeDislikeIconButton(
    icon: Painter,
    contentDescription: String,
    onIconClick: () -> Unit,
    //  onUserInteraction: (userInteractionRequest: UserInteractionRequest) -> Unit,
    color: Color,
    modifier: Modifier,
    isSelected: Boolean = false


) {
    // var isSelected by remember { mutableStateOf(false) }


    IconButton(
        onClick = {
            Timber.d("onClick")

            // isSelected = !isSelected // ✅ Toggle selection state
            onIconClick()


        },
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f)) // ✅ Semi-transparent background
    )
    {
        Icon(


            painter = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) color else Color.White, // ✅ Change icon color when selected
            modifier = Modifier.size(24.dp)

        )
    }
}


@Composable
fun TransparentReportIconButton(
    icon: Painter,
    contentDescription: String,
    onIconClick: () -> Unit,
    //  onUserInteraction: (userInteractionRequest: UserInteractionRequest) -> Unit,
    color: Color,
    modifier: Modifier,
    isSelected: Boolean = false


) {
    // var isSelected by remember { mutableStateOf(false) }


    IconButton(
        onClick = {
            Timber.d("onClick")

            // isSelected = !isSelected // ✅ Toggle selection state
            onIconClick()


        },
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f)) // ✅ Semi-transparent background
    )
    {
        Icon(


            painter = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) color else Color.White, // ✅ Change icon color when selected
            modifier = Modifier.size(24.dp)

        )
    }
}


@Composable
fun ShowLikeRow(
    modifier: Modifier,
    onLikeClick: () -> Unit,
    onDislikeClick: () -> Unit,
    onReportClick: () -> Unit,
    likeStatus: ProductDetailsViewModel.LikeStatus,
    state: ProductDetailsViewModel.UserInteractionState,
    isLiked: Boolean = false,
    isDisliked: Boolean = false,


    ) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    )
    {
        TransparentLikeDislikeIconButton(

            modifier = modifier,
            icon = painterResource(R.drawable.like),
            contentDescription = "Like",
            // onClick = onLikeClick,
            onIconClick = {
                Timber.d("onLikeClick")
                onLikeClick()


            },
            color = Color.Green,
            isSelected = (likeStatus == ProductDetailsViewModel.LikeStatus.LIKED)


        )

        TransparentLikeDislikeIconButton(

            icon = painterResource(R.drawable.dislike),
            modifier = modifier,


            contentDescription = "dislike",
            onIconClick =
                onDislikeClick,
            //  onUserInteraction = onDislikeClick,
            //onClick = onDislikeClick


            color = Color.Red,
            isSelected =  (likeStatus == ProductDetailsViewModel.LikeStatus.DISLIKED)


        )

        TransparentReportIconButton(
            icon = painterResource(R.drawable.report),
            modifier = modifier,
            contentDescription = "dislike",
            onIconClick = onReportClick,
            color = Color.Red,


            )


    }


}


@Preview(showBackground = true)
@Composable
fun show() {
    Text("-------")
    NobinoGradientCardWithImdb(
        modifier = Modifier,
        text = "99999"


    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDialog(
    onDismissRequest: () -> Unit,
    onTextChanged: (String) -> Unit,
    onSubmitted: (reportText: String) -> Unit,
    text: String? = "",
    isLoading: Boolean = false,
    feedbackMessage: String?,
    // viewModel: ProductDetailsViewModel


    ) {

    //  val reportResult= viewModel.userInteractionState.collectAsState()



   // val reportText by remember { mutableStateOf("") }
    BasicAlertDialog(
        onDismissRequest = {
            // Only allow dismissing (e.g., by clicking outside) if not currently loading.
            if (!isLoading) onDismissRequest()
        }
    ) {
        // --- 1. CREATE THE DIALOG'S APPEARANCE ---
        // We build the visual container for our content manually.
        Column(
            modifier = Modifier
                .width(300.dp) // Control the size of the dialog
                .background(
                    color = MaterialTheme.colorScheme.surface, // Use a theme color for the background
                    shape = RoundedCornerShape(16.dp) // Give it rounded corners
                )
                .padding(24.dp) // Add internal padding for the content
        ) {
            // --- 2. DIALOG CONTENT ---
            // Title
            Text(
                text = "ثبت گزارش تخلف", // "Submit a Report"
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Body: Show EITHER the input field OR the feedback message.
            if (!feedbackMessage.isNullOrBlank()) {
                // If there's a feedback message, show it.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp), // Give it a fixed height
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Otherwise, show the input TextField.
                Column {
                    Text(
                        "پبام گزارش", // "Report Message"
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = text.toString(), // BIND to the ViewModel's state
                        onValueChange = onTextChanged, // REPORT changes up to the ViewModel
                        maxLines = 10,
                        enabled = !isLoading, // Disable the text field while loading
                        modifier = Modifier
                            .height(150.dp)
                            .fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 3. ACTION BUTTON ---
            // We align the button to the end (right side) manually.
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                // If there's feedback, the button's text and action change to "OK".
                if (!feedbackMessage.isNullOrBlank()) {
                    Button(onClick = onDismissRequest) {
                        Text("باشه") // "OK"
                    }
                } else {
                    // Otherwise, it's the "Submit" button.
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSubmitted(text.toString()) },
                        enabled = !isLoading, // Disable button while loading
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        if (isLoading) {
                            // Show a spinner on the button itself for excellent UX.
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("تایید") // "Confirm"
                        }
                    }
                }
            }
        }
    }









    /**

    BasicAlertDialog(

        modifier = Modifier
            .size(300.dp, 400.dp)
            .background(MaterialTheme.colorScheme.ageSelectedButton),
        onDismissRequest =
            {
                  if(!isLoading)
                      onDismissRequest()
            },

        // properties = DialogProperties(),
        content =


            {
                Column(
                    modifier = Modifier.padding(16.dp)

                )
                {

                    Text("ثبت گزارش تخلف")

                    // Body: Show EITHER the input field OR the feedback message.
                    if (!feedbackMessage.isNullOrBlank()) {
                        // If there's a feedback message, show it.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp), // Give it a fixed height
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = feedbackMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    else{

                        Column {
                            Text(
                                "پبام گزارش",
                                style = MaterialTheme.typography.nobinoVazir_14,


                                )
                            TextField(

                                value = text.toString(),
                                onValueChange = onTextChanged,
                                maxLines = 20,
                                modifier = Modifier
                                    .height(200.dp)
                                    .padding(16.dp),
                                textStyle = MaterialTheme.typography.nobinoVazir_14,


                                )








                        }










                    }

                    Spacer(modifier = Modifier.height(24.dp))








                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    )

                    {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                // Submit the current text from the ViewModel's state.
                                onSubmitted(text.toString())
                            },
                            enabled = !isLoading, // Disable button while loading
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red,
                            )
                        )


                        {
                            if (isLoading) {
                                // Show a spinner on the button itself for excellent UX.
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("تایید") // "Confirm"
                            }
                        }


                    }

                    // Text("reportResult $text")


                }

            })

    */
}
