package com.smcdeveloper.nobinoapp.data.mapper

import com.smcdeveloper.nobinoapp.data.model.sliders.Slider as DataSlider
import com.smcdeveloper.nobinoapp.domain.model.Slider as DomainSlider
import com.smcdeveloper.nobinoapp.domain.model.Movie
import com.smcdeveloper.nobinoapp.domain.model.Image
import com.smcdeveloper.nobinoapp.domain.model.Country
import com.smcdeveloper.nobinoapp.data.model.sliders.Slider.Sliderinfo.Product as DataProduct

fun DataSlider.toDomain(): List<DomainSlider> {
    return this.sliderData?.mapNotNull { it?.toDomain() } ?: emptyList()
}

fun DataSlider.Sliderinfo.toDomain(): DomainSlider {
    return DomainSlider(
        id = this.id ?: 0,
        imageHorizontalPath = this.imageHorizontalPath ?: "",
        imageVerticalPath = this.imageVerticalPath ?: "",
        product = this.product?.toDomain(),
        sort = this.sort ?: 0
    )
}

fun DataProduct.toDomain(): Movie {
    return Movie(
        id = this.id ?: 0,
        name = this.name ?: "",
        translatedName = this.translatedName,
        description = this.longDescription,
        shortDescription = this.shortDescription,
        images = this.images?.mapNotNull { it?.toDomain() } ?: emptyList(),
        imdbRating = this.imdbRating.toString(),
        productionYear = this.productionYear,
        category = this.category,
        countries = this.countries?.mapNotNull { it?.toDomain() } ?: emptyList(),
        ages = this.ages,
        isBookmarked = false, // Not available in Slider Product
        isLiked = false,
        isDisliked = false
    )
}

fun DataProduct.Image.toDomain(): Image {
    return Image(
        id = this.id ?: 0,
        imageType = this.imageType,
        src = this.src
    )
}

fun DataProduct.Country.toDomain(): Country {
    return Country(
        id = this.id ?: 0,
        name = this.name,
        code = this.code
    )
}
