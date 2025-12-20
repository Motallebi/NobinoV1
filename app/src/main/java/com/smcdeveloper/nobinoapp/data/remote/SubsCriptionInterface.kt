package com.smcdeveloper.nobinoapp.data.remote

import com.smcdeveloper.nobinoapp.data.model.payment.DiscountResult
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentRequest
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentResponse
import com.smcdeveloper.nobinoapp.data.model.plans.Plan
import com.smcdeveloper.nobinoapp.data.model.plans.Plans
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface SubsCriptionInterface {



    @GET("api/plans")
    suspend fun getSubscriptionPlans(

    ): Response<Plans>




    @GET("api/plans/{id}")
    suspend fun getSubscriptionPlan(
       @Path("id") planId : String


    ): Response<Plan>


    @GET("api/discounts/{code}?fetch=code")
    suspend fun getDiscount(
        @Path("code") code: String,
        //  @Query("fetch") fetch: String = "code"
    ): Response<DiscountResult>


    @POST("api/subscriptions")
    suspend fun postUserPayment(
        // @Header("Authorization") auth: String ="",
        @Body paymentRequest: PaymentRequest






    ): Response<PaymentResponse>




}