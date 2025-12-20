package com.smcdeveloper.nobinoapp.ui.screens.payment

import com.smcdeveloper.nobinoapp.data.model.profile.DiscountStatus

data class PaymentCardUiState(

    val planName:String?=null,
    val isNetworkCallSuccessful:Boolean=false,
    val isLoading:Boolean=false,
    val error:String?=null,
    val imagePath: String="",
    val  subscriptionType :String="",
    val  price:String="",
    val vat:String="",
    val totalPrice:String="",
    val discountCode:String="",
    val discountStatus: DiscountStatus = DiscountStatus.IDLE,


    val planId :String="",















    )
