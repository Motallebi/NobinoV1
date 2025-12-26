package com.smcdeveloper.nobinoapp.domain.usecase

import com.smcdeveloper.nobinoapp.domain.model.Slider
import com.smcdeveloper.nobinoapp.domain.repository.HomeRepository
import javax.inject.Inject

class GetHomeSliderUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(): Result<List<Slider>> {
        return repository.getSlider()
    }
}
