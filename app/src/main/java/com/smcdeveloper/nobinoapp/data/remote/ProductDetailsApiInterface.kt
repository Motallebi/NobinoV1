package com.smcdeveloper.nobinoapp.data.remote

import com.smcdeveloper.nobinoapp.data.model.advertise.Advertise
import com.smcdeveloper.nobinoapp.data.model.prducts.UserInteractionRequest
import com.smcdeveloper.nobinoapp.data.model.prducts.UserInteractionResponse
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieCat
import com.smcdeveloper.nobinoapp.data.model.prducts.MovieResult
import com.smcdeveloper.nobinoapp.data.model.prducts.ProductModel
import com.smcdeveloper.nobinoapp.data.model.prducts.UserViokationResponse
import com.smcdeveloper.nobinoapp.data.model.prducts.UserViolation
import com.smcdeveloper.nobinoapp.data.model.search.Actor
import com.smcdeveloper.nobinoapp.data.model.sliders.Slider
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ProductDetailsApiInterface {

    @GET("api/products")
    suspend fun getMovies() : Response<MovieResult>



    @GET("api/products/{productId}")
    suspend fun getProductDetailInfo(

        @Path("productId") id: Int,
       // @Header("Authorization") auth: String =""


    ):Response<ProductModel>



    @GET("api/products/{productId}")
    suspend fun getProductDetailInfoWithoutAuth(

        @Path("productId") id: Int,



    ):Response<ProductModel>








    @GET("api/products")
    suspend fun getRelatedProducts(

       // @Path("productId") id: Int,
        @Query("tags") tags :String="",
        //@Header("Authorization") auth: String =""


    ):Response<MovieResult>




    @GET("api/products")
    suspend fun getRelatedProductsByTagList(

        // @Path("productId") id: Int,
        @Query("tags") tags :List<String> = emptyList(),
      //  @Query("category") category :String ="SERIES"
        //@Header("Authorization") auth: String =""


    ):Response<MovieResult>








    @GET("api/products")
    suspend fun getMoviesByQueryParams(
        @Query("size") size: Int=10,
        @Query("category") category: String="SERIES",
        @Query("tags") tags: String = "",
        @Query("offset") offset: Int = 0,

    ):Response<MovieResult>


    @GET("api/products")
       suspend fun getMovieTest(
        @Query("size") size: String="20",
        @Query("category") category: String="",
       @Query("tags") tags: String = "",
        @Query("offset") offset: Int = 0,
    ):Response<MovieResult>








    @GET("api/settings/mainPage/sliders")
    suspend fun getSlider():Response<Slider>



    @GET("movies/{id}")
    suspend fun fetchMovieDetails(
        @Path("id") id: Int
    ): Response<MovieResult>

    @GET("api/settings/mainPage/queries/{id}")
    suspend fun fetchMovieTags(
        @Path("id") id: Int
    ): Response<MovieCat>



    @GET("api/products/relatedProducts/{id}")
    suspend fun getSeriesEpisodes(
        @Path("id") id: Int) :Response<MovieResult>





    @POST("/api/v2/user-interactions")
    suspend fun saveUserInteraction(
       //@Header("Authorization") auth: String ="",
        @Body userInteraction: UserInteractionRequest
    ): Response<UserInteractionResponse>







    @POST("/api/violations")
    suspend fun saveUserReport(
        //@Header("Authorization") auth: String ="",
        @Body userReport: UserViolation
    ): Response<UserViokationResponse>













    @HTTP(method = "DELETE", path = "/api/v2/user-interactions", hasBody = true)
    suspend fun removeUserInteraction(
        //@Header("Authorization") auth: String ="",
        @Body userInteraction: UserInteractionRequest
    ): Response<UserInteractionResponse>






    @GET("/api/v2/persons/")
    suspend fun getActorDetails(
        @Query("ids") id: Int) :Response<Actor>







    @GET("api/v2/advertisements/random")
    suspend fun getProductAdv(
        @Query("productId") id: Int) :Response<Advertise>






}





















