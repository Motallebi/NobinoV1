package com.smcdeveloper.nobinoapp.data.model.profile

data class DiscountUiState(

    val discountCode: String = "",
    // val discountText: String = "",
    val discountAmount: String = "",


    val isLoading: Boolean = false,

    val status: DiscountStatus = DiscountStatus.IDLE,

    val errorMessage: String? = null


)


enum class DiscountStatus {
    IDLE,
    VALIDATING,
    VALID,
    INVALID
}