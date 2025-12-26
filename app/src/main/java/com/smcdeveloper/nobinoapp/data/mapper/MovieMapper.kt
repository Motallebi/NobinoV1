package com.smcdeveloper.nobinoapp.data.mapper

import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.domain.model.Movie

fun MovieResult.DataMovie.Item.toDomain(): Movie {
    return Movie(
        id = this.id ?: 0,
        name = this.name ?: "",
        description = this.longDescription ?: "",
        shortDescription = this.shortDescription ?: "",
        imdbRating = this.imdbRating ?: "",
        productionYear = this.productionYear ?: 0,
        directorName = this.directors?.firstOrNull()?.name ?: "",
        actors = this.actors?.mapNotNull { it?.name } ?: emptyList(),
        images = this.images?.mapNotNull { it?.src } ?: emptyList(),
        tags = this.tags?.mapNotNull { it?.name } ?: emptyList()
    )
}
