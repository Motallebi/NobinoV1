package com.smcdeveloper.nobinoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smcdeveloper.nobinoapp.data.datastore.DataStoreRepository
import com.smcdeveloper.nobinoapp.util.AgeSelection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class DataStoreViewModel @Inject constructor(
    private val repository: DataStoreRepository



):ViewModel() {


    companion object {
        const val USER_LANGUAGE_KEY = "USER_LANGUAGE_KEY"
        const val USER_TOKEN_KEY = "USER_TOKEN_KEY"
        const val USER_ID_KEY = "USER_ID_KEY"
        const val USER_PROFILE_ID_KEY = "USER_PROFILE_ID_KEY"

        const val USER_PHONE_KEY = "USER_PHONE_KEY"
        const val USER_PASSWORD_KEY = "USER_PASSWORD_KEY"
        const val USER_FIRST_NAME_KEY = "USER_FIRST_NAME_KEY"
        const val USER_LAST_NAME_KEY = "USER_LAST_NAME_KEY"

        const val USER_ADDRESS_KEY = "USER_ADDRESS_KEY"
        const val USER_REF_KEY = "USER_REF_KEY"
        const val USER_EMAIL_KEY = "USER_EMAIL_KEY"
        const val USER_BD_KEY = "USER_BD_KEY"
        const val USER_LOGIN_STATUS_KEY = "USER_LOGIN_STATUS_KEY"
        const val FLOW_USER_LOGIN_STATUS_KEY = "FLOW_USER_LOGIN_STATUS_KEY"
        const val FLOW_USER_PROFILE_ENABLED_STATUS_KEY = "FLOW_USER_PROFILE_ENABLED_STATUS_KEY"
        const val FLOW_USER_TOKEN_KEY = "FLOW_USER_TOKEN_KEY"
        const val FLOW_USER_PROFILE_ID_KEY = "FLOW_USER_PROFILE_ID_KEY"
        const val FLOW_USER_PHONE = "FLOW_USER_PHONE"

        const val FLOW_USER_PROFILE_AGE_KEY = "USER_PROFILE_AGE_KEY"








    }



    // StateFlow for observing user data
    private val _userToken = MutableStateFlow<String?>(null)
    val userToken: StateFlow<String?> get() = _userToken

    private val _userId = MutableStateFlow<String?>(null)
    val userId: StateFlow<String?> get() = _userId

    private val _userPhone = MutableStateFlow<String?>(null)
    val userPhone: StateFlow<String?> get() = _userPhone

    private val _userFirstName = MutableStateFlow<String?>(null)
    val userFirstName: StateFlow<String?> get() = _userFirstName

    private val _userLastName = MutableStateFlow<String?>(null)
    val userLastName: StateFlow<String?> get() = _userLastName



    private val _userAddress = MutableStateFlow<String?>(null)
    val userAddress: StateFlow<String?> get() = _userAddress

    private val _userRefKey = MutableStateFlow<String?>(null)
    val userRefKey: StateFlow<String?> get() =  _userRefKey

    private val _userEmailKey = MutableStateFlow<String?>(null)
    val userEmailKey: StateFlow<String?> get() =  _userEmailKey

    private val _userBdateKey = MutableStateFlow<String?>(null)
    val userBdateKey: StateFlow<String?> get() =  _userBdateKey


    private val _userLoginStatus = MutableStateFlow<Boolean?>(null)
    val userLoginStatus: StateFlow<Boolean?> get() =  _userLoginStatus

    private val _userProfileIdKey = MutableStateFlow<Int?>(1)
    val userProfileIdKey: StateFlow<Int?> get() =  _userProfileIdKey



    // into a "hot" StateFlow that the UI can collect safely.
    val userLoginStatusFlow: StateFlow<Boolean> = repository.getBooleanFlow(FLOW_USER_LOGIN_STATUS_KEY)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false // Provide a sensible default
        )


    val userTokenFlow: StateFlow<String> = repository.getStringFlow(FLOW_USER_TOKEN_KEY)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "" // Provide a sensible default
        )



    val userProfileIdFlow: StateFlow<Int> = repository.getIntFlow(FLOW_USER_PROFILE_ID_KEY)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1 // Provide a sensible default
        )



    val userProfileAgedFlow: StateFlow<String> = repository.getStringFlow(FLOW_USER_PROFILE_AGE_KEY)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AgeSelection.AGE_18_ABOVE.value // Provide a sensible default
        )








    val userPhoneFlow: StateFlow<String> = repository.getStringFlow(FLOW_USER_PHONE)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "" // Provide a sensible default
        )










    fun setDefaultValues() {
        viewModelScope.launch {
            _userToken.value = repository.getString(USER_TOKEN_KEY)
            _userId.value = repository.getString(USER_ID_KEY)
            _userProfileIdKey.value = repository.getInt(USER_PROFILE_ID_KEY)

            _userPhone.value = repository.getString(USER_PHONE_KEY)
            _userFirstName.value = repository.getString(USER_FIRST_NAME_KEY)
            _userLastName.value = repository.getString(USER_LAST_NAME_KEY)

            _userAddress.value = repository.getString(USER_ADDRESS_KEY)
            _userRefKey.value = repository.getString(USER_REF_KEY)
            _userEmailKey.value=repository.getString(USER_EMAIL_KEY)
            _userBdateKey.value=repository.getString(USER_BD_KEY)
            _userLoginStatus.value=repository.getBoolean(USER_LOGIN_STATUS_KEY)




        }
    }






    init {
      /*  viewModelScope.launch {
            _userToken.value = repository.getString(USER_TOKEN_KEY)
            _userId.value = repository.getString(USER_ID_KEY)
            _userProfileIdKey.value = repository.getInt(USER_PROFILE_ID_KEY)

            _userPhone.value = repository.getString(USER_PHONE_KEY)
            _userFirstName.value = repository.getString(USER_FIRST_NAME_KEY)
            _userLastName.value = repository.getString(USER_LAST_NAME_KEY)

            _userAddress.value = repository.getString(USER_ADDRESS_KEY)
            _userRefKey.value = repository.getString(USER_REF_KEY)
            _userEmailKey.value=repository.getString(USER_EMAIL_KEY)
            _userBdateKey.value=repository.getString(USER_BD_KEY)
            _userLoginStatus.value=repository.getBoolean(USER_LOGIN_STATUS_KEY)




        }*/

    }


























  /*  fun getUserLoginStatusFlow()=
        viewModelScope.launch {
             repository.isUserLoggedInFlow(USER_LOGIN_STATUS_KEY_FLOW)
        }*/






    fun getUserProfileEnabledFlow(): Flow<Boolean?> {
        return repository.getBooleanFlow(FLOW_USER_PROFILE_ENABLED_STATUS_KEY)

    }



    fun saveUserPhone(value: String) {
        viewModelScope.launch {
            repository.putString(USER_PHONE_KEY, value)

        }
    }


    fun getUserPhoneNumber(): String? = runBlocking {
        repository.getString(USER_PHONE_KEY)
    }

    fun getUserRefKey(): String? = runBlocking {
        repository.getString(USER_REF_KEY)
    }

    fun saveUserRefKey(value: String) {
        viewModelScope.launch {
            repository.putString(USER_REF_KEY, value)
        }
    }

    fun saveUserProfileIdKey(value: Int) {
        viewModelScope.launch {
            repository.putInt(USER_PROFILE_ID_KEY, value)
            //_userProfileIdKey.value = value
        }
    }

    fun getUserCurrentProfileId(): Int= runBlocking {
      val profileId=  repository.getInt(USER_PROFILE_ID_KEY) ?: 1
      _userProfileIdKey.value=profileId
        profileId
    }


    fun getUserCurrentProfileId1() = flow{

        val  profileId=  repository.getString(USER_PROFILE_ID_KEY) ?: "1"
         emit(profileId)




    }













    fun getUserToken(): String? = runBlocking {
        repository.getString(USER_TOKEN_KEY)
    }



    fun getUserProfileId(): String? = runBlocking {
        repository.getString(USER_TOKEN_KEY)
    }





    fun getUserId(): String? = runBlocking {
        repository.getString(USER_ID_KEY)
    }

    fun getUserFirstName(): String? = runBlocking {
        repository.getString(USER_FIRST_NAME_KEY)
    }



    fun saveUserFirstName(value: String) {
        viewModelScope.launch {
            repository.putString(USER_FIRST_NAME_KEY, value)
        }
    }








    fun getUserLastName(): String? = runBlocking {
        repository.getString(USER_LAST_NAME_KEY)
    }


    fun saveUserLastName(value: String) {
        viewModelScope.launch {
            repository.putString(USER_LAST_NAME_KEY, value)
        }
    }






    fun saveUserToken(value: String) {
        viewModelScope.launch {
            repository.putString(USER_TOKEN_KEY, value)
        }
    }



    fun saveUserBirthDay(value: String) {
        viewModelScope.launch {
            repository.putString(USER_BD_KEY, value)
        }
    }



    fun getUserLoginStatus(): Boolean = runBlocking {
        repository.getBoolean(USER_LOGIN_STATUS_KEY) ?: false
    }


    fun saveUserLoginStatus(value: Boolean) {
        viewModelScope.launch {
            repository.putBoolean(USER_LOGIN_STATUS_KEY, value)
        }
    }


    ///FlowFunctions



    fun saveUserLoginStatusFlow(value: Boolean) {
        viewModelScope.launch {
            repository.putBoolean(FLOW_USER_LOGIN_STATUS_KEY, value)
        }
    }


    fun saveUserTokenFlow(value: String) {
        viewModelScope.launch {
            repository.putString(FLOW_USER_TOKEN_KEY, value)
        }
    }

    fun saveUserProfileIdFlow(value: Int) {
        viewModelScope.launch {
            repository.putInt(FLOW_USER_PROFILE_ID_KEY, value)
        }
    }


    fun saveUserPhoneFlow(value: String) {
        viewModelScope.launch {
            repository.putString(FLOW_USER_PHONE, value)
        }
    }


    fun logout() {
        viewModelScope.launch {
            // Call all the individual save functions to reset the data
            repository.putString(FLOW_USER_TOKEN_KEY, "")
            repository.putBoolean(FLOW_USER_LOGIN_STATUS_KEY, false)
            repository.putInt(FLOW_USER_PROFILE_ID_KEY, 1) // Reset to a default/invalid ID
            repository.putBoolean(FLOW_USER_PROFILE_ENABLED_STATUS_KEY, false)
            repository.putString(FLOW_USER_PHONE, "")

            // Clear any other user data you have stored
            // repository.putString("USER_FIRST_NAME_KEY", "")
            // repository.putString("USER_LAST_NAME_KEY", "")
        }
    }









}