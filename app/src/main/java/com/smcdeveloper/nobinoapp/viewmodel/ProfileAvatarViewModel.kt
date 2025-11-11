package com.smcdeveloper.nobinoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.model.avatar.Avatar
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.ProfileRepository
import com.smcdeveloper.nobinoapp.ui.screens.profile.ProfileScreenState
import com.smcdeveloper.nobinoapp.ui.screens.profile.UserAvatarUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileAvatarViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserAvatarUiState(avatarList = emptyList()))
    val uiState: StateFlow<UserAvatarUiState> = _uiState.asStateFlow()

    init {
        fetchAvatarList()
    }




    fun fetchAvatarList() =
        viewModelScope.launch {


            try{
                val result = repository.getAvatars()
                when(result){
                    is NetworkResult.Success -> {
                        _uiState.value = UserAvatarUiState(
                            avatarList = result.data!!.avatarData,


                        )



                    }
                    is NetworkResult.Error -> {

                        _uiState.value = UserAvatarUiState(
                            avatarList = emptyList(),
                            errorMessage = result.message.toString()




                        )



                    }
                    is NetworkResult.Loading -> {

                        _uiState.value = UserAvatarUiState(
                            avatarList = emptyList(),
                        )


                    }
                }


















            }
            catch (e: Exception){
                e.printStackTrace()
            }



















        }


    fun activeAvatarClicked(avatarId: Int) {

        _uiState.update(
            { currentState->

               currentState.copy(avatarId = avatarId)

            }



        )



    }






}