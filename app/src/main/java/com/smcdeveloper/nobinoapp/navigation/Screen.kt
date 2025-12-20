package com.smcdeveloper.nobinoapp.navigation

import android.util.Log

sealed class Screen(val route: String) {

    data object Splash : Screen("splash_screen")
    data object Search : Screen("search_screen")
    data object Profile : Screen("profile_screen")
    data object Categories : Screen("categories_screen")
    data object Series : Screen("series_screen")
    data object Movies : Screen("movies_screen")
    data object Actors : Screen("actor_screen")

    data object Favorite : Screen("favorite_screen")
    data object Training : Screen("training_screen")
    data object KidsByAge : Screen("kidsByAge_screen")


    data object Login : Screen("login_screen")
    data object SignUp : Screen("SignUp_screen")
    data object NewMember : Screen("new_member_screen")
    {
        fun withArgs(name: String,age: String): String {
            return "new_member_screen?name=$name&age=$age"

        }
    }

    data object NewMemberSelection : Screen("new_member_selection_screen")
    {
        fun withNewMemberSelectionArgs(name: String,age: String): String {
            return "new_member_selection_screen?name=$name&age=$age"

        }


    }


    data object BoxScreen : Screen("Box_screen")
    data object Home : Screen("Home_Screen")
    {
        fun withArgs(name: String, id: Int): String {
            return "home_screen?name=$name&id=$id"
        }

    }



    data object Kids : Screen("Kids_Screen")

    data object Product : Screen("Product_Screen")
    data object ProductDetails : Screen("Product_Detail_Screen")
    data object OtpValidation : Screen("Otp_Validation_Screen")
    {

        fun withArgs(
            mode: String ="",
            phone: String="",
            refNumber: String="",
            name: String="test1",
            username: String="test2",
            avatarId: Int=1,
            profileid:String="1",
            selectedAge:String="1",

        ): String {
            return "Otp_Validation_Screen/$mode/$refNumber?userPhone=$phone&profileId=$profileid&name=$name&username=$username&avatarId=$avatarId" +
                    "&selectedAge=$selectedAge"
        }




    }




    data object DemoScreen : Screen("Demo_Screen")
    data object VideoPlayerScreen : Screen("VideoPlayer_Screen")

    data object SeriesDetailScreen : Screen("SeriesDetail_Screen")


    data object EditProfile : Screen("edit_profile_screen")
    data object BuySubscription : Screen("buy_subscription_screen")
    data object SubscriptionConfirmation : Screen("subscription_confirmation_screen")


    data object PaymentHistory : Screen("payment_history_screen")
    data object PaymentResult : Screen("payment_verify_screen")


    fun createRoute(id: String, planId: String, discountCode: String?): String {
        // Start with the base route
        var path = "$route?id=$id&planId=$planId"
        // Only add the discountCode if it's not null or blank
        if (!discountCode.isNullOrBlank()) {
            path += "&discountCode=$discountCode"
        }
        return path
    }





    data object PaymentResultProcess : Screen("payment_result_screen")






    data object FAQ : Screen("faq_screen")
    data object TermsAndConditions : Screen("terms_conditions")
    data object ContactUs : Screen("contact_us")
    data object Logout : Screen("logout")


//home_screen?name={param1}&id={param2}






    fun withArgs(vararg args: Any): String {
        return buildString {
            append(route)
            args.forEach {
                append("/$it")
            }


        }


    }


    fun withArgs2(vararg args: Any): String {
        val result = buildString {
            append(route)
            args.forEach {
                append("/$it")
            }


        }

        Log.d("args", "arg param is ${result}")
        return result


    }


}