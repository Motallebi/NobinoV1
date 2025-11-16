package com.smcdeveloper.nobinoapp.ui.screens.profile

import com.smcdeveloper.nobinoapp.navigation.Screen

data class OtpValidationState(

    val isLoading: Boolean = false,
    val error: String? = null,
    val navigateToScreen: Screen? = null, // This will be used to trigger navigation
    val isOtpInvalid: Boolean = false





)
