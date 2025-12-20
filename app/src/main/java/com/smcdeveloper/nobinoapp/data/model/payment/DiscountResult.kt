package com.smcdeveloper.nobinoapp.data.model.payment

import com.google.gson.annotations.SerializedName

data class DiscountResult(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("userMessage")
    val userMessage: String,

    // This will be null in the error case
    @SerializedName("data")
    val data: DiscountData? = null,

    // This will be null in the success case
    @SerializedName("code")
    val errorCode: String? = null,

    @SerializedName("developerMessage")
    val developerMessage: String? = null
)


data class DiscountData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("code")
    val code: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("value")
    val value: Double
)









