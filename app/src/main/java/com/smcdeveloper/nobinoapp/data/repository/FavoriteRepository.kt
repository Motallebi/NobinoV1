package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.model.favorit.Favorite
import com.smcdeveloper.nobinoapp.data.remote.BaseApiResponse2
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.remote.ProfileApiInterface
import timber.log.Timber
import javax.inject.Inject

class FavoriteRepository @Inject constructor(private val api: ProfileApiInterface): BaseApiResponse2() {


    suspend fun getUserFavorites(size:Int,pageNum:Int): NetworkResult<Favorite> {

        val result = safeApiCall {


            api.getUserFavorits(size=size, page = pageNum)


        }

        Timber.d("Api call")


        return result
    }


}
