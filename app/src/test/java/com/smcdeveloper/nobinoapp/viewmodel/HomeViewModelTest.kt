package com.smcdeveloper.nobinoapp.viewmodel

import com.smcdeveloper.nobinoapp.domain.model.Slider
import com.smcdeveloper.nobinoapp.domain.usecase.GetHomeSliderUseCase
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.HomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private lateinit var viewModel: HomeViewModel
    private lateinit var getHomeSliderUseCase: GetHomeSliderUseCase
    private lateinit var repository: HomeRepository

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getHomeSliderUseCase = mock(GetHomeSliderUseCase::class.java)
        repository = mock(HomeRepository::class.java)
        viewModel = HomeViewModel(repository, getHomeSliderUseCase)
    }

    @Test
    fun `getSlider should update slider state with success when use case returns success`() = runTest {
        // Arrange
        val domainSlider = Slider(1, "h", "v", null, 0)
        val domainSliders = listOf(domainSlider)
        whenever(getHomeSliderUseCase()).thenReturn(Result.success(domainSliders))

        // Act
        viewModel.getSlider()
        advanceUntilIdle()

        // Assert
        val state = viewModel.slider.value
        assert(state is NetworkResult.Success)
        assertEquals(domainSliders, (state as NetworkResult.Success).data)
        verify(getHomeSliderUseCase).invoke()
    }
}
