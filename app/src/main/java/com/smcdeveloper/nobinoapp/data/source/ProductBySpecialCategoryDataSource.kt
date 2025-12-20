package com.smcdeveloper.nobinoapp.data.source


import android.annotation.SuppressLint
import android.util.Log
import androidx.paging.LOG_TAG
import com.smcdeveloper.nobinoapp.data.repository.HomeRepository
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.repository.ProfileRepository
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.max

class ProductBySpecialCategoryDataSource(

    private val repository:HomeRepository,
    val tagName:String,
    val categoryName:String="",
    val countries:String="",
    val name: String="",
   // var offset :Int=0,
   // var size: Int =20


    //  val specialId:Int

) :PagingSource <Int,MovieResult.DataMovie.Item>()


{




     fun getRefreshKey1(state: PagingState<Int, MovieResult.DataMovie.Item>): Int? {
        Log.d("PagingSource","refresh...product special")
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }


    }
    override fun getRefreshKey(state: PagingState<Int, MovieResult.DataMovie.Item>): Int? {
        Log.d("PagingSource", "refresh...")
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey
                ?: state.closestPageToPosition(anchorPosition)?.nextKey
        }


    }






     suspend fun load1(params: LoadParams<Int>): LoadResult<Int, MovieResult.DataMovie.Item> {
        val offset = params.key ?: 0 // Default to 0 if no key provided
        var size =20


        size = if(params.loadSize==60) {
            20
        } else
            params.loadSize // The number of items to load per page

        //size1=20
        Log.d("page" ,"offset is:${offset} size is: ${size}")


        return try {
            // Make the API call with the correct parameters
            Log.d("page" ,"current offset is:${offset} size is: ${size}")


            val response = repository.fetchMovieTest(
                size = size,
                tag = tagName,
                categoty = categoryName,
                offset = offset,
                countries = countries,
                name = name


            )

            // Extract the data from the response
            val dataMovie = response.data?.movieInfo

            if (response.data?.success == true && dataMovie != null) {
                // Log successful responses for debugging purposes
                Log.d("NobinoApp", "PAGING3 Success: ${dataMovie.items}")

                // Return a successful LoadResult.Page
                val nextOffset = if (response.data.movieInfo.size!! < size ) null else offset + size
                LoadResult.Page(
                    data = dataMovie.items?.filterNotNull() ?: emptyList(),

                    prevKey = if (offset == 0) null else offset - size,


                 //   nextKey = if ((offset + size) >= (dataMovie.total ?: 0)) null else offset + size
                    nextKey = nextOffset
                )
            } else {
                // Log user-friendly error messages
                Log.e("NobinoApp", "Error: ${response.data?.userMessage ?: "Unknown error"}")
                LoadResult.Error(Exception(response.data?.userMessage ?: "Unknown error"))
            }
        } catch (exception: IOException) {
            Log.e("NobinoApp", "Network error: ${exception.message}", exception)
            LoadResult.Error(exception)
        } catch (exception: HttpException) {
            Log.e("NobinoApp", "HTTP error: ${exception.message}", exception)
            LoadResult.Error(exception)
        } catch (exception: Exception) {
            Log.e("NobinoApp", "Unexpected error: ${exception.message}", exception)
            LoadResult.Error(exception)
        }
    }

     suspend fun load2(params: LoadParams<Int>): LoadResult<Int, MovieResult.DataMovie.Item> {
        val offset = params.key ?: 0
        val limit = params.loadSize

        Log.d("PagingSource", "🚀 Loading movies from offset=$offset, limit=$limit")

        return try {
            val response = repository.fetchMovieTest(

                size = limit,
                tag = tagName,
                categoty = categoryName,
                offset = offset,
                countries = countries,
                name = name

            )
            Log.d("PagingSource", "✅ Received ${response.data?.movieInfo!!.size} items from API")

            // ❗ Ensure API returns expected data
            if (response.data.movieInfo.items.isNullOrEmpty()) {
                Log.d("PagingSource", "⛔ No more data available, stopping pagination.")
                return LoadResult.Page(emptyList(), prevKey = null, nextKey = null) // Stop pagination
            }

            val nextOffset = if (response.data.movieInfo.items.size < limit) {
                Log.d("PagingSource", "🚨 API returned less than requested, setting nextKey=null")
                null
            } else {
                offset + limit
            }

            LoadResult.Page(
                data = response.data.movieInfo.items.filterNotNull() ?: emptyList(),
                prevKey = if (offset == 0) null else offset - limit,
                nextKey = nextOffset
            )
        } catch (e: Exception) {
            Log.e("PagingSource", "❌ Error loading movies at offset=$offset: ${e.message}", e)
            LoadResult.Error(e)
        }
    }


    suspend fun load3(params: LoadParams<Int>): LoadResult<Int, MovieResult.DataMovie.Item> {
        // The `key` IS the `offset` for the next page of data. For the very first load, it's null, so we use 0.
        val offset = params.key ?: 0

        // `loadSize` is the number of items to fetch (which corresponds to the `size` parameter in your API).
        // It's determined by the PagingConfig in your ViewModel.
        val limit = params.loadSize

        Log.d("PagingSource12", "🚀 Loading movies: offset=$offset, limit=$limit")
        Log.d("PagingSource12", "🚀 Loading movies: paramkey=${params.key} paramloadSize=${params.loadSize}")

        // Make the single API call with the correct offset and limit.
        return try {



            val response = repository.fetchMovieTest(
                size = limit,
                offset = offset,
                tag = tagName,
                categoty = categoryName,
                countries = countries,
                name = name,

            )

            Log.d("PagingSource13", "🚀 Loading movies: offset=$offset, limit=$limit")
            Log.d("PagingSource13", "🚀 Loading movies: paramkey=${params.key} paramloadSize=${params.loadSize}")
            val movies = response.data?.movieInfo?.items?.filterNotNull() ?: emptyList()

            val nextKey = if (movies.isEmpty()) {
                // If the API returns an empty list, we have reached the end of the data.
                // Returning null tells the Paging library to stop loading more pages.
                null
            } else {
                // The next offset is the current offset plus the page size.
                // This follows your rule: 0, 18, 36, 54...
                offset + movies.size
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


    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MovieResult.DataMovie.Item> {
        // The 'key' is our 'offset'. For the first load, it's null, so we default to 0.
        val offset = params.key ?: 0
        // `loadSize` is the number of items to fetch per page.
        val limit = params.loadSize

        Log.d("PagingSource", "🚀 Loading movies: offset=$offset, limit=$limit")

        try {
            // Make the single API call with the correct offset and limit.
            val response = repository.fetchMovieTest(
                size = limit,
                offset = offset,
                tag = tagName,
                categoty = categoryName,
                countries = countries,
                name = name
            )

            val movies = response.data?.movieInfo?.items?.filterNotNull() ?: emptyList()
            Log.d("PagingSource", "✅ Received ${movies.size} items from API")

            // Determine the key for the next page to load.
            val nextKey = if (movies.size < limit) {
                // If the API returns fewer items than we asked for, we've reached the end.
                // Returning null tells the Paging library to stop loading more pages.
                Log.d("PagingSource", "🚨 End of list reached.")
                null
            } else {
                // The next offset is the current offset plus the page size.
                // This follows your rule: 0, 28, 56...
                offset + limit
            }

            // Return a successful page of data to the Paging library.
            return LoadResult.Page(
                data = movies,
                // The previous offset is null if we are on the first page.
                prevKey = if (offset == 0) null else offset - limit,
                nextKey = nextKey
            )
        } catch (exception: IOException) {
            Log.e("PagingSource", "Network error: ${exception.message}", exception)
            return LoadResult.Error(exception)
        } catch (exception: HttpException) {
            Log.e("PagingSource", "HTTP error: ${exception.message}", exception)
            return LoadResult.Error(exception)
        } catch (e: Exception) {
            Log.e("PagingSource", "❌ Unknown error: ${e.message}", e)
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




