package com.smcdeveloper.nobinoapp.data.model

data class specialSerriesBanner(
    val products: List<specialSerriesProduct>,
    val mainBannerImagePath: String ,
    val numberOfImages: Int,




)


data class specialSerriesProduct(
    val productImagesPath: String,
    val productId:String,
    val productTitle: String = "",




)