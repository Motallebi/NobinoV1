package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.model.payment.DiscountResult
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentRequest
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentResponse
import com.smcdeveloper.nobinoapp.data.model.plans.Plan
import com.smcdeveloper.nobinoapp.data.model.plans.Plans
import com.smcdeveloper.nobinoapp.data.remote.BaseApiResponse2
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.remote.SubsCriptionInterface
import timber.log.Timber
import javax.inject.Inject

class SubsCriptioonRepository @Inject constructor(private val api:SubsCriptionInterface  ):BaseApiResponse2() {



  suspend fun showPlans(): NetworkResult<Plans> =

      safeApiCall {


          api.getSubscriptionPlans()


      }



    suspend fun showPlanDetails1(id:String):NetworkResult<Plan> =

        safeApiCall {

            api.getSubscriptionPlan(id)


        }



    suspend fun showPlanDetails(id: String): NetworkResult<Plan> {
        Timber.d("Fetching plan details for ID: $id") // Log request start

        return safeApiCall {
            try {
                val response = api.getSubscriptionPlan(id)
                Timber.d("Response received: ${response.body()}") // Log successful response
                response
            }

            catch (e: Exception) {
                Timber.e(e, "Error fetching plan details") // Log errors
                throw e
            }
        }
    }


    suspend fun getUserDiscount(discountCode: String): NetworkResult<DiscountResult> =

        safeApiCall {

            api.getDiscount(code = discountCode)


        }


    suspend fun sendUserPayment(paymentRequest: PaymentRequest): NetworkResult<PaymentResponse> =

        safeApiCall {

            api.postUserPayment(paymentRequest)


        }











}