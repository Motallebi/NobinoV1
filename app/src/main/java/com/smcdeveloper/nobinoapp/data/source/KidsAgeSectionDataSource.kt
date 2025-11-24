package com.smcdeveloper.nobinoapp.data.source


import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.ui.geometry.isEmpty

import androidx.paging.LOG_TAG
import com.smcdeveloper.nobinoapp.data.repository.HomeRepository
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.smcdeveloper.nobinoapp.data.model.favorit.Favorite
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.repository.KidsSectionRepository
import com.smcdeveloper.nobinoapp.data.repository.ProfileRepository
import com.smcdeveloper.nobinoapp.data.repository.SearchRepository
import com.smcdeveloper.nobinoapp.util.Constants.USER_TOKEN
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.max

class KidsAgeSectionDataSource(

    private val repository: KidsSectionRepository,
    val tagName:String?=null,
    val categoryName:List<String>?=null,
    val age:List<String>?=null,


   // var offset :Int=0,
    var size: Int=10,



    //  val specialId:Int

) :PagingSource <Int,MovieResult.DataMovie.Item>() {
    var loadedItems = 0





    override fun getRefreshKey(state: PagingState<Int, MovieResult.DataMovie.Item>): Int? {
        Log.d("PagingSource", "refresh...")
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey
                ?: state.closestPageToPosition(anchorPosition)?.nextKey
        }


    }


    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MovieResult.DataMovie.Item> {
        // The `key` IS the `offset` for the next page of data. For the very first load, it's null, so we use 0.
        val offset = params.key ?: 0

        // `loadSize` is the number of items to fetch (which corresponds to the `size` parameter in your API).
        // It's determined by the PagingConfig in your ViewModel.
        val limit = params.loadSize

        Log.d("PagingSource", "🚀 Loading movies: offset=$offset, limit=$limit")

        // Make the single API call with the correct offset and limit.
        return try {



            val response = repository.getKidsMovieByAge(
                tag = tagName,
                category = categoryName,
                age=age,
                size = limit,
                offset = offset
            )
            val movies = response.data?.movieInfo?.items?.filterNotNull() ?: emptyList()

            val nextKey = if (movies.isEmpty()) {
                // If the API returns an empty list, we have reached the end of the data.
                // Returning null tells the Paging library to stop loading more pages.
                null
            } else {
                // The next offset is the current offset plus the page size.
                // This follows your rule: 0, 18, 36, 54...
                offset + limit
            }

            // Determine the previous offset (the previous key).
            val prevKey = if (offset == 0) {
                // We are on the first page, so there is no previous page.
                null
            } else {
                // The previous offset is the current offset minus the page size.
                // We use maxOf to prevent it from ever going below 0.
                max(0, offset - limit)
            }

            // Return a successful page of data to the Paging library.
            LoadResult.Page(
                data = movies,
                prevKey = prevKey,
                nextKey = nextKey
            )
        }

        catch (exception: IOException) {
            // Handle network errors (e.g., no internet connection).
            Log.e("PagingSource", "Network error while loading: ${exception.message}", exception)
            return LoadResult.Error(exception)
        } catch (exception: HttpException) {
            // Handle HTTP errors (e.g., 404 Not Found, 500 Server Error).
            Log.e("PagingSource", "HTTP error while loading: ${exception.message}", exception)
            return LoadResult.Error(exception)
        } catch (e: Exception) {
            // Handle any other unexpected errors during the loading process.
            Log.e("PagingSource", "❌ Error loading movies at offset=$offset: ${e.message}", e)
            return LoadResult.Error(e)
        }
    }

































    /* override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MovieResult.DataMovie.Item> {


         val offset = params.key ?: 0 // Start from offset 0 if no key is provided
         val limit = params.loadSize  // Size of each page to load


         return try {
            *//* val response1 = repository.fetchAllProductsByTag(

             size = 10,
            // tags =tagName.substring(1, tagName.length - 1),
                tags = "69f24e0b-b6c1-4094-88df-4db7476a2147",

                category = "SERIES",
                offset =offset
            )*//*

            val response= repository.fetchMovieTest(tagName,"")



            val dataMovie = response.data?.movieInfo
            Log.d("NobinoApp","PAGING3----------------${response.message}")
            Log.d("NobinoApp","PAGING3----------------")
            Log.d("NobinoApp","PAGING3----------------${dataMovie?.items.toString()}")



            if (response.data?.success == true && dataMovie != null) {
                LoadResult.Page(
                    data = dataMovie.items?.filterNotNull() ?: emptyList(),
                    prevKey = if (offset == 0) null else offset - limit,
                    nextKey = if ((offset + limit) >= (dataMovie.total ?: 0)) null else offset + limit
                )
            } else {
                LoadResult.Error(Exception(response.data?.userMessage ?: "Unknown error"))
            }
        }


        catch (exception: IOException) {
            LoadResult.Error(exception)


        }

        catch (exception: HttpException) {
            LoadResult.Error(exception)

        }















        }*/



}




