package com.smcdeveloper.nobinoapp.ui.screens.home

data class HomeScreenState(
    val productCategory: String,
    val productId: Int,
    val isLoading: Boolean = false,
    val error: String? = null,




) {
}