package com.smcdeveloper.nobinoapp.navigation


import OtpValidationRoute
import RegisterScreen
import SubscriptionSelectionPage
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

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
import com.smcdeveloper.nobinoapp.ui.screens.payment.PaymentResultProcess
import com.smcdeveloper.nobinoapp.ui.screens.product.KidsAgeSection
import com.smcdeveloper.nobinoapp.ui.screens.product.ProductDetailPage
import com.smcdeveloper.nobinoapp.ui.screens.product.ProductScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.ContactUs
import com.smcdeveloper.nobinoapp.ui.screens.profile.EditUserInfoPage
import com.smcdeveloper.nobinoapp.ui.screens.profile.FaqScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.NewMemberPage
import com.smcdeveloper.nobinoapp.ui.screens.profile.PaymentHistoryPage
import com.smcdeveloper.nobinoapp.ui.screens.payment.PaymentResultScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.ProfilePictureSelectionPage
import com.smcdeveloper.nobinoapp.ui.screens.profile.ProfileScreen
import com.smcdeveloper.nobinoapp.ui.screens.profile.SubscriptionConfirmationPage
import com.smcdeveloper.nobinoapp.ui.screens.search.Search
import com.smcdeveloper.nobinoapp.ui.screens.series.SeriesDetailPage
import com.smcdeveloper.nobinoapp.ui.screens.series.SeriesScreen
import com.smcdeveloper.nobinoapp.ui.screens.splash.SplashScreen
import com.smcdeveloper.nobinoapp.ui.screens.training.TrainingScreen
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.LoginViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProfileAvatarViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProfileViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets


@Composable
fun SetupNavGraph(
    navController: NavHostController,
    context: Context
    // loginViewModel: LoginViewModel,
    //dataStoreViewModel: DataStoreViewModel


) {

    val sharedDataStoreViewModel: DataStoreViewModel = hiltViewModel()
    val sharedProfileViewModel: ProfileViewModel = hiltViewModel()
    val sharedLoginViewModel: LoginViewModel = hiltViewModel()
    val sharedProfileAvatarViewModel: ProfileAvatarViewModel = hiltViewModel()

    // val context=localContext.current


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

        composable(

            route = Screen.KidsByAge.route + "/{ageRange}/{age}",
            arguments = listOf(
                navArgument("ageRange")
                {
                    type = NavType.StringType


                },

                navArgument("age")
                {
                    type = NavType.StringType


                },


            )




            ,
        )


        {
            val ageRangesString = it.arguments?.getString("ageRange") ?: ""
            val age = it.arguments?.getString("age") ?: ""

            val ageRangeList: List<String> = ageRangesString.split(',').filter { it.isNotBlank() }



            KidsAgeSection(
                navController = navController,
                ageRange = ageRangeList,
                age = age


            )

        }


















        composable(route = Screen.SignUp.route) {


            // 2. Collect the UI state from the ViewModel.
            val registerState by sharedProfileViewModel.registerUiState.collectAsState()
            Log.d("navhost", "SignUp Screen..${registerState.phoneNumber}")
            Log.d("navhost", "SignUp Screen..${registerState.isLoading}")
            Log.d("navhost", "SignUp Screen..${registerState.isPhoneValid}")
            Log.d("navhost", "SignUp Screen..${registerState.phoneNumber}")


            // Local UI state (like a checkbox) can live here.
            //  var isAgreementChecked by remember { mutableStateOf(false) }

            // 3. Handle navigation and other side effects HERE.
            LaunchedEffect(registerState.refNumber) {
                registerState.refNumber?.let { refNum ->
                    // Navigate to the OTP screen when refNumber appears
                    //  "${Screen.OtpValidation.route}/SubProfile/SubProfile?name=$name&username=avatar&avatarId=${state.avatarId}&selectedAge=$selectedAge")

                    //   navController.navigate(Screen.OtpValidation.withArgs(phone = registerState.phoneNumber,refNum))
                    navController.navigate(

                        route = "${Screen.OtpValidation.route}/mode/$refNum?userPhone=${registerState.phoneNumber}&profileId=1&name=1&username=1&avatarId=1&selectedAge=1",


                        )


                    // IMPORTANT: Tell the ViewModel we're done to prevent re-navigation
                    sharedProfileViewModel.onOtpNavigationComplete()
                }
            }


            LaunchedEffect(registerState.error) {
                // Show a toast for any errors
                registerState.error?.let { errorMessage ->
                    // Toast.makeText(context, errorMessage, ...).show()
                }
            }

            RegisterScreen(
                uiState = registerState,
                //  isAgreementChecked = isAgreementChecked,
                onPhoneNumberChange = { newNumber ->
                    // Event up -> Call ViewModel function
                    sharedProfileViewModel.onPhoneNumberChange(newNumber)
                },
                onAgreementCheckedChange = { isChecked ->
                    // Handle local UI state change
                    //  isAgreementChecked = isChecked
                },
                onGetOtpClick = {
                    // Event up -> Call ViewModel function
                    sharedProfileViewModel.getOtp()
                }
            )


            /*
                        RegisterScreen1(
                            navController = navController,
                            dataStoreViewModel = sharedDataStoreViewModel,
                            profileViewModel = sharedProfileViewModel,



                        )*/


        }
        composable(route = Screen.BoxScreen.route) {
            BoxScreen(navController = navController)


        }

        composable(route = Screen.Search.route) {
            Search(navController = navController)


        }
        composable(route = Screen.Profile.route) {
            Log.d("navhost", "Profile Screen")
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

        composable(
            route =

                Screen.Home.route

        ) {
            Log.d("navhost", "Home Screen")
            HomeScreen(
                navController = navController,
                dataStoreViewModel = sharedDataStoreViewModel,





            )


        }










        composable(route = Screen.EditProfile.route) {
            EditUserInfoPage(navController = navController)


        }


        composable(route = Screen.ContactUs.route) {

            Log.d("navhost", "Contact Us Scrren")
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
                    type = NavType.StringType

                },
                navArgument("categoryName")

                {
                    type = NavType.StringType

                },
                navArgument("categoryId")

                {
                    type = NavType.IntType

                },
                navArgument("sourceRequest")

                {
                    type = NavType.StringType

                },


                )


        )


        { backStackEntry ->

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
            route = Screen.DemoScreen.route
        )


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

            route = "${Screen.OtpValidation.route}/{mode}/{refNumber}?userPhone={userPhone}&profileId={profileId}&name={name}&username={username}&avatarId={avatarId}&selectedAge={selectedAge}",


            arguments = listOf(

                navArgument("mode")
                {
                    type = NavType.StringType
                },
                navArgument("profileId")
                {
                    type = NavType.IntType
                    defaultValue = 1


                },


                navArgument("refNumber")
                {
                    type = NavType.StringType
                },

                navArgument("name")
                {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                },

                navArgument("userPhone")
                {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                },


                navArgument("username")
                {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                },
                navArgument("avatarId")
                {
                    type = NavType.IntType
                    defaultValue = 1

                },
                navArgument("selectedAge")
                {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true

                }


            )


        )


        { backStackEntry ->

            val mode = backStackEntry.arguments?.getString("mode") ?: ""
            val refNumber = backStackEntry.arguments?.getString("refNumber") ?: ""
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val selectedAge = backStackEntry.arguments?.getString("selectedAge") ?: ""
            val profileId = backStackEntry.arguments?.getInt("profileId") ?: 1
            val avatarId = backStackEntry.arguments?.getInt("avatarId") ?: 1
            val username = backStackEntry.arguments?.getString("username") ?: ""
            // val age = backStackEntry.arguments?.getString("age") ?: ""
            val phone = backStackEntry.arguments?.getString("userPhone") ?: ""
            //   val otpState by sharedProfileViewModel.otpValidationState.collectAsState()

            /* LaunchedEffect(otpState.isOtpInvalid) {
                 Log.d("navhost", "is otp valid  ${otpState.isOtpInvalid}")
                 // We trigger the clear action when the state goes from TRUE -> FALSE.
                 // This means the 2-second delay in the ViewModel has just finished.
                *//* if (!otpState.isOtpInvalid && otpState.error == null) {
                    otpValues = List(5) { "" }
                }*//*
            }


            Log.d("navhost", "is otp invalid ${otpState.isOtpInvalid}")*/


            // State for the OTP text fields is managed here at the top level.

            /**
            ///////OLD LAUNCHED EFFCTS

            // 4. Handle ALL side-effects (API calls, navigation) in LaunchedEffects.
            // This is where your `initiateProfileCreation` logic goes.
            LaunchedEffect(key1 = refNumber, key2 = mode) {
            if (mode == "SubProfile" && refNumber.isNotBlank()) {
            val userToken = sharedDataStoreViewModel.userTokenFlow.first() // Get token once
            sharedProfileViewModel.initiateProfileCreation(
            auth = "Bearer $userToken",
            name = name, // from nav args
            username = username, // from nav args
            avatarId = avatarId, // from nav args
            age = age // from nav args
            )
            } else if (mode == "Activate") {

            sharedProfileViewModel.completeProfileActivation(refNumber,profileId)
            // dataStoreViewModel.saveUserProfileIdKey(profileId)
            sharedDataStoreViewModel.saveUserProfileIdFlow(profileId)
            navController.navigate(Screen.Profile.route)
            {
            popUpTo(Screen.Profile.route) {
            inclusive = true
            }


            }









            }
            }

            // This is the single, robust, sequential login flow.
            LaunchedEffect(loginResponse) {
            Log.d("navhost","Login Response..${loginResponse?.data.toString()}")
            val response = loginResponse
            if (response is NetworkResult.Success) {
            val token = response.data?.access_token
            if (token.isNullOrBlank()) {
            /* Show toast */ return@LaunchedEffect
            }

            // Step 1: Save token
            sharedDataStoreViewModel.saveUserTokenFlow(token)
            sharedDataStoreViewModel.saveUserLoginStatusFlow(true)

            // Step 2: Fetch profile
            sharedProfileViewModel.fetchUserProfile("")
            }
            }

            // This effect handles what happens AFTER the profile is fetched.
            LaunchedEffect(userProfileResponse) {
            val response = userProfileResponse
            if (response is NetworkResult.Success) {
            val profileId = response.data?.profileData?.activeProfile?.id


            if (profileId != null && profileId != 0) {
            // Path A: Existing user
            sharedDataStoreViewModel.saveUserProfileIdKey(profileId)
            navController.navigate(Screen.Profile.route) {
            popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
            }
            }
            else if (response is NetworkResult.Error) {
            Toast.makeText(
            context,
            "Login successful, but could not load profile data.",
            Toast.LENGTH_LONG
            ).show()
            return@LaunchedEffect

            }



            }

            LaunchedEffect(Unit) {
            sharedLoginViewModel.setLoginTimer()
            }

            ////////
             */


            OtpValidationRoute(
                navController = navController,
                refNumber = refNumber,
                mode = mode,
                userPhone = phone,
                profileId = profileId,
                name = name,
                username = username,
                avatarId = avatarId,
                selectedAge = selectedAge,
                profileViewModel = sharedProfileViewModel,
                loginViewModel = sharedLoginViewModel,


                )


        }


        // 5. Call your new, stateless UI. Pass state down and events up.


        /*  OtpValidationScreen1(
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


    }*/






        composable(
           // route = Screen.PaymentResult.route,
            route = Screen.PaymentResult.route + "?id={id}&planId={planId}&discountCode={discountCode}",
            //route = Screen.PaymentResult.route + "/{planId}/{discountCode}/{id}",


            deepLinks = listOf(
                navDeepLink {
                 //   uriPattern = "nobinoapp1://payment_result_screen/{planId}/{discountCode}/{id}"
                   uriPattern = "nobinoapp://payment_result_screen/?id={id}&planId={planId}&discountCode={discountCode}"
                }
            ),
            arguments = listOf(
                navArgument("planId")
                {
                    type = NavType.IntType
                  //  nullable = true

                    defaultValue = 31
                },
                navArgument("id") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },

                navArgument("discountCode")
                {
                    type = NavType.StringType
                    nullable=true
                    defaultValue = ""

                }

            )


        )


        {

                backStackEntry ->
            val planId = backStackEntry.arguments?.getInt("planId") ?:1
            val discountCode = backStackEntry.arguments?.getString("discountCode") ?: ""
            val id = backStackEntry.arguments?.getString("id") ?: ""



            PaymentResultScreen(planId = planId,
                discountCode = discountCode, id = id,
                navController = navController,

            )


        }




        composable(
            route = Screen.PaymentResult.route + "?success={success}&paymentId={paymentId}",
            arguments = listOf(
                navArgument("success") {
                    type = NavType.BoolType
                    defaultValue = false // Default to failure if not provided
                },
                navArgument("paymentId") {
                    type = NavType.StringType
                    nullable = true // The paymentId might not always be present
                    defaultValue = null
                }
            ),

            // 3. Define the deep link URI structure. This must match your link exactly.
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "nobinoapp://payment_result_screen?success={success}&paymentId={paymentId}"
                }
            )
        )


        {
                backStackEntry ->
            // 4. Extract the strongly-typed values from the arguments.
            val isSuccess = backStackEntry.arguments?.getBoolean("success") ?: false
            val paymentId = backStackEntry.arguments?.getString("paymentId")


           PaymentResultProcess(
               navController = navController,
               isSuccess = isSuccess,
               paymentId = paymentId

           )




        }


































        composable(
            route = Screen.Product.route + "/{tags}/{category}/{categoryName}",


            arguments = listOf(
                navArgument("tags") {
                    type = NavType.StringType


                },

                navArgument("category") {
                    type = NavType.StringType
                },
                navArgument("categoryName")
                {
                    type = NavType.StringType

                }


            )


        )


        {


            val tagsJson = it.arguments?.getString("tags")
            //  val tagsList: List<String> = Gson().fromJson(tagsJson, object : TypeToken<List<String>>() {}.type)


            val tag = it.arguments?.getString("tags")
            val category = it.arguments?.getString("category")
            val categoryTitle = it.arguments?.getString("categoryName")




            if (tag != null) {
                ProductScreen(
                    navController = navController,
                    tag = tag,
                    categoryName = category.orEmpty(),
                    categoryTitle = categoryTitle.orEmpty()


                )
            }


        }


        composable(
            route = Screen.ProductDetails.route + "/{productId}",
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


        composable(
            route = Screen.SeriesDetailScreen.route + "/{productId}",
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

        composable(route = Screen.Kids.route)
        {
            KidsScreen(navController = navController)

        }



        composable(route = Screen.NewMember.route)
        {
            NewMemberPage(navController = navController)

        }


        composable(
            route = "${Screen.NewMemberSelection.route}?name={name}&age={age}",
            arguments = listOf(
                navArgument("name")
                {
                    type = NavType.StringType
                    defaultValue = ""


                },

                navArgument("age")
                {
                    type = NavType.StringType
                    defaultValue = ""


                }


            ))


        {


            val name = it.arguments?.getString("name") ?: ""
            val age = it.arguments?.getString("age") ?: ""
            val avatarState by sharedProfileAvatarViewModel.uiState.collectAsState()

            LaunchedEffect(avatarState.navigateToOtpRequestId) {
                avatarState.navigateToOtpRequestId?.let { refNum ->
                    // Navigate to the OTP screen, passing all necessary info
                    Log.d("navhost", "NewMemberSelection Screen $refNum")
                    Log.d("navhost", "NewMemberSelection Screen $name")
                    Log.d("navhost", "NewMemberSelection Screen $age")

                    navController.navigate(
                        Screen.OtpValidation.withArgs(
                            mode = "SubProfile",
                            phone = "",
                            refNumber = refNum,

                            name = name,
                            username = "test2",
                            avatarId = avatarState.avatarId,
                            profileid = "1",
                            selectedAge = age,
                        )
                    )

                    // Tell the ViewModel we're done navigating to prevent loops


                    // Tell the ViewModel we're done navigating to prevent loops.
                    sharedProfileAvatarViewModel.onNavigationComplete()
                }
            }


            // Handle error toasts
            // val context = LocalContext.current
            LaunchedEffect(avatarState.errorMessage) {
                avatarState.errorMessage?.let { error ->
                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                    sharedProfileAvatarViewModel.onNavigationComplete() // Also clear the error
                }
            }





            ProfilePictureSelectionPage(
                state = avatarState,
                onAvatarClicked = {
                    sharedProfileAvatarViewModel.activeAvatarClicked(it)


                },
                navController = navController,
                name = name,
                selectedAge = age.toString(),

                onConfirmClick = {
                    sharedProfileAvatarViewModel.initiateSubProfileCreation(
                        name = name,
                        username = "",
                        avatarId = avatarState.avatarId,
                        age = age


                    )


                },
                onBackPressed = {
                    navController.popBackStack()


                }


            )

        }

























        composable(
            route = Screen.VideoPlayerScreen.route + "/{videoUrl}/{productId}",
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


        composable(
            route = Screen.Actors.route + "/{id}",

            arguments = listOf(
                navArgument("id")
                {
                    type = NavType.IntType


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

        composable(
            route = Screen.SubscriptionConfirmation.route + "/{id}",

            arguments = listOf(
                navArgument("id")
                {
                    type = NavType.StringType


                }

            )

        )


        {

            val id = it.arguments?.getString("id")




            SubscriptionConfirmationPage(
                navController = navController,
                planid = id.toString(),
             //   onDiscountCode = sharedProfileViewModel::getUserDiscount




            )


        }


    }
}













