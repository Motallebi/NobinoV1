package com.smcdeveloper.nobinoapp.domain.model

data class Slider(
    val id: Int,
    val imageHorizontalPath: String,
    val imageVerticalPath: String,
    val product: Movie?,
    val sort: Int
)
