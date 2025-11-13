package com.smcdeveloper.nobinoapp.navigation


import OtpValidationScreen
import RegisterScreen
import SubscriptionSelectionPage
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

import androidx.navigation.NavArgument
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.smcdeveloper.nobinoapp.ui.screens.Actors.ActorScreen
import com.smcdeveloper.nobinoapp.ui.screens.bs.BoxScreen
import com.smcdeveloper.nobinoapp.ui.screens.categories.Categories
import com.smcdeveloper.nobinoapp.ui.screens.search.BottomSheetSearch
import com.smcdeveloper.nobinoapp.ui.player.VideoPlay
import com.smcdeveloper.nobinoapp.ui.screens.favorit.FavoriteScreen
import com.smcdeveloper.nobinoapp.ui.screens.home.HomeScreen
import com.smcdeveloper.nobinoapp.ui.screens.home.KidsScreen
import com.smcdeveloper.nobinoapp.ui.screens.login.LoginScreen
import com.smcdeveloper.nobinoapp.ui.screens.movie.MovieScreen
import com.smcdeveloper.nobinoapp.ui.screens.product.ProductDetailPage
import com.smcdeveloper.nobinoapp.ui.screens.product.ProductScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.ContactUs
import com.smcdeveloper.nobinoapp.ui.screens.profile.EditUserInfoPage
import com.smcdeveloper.nobinoapp.ui.screens.profile.FaqScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.NewMemberPage
import com.smcdeveloper.nobinoapp.ui.screens.profile.PaymentHistoryPage
import com.smcdeveloper.nobinoapp.ui.screens.profile.PaymentResultScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.ProfilePictureSelectionPage
import com.smcdeveloper.nobinoapp.ui.screens.profile.ProfileScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.SubscriptionConfirmationPage
import com.smcdeveloper.nobinoapp.ui.screens.search.Search
import com.smcdeveloper.nobinoapp.ui.screens.series.SeriesDetailPage
import com.smcdeveloper.nobinoapp.ui.screens.series.SeriesScreen
import com.smcdeveloper.nobinoapp.ui.screens.splash.SplashScreen
import com.smcdeveloper.nobinoapp.ui.screens.training.TrainingScreen
import com.smcdeveloper.nobinoapp.util.AgeSelection
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.LoginViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProfileViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets


