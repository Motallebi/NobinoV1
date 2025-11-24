package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.remote.BaseApiResponse2
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.remote.SearchApi
import com.smcdeveloper.nobinoapp.data.source.SearchDataSource
import javax.inject.Inject

class KidsSectionRepository @Inject constructor(

    private val api: SearchApi


) : BaseApiResponse2() {


   suspend fun getKidsMovieByAge(

        tag: String?,
        category: List<String>?,
        age: List<String>?,

        size: Int,
        offset: Int,



    ): NetworkResult<MovieResult> {


         val result =
             safeApiCall {

                 api.getAgeRelatedMoviesWithPages(

                     tags = tag,
                     categoris = category,
                     size = 20,
                     offset = offset,
                     ages = age



                     )



             }


       return result











    }


}