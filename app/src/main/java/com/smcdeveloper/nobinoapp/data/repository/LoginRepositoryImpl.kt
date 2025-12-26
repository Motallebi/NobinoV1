package com.smcdeveloper.nobinoapp.data.repository

import com.smcdeveloper.nobinoapp.data.model.profile.LoginResponse
import com.smcdeveloper.nobinoapp.data.remote.BaseApiResponse2
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.remote.ProfileApiInterface
import com.smcdeveloper.nobinoapp.domain.repository.LoginRepository
import com.smcdeveloper.nobinoapp.util.DigitHelper
import timber.log.Timber
import javax.inject.Inject

class LoginRepositoryImpl @Inject constructor(private val api: ProfileApiInterface) : BaseApiResponse2(), LoginRepository {

    override suspend fun getOtp(mobile: String): NetworkResult<LoginResponse> {
        Timber.d("Request: mobile=$mobile")
        return safeApiCall {
            val response = api.getOtp(mobile = DigitHelper.digitByLocateFaToEn(mobile))
            Timber.d("Response: ${response.body().toString()}")
            Timber.d("Raw Response: ${response.raw()}")
            Timber.d("Response Body: ${response.body()}")
            response
        }
    }

    override suspend fun validateOtp(
        refNumber: String,
        otp: String,
        mobile: String
    ): NetworkResult<LoginResponse> {
        Timber.d("Request: ref_num=$refNumber")
        Timber.d("Request: mobile_num=${DigitHelper.digitByLocateFaToEn(mobile)}")

        return safeApiCall {
            val response = api.validateOtp(refNumber = refNumber, otp = otp, mobile = DigitHelper.digitByLocateFaToEn(mobile))
            Timber.d("Request: ref_num=${response.body().toString()}")
            response
        }
    }
}
