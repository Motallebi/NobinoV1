package com.smcdeveloper.nobinoapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.model.plans.Plan
import com.smcdeveloper.nobinoapp.data.model.plans.Plans
import com.smcdeveloper.nobinoapp.data.model.profile.DiscountStatus
import com.smcdeveloper.nobinoapp.data.model.profile.DiscountUiState
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.SubsCriptioonRepository
import com.smcdeveloper.nobinoapp.ui.screens.payment.PaymentCardUiState
import com.smcdeveloper.nobinoapp.util.Constants.IMAGE_BASE_URL
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SubsCriptionViewModel @Inject constructor(private val repository: SubsCriptioonRepository) :
    ViewModel() {


    private val _plans = MutableStateFlow<NetworkResult<Plans>>(NetworkResult.Loading())
    val plans: StateFlow<NetworkResult<Plans>> get() = _plans.asStateFlow()

    private val _isLoading = MutableStateFlow(false) // 🔴 Loading state
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentPlan = MutableStateFlow<NetworkResult<Plan>>(NetworkResult.Loading())
    val currentPlan: StateFlow<NetworkResult<Plan>> get() = _currentPlan.asStateFlow()

    private val _paymentCardUiState = MutableStateFlow(PaymentCardUiState())
    val paymentCardUiState: StateFlow<PaymentCardUiState> = _paymentCardUiState.asStateFlow()

    private val _discountUiState = MutableStateFlow(DiscountUiState())
    val discountUiState: StateFlow<DiscountUiState> = _discountUiState.asStateFlow()


    fun fetchCurrentSubsCription() {
        viewModelScope.launch {
            _isLoading.value = true
            val data = repository.showPlans()
            _plans.value = data
            _isLoading.value = false
        }
    }


    fun fetchCurrentSubsCriptionPlan(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _paymentCardUiState.update { it.copy(isLoading = true) }

            val data = repository.showPlanDetails(id)
            Timber.d("Plan data ")
            when (data) {
                is NetworkResult.Error -> {
                    _paymentCardUiState.update {

                        it.copy(
                            error = data.message,
                            isLoading = false,
                            //  isNetworkCallSuccessful = true,


                        )
                    }

                }

                is NetworkResult.Loading -> {

                    _paymentCardUiState.update { it.copy(isLoading = true) }


                }

                is NetworkResult.Success -> {
                    _paymentCardUiState.update {
                        it.copy(
                            planName = data.data?.planData?.name,

                            imagePath = IMAGE_BASE_URL + data.data?.planData?.logo.toString(),
                            subscriptionType = data.data?.planData?.name.toString(),
                            price = data.data?.planData?.price?.amount.toString(),
                            vat = data.data?.planData?.price?.vat.toString(),
                            totalPrice = data.data?.planData?.price?.totalAmount.toString(),

                            planId = id,
                            isLoading = false,
                            isNetworkCallSuccessful = true,
                            // discountStatus = DiscountStatus.VALIDATING


                        )


                    }


                }
            }



            _currentPlan.value = data
            _isLoading.value = false
        }
    }


    fun applyDiscount(discountCode: String) {
        Log.d("discountCode", "code is $discountCode")
        if (discountCode.isBlank()) {
            _discountUiState.value = DiscountUiState() // Reset to idle
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getUserDiscount(discountCode)
            when (result) {
                is NetworkResult.Success -> {

                    val newPrice =
                        _paymentCardUiState.value.price.toDouble() * (1 - result.data?.data?.value?.toDouble()!! / 100)


                    _paymentCardUiState.update {

                        it.copy(
                            discountCode = result.data?.data?.code ?: "",
                            discountStatus = DiscountStatus.VALID,
                            price = newPrice.toInt().toString()


                        )


                    }
                    _discountUiState.update {
                        it.copy(

                            status = DiscountStatus.VALID,
                            errorMessage = null


                        )


                    }


                }


                is NetworkResult.Error -> {

                    _paymentCardUiState.update {

                        it.copy(
                            error = result.data?.userMessage,
                            discountStatus = DiscountStatus.INVALID,
                            isNetworkCallSuccessful = true


                        )


                    }

                    _discountUiState.update {
                        it.copy(

                            status = DiscountStatus.INVALID,
                            errorMessage = result.message


                        )


                    }


                }


                is NetworkResult.Loading<*> -> TODO()
            }
        }
    }

    fun updateDiscountTextValue(discountCode: String) {

        _paymentCardUiState.update {
            it.copy(
                discountCode = discountCode,
                discountStatus = DiscountStatus.IDLE

                //  isDiscountValid = true

            )



        }







    }


}