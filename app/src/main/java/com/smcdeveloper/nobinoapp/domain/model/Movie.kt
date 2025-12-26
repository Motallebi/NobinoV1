package com.smcdeveloper.nobinoapp.domain.model

data class Movie(
    val id: Int,
    val name: String,
    val description: String,
    val shortDescription: String,
    val imdbRating: String,
    val productionYear: Int,
    val directorName: String,
    val actors: List<String>,
    val images: List<String>,
    val tags: List<String>
)
