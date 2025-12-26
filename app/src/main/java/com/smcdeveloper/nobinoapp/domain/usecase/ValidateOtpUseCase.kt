package com.smcdeveloper.nobinoapp.domain.usecase

import com.smcdeveloper.nobinoapp.data.model.profile.LoginResponse
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.domain.repository.LoginRepository
import javax.inject.Inject

class ValidateOtpUseCase @Inject constructor(private val repository: LoginRepository) {
    suspend operator fun invoke(refNumber: String, otp: String, mobile: String): NetworkResult<LoginResponse> {
        return repository.validateOtp(refNumber, otp, mobile)
    }
}
