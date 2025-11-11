package com.smcdeveloper.nobinoapp.ui.screens.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.model.profile.UpdateUserProfileRequest
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor( private val repository: ProfileRepository) : ViewModel() {

    val _editProfileState = MutableStateFlow(EditProfileScreenState())
    val editProfileState = _editProfileState.asStateFlow()
    private val _message = MutableSharedFlow<String>()

    val message: SharedFlow<String?> get() = _message.asSharedFlow()


    fun fetchUserProfile(auth: String) {
        viewModelScope.launch {
            // Set loading state

            _editProfileState.update {

                it.copy(isLoading = true)


            }
            val response = repository.getUserProfile(auth)


            when (response) {
                is NetworkResult.Success -> {
                    // Handle Success case cleanly

                    Log.d("profile", "response is.... ${response.data.toString()}")
                    Log.d("profile", "response is.... ${response.data?.profileData?.firstName}")
                    val userInfo =UserInformation(
                        userEmail = response.data?.profileData?.email ?:"",
                        userName = response.data?.profileData?.firstName ?:"",
                        userLastName = response.data?.profileData?.lastName ?:"",
                        userProfileName = response.data?.profileData?.username ?:""





                    )


                    _editProfileState.update {currentState->
                        currentState.copy(
                            isLoading = false,
                            error = null,


                            originalUserInfo = userInfo,
                            editedUserInfo = userInfo





                        )










                    }


                }

                is NetworkResult.Error -> {
                    // Use the error message and code directly from the response
                    when (response.code) {
                        401 -> {
                            // Specific handling for Unauthorized

                            _editProfileState.update { it.copy(isLoading=false,error ="Unauthorized" ) }
                        }

                        else -> {
                            // General error handling

                            _editProfileState.update { it.copy(isLoading=false,error =response.message ) }
                        }
                    }

                    // You can emit the message here for error feedback
                    _message.emit("Profile Error: ${response.message}")
                }

                is NetworkResult.Loading -> {
                    // Loading is handled outside the repository call, so this case
                    // in the 'when' expression is usually not needed here.
                }
            }
























        }


    }


    fun handleBackPress(): Boolean {
        val currentState = _editProfileState.value
        // Check if any field is currently being edited.
        if (currentState.activeEditingField != EditingField.NONE) {
            // If so, consume the back press by resetting the form state.
            // This is the same logic as the "Cancel" button.
            onCancelChanges()
            // Return true to tell the BackHandler that we've handled it.
            return true
        }
        // If no field was being edited, return false to allow normal back navigation.
        return false
    }


    fun onUserInfoChange(newUserInfo: UserInformation) {
        // This function is called by the UI every time a TextField value changes.
        _editProfileState.update { it.copy(editedUserInfo = newUserInfo) }
    }


    fun onCancelChanges() {
        // The "Cancel" button calls this to reset the form.
        _editProfileState.update { it.copy(
            editedUserInfo = it.originalUserInfo,
            isEditingEnabled = false,
            activeEditingField = EditingField.NONE



        ) }
    }



    fun enableEditing() {
        _editProfileState.update { it.copy(isEditingEnabled = true) }
    }



    // Called when the user clicks an "Edit" icon. It passes which field to activate.
    fun setActiveField(field: EditingField) {
        _editProfileState.update { it.copy(activeEditingField = field) }
    }


    fun saveUserInfoChanges(

    )

    {
        val currentState = _editProfileState.value
        val updatedInfo = currentState.editedUserInfo










        viewModelScope.launch {
            _editProfileState.update { it.copy(isLoading=true) }
            val updateRequest = UpdateUserProfileRequest(

                email = updatedInfo.userEmail,
                firstName = updatedInfo.userName,
                lastName = updatedInfo.userLastName,
                username = updatedInfo.userProfileName





            )










            try {
                val result = repository.updateUserProfile(updateRequest)
                val code = result.code











                Log.d("update", "code is ${result.data?.profileData?.errorCode}")
                Log.d("update", "code is ${result.toString()}")
                Log.d("update", "code is ${result.code}")

                when (code) {
                    200 -> {

                        _editProfileState.update {currentState->
                            currentState.copy(
                                isLoading=false,
                                error = null,
                                originalUserInfo = updatedInfo,
                                isEditingEnabled = false,
                                activeEditingField = EditingField.NONE // Exit editing mode


                            )




                        }



                        _message.emit("Update Success")


                    }

                    else -> {

                        // The user's changes remain in the text fields so they can retry.
                        _editProfileState.update {
                            it.copy(isLoading = false, error = result.message)}


                        _message.emit("Update Failed $code")


                    }


                }


            } catch (e: IOException) {

               // _userProfile.value = NetworkResult.Error("Network error occurred +$e")

            } catch (e: Exception) {

               // _userProfile.value = NetworkResult.Error("Network error occurred +$e")

            }


        }


    }
















}
