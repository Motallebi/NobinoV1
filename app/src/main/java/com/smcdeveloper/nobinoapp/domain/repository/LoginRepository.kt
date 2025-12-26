package com.smcdeveloper.nobinoapp.domain.repository

import com.smcdeveloper.nobinoapp.data.model.profile.LoginResponse
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult

interface LoginRepository {
    suspend fun getOtp(mobile: String): NetworkResult<LoginResponse>
    suspend fun validateOtp(refNumber: String, otp: String, mobile: String): NetworkResult<LoginResponse>
}
