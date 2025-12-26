package com.smcdeveloper.nobinoapp.data.mapper

import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult.DataMovie.Item as DataMovieItem
import com.smcdeveloper.nobinoapp.domain.model.Movie
import com.smcdeveloper.nobinoapp.domain.model.Image
import com.smcdeveloper.nobinoapp.domain.model.Country

fun DataMovieItem.toDomain(): Movie {
    return Movie(
        id = this.id ?: 0,
        name = this.name ?: "",
        translatedName = this.translatedName,
        description = this.longDescription,
        shortDescription = this.shortDescription,
        images = this.images?.mapNotNull { it?.toDomain() } ?: emptyList(),
        imdbRating = this.imdbRating,
        productionYear = this.productionYear,
        category = this.category,
        countries = this.countries?.mapNotNull { it?.toDomain() } ?: emptyList(),
        ages = this.ages,
        isBookmarked = this.bookmarked,
        isLiked = this.liked,
        isDisliked = this.dislike
    )
}

fun DataMovieItem.Image.toDomain(): Image {
    return Image(
        id = this.id ?: 0,
        imageType = this.imageType,
        src = this.src
    )
}

fun DataMovieItem.Country.toDomain(): Country {
    return Country(
        id = this.id ?: 0,
        name = this.name,
        code = this.code
    )
}
