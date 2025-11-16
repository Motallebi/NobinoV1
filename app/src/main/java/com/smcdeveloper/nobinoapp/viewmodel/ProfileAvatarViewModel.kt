package com.smcdeveloper.nobinoapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.datastore.DataStoreRepository
import com.smcdeveloper.nobinoapp.data.model.profile.NewUserProfileRequest
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.ProfileRepository
import com.smcdeveloper.nobinoapp.ui.screens.profile.AvatarScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class ProfileAvatarViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val dataStoreRepository: DataStoreRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AvatarScreenState(avatarList = emptyList()))
    val uiState: StateFlow<AvatarScreenState> = _uiState.asStateFlow()

    init {
        fetchAvatarList()
    }




    fun fetchAvatarList() =
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try{
                val result = repository.getAvatars()
                when(result){
                    is NetworkResult.Success -> {
                        _uiState.update {

                            it.copy(isLoading = false, avatarList = result.data?.avatarData ?: emptyList())


                        }



                    }
                    is NetworkResult.Error -> {

                        _uiState.update { it.copy(isLoading = false, errorMessage = result.message.toString()) }


                    }
                    is NetworkResult.Loading -> {

                        _uiState.value = AvatarScreenState(
                            avatarList = emptyList(),
                        )


                    }
                }


















            }
            catch (e: Exception){
                e.printStackTrace()
            }



















        }


    fun initiateSubProfileCreation(
        name: String,
        username: String,
        avatarId: Int = 1,
        age: String = "AGE_3_TO_10"
    )

    {
        val currentState = _uiState.value
        val avatarId = currentState.avatarId
        val token =
            runBlocking { dataStoreRepository.getStringFlow(DataStoreViewModel.USER_TOKEN_KEY).first() }
        if (avatarId == null) {
            _uiState.update { it.copy(errorMessage = "Please select an avatar.") }
            return
        }
        if (token.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessage = "User not logged in.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val step0Request = NewUserProfileRequest(step = 0, age = age)
            val step0Response = repository.makeNewProfile(
                //auth,
                step0Request)


            when (step0Response) {

                is NetworkResult.Success -> {
                    Log.d("step0Response", step0Response.data.toString())
                    _uiState.update {
                        it.copy(isLoading = false, navigateToOtpRequestId = step0Response.data?.requestId)
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = step0Response.message) }
                    Log.d("step0Response", step0Response.data.toString())
                }
                else -> {}
            }














        }












    }





















    fun activeAvatarClicked(avatarId: Int) {

        _uiState.update(
            { currentState->

               currentState.copy(avatarId = avatarId)

            }



        )



    }





    // Called by the NavGraph after navigation has occurred.
    fun onNavigationComplete() {
        _uiState.update { it.copy(navigateToOtpRequestId = null, errorMessage = null) }
    }


















}