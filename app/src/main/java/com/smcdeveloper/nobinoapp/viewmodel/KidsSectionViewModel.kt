package com.smcdeveloper.nobinoapp.viewmodel

import androidx.compose.animation.core.copy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.repository.KidsSectionRepository
import com.smcdeveloper.nobinoapp.data.source.KidsAgeSectionDataSource
import com.smcdeveloper.nobinoapp.data.source.SearchDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.text.category


/**
 * A data class to hold all the filter parameters for the kids' section.
 * This acts as the single source of truth for the current query.
 */
data class KidsSectionParams(
    val tag: String = "",
    val category: List<String> = emptyList(),
    val age: List<String> = emptyList()
)



@HiltViewModel
class KidsSectionViewModel @Inject constructor(
    private val repository: KidsSectionRepository
) : ViewModel() {

    private val _kidsProduct =
        MutableStateFlow<PagingData<MovieResult.DataMovie.Item>>(PagingData.empty())
    val kidsProduct = _kidsProduct.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()


    private val _searchParams = MutableStateFlow(KidsSectionParams())
















  @OptIn(ExperimentalCoroutinesApi::class)
  val kidsProductFlow: Flow<PagingData<MovieResult.DataMovie.Item>> =

      _searchParams.flatMapLatest { params ->
          Pager(
              config =
                  PagingConfig(
                      pageSize =20,
                      enablePlaceholders = false,
                      initialLoadSize = 20

                  ),
              pagingSourceFactory = {

                  KidsAgeSectionDataSource(
                      repository = repository,
                      tagName = params.tag,
                      categoryName = params.category,
                      age = params.age





                  )


              }









          ).flow
}.cachedIn(viewModelScope)






    fun updateFilters(
        tag: String? = null,
        category: List<String>? = null,
        age: List<String>? = null
    ) {
        _searchParams.value = _searchParams.value.copy(
            tag = tag ?: _searchParams.value.tag,
            category = category ?: _searchParams.value.category,
            age = age ?: _searchParams.value.age
        )
    }












}















