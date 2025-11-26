package com.smcdeveloper.nobinoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.smcdeveloper.nobinoapp.data.model.favorit.Favorite
import com.smcdeveloper.nobinoapp.data.repository.FavoriteRepository
import com.smcdeveloper.nobinoapp.data.source.FavoriteDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(val repository: FavoriteRepository):ViewModel()

{

    private val _favoriteData = MutableStateFlow<PagingData<Favorite.FavoriteData.Item>>(PagingData.empty())
    val favoriteData: StateFlow<PagingData<Favorite.FavoriteData.Item>> = _favoriteData.asStateFlow()







  fun getUserFavorites(pageSize:Int,pageNumber: Int) : Flow<PagingData<Favorite.FavoriteData.Item>>
  {




        //  Timber.d("getmovie......")
      //    Timber.d("tag is......${tag.toString()}")

          return Pager(
              config = PagingConfig(
                  pageSize =5, // Page size
                  enablePlaceholders = false
              ),


              pagingSourceFactory = {

                  Timber.d("Creating new MoviePagingSource with categoryId: ${pageSize.toString()}")

                  FavoriteDataSource(repository, pageNum = pageNumber, pagesize = pageSize  )


              }
          ).flow.cachedIn(viewModelScope)
      }









  }

















    















