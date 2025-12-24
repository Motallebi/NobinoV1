package com.smcdeveloper.nobinoapp.util

import androidx.webkit.internal.ApiFeature
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieCat
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.Section

data class MovieDisplayData(
    val movieCat: MovieCat.MovieCatData,
    val movieResult: MovieResult,
    val movieItems: List<MovieResult.DataMovie.Item?>


)


data class MovieSectionByTitle(
    val movieCat: MovieCat.MovieCatData,




)