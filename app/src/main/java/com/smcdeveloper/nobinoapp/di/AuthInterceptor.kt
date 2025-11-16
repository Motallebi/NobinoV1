package com.smcdeveloper.nobinoapp.di

// Create a new file named AuthInterceptor.kt

import android.util.Log
import com.smcdeveloper.nobinoapp.data.datastore.DataStoreRepository
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_LOGIN_STATUS_KEY
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_PROFILE_ID_KEY
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_TOKEN_KEY

import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.USER_TOKEN_KEY
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val dataStoreRepository: DataStoreRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // This is one of the few appropriate places to use runBlocking.
        // It's safe because interceptors run on background threads.
        // It allows us to get the LATEST data from DataStore synchronously.
        val (token, isLoggedIn, profileId) = runBlocking {
            Triple(
                dataStoreRepository.getStringFlow(FLOW_USER_TOKEN_KEY).first(),
                dataStoreRepository.getBooleanFlow(FLOW_USER_LOGIN_STATUS_KEY).first(),
                dataStoreRepository.getIntFlow(FLOW_USER_PROFILE_ID_KEY).first()
            )
        }





        val requestBuilder = chain.request().newBuilder()
        Log.d("net", "user Token: $token")
        Log.d("net", "user Logged in: $isLoggedIn")
        Log.d("net", "user Profile Id: $profileId")





        // Use the FRESH data we just read from DataStore
        if (isLoggedIn && !token.isNullOrBlank()) {
            // Add the token for every logged-in request
            Log.d("net", "user Logged in")
            requestBuilder.addHeader("Authorization", "Bearer $token")

            // Add the profile ID only if it's valid (not the default value)
            if (profileId != null && profileId != 1 && profileId != 0) {
                Log.d("net", "user Logged in and have id")
                requestBuilder.addHeader("Profile-Id", profileId.toString())
            }
        }



        return chain.proceed(requestBuilder.build())
    }
}