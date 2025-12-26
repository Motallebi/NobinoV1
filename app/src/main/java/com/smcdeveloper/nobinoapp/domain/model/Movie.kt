package com.smcdeveloper.nobinoapp.domain.model

data class Movie(
    val id: Int,
    val name: String,
    val translatedName: String?,
    val description: String?,
    val shortDescription: String?,
    val images: List<Image>,
    val imdbRating: String?,
    val productionYear: Int?,
    val category: String?,
    val countries: List<Country>,
    val ages: String?,
    val isBookmarked: Boolean,
    val isLiked: Boolean,
    val isDisliked: Boolean
)

data class Image(
    val id: Int,
    val imageType: String?,
    val src: String?
)

data class Country(
    val id: Int,
    val name: String?,
    val code: String?
)
