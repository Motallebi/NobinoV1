package com.smcdeveloper.nobinoapp.ui.screens.profile

data class RegisterUiState(

    val phoneNumber: String = "",
    val isPhoneValid: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val refNumber: String? = null // This will trigger navigation








)