@Composable
fun SetupNavGraph(
    navController: NavHostController,
   // loginViewModel: LoginViewModel,
    //dataStoreViewModel: DataStoreViewModel


) {

    val sharedDataStoreViewModel: DataStoreViewModel = hiltViewModel()
    val sharedProfileViewModel: ProfileViewModel = hiltViewModel()
   // val sharedLoginViewModel: LoginViewModel = hiltViewModel()


    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route


    )



    {

        composable(route = Screen.Splash.route) {
            SplashScreen(navController = navController)


        }
        composable(route = Screen.Login.route) {
            LoginScreen(navController = navController)


        }







        composable(route = Screen.SignUp.route) {

            RegisterScreen(
                navController = navController,
                dataStoreViewModel = sharedDataStoreViewModel,
                profileViewModel = sharedProfileViewModel,



            )


        }
        composable(route = Screen.BoxScreen.route) {
            BoxScreen(navController = navController)


        }

        composable(route = Screen.Search.route) {
            Search(navController = navController)


        }
        composable(route = Screen.Profile.route) {
            Log.d("navhost","Profile Screen")
            ProfileScreen(
                navController = navController,
                //loginViewModel = loginViewModel,
                dataStore = sharedDataStoreViewModel,
                profileViewModel = sharedProfileViewModel,
               // loginViewModel = sharedLoginViewModel
            )


        }
        composable(route = Screen.Favorite.route) {
            FavoriteScreen(navController = navController)



        }

        composable(route = Screen.Categories.route) {
            Categories(navController = navController)


        }

        composable(route =

        Screen.Home.route

        ) {
            Log.d("navhost","Home Screen")
            HomeScreen(navController = navController,dataStoreViewModel = sharedDataStoreViewModel)


        }










        composable(route = Screen.EditProfile.route) {
            EditUserInfoPage(navController = navController)


        }


        composable(route = Screen.ContactUs.route) {

            Log.d("navhost","Contact Us Scrren")
            ContactUs(navController)


        }





        composable(route = Screen.BuySubscription.route) {
            SubscriptionSelectionPage(navController = navController)


        }

        composable(route = Screen.FAQ.route) {
            FaqScreen(navController = navController)


        }

        composable(route = Screen.TermsAndConditions.route) {
            HomeScreen(navController = navController, dataStoreViewModel = sharedDataStoreViewModel)


        }

        composable(route = Screen.Logout.route) {
            HomeScreen(navController = navController, dataStoreViewModel = sharedDataStoreViewModel)

        }



























        composable(route = Screen.Series.route) {
            SeriesScreen(navController = navController)


        }


        composable(
            route = "${Screen.DemoScreen.route}/?tags={tags}?categoryName={categoryName}?categoryId={categoryId}?sourceRequest={sourceRequest}",
            arguments = listOf(
                navArgument("tags")

            {
                type =NavType.StringType

            },
                navArgument("categoryName")

                {
                    type =NavType.StringType

                },
                navArgument("categoryId")

                {
                    type =NavType.IntType

                },
                navArgument("sourceRequest")

                {
                    type =NavType.StringType

                },






                )


            )


        { backStackEntry->

            val tags = backStackEntry.arguments?.getString("tags") ?: ""


            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            val categoryId = backStackEntry.arguments?.getInt("categoryId") ?: 1
            val sourceRequest = backStackEntry.arguments?.getString("sourceRequest") ?: ""


            BottomSheetSearch(
                navController = navController,
                tags = tags,
                categoryName = categoryName,
                categoryId = categoryId,
                sourceRequest = sourceRequest



            )

        }



        composable(
            route = Screen.DemoScreen.route)


        {



            BottomSheetSearch(navController = navController, tags = "")

        }









           // MovieScreen1()
           // DemoDialogSearch(navController = navController)
            //TestScreen(navController)
           // test1(navController,viewModel)
           // FavoriteScreen(navController)
           // Search(navController)











        composable(
          //  val otpRoute = "${Screen.OtpValidation.route}/{refNumber}?name={name}&username={username}&avatarId={avatarId}"
          //  route = Screen.OtpValidation.route +"/{refNumber}?name={name}?username={username}&avatarId={avatarId}",

            route = "${Screen.OtpValidation.route}/{mode}/{refNumber}?profileId={profileId}&name={name}&username={username}&avatarId={avatarId}&selectedAge={selectedAge}",






            arguments = listOf(

                navArgument("mode")
                {
                    type = NavType.StringType
                },
                navArgument("profileId")
                {
                    type = NavType.IntType
                    defaultValue=1



    },





                navArgument("refNumber")
            {
                type = NavType.StringType
            },

                navArgument("name")
                {
                    type = NavType.StringType
                    defaultValue=""
                    nullable=true
                },


                navArgument("username")
                {
                    type = NavType.StringType
                    defaultValue=""
                    nullable=true
                },
                navArgument("avatarId")
                {
                    type = NavType.IntType
                    defaultValue=1

                },
                navArgument("selectedAge")
                {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true

                }



                )


        )


        {
            backStackEntry->

            val mode = backStackEntry.arguments?.getString("mode") ?: ""
            val refNumber = backStackEntry.arguments?.getString("refNumber") ?: ""
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val selectedAge = backStackEntry.arguments?.getString("selectedAge") ?: ""
            val profileId = backStackEntry.arguments?.getInt("profileId") ?: 1

            OtpValidationScreen(
                mode = mode,
                navController = navController,
                refNumber = refNumber,
                name= name,
                username= backStackEntry.arguments?.getString("username").toString(),
                avatarId =  backStackEntry.arguments?.getInt("avatarId") ?: 1,
              //  loginViewModel = loginViewModel,
                profileId = profileId,
                dataStoreViewModel = sharedDataStoreViewModel,
                profileViewModel = sharedProfileViewModel,
              //  loginViewModel = sharedLoginViewModel,

                selectedAge = selectedAge


            )




        }






        composable(
            route = Screen.PaymentResult.route + "/{planId}/{discountCode}/{id}",
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "nobinoapp://payment_result_screen/{planId}/{discountCode}/{id}"
                }
            ),
            arguments = listOf(
                navArgument("planId")
                {
                    type = NavType.IntType
                },

                navArgument("discountCode")
                {
                    type = NavType.StringType
                }

            )






        )


        {

                backStackEntry ->
            val planId = backStackEntry.arguments?.getInt("planId") ?: 1
            val discountCode = backStackEntry.arguments?.getString("discountCode") ?: ""
            val id = backStackEntry.arguments?.getString("id") ?: ""



            PaymentResultScreen(planId = planId, discountCode = discountCode,id=id)


        }






















        composable(route = Screen.Product.route + "/{tags}/{category}/{categoryName}",




            arguments = listOf(
                navArgument("tags") {
                    type = NavType.StringType


                },

                navArgument("category") {
                    type = NavType.StringType
                },
                navArgument("categoryName")
                {
                    type=NavType.StringType

                }


            )


        )


        {


            val tagsJson = it.arguments?.getString("tags")
          //  val tagsList: List<String> = Gson().fromJson(tagsJson, object : TypeToken<List<String>>() {}.type)



            val tag = it.arguments?.getString("tags")
            val category = it.arguments?.getString("category")
            val categoryTitle =it.arguments?.getString("categoryName")




            if (tag != null) {
                ProductScreen(
                    navController = navController,
                    tag = tag,
                    categoryName = category.orEmpty(),
                    categoryTitle = categoryTitle.orEmpty()



                )
            }


        }


        composable(route = Screen.ProductDetails.route + "/{productId}",
            arguments = listOf(
                navArgument("productId")
                {
                    type = NavType.IntType

                }

            )
        )


        {
            val productId = it.arguments?.getInt("productId")
            if (productId != null) {
                ProductDetailPage(
                    navController = navController,

                    productId = productId,
                   // dataStoreViewModel = dataStoreViewModel,
                   // loginViewModel = loginViewModel


                )
            }


        }


        composable(route = Screen.SeriesDetailScreen.route + "/{productId}",
            arguments = listOf(
                navArgument("productId")
                {
                    type = NavType.IntType

                }

            )
        )


        {
            val productId = it.arguments?.getInt("productId")
            if (productId != null) {
               SeriesDetailPage(
                    navController = navController,

                    productId = productId,
                  // dataStoreViewModel = dataStoreViewModel
                  // loginViewModel = loginViewModel


                )
            }


        }

        composable(route=Screen.Kids.route)
        {
            KidsScreen(navController=navController)

        }



        composable(route=Screen.NewMember.route)
        {
            NewMemberPage(navController= navController)

        }


        composable(route="${Screen.NewMemberSelection.route}?name={name}&age={age}",
           arguments = listOf(
               navArgument("name")
               {
                   type=NavType.StringType
                   defaultValue=""


               },

               navArgument("age")
               {
                   type=NavType.StringType
                   defaultValue=""


               }



           ))



        {



           val name = it.arguments?.getString("name")
           val age = it.arguments?.getString("age")

            ProfilePictureSelectionPage(
                navController= navController,
                name = name.toString(),
                selectedAge = age.toString()


            )

        }

























        composable(route = Screen.VideoPlayerScreen.route + "/{videoUrl}/{productId}",
            arguments = listOf(
                navArgument("videoUrl")
                {
                    type = NavType.StringType

                },

                  navArgument("productId")
                {
                    type = NavType.StringType

                }


            )


        )
        {

            val videoUrl = it.arguments?.getString("videoUrl").toString()
            val productId = it.arguments?.getString("productId").toString()
            val videoUrlDecode = URLDecoder.decode(videoUrl, StandardCharsets.UTF_8.toString())
            Log.d("ProductBanner", "Navigating to video player with ORIGINAL_URL: $videoUrl")
            Log.d("ProductBanner", "Navigating to video player with DECODED_URL: $videoUrlDecode")



         //   VideoPlay(videoUrl=videoUrlDecode, productId = productId)
            VideoPlay(productId = productId)
          //  VideoPlay(videoUrl=videoUrl, productId = productId)



        }







        /////
        composable(route = Screen.Movies.route) {
            MovieScreen(navController = navController)


        }


        composable(route = Screen.Actors.route+"/{id}",

            arguments = listOf(navArgument("id")
            {
                type=NavType.IntType


            }





        )
        )

            {

                val id = it.arguments?.getInt("id")





                if (id != null) {
                    ActorScreen(navController = navController, actorId = id)
                }


        }




        composable(route = Screen.PaymentHistory.route) {
            PaymentHistoryPage(navController = navController)


        }







        composable(route = Screen.Training.route) {
            TrainingScreen(navController = navController)


        }

        composable(route = Screen.SubscriptionConfirmation.route+"/{id}",

            arguments = listOf(navArgument("id")
            {
                type=NavType.StringType


            }

            )

        )


            {

            val id = it.arguments?.getString("id")




                SubscriptionConfirmationPage(navController=navController, planid = id.toString())















        }










    }
}













