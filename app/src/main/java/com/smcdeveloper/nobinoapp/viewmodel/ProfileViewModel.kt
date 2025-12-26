package com.smcdeveloper.nobinoapp.viewmodel

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.smcdeveloper.nobinoapp.data.datastore.DataStoreRepository
import com.smcdeveloper.nobinoapp.data.model.avatar.Avatar
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentHistory
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentRequest
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentRequestWithoutDiscount
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentResponse
import com.smcdeveloper.nobinoapp.data.model.profile.ActiveUserProfile
import com.smcdeveloper.nobinoapp.data.model.profile.DiscountStatus
import com.smcdeveloper.nobinoapp.data.model.profile.DiscountUiState
import com.smcdeveloper.nobinoapp.data.model.profile.LoginResponse
import com.smcdeveloper.nobinoapp.data.model.profile.NewUserProfileRequest
import com.smcdeveloper.nobinoapp.data.model.profile.ProfileActivationRequest
import com.smcdeveloper.nobinoapp.data.model.profile.ProfileResponse
import com.smcdeveloper.nobinoapp.data.model.profile.UpdateUserProfileRequest
import com.smcdeveloper.nobinoapp.data.model.profile.UserInfo
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.data.repository.ProfileRepository
import com.smcdeveloper.nobinoapp.domain.usecase.GetOtpUseCase
import com.smcdeveloper.nobinoapp.domain.usecase.ValidateOtpUseCase
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.screens.profile.OtpValidationState
import com.smcdeveloper.nobinoapp.ui.screens.profile.ProfileScreenState
import com.smcdeveloper.nobinoapp.ui.screens.profile.ProfileUiState
import com.smcdeveloper.nobinoapp.ui.screens.profile.RegisterUiState
import com.smcdeveloper.nobinoapp.ui.screens.profile.UserInformation
import com.smcdeveloper.nobinoapp.ui.screens.profile.ValidationStatus
import com.smcdeveloper.nobinoapp.util.Constants.DEFAULT_REQUEST_ID
import com.smcdeveloper.nobinoapp.util.DigitHelper
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_LOGIN_STATUS_KEY
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_PHONE
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_PROFILE_AGE_KEY
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_PROFILE_ID_KEY
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel.Companion.FLOW_USER_TOKEN_KEY
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val dataStoreRepository: DataStoreRepository,
    private val getOtpUseCase: GetOtpUseCase,
    private val validateOtpUseCase: ValidateOtpUseCase
) : ViewModel() {


    //Shared View Model
    // var screenState by mutableStateOf(ProfileScreenState.LOGIN_STATE)
    var inputPhoneState by mutableStateOf(DigitHelper.digitByLocate(""))
    var inputRefSates by mutableStateOf("")
    var inputOtpState by mutableStateOf("")
    var loadingState by mutableStateOf(false)
    var refNumberStat by mutableStateOf("")
    private val _otpCode = mutableStateOf("")
    val otpCode: State<String> = _otpCode

    private val _requestId = mutableStateOf<String?>(null)
    val requestId: State<String?> = _requestId
    var status by mutableStateOf<ValidationStatus>(ValidationStatus.Default)

    private var _userEmail = MutableStateFlow("")
    private val userEmail: StateFlow<String> = _userEmail.asStateFlow()


    private val _profileState =
        MutableStateFlow<NetworkResult<ProfileResponse>>(NetworkResult.Loading())
    val profileState: StateFlow<NetworkResult<ProfileResponse>> = _profileState


//// PaymentHistoryFlow

    private val _paymentHistoryData =
        MutableStateFlow<PagingData<PaymentHistory.PaymentHistoryData.Payment>>(PagingData.empty())
    val paymentHistoryData = _paymentHistoryData


    private val _currentState = MutableStateFlow(
        ProfileScreenState.LOGIN_STATE
    )
    val currentState: StateFlow<ProfileScreenState> = _currentState


    // var OtpState by  MutableStateFlow("")


    val loginResponse = MutableStateFlow<NetworkResult<LoginResponse>>(NetworkResult.Loading())

    val setUserNameResponse = MutableStateFlow<NetworkResult<String>>(NetworkResult.Loading())
    val _paymentResponse = MutableStateFlow<NetworkResult<PaymentResponse>>(NetworkResult.Loading())
    val paymentResponse: StateFlow<NetworkResult<PaymentResponse>> get() = _paymentResponse.asStateFlow()


    val _avatar = MutableStateFlow<NetworkResult<Avatar>>(NetworkResult.Loading())
    val avatar: StateFlow<NetworkResult<Avatar>> get() = _avatar.asStateFlow()


    private val _imageBitmaps = MutableStateFlow<List<ImageBitmap>>(emptyList())
    val imageBitmaps: StateFlow<List<ImageBitmap>> = _imageBitmaps


    val _activeUserProfile =
        MutableStateFlow<NetworkResult<List<ActiveUserProfile>>>(NetworkResult.Loading())
    val activeUserProfile: StateFlow<NetworkResult<List<ActiveUserProfile>>> get() = _activeUserProfile.asStateFlow()

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            activeProfileId = 1,
            profileList = emptyList(),
            enableAddNewProfile = false,
            isProfileEnabled = false


        )
    )








    // Initial state
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()


    ///Register.....

    private val _registerUiState = MutableStateFlow(RegisterUiState())
    val registerUiState: StateFlow<RegisterUiState> = _registerUiState.asStateFlow()

    // Called when the user types in the phone number field
    fun onPhoneNumberChange(newNumber: String) {
        Timber.d("onPhoneNumberChange ${newNumber}")
       val phone= DigitHelper.digitByLocateFaToEn(newNumber)
        val isValid = phone.length == 11 && phone.startsWith("09")
        _registerUiState.update {
            it.copy(
                DigitHelper.digitByLocateFaToEn(newNumber),
             //   phoneNumber = newNumber,

                isPhoneValid = isValid)
        }
    }


    // Called when the "Get OTP" button is clicked
    fun getOtp() {
        // Get the phone number FROM OUR OWN STATE
        val currentPhoneNumber = _registerUiState.value.phoneNumber
        if (!_registerUiState.value.isPhoneValid || _registerUiState.value.isLoading) {
            return
        }

        viewModelScope.launch {
            _registerUiState.update { it.copy(isLoading = true) }

            val result = getOtpUseCase(mobile = currentPhoneNumber)

            when (result) {
                is NetworkResult.Success -> {
                    _registerUiState.update {
                        it.copy(isLoading = false, refNumber = result.data?.refNumber)
                    }
                }
                is NetworkResult.Error -> {
                    _registerUiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                else -> {}
            }
        }
    }

    // Called after navigation to prevent re-triggering
    fun onOtpNavigationComplete() {
        _registerUiState.update { it.copy(refNumber = null) }
    }















    //  private val _userProfile = MutableStateFlow<UserInfo?>(null)
    //  val userProfile: StateFlow<UserInfo?> = _userProfile


    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading


    private val _userProfile = MutableStateFlow<NetworkResult<UserInfo>>(NetworkResult.Loading())
    val userProfile: StateFlow<NetworkResult<UserInfo>> get() = _userProfile.asStateFlow()










    //  private val _message = MutableStateFlow<String?>(null)
    //  val message: StateFlow<String?> = _message
    private val _message = MutableSharedFlow<String>()

    val message: SharedFlow<String?> get() = _message.asSharedFlow()
    // val message: SharedFlow<String?> =_message


    ///OTP ValidationFlow

    private val _otpValidationState = MutableStateFlow(OtpValidationState())
    val otpValidationState: StateFlow<OtpValidationState> = _otpValidationState.asStateFlow()








    fun clearOtpInvalidFlag() {
        if (_otpValidationState.value.isOtpInvalid) {
            _otpValidationState.update { it.copy(isOtpInvalid = false) }
        }
    }


fun updateProfileAgeSelection(age: String)


{
    viewModelScope.launch {

        dataStoreRepository.putString(FLOW_USER_PROFILE_AGE_KEY, age)
    }





}









    // --- THIS IS THE "BRAIN" FUNCTION ---
    // It handles the entire complex, sequential flow for all modes.
    fun submitOtpAndProceed(
        refNumber: String,
        otp: String,
        mobile: String,
        mode: String,
        profileIdToActivate: Int, // From nav args
        subProfileName: String, // From nav args
        subProfileUsername: String, // From nav args
        subProfileAvatarId: Int, // From nav args
        subProfileAge: String // From nav args
    ) {
        if (_otpValidationState.value.isLoading) return // Prevent multiple clicks

        viewModelScope.launch {
            // 1. Update state to show loading
            _otpValidationState.update { it.copy(isLoading = true, error = null) }

            // --- ALL YOUR LOGIC LIVES HERE, SAFELY INSIDE THE VIEWMODEL ---

            // A. Handle different modes first
            if (mode == "Activation") {
                Timber.d("Activation Mode.. ${profileIdToActivate}")
                Timber.d("Activation Mode.. uistateid ${_uiState.value.activeProfileId}")



                handleProfileActivation(refNumber, _uiState.value.activeProfileId,otp)
                return@launch
            } else if (mode == "SubProfile") {
                Timber.d("SubProfile Creation Mode.. ${profileIdToActivate}")
                Timber.d("SubProfile Creation Name.. ${subProfileName}")
                Timber.d("SubProfile Creation AGE.. ${subProfileAge}")
                Timber.d("SubProfile Creation AVATAR_ID.. ${subProfileAvatarId}")
                Timber.d("SubProfile Creation AVATAR_ID.. ${otp}")
                completeProfileCreationNew(
                    auth = "",
                    otp = otp,
                    name = subProfileName,
                    username = subProfileUsername,
                    avatarId = subProfileAvatarId,
                    age = subProfileAge,
                    requestId = refNumber
                )
                _otpValidationState.update { it.copy(isLoading = false, navigateToScreen = Screen.Profile) }









                // This logic would go here if needed, for now we focus on the main login


               // val userToken = dataStoreRepository.getStringFlow(FLOW_USER_TOKEN_KEY) // Get token once
              /*  initiateProfileCreation(
                    //auth = "Bearer $userToken",
                    name = subProfileName, // from nav args
                    username = subProfileUsername, // from nav args
                    avatarId = subProfileAvatarId, // from nav args
                    age = subProfileAge // from nav args
                )
*/












            }

            // B. Handle the main Login/OTP Validation Flow
            val loginResult = validateOtpUseCase(refNumber = refNumber, otp = otp, mobile = mobile)

            if (loginResult is NetworkResult.Success) {
                val token = loginResult.data?.access_token
                if (token.isNullOrBlank()) {
                    _otpValidationState.update { it.copy(isLoading = false, error = "Login failed: Token not provided.") }
                    return@launch
                }

                // Save token & status
                dataStoreRepository.putString(FLOW_USER_TOKEN_KEY, token)
                dataStoreRepository.putBoolean(FLOW_USER_LOGIN_STATUS_KEY, true)

                // Fetch Profile
                val profileResult = repository.getUserProfile("Bearer $token")
                if (profileResult is NetworkResult.Success) {
                    val profileId = profileResult.data?.profileData?.activeProfile?.id
                    if (profileId != null && profileId != 0) {
                        dataStoreRepository.putInt(DataStoreViewModel.USER_PROFILE_ID_KEY, profileId)
                        // Update state to navigate to Profile
                        _otpValidationState.update { it.copy(isLoading = false, navigateToScreen = Screen.Profile) }
                    } else {
                        // Update state to navigate to Create Profile
                      //  _otpValidationState.update { it.copy(isLoading = false, navigateToScreen = Screen.CreateProfile) }
                    }
                } else {
                    val errorMessage = (profileResult as? NetworkResult.Error)?.message ?: "Could not load profile."
                    _otpValidationState.update { it.copy(isLoading = false, error = errorMessage) }
                }
            } else {
                val errorMessage = (loginResult as? NetworkResult.Error)?.message ?: "Invalid OTP."
                _otpValidationState.update { it.copy(isLoading = false, error = errorMessage, isOtpInvalid = true) }

                delay(2000L)
                _otpValidationState.update { it.copy(isOtpInvalid = false, error = null) }
            }
        }
    }





    private suspend fun handleProfileActivation(refNumber: String, profileIdToActivate: Int, otp: String) {

        val step1Request = ProfileActivationRequest(
            id = profileIdToActivate,
            step = 1,
            requestId = refNumber,
            otpCode = otp
        )

        viewModelScope.launch {

            val activationResult = repository.activeCurrentProfile(step1Request)
            if (activationResult is NetworkResult.Success) {
                dataStoreRepository.putInt(
                   FLOW_USER_PROFILE_ID_KEY,
                    profileIdToActivate
                )
                _otpValidationState.update {
                    it.copy(
                        isLoading = false,
                        navigateToScreen = Screen.Profile
                    )
                }


            } else {
                val errorMessage =
                    (activationResult as? NetworkResult.Error)?.message ?: "Activation Failed"
                _otpValidationState.update { it.copy(isLoading = false, error = errorMessage) }


            }
        }


    }


    fun onNavigationComplete() {
        _otpValidationState.update { it.copy(navigateToScreen = null, error = null, isOtpInvalid = false) }
    }





















    // Store profile details needed to complete creation
    private val _name = mutableStateOf("")
    private val _username = mutableStateOf("")
    private val _avatarId = mutableStateOf(1)
    private val _age = mutableStateOf("")


    var _name1 = mutableStateOf("")
    var _username1 = mutableStateOf("")


    init {

        viewModelScope.launch {
            dataStoreRepository.getBooleanFlow(FLOW_USER_LOGIN_STATUS_KEY)
          .collect { isEnabled ->
                _uiState.update { it.copy(isProfileEnabled = isEnabled) }
            }
        }











       // getUserProfile()
        Timber.d("ViewModel created")
        Timber.d(
            "initialize State.... name is ${_name.value} username is ${_username.value}"
        )


    }




    fun getGetCurrentProfileId()
    {
        viewModelScope.launch {
            dataStoreRepository.getIntFlow(FLOW_USER_PROFILE_ID_KEY).collect {

                _uiState.update { it.copy(activeProfileId = it.activeProfileId) }

            }


        }








    }


    fun getUserPhone()
    {
        viewModelScope.launch {
            dataStoreRepository.getStringFlow(FLOW_USER_PHONE).collect {
                inputPhoneState = it
            }




        }






    }






    /// using ValidationFlow
    private val _validationStatus = MutableStateFlow<ValidationStatus>(ValidationStatus.Default)
    val validationStatus: StateFlow<ValidationStatus> = _validationStatus

    fun setError() {
        _validationStatus.value = ValidationStatus.Error

        viewModelScope.launch {
            delay(2000)
            _validationStatus.value = ValidationStatus.Default
        }
    }
/////


    private val _validationEvents = MutableSharedFlow<ValidationStatus>()
    val validationEvents = _validationEvents.asSharedFlow()


    //Clear message
    suspend fun clearMessage() {

        _message.emit("")
    }


    fun selectProfileId(profileId: Int) {
        _uiState.update { it.copy(activeProfileId = profileId) }


    }


    fun triggerError() {
        viewModelScope.launch {


            _validationEvents.emit(ValidationStatus.Error)
            _validationStatus.emit(ValidationStatus.Error)
            Timber.d("Status is Error")

            delay(1000)
            _validationEvents.emit(ValidationStatus.Default)
            _validationStatus.emit(ValidationStatus.Default)
            Timber.d("Status is Default")
        }
    }


    fun setProfileData(name: String, username: String, avatarId: Int, age: String) {
        Timber.d("set profile......")
        _name.value = name
        _username.value = username
        _avatarId.value = avatarId
        _age.value = age

        Timber.d(
            "initialize State.... name is ${_name.value} username is ${_username.value}"
        )
    }


    //  var currentState: ProfileScreenState = ProfileScreenState.LOGIN_STATE


    fun updateState(newState: ProfileScreenState) {
        viewModelScope.launch {
            _currentState.emit(newState)
        }
    }


    fun setOtpCode(code: String) {
        _otpCode.value = code
    }


    fun getAvatars() {
        viewModelScope.launch {

            try {

                _isLoading.value = true

                val result = repository.getAvatars()
                _avatar.value = result


            } catch (e: Exception) {
                // Handle error as needed.
                e.printStackTrace()
            }


        }

        _isLoading.value = false


    }


    fun makeNewProfile(
        auth: String,
        profileRequest2: NewUserProfileRequest,
        otp: String,
        name: String,
        username: String
    ) {
        viewModelScope.launch {

            var profileRequest = NewUserProfileRequest(
                step = 0,
                age = "AGE_3_TO_10"


            )

            val data1 = async { repository.makeNewProfile(
                //auth,
                profileRequest) }

            profileRequest = NewUserProfileRequest(

                step = 1,
                requestId = data1.await().data?.requestId,
                otpCode = otpCode.value


            )


            val data2 = async { repository.makeNewProfile(
                //auth,
                profileRequest) }

            profileRequest = NewUserProfileRequest(

                step = 2,
                requestId = data1.await().data?.requestId,
                otpCode = otp,
                name = name,
                username = username


            )


            val response = async { repository.makeNewProfile(
                //auth,
                profileRequest) }

            val data1Response = data1.await()
            val data2Response = data2.await()
            val finalresult = response.await()


        }


    }


    fun createProfileFlow(
        auth: String,
        //  otp: String,
        name: String,
        username: String
    ): Flow<NetworkResult<ProfileResponse>> = flow {
        // Emit initial loading state
        emit(NetworkResult.Loading())

        // Step 0: Create the initial profile (e.g., setting the age)
        val step0Request = NewUserProfileRequest(
            step = 0,
            age = "AGE_3_TO_10"
        )
        val step0Response = repository.makeNewProfile(
            //auth,
            step0Request)
        if (step0Response is NetworkResult.Error) {
            emit(NetworkResult.Error("Step 0 error: ${step0Response.message ?: "Unknown error"}"))
            return@flow
        }

        // Step 1: Verify OTP using the requestId from step 0


        val step1Request = NewUserProfileRequest(
            step = 1,
            requestId = (step0Response as NetworkResult.Success).data?.requestId,
            otpCode = otpCode.value
        )


        val step1Response = repository.makeNewProfile(
            //auth,
            step1Request)
        if (step1Response is NetworkResult.Error) {
            emit(NetworkResult.Error("Step 1 error: ${step1Response.message ?: "Unknown error"}"))
            return@flow
        }

        // Step 2: Finalize the profile with additional details (name, username)
        val step2Request = NewUserProfileRequest(
            step = 2,
            requestId = (step1Response as NetworkResult.Success).data?.requestId,
            otpCode = "",
            name = name,
            username = username
        )
        val step2Response = repository.makeNewProfile(
            //auth,
            step2Request)
        if (step2Response is NetworkResult.Error) {
            emit(NetworkResult.Error("Step 2 error: ${step2Response.message ?: "Unknown error"}"))
            return@flow
        }

        // Emit final successful result
        emit(step2Response)
    }.flowOn(Dispatchers.IO) // Run network calls on the IO dispatcher


    fun activeProfileFlow(
        auth: String,
        profileId: Int
        //  otp: String,
        // name: String,
        // username: String
    ): Flow<NetworkResult<ProfileResponse>> = flow {
        // Emit initial loading state
        emit(NetworkResult.Loading())
        val responseProfileId = 1

        // Step 0: Create the initial profile (e.g., setting the age)
        val step0Request = ProfileActivationRequest(
            step = 0,
            id = profileId
        )
        val step0Response = repository.activeCurrentProfile(step0Request)

        when (step0Response) {
            is NetworkResult.Success -> {
                if (step0Response.data?.requestId != DEFAULT_REQUEST_ID) {
                    /*val step1Request = ProfileActivationRequest(
                        step = 1,
                        requestId = step0Response.data?.requestId,
                        otpCode = otpCode.value
                    )*/
                    //  val step1Response = repository.activeCurrentProfile(step1Request)
                    emit(
                        NetworkResult.Success(
                            ProfileResponse(
                                profileId = profileId.toString(),
                                requestId = step0Response.data?.requestId.toString()


                            )

                        )


                    )
                    _requestId.value = step0Response.data?.requestId
                    _message.emit("Profile Activated")

                } else {
                    emit(NetworkResult.Success(ProfileResponse(profileId = step0Response.data.profileId.toString())))


                }


            }

            is NetworkResult.Error -> {
                emit(NetworkResult.Error("Step 0 error: ${step0Response.message ?: "Unknown error"}"))
                return@flow
            }

            is NetworkResult.Loading -> {
                emit(NetworkResult.Loading())
                return@flow

            }


        }


        // Step 1: Verify OTP using the requestId from step 0


        // Step 2: Finalize the profile with additional details (name, username)


        // Emit final successful result
        //  emit(NetworkResult.Success(ProfileResponse(profileId = responseProfileId.toString())))
    }.flowOn(Dispatchers.IO) // Run network calls on the IO dispatcher


    fun completeProfileActivation(requestId: String, profileId: Int) {
        Timber.d("completeProfileActivation.. ${requestId}")
        Timber.d(
            "completeProfileActivation..OTP  otpCode:${otpCode.value} otpState:${inputOtpState}"
        )


        val step1Request = ProfileActivationRequest(
            id = profileId,
            step = 1,
            requestId = requestId,
            otpCode = otpCode.value
        )

        viewModelScope.launch {
            try {
                val result =
                    repository.activeCurrentProfile(profileActivationRequest = step1Request)
                if (result is NetworkResult.Success) {
                    _message.emit("Profile Activated")


                    Timber.d("completeProfileActivation..${result.data?.profileId}")
                    Timber.d("completeProfileActivation")

                } else if (result is NetworkResult.Error) {
                    Timber.d("completeProfileActivation..${result.message} ${result.code} ")


                }


            } catch (e: Exception) {

                _message.emit("Error " + e.message.toString())


            }


        }


    }



    fun completeProfileActivation1(requestId: String, profileId: Int) {
        Timber.d("completeProfileActivation.. ${requestId}")
        Timber.d(
            "completeProfileActivation..OTP  otpCode:${otpCode.value} otpState:${inputOtpState}"
        )


        val step1Request = ProfileActivationRequest(
            id = profileId,
            step = 1,
            requestId = requestId,
            otpCode = otpCode.value
        )

        viewModelScope.launch {
            try {
                val result =
                    repository.activeCurrentProfile(profileActivationRequest = step1Request)
                if (result is NetworkResult.Success) {
                    _message.emit("Profile Activated")


                    Timber.d("completeProfileActivation..${result.data?.profileId}")
                    Timber.d("completeProfileActivation")

                } else if (result is NetworkResult.Error) {
                    Timber.d("completeProfileActivation..${result.message} ${result.code} ")


                }


            } catch (e: Exception) {

                _message.emit("Error " + e.message.toString())


            }


        }


    }







    fun deleteCurrentUserProfile(profileId: Int) {
        viewModelScope.launch {
            try {
                val result = repository.deleteCurrentProfile(profileId)

                _message.emit(result.message.toString())


            } catch (e: Exception) {
                _message.emit(e.message.toString())


            }


        }


    }


    fun deleteCurrentUserProfileWithState(profileId: Int) {
        viewModelScope.launch {
            try {
                val result = repository.deleteCurrentProfile(profileId)
                if (result is NetworkResult.Success) {

                    _uiState.update { currentState ->

                        val updatedList = currentState.profileList.filter { it.id != profileId }

                        currentState.copy(profileList = updatedList,
                            enableAddNewProfile = updatedList.size<3


                        )


                    }
                    _message.emit("Profile Deleted")

                } else if (result is NetworkResult.Error) {

                    _message.emit("Profile Delete Error")


                }





              //  _message.emit(result.message.toString())


            } catch (e: Exception) {
                _message.emit(e.message.toString())


            }


        }


    }


    fun startProfileCreation(auth: String, name: String, username: String) {
        viewModelScope.launch {
            createProfileFlow(auth, name, username)
                .collect { result ->
                    _profileState.value = result
                }
        }
    }


    fun setOtpValue() {
        //OtpState ="88998"

        viewModelScope.launch {


        }


    }


    fun getOtp1(phoneNumber: String) {
       // getUserPhone()

        viewModelScope.launch {
            loadingState = true
            val result = repository.getOtp(mobile = phoneNumber)





            loginResponse.emit(result)
            if (result is NetworkResult.Success) {

                inputRefSates = result.data?.refNumber ?: ""
            }


            // val loginRequest = LoginRequest(client_id = "nobino-direct", mobile = inputPhoneState, grant_type = "password")
            //loginResponse.emit(repository.getOtp(mobile = inputPhoneState))

        }

        loadingState = false


    }





































    fun validateOtp(
        refNumber: String,
        otp: String,
        mobile: String,
        onValidate: (ValidationStatus) -> Unit
    ) {


        Timber.d("ref num is $refNumber otp is $otp mobile is $mobile")


        viewModelScope.launch {
            loadingState = true
            val result = repository.validateOtp(
                ref_number = refNumber,
                otp = otp,
                mobile = mobile,
                token = ""


            )



            loginResponse.emit(result)

            if (result is NetworkResult.Success) {
                val token = result.data?.access_token
                status = ValidationStatus.Success
                onValidate(ValidationStatus.Success)
                _validationStatus.value = ValidationStatus.Success

                // Handle token if needed
            }
            loadingState = false
            //  status=ValidationStatus.Error
            //  onValidate(ValidationStatus.Error)
            // _validationStatus.value=ValidationStatus.Error
            //  _validationEvents.emit(ValidationStatus.Error)
        }
    }

    fun requestNewOtp() {
        TODO("Not yet implemented")
    }


    fun fetchUserProfile1(auth: String) {
        viewModelScope.launch {
            _userProfile.value = NetworkResult.Loading() // Show loading state

            delay(2000)
            val response = repository.getUserProfile(auth) // Fetch data and update state
            Timber.d("response is ${response.data.toString()}")

            val code = response.code

            when (code) {
                200 -> {
                    _userProfile.value = NetworkResult.Success(response.data)
                }

                401 -> {
                    _userProfile.value = NetworkResult.Error(message = "Error", code = 401)


                }

                else -> {

                    _userProfile.value =
                        NetworkResult.Error(message = response.message.toString(), code = code)


                }


            }

            if (response is NetworkResult.Success) {

                _userProfile.value = NetworkResult.Success(response.data)


            }




            _message.emit("Profile Error")
        }
    }


    fun fetchUserProfile(auth: String) {
        viewModelScope.launch {
            // Set loading state
            _userProfile.value = NetworkResult.Loading()



            // Delay is generally only for debugging/demo; remove this in production
          //  delay(2000)

            val response = repository.getUserProfile(auth)

            // 🚀 CONSOLIDATED LOGIC: Handle all cases based on the response type
            when (response) {
                is NetworkResult.Success -> {
                    // Handle Success case cleanly
                    _userProfile.value = NetworkResult.Success(response.data)
                    Timber.d("response is.... ${response.data.toString()}")
                    Timber.d("response is.... ${response.data?.profileData?.firstName}")
                    val userInfo =UserInformation(
                        userEmail = response.data?.profileData?.email ?:"",
                        userName = response.data?.profileData?.firstName ?:"",
                        userLastName = response.data?.profileData?.lastName ?:"",
                        userProfileName = response.data?.profileData?.username ?:""





                    )













                    }




                is NetworkResult.Error -> {
                    // Use the error message and code directly from the response
                    when (response.code) {
                        401 -> {
                            // Specific handling for Unauthorized
                            _userProfile.value =
                                NetworkResult.Error(message = "Unauthorized.", code = 401)

                        }

                        else -> {
                            // General error handling
                            _userProfile.value = NetworkResult.Error(
                                message = response.message ?: "An unknown error occurred.",
                                code = response.code
                            )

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

            // ❌ Remove the redundant/misplaced '_message.emit("Profile Error")' here
        }
    }




/**
    *
    * Handles the back press event from the UI.
    * @return `true` if the back press was consumed (i.e., we were in editing mode),
    *         `false` otherwise, allowing the default back navigation to proceed.
    */




    // --- Public Functions for the UI to Call ---














    fun saveUserInfoChanges(userInfo: UserInformation)
    {}
    fun saveUserInfoChanges(

    )

    {






        Timber.d("user email is $userEmail")



        viewModelScope.launch {








            _userProfile.value = NetworkResult.Loading()
            val updateRequest = UpdateUserProfileRequest(
                email = userEmail.value)




            try {
                val result = repository.updateUserProfile(updateRequest)
                val code = result.code











                Timber.d("code is ${result.data?.profileData?.errorCode}")
                Timber.d("code is ${result.toString()}")
                Timber.d("code is ${result.code}")

                when (code) {
                    200 -> {
                        _userProfile.value = NetworkResult.Success(result.data)




                        _message.emit("Update Success")


                    }

                    else -> {
                        _userProfile.value = NetworkResult.Error("Update Error")
                        // The user's changes remain in the text fields so they can retry.



                        _message.emit("Update Failed $code")


                    }


                }


            } catch (e: IOException) {

                _userProfile.value = NetworkResult.Error("Network error occurred +$e")

            } catch (e: Exception) {

                _userProfile.value = NetworkResult.Error("Network error occurred +$e")

            }


        }


    }


    fun postPayment(paymentRequest: PaymentRequest) {

        viewModelScope.launch {


            _isLoading.value = true
            val result = repository.sendUserPayment(paymentRequest)
            _paymentResponse.value = result


            _isLoading.value = false


        }


    }


    fun postPaymentWithoutDiscount(paymentRequest: PaymentRequestWithoutDiscount) {

        viewModelScope.launch {


            _isLoading.value = true
            val result = repository.sendUserPaymentWithoutDiscount(paymentRequest)
            _paymentResponse.value = result


            _isLoading.value = false


        }


    }








    fun getPaymentHistory() {

        viewModelScope.launch {

            repository.getPaymentHistory()


                .cachedIn(viewModelScope).collect {
                    _paymentHistoryData.value = it
                }


        }


    }


    /**
     * Initiates profile creation by performing step 0.
     * This call sends the OTP to the user and saves the request ID.
     */
    fun initiateProfileCreation(
       // auth: String,
        name: String,
        username: String,
        avatarId: Int = 1,
        age: String = "AGE_3_TO_10"
    )
    {

        Timber.d("initialize State....")
        viewModelScope.launch {
            _profileState.value = NetworkResult.Loading()
            // Save profile data for later use in step 2
            Timber.d("initialize State.... name is $name user name is $username ")
            //  setProfileData(name, username)
            Timber.d(
                "initialize State.... name is ${_name.value} username is ${_username.value}"
            )

            //Timber.d("initialize State.... name is $_name name is ${_username.value} ")


            val step0Request = NewUserProfileRequest(step = 0, age = age)
            val step0Response = repository.makeNewProfile(
                //auth,
                step0Request)
            if (step0Response is NetworkResult.Success) {

                setProfileData(name, username, avatarId, age)

                _requestId.value = step0Response.data?.requestId
                // You might want to update state here to show that OTP has been sent.
                Timber.d("requestid is....${requestId.value}")
                _profileState.value = step0Response
            } else if (step0Response is NetworkResult.Error) {
                _profileState.value = step0Response
            }
        }

        Timber.d("requestid is....${requestId.value}")
        Timber.d("end of initialize State....")


    }

    fun initiateProfileCreation2(
        auth: String,
        name: String,
        username: String,
        avatarId: Int = 1,
        age: String = "AGE_3_TO_10"
    ) {

        viewModelScope.launch {
            _profileState.value = NetworkResult.Loading()
            val step0Request = NewUserProfileRequest(step = 0, age = "AGE_3_TO_10")
            val step0Response = async { repository.makeNewProfile(
                //auth,
                step0Request) }


            val step0ResponseResult = step0Response.await()

            if (step0ResponseResult is NetworkResult.Success) {
                setProfileData(name, username, avatarId, age)
                _requestId.value = step0ResponseResult.data?.requestId
                _profileState.value = step0ResponseResult
            } else if (step0ResponseResult is NetworkResult.Error) {
                _profileState.value = step0ResponseResult
            }


        }


    }


    /**
     * Completes the profile creation using the stored OTP.
     * This function performs steps 1 (OTP verification) and 2 (finalizing profile).
     */
    fun completeProfileCreation1(auth: String) {
        viewModelScope.launch {
            // Validate OTP locally (basic check)
            if (otpCode.value.isBlank() || otpCode.value.length != 5) {
                _profileState.value = NetworkResult.Error("Invalid OTP")
                return@launch
            }
            val currentRequestId = requestId.value
            if (currentRequestId == null) {
                _profileState.value =
                    NetworkResult.Error("Missing request ID. Please initiate profile creation first.")
                return@launch
            }
            _profileState.value = NetworkResult.Loading()
            // Step 1: Verify OTP using the stored requestId and entered OTP
            val step1Request = NewUserProfileRequest(
                step = 1,
                requestId = currentRequestId,
                otpCode = otpCode.value
            )
            val step1Response = repository.makeNewProfile(
                //auth,
                step1Request)
            if (step1Response is NetworkResult.Error) {
                _profileState.value =
                    NetworkResult.Error("OTP Verification Error: ${step1Response.message}")
                return@launch
            }
            // Step 2: Finalize profile creation with additional details
            val step2Request = NewUserProfileRequest(
                step = 2,
                requestId = (step1Response as NetworkResult.Success).data?.requestId,
                otpCode = otpCode.value,
                name = _name.value,
                username = _username.value
            )
            val step2Response = repository.makeNewProfile(
                //auth,
                step2Request)
            _profileState.value = step2Response
        }
    }


    fun completeProfileCreationFlow(
        auth: String,
        otp: String,
        name: String,
        username: String,
        avatarId: Int,
        age: String = "AGE_3_TO_10"
    ): Flow<NetworkResult<ProfileResponse>> = flow {
        // Step 0: Initiate Profile Creation (send OTP)
        emit(NetworkResult.Loading())  // Emit loading state
        val step0Request = NewUserProfileRequest(step = 0, age = age)
        val step0Response = repository.makeNewProfile(
            //auth,
            step0Request)
        if (step0Response is NetworkResult.Error) {
            emit(NetworkResult.Error("Step 0 failed: ${step0Response.message}"))
            return@flow  // Stop if step 0 fails.
        }
        // Capture requestId from step 0
        val requestId = (step0Response as NetworkResult.Success).data?.requestId

        // Step 1: Verify OTP using the obtained requestId
        emit(NetworkResult.Loading())  // Indicate next step is starting
        val step1Request = NewUserProfileRequest(
            step = 1,
            requestId = requestId,
            otpCode = otp,
            age = age

        )
        val step1Response = repository.makeNewProfile(
            //auth,
            step1Request)
        if (step1Response is NetworkResult.Error) {
            emit(NetworkResult.Error("Step 1 failed: ${step1Response.message}"))
            return@flow
        }

        // Step 2: Finalize Profile Creation with name & username
        emit(NetworkResult.Loading())  // Indicate next step is starting
        val step2Request = NewUserProfileRequest(
            step = 2,
            requestId = (step1Response as NetworkResult.Success).data?.requestId,
            otpCode = otp,
            name = name,
            username = username,
            avatar = avatarId,
            age = age
        )
        val step2Response = repository.makeNewProfile(
            //auth,
            step2Request)
        // Final emission (either Success or Error) will have the type NetworkResult<ProfileResponse>
        emit(step2Response)
    }.flowOn(Dispatchers.IO)


    fun completeProfileCreationFlowNew(
        auth: String,
        otp: String,
        name: String,
        username: String,
        avatarId: Int,
        age: String = "AGE_3_TO_10",
        requestId:String
    ): Flow<NetworkResult<ProfileResponse>> = flow {
        // Step 0: Initiate Profile Creation (send OTP)
        emit(NetworkResult.Loading())  // Emit loading state



        // Capture requestId from step 0


        // Step 1: Verify OTP using the obtained requestId
        emit(NetworkResult.Loading())  // Indicate next step is starting
        val step1Request = NewUserProfileRequest(
            step = 1,
            requestId = requestId,
            otpCode = otp,
            age = age

        )
        val step1Response = repository.makeNewProfile(
            //auth,
            step1Request)
        if (step1Response is NetworkResult.Error) {
            emit(NetworkResult.Error("Step 1 failed: ${step1Response.message}"))
            return@flow
        }

        // Step 2: Finalize Profile Creation with name & username
        emit(NetworkResult.Loading())  // Indicate next step is starting
        val step2Request = NewUserProfileRequest(
            step = 2,
          //  requestId = (step1Response as NetworkResult.Success).data?.requestId,
            requestId =requestId,
            otpCode = otp,
            name = name,
            username = username,
            avatar = avatarId,
            age = age
        )
        val step2Response = repository.makeNewProfile(
            //auth,
            step2Request)
        // Final emission (either Success or Error) will have the type NetworkResult<ProfileResponse>
        emit(step2Response)
    }.flowOn(Dispatchers.IO)







    fun completeProfileCreationNew(
        auth: String,
        otp:String,
        name: String,
        username: String,
        avatarId: Int,age: String,
        requestId:String) {

        Timber.d("username is:" + _username.value + "name is .." + _name.value)

        viewModelScope.launch {
            completeProfileCreationFlowNew(
                auth, otp, name, username, avatarId, age,requestId
            )
                .collect { result ->
                    _profileState.value = result
                    //  getUserProfile()


                }
        }
    }














    fun completeProfileCreation(auth: String) {

        Timber.d("username is:" + _username.value + "name is .." + _name.value)

        viewModelScope.launch {
            completeProfileCreationFlow(
                auth, otpCode.value, _name.value, _username.value, _avatarId.value, _age.value
            )
                .collect { result ->
                    _profileState.value = result
                  //  getUserProfile()


                }
        }
    }


    fun getUserProfile() {
        Timber.d("fetch user profile")
        _isLoading.value = true

        viewModelScope.launch {
            _isLoading.value = true

            val result = repository.getCurrentUserProfile()
            Timber.d("fetch user profile ${result.data?.size}")
            result.data?.size?.let { Timber.d("fetch user profile ${it<3}") }


            _activeUserProfile.value = result

            when(result)
            {
               is NetworkResult.Success -> {
                   _uiState.update { currentState ->
                       currentState.copy(profileList = result.data!!,
                           enableAddNewProfile = result.data.size<3


                       )
                   }
                   _isLoading.value = false


               }

               is NetworkResult.Error -> {
                   _isLoading.value = false

               }

               is NetworkResult.Loading -> {
                   _isLoading.value = true

               }





            }



                /*_uiState.update {
                it.copy(profileList = result.data!!)


            }*/
            }



        }





    fun updateEmail(email: String) {
        //_userEmail.value=email
        _userEmail.value = email


        Timber.d("user email is $email")

        Timber.d("user email is ${userEmail.value}")


    }


    fun exitUserProfile()
    {
        _uiState.update {
            it.copy(
                activeProfileId = -1,
                profileList = emptyList(),
                enableAddNewProfile = false,
                isProfileEnabled = false




            )
        }








    }


fun updateUserProfileStatus()
{
    _uiState.update {
        it.copy(isProfileEnabled = true)



    }




}


















}








private fun checkUserLogin() {


}

















































