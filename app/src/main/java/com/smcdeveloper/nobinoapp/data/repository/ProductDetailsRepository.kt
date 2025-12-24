package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.model.advertise.Advertise
import com.smcdeveloper.nobinoapp.data.model.prducts.UserInteractionRequest
import com.smcdeveloper.nobinoapp.data.model.prducts.UserInteractionResponse
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.ProductModel
import com.smcdeveloper.nobinoapp.data.model.prducts.UserViokationResponse
import com.smcdeveloper.nobinoapp.data.model.prducts.UserViolation
import com.smcdeveloper.nobinoapp.data.model.search.Actor
import com.smcdeveloper.nobinoapp.data.remote.BaseApiResponse2
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.remote.ProductDetailsApiInterface
import timber.log.Timber
import javax.inject.Inject

class ProductDetailsRepository @Inject constructor(
    private val api: ProductDetailsApiInterface,





): BaseApiResponse2() {


  /*  suspend fun getProductDetails(productId: Int, auth: String): NetworkResult<ProductModel> {
        val result= safeApiCall(
            apiCall = { api.getProductDetailInfo(productId, auth) },
            parseResponse = { it?.data }
        )



        return result
    }*/


    suspend fun getProductDetails(productId: Int, auth: String): NetworkResult<ProductModel> {
        Timber.d("Fetching product details for productId: $productId, auth: $auth")

        val result = safeApiCall(
            apiCall = { api.getProductDetailInfo(productId) },
          //  parseResponse = { it?.data }
        )

        // Log the result state
        when (result) {
            is NetworkResult.Loading -> {
                Timber.d("API call is in Loading state.")
            }
            is NetworkResult.Success -> {
                Timber.d("API call succeeded. Data: ${result.data}")
            }
            is NetworkResult.Error -> {
                Timber.e("API call failed. Error: ${result.message}")
            }
        }

        return result
    }



    suspend fun getActorDetails(ids:Int):NetworkResult<Actor> =
       safeApiCall {

           api.getActorDetails(ids)



       }

    suspend fun getProductAdv1(productId: Int):NetworkResult<Advertise> =
        safeApiCall {

            api.getProductAdv(productId)



        }


    suspend fun getProductDetails(productId: Int): NetworkResult<ProductModel> {
        // Timber.d("Fetching product details for productId: $productId, auth: $auth")

        val result = safeApiCall(
            apiCall = { api.getProductDetailInfoWithoutAuth(productId) },
            //  parseResponse = { it?.data }
        )

        // Log the result state
        when (result) {
            is NetworkResult.Loading -> {
                Timber.d("API call is in Loading state.")
            }
            is NetworkResult.Success -> {
                Timber.d("API call succeeded. Data: ${result.data}")
            }
            is NetworkResult.Error -> {
                Timber.e("API call failed. Error: ${result.message}")
            }
        }

        return result
    }











    suspend fun getProductAdv(productId: Int): NetworkResult<Advertise> {
       // Timber.d("Fetching product details for productId: $productId, auth: $auth")

        val result = safeApiCall(
            apiCall = { api.getProductAdv(productId) },
            //  parseResponse = { it?.data }
        )

        // Log the result state
        when (result) {
            is NetworkResult.Loading -> {
                Timber.d("API call is in Loading state.")
            }
            is NetworkResult.Success -> {
                Timber.d("API call succeeded. Data: ${result.data}")
            }
            is NetworkResult.Error -> {
                Timber.e("API call failed. Error: ${result.message}")
            }
        }

        return result
    }












    /* suspend fun fetchRelatedMovies(productId: Int, tags: String): NetworkResult<MovieResult> {
         return safeApiCall(
             apiCall = { api.getRelatedProducts(productId, tags) },
           //  parseResponse = { it?.data }

         )

     }*/


    suspend fun fetchRelatedMovies(tags: String): NetworkResult<MovieResult> {
        Timber.d("Initiating API call for related movies. Product ID:  Tags: $tags")

        val result = safeApiCall(
            apiCall = {
                val response = api.getRelatedProducts(tags = tags)
                Timber.d("Raw API response received: $response")
                response
            },
           /* parseResponse = { parsedResponse ->
                Timber.d("Parsed response: $parsedResponse")
                parsedResponse?.data // Extract the `data` field from the response
            }*/
        )

        // Log the result based on the state of `NetworkResult`
        when (result) {
            is NetworkResult.Loading -> {
                Timber.d("API call is in Loading state.")
            }
            is NetworkResult.Success -> {
                Timber.d("API call succeeded. Related movies: ${result.data}")
            }
            is NetworkResult.Error -> {
                Timber.e("API call failed. Error: ${result.message}")
            }
        }

        return result
    }


    suspend fun fetchRelatedMovies(tags: List<String>): NetworkResult<MovieResult> {
        Timber.d("Initiating API call for related movies. Product ID:  Tags: $tags")

        val result = safeApiCall(
            apiCall = {
                val response = api.getRelatedProductsByTagList(tags = tags)
                Timber.d("Raw API response received: $response")
                response
            },
            /* parseResponse = { parsedResponse ->
                 Timber.d("Parsed response: $parsedResponse")
                 parsedResponse?.data // Extract the `data` field from the response
             }*/
        )

        // Log the result based on the state of `NetworkResult`
        when (result) {
            is NetworkResult.Loading -> {
                Timber.d("API call is in Loading state.")
            }
            is NetworkResult.Success -> {
                Timber.d("API call succeeded. Related movies: ${result.data}")
            }
            is NetworkResult.Error -> {
                Timber.e("API call failed. Error: ${result.message}")
            }
        }

        return result
    }



    suspend fun getSeriesEpisodes(id: Int): NetworkResult<MovieResult> =
        safeApiCall {
            api.getSeriesEpisodes(id)
        }



   suspend fun saveUserInteraction(userInteractionRequest: UserInteractionRequest, auth: String):NetworkResult<UserInteractionResponse> =




       safeApiCall {

           api.saveUserInteraction(
              // auth = auth,
               userInteraction =userInteractionRequest
           )






       }



    suspend fun removeUserInteraction(userInteractionRequest: UserInteractionRequest, auth: String):NetworkResult<UserInteractionResponse>

    {
        Timber.d("removing bookmark")
        Timber.d(userInteractionRequest.toString())

     val result=   safeApiCall {

         api.removeUserInteraction(
             //auth = auth,
             userInteraction = userInteractionRequest
         )

     }

        return result




        }



    suspend fun sendReport(report: UserViolation):NetworkResult<UserViokationResponse> =

          safeApiCall {

              api.saveUserReport(report)



          }
















}









































































































































