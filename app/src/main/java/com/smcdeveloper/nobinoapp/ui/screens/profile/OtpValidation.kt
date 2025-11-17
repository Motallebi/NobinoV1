import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.isEmpty
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.text.isDigitsOnly
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.data.model.profile.ActiveUserProfile
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.screens.profile.ValidationStatus
import com.smcdeveloper.nobinoapp.ui.theme.OtpValidationBoxColor
import com.smcdeveloper.nobinoapp.ui.theme.font_bold
import com.smcdeveloper.nobinoapp.ui.theme.font_standard
import com.smcdeveloper.nobinoapp.ui.theme.nobinoLarge
import com.smcdeveloper.nobinoapp.ui.theme.nobinoMedium
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_14
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_16
import com.smcdeveloper.nobinoapp.ui.theme.nobino_fonts
import com.smcdeveloper.nobinoapp.ui.theme.nobino_vazir_fonts
import com.smcdeveloper.nobinoapp.ui.theme.roundedShape
import com.smcdeveloper.nobinoapp.util.AppConfigManager
import com.smcdeveloper.nobinoapp.util.Constants.NOBINO_LOG_TAG
import com.smcdeveloper.nobinoapp.util.Constants.USER_TOKEN
import com.smcdeveloper.nobinoapp.util.DigitHelper
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.LoginViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProfileViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


@Composable
fun OtpValidationRoute(
    navController: NavController,
    refNumber: String,
    mode: String,
    userPhone: String,
    profileId: Int,
    name: String,
    username: String,
    avatarId: Int,
    selectedAge: String,


// Inject the shared ViewModels using the hiltViewModel() with the NavController
    profileViewModel: ProfileViewModel,
    loginViewModel: LoginViewModel
) {

    val otpState by profileViewModel.otpValidationState.collectAsState()
    val timer by loginViewModel.loginTimer.collectAsState()

    // 2. Manage local UI state (like the text in the OTP fields).
    var otpValues by remember { mutableStateOf(List(5) { "" }) }

    // 3. Handle side-effects like showing Snackbars and navigating.
    val snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current


    // 3. Collect ALL state the UI needs from the ViewModels.
    //val loginResponse by profileViewModel.loginResponse.collectAsState(initial = null)
    //val userProfileResponse by profileViewModel.userProfile.collectAsState(initial = null)









    LaunchedEffect(otpState.isOtpInvalid) {
         Log.d("navhost", "is otp invalid ${otpState.isOtpInvalid}")
        // We trigger the clear action when the state goes from TRUE -> FALSE.
        // This means the 2-second delay in the ViewModel has just finished.
        if (!otpState.isOtpInvalid && otpState.error == null) {
            otpValues = List(5) { "" }
        }
    }




    LaunchedEffect(otpState.navigateToScreen) {
        otpState.navigateToScreen?.let { destinationScreen ->
            navController.navigate(destinationScreen.route) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
            // Tell the ViewModel we're done navigating to prevent loops
            profileViewModel.onNavigationComplete()
            loginViewModel.stopLoginTimer()
        }
    }

    LaunchedEffect(Unit) {
        loginViewModel.setLoginTimer()


    }

    Scaffold(
        snackbarHost = {SnackbarHost(hostState = snackbarHostState)}



    ) {
        Box(modifier = Modifier.padding(it))
        {

            OtpValidationScreen(
                isOtpInvalid = otpState.isOtpInvalid,
                timer = timer * 1000L,
                userPhone = userPhone, // from nav args
                otpValues = otpValues,
              // isLoading = loginResponse is NetworkResult.Loading || userProfileResponse is NetworkResult.Loading,
                isLoading = false,


                onOtpValueChange = { index, value ->
                    profileViewModel.clearOtpInvalidFlag()
                    val newOtpValues = otpValues.toMutableList()
                    newOtpValues[index] = value
                    otpValues = newOtpValues

                },
                onSubmitClick = {

                    val otpString = otpValues.joinToString("")

                    // Event up -> Tell the ViewModel to act
                    /*   sharedProfileViewModel.validateOtp(
                       refNumber = refNumber,
                       otp = otpString,
                       mobile = phone,
                       onValidate = { sharedProfileViewModel.status }


                   )*/

                    profileViewModel.submitOtpAndProceed(
                        refNumber = refNumber,
                        otp = otpString,
                        mobile = userPhone,
                        mode = mode,
                        profileIdToActivate = profileId,
                        subProfileName = name,
                        subProfileUsername = username,
                        subProfileAvatarId = avatarId,
                        subProfileAge = selectedAge
                    )


                    //   /* if(sharedProfileViewModel.status== ValidationStatus.Success)

                    /*  navController.navigate(Screen.Profile.route)
                  {
                      popUpTo(Screen.Profile.route) {
                          inclusive = true
                      }


                  }*/


                },
                onResendOtpClick = {


                },
                onEditPhoneNumberClick = { navController.popBackStack() }
            )
        }

    }





}


@Composable
fun OtpValidationScreen(
    isOtpInvalid: Boolean,
    timer: Long,
    userPhone: String,
    otpValues: List<String>,
    isLoading: Boolean,

    // --- EVENTS to report up to the NavGraph ---
    onOtpValueChange: (index: Int, value: String) -> Unit,
    onSubmitClick: () -> Unit,
    onResendOtpClick: () -> Unit,
    onEditPhoneNumberClick: () -> Unit


) {


    // --- STATE passed down from the NavGraph ---

    // This Composable now has NO ViewModels and NO complex logic.
    // It is simple, reusable, and easy to preview.
    val focusRequesters = remember { List(5) { FocusRequester() } }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {




        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(16.dp)


            )
            {


                Image(painterResource(R.drawable.nobino_logo_title_large), "")


            }

            // Logo


            // Title
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(end = 16.dp),
                horizontalArrangement = Arrangement.End




            )
            {
                Text(
                    text = "کد تایید",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(end = 16.dp)
                ,
                horizontalArrangement = Arrangement.End

            )
            {
                if (userPhone !== "")// Instructions
                {
                    Text(
                        text = "لطفاً کد ارسال شده به    ${
                            DigitHelper.digitByLocate(
                                userPhone.toString()
                            )
                        }   را وارد نمایید",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                }


            }


            // OTP Input Fields
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                //.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            )

            {
                otpValues.forEachIndexed { index, value ->
                    OtpInputField(
                        isOtpInValid = isOtpInvalid,
                        value = DigitHelper.digitByLocate(value),
                        onValueChange = { newValue ->
                            if (newValue.length <= 1) {
                                onOtpValueChange(index, newValue) // Report change up
                                if (newValue.isNotBlank() && index < otpValues.size - 1) {
                                    focusRequesters[index + 1].requestFocus()
                                } else if (newValue.isEmpty() && index > 0) {
                                    focusRequesters[index - 1].requestFocus()
                                }
                            }
                        },
                        focusRequester = focusRequesters[index]
                    )
                }


            }

            Spacer(modifier = Modifier.height(16.dp))

            // Validate OTP Button
            val otp = otpValues.joinToString("")
            //  Log.d("otp", "is enabled button  $isEnabled")

            Button(

                onClick = onSubmitClick, // Report click up
                //  enabled = !isLoading, // Disable button when loading


                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                shape = MaterialTheme.roundedShape.medium

                )


            {
                Text(
                    "تایید کد",
                    color = Color.White,
                    style = MaterialTheme.typography.nobinoVazir_14,
                    modifier = Modifier.padding(16.dp)



                )
            }



            Spacer(modifier = Modifier.height(16.dp))

            Text(
                style = MaterialTheme.typography.nobinoVazir_14,
                text = "ویرایش شماره همراه", color = Color.Red,
                textDecoration = TextDecoration.Underline

                ,

                modifier = Modifier.clickable {


                   onEditPhoneNumberClick()


                }


            )


          /*  // Resend OTP Button
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "دریافت کد از طریق پیامک", color = Color.White)
            }*/

            Spacer(modifier = Modifier.height(16.dp))

            // Edit Phone Number Option

            Row()
            {
                Text(text = stringResource(R.string.reminding_time_string))
                Spacer(modifier = Modifier.width(8.dp))
                Text(DigitHelper.formatMsToString(timer))


            }


            // modifier = Modifier.padding(top = 16.dp)




        }
    }


}


@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpValidationScreen1(
    navController: NavController,
    refNumber: String,
    profileId: Int,
    mode: String = "",
    name: String,
    username: String,
    avatarId: Int = 1,
    selectedAge: String = "",
    dataStoreViewModel: DataStoreViewModel,
    // loginViewModel: LoginViewModel,
    profileViewModel: ProfileViewModel,


    //   loginViewModel: LoginViewModel


) {
    //  val profileViewModel: ProfileViewModel = hiltViewModel()
    //  val  dataStoreViewModel: DataStoreViewModel = hiltViewModel()
    val loginViewModel: LoginViewModel = hiltViewModel()


    Log.d("OTP_STEP", "refnumber is $refNumber ")


    val userPhone by dataStoreViewModel.userPhoneFlow.collectAsState()


    val otpLength = 5
    var otpValues = mutableStateListOf("", "", "", "", "")
    val context = LocalContext.current
    var isValid by remember { mutableStateOf(true) }
    var isEnabled by remember { mutableStateOf(false) }
    val profileState by profileViewModel.profileState.collectAsState()
    var validationStatus = profileViewModel.status
    var errorTrigger by remember { mutableStateOf(0) }
    val uiState by profileViewModel.uiState.collectAsState()


    // Focus requesters for managing focus between fields
    val focusRequesters = List(otpLength) { FocusRequester() }

    /* LaunchedEffect(validationStatus) {

         Log.d("valid",validationStatus.toString())
         if (validationStatus == ValidationStatus.Error || validationStatus == ValidationStatus.Success) {
             delay(2000L) // 2 seconds
             validationStatus = ValidationStatus.Default
             otpValues= mutableStateListOf("", "", "", "", "")
         }
     }*/
    var status by remember { mutableStateOf(ValidationStatus.Default) }

    /* LaunchedEffect(Unit) {
         profileViewModel.validationEvents.collect { newStatus ->

             if (newStatus is ValidationStatus.Error) {
                 delay(5000)

                 status = ValidationStatus.Default
                 otpValues= mutableStateListOf("", "", "", "", "")
             }
         }
     }*/


    // Initialize refNumber in ViewModel
    LaunchedEffect(refNumber) {
        Log.d("OTP_STEP", "refnumber is $refNumber ")
        if (refNumber == "SubProfile") {
            profileViewModel.initiateProfileCreation(
                //auth = "Bearer $USER_TOKEN",
                name = name,
                username = username,
                avatarId = avatarId,
                age = selectedAge


            )

            // updatetUserData(navController,profileViewModel)


        }
        profileViewModel.inputRefSates = refNumber


        dataStoreViewModel.saveUserRefKey(refNumber)

    }


    // Observe loginResponse
    LaunchedEffect(refNumber) {
        profileViewModel.loginResponse.collectLatest { loginResponse ->
            when (loginResponse) {
                is NetworkResult.Success -> {
                    loginResponse.data?.let { response ->


                        val token = response.access_token
                        Log.d(NOBINO_LOG_TAG, "Token is $token")
                        Log.d(NOBINO_LOG_TAG, "Token is ${response.toString()} ")


                        if (token.isNullOrBlank()) {
                            Toast.makeText(
                                context,
                                "Login failed: Token was not provided.",
                                Toast.LENGTH_LONG
                            ).show()
                            return@collectLatest
                        }


                        // dataStoreViewModel.saveUserToken(token)
                        dataStoreViewModel.saveUserTokenFlow(token)
                        // dataStoreViewModel.saveUserLoginStatus(true)
                        dataStoreViewModel.saveUserLoginStatusFlow(true)


                        //  dataStoreViewModel.saveUserProfileIdFlow(response.otp)
                        //  dataStoreViewModel.saveUserProfileIdKey(user.)

                        //loginViewModel.updateLoging(true)
                        // updateUserData(navController,profileViewModel,dataStoreViewModel)
                        //navController.popBackStack()

                        // AppConfigManager.updateToken(token)


                        // navController.popBackStack()


                    }

                }


                is NetworkResult.Error -> {
                    profileViewModel.triggerError()
                    Toast.makeText(
                        context,
                        loginResponse.message + "Error...." ?: "Invalid OTP or refNumber",
                        Toast.LENGTH_LONG
                    ).show()
                    // otpValues.clear()
                    // otpValues= mutableStateListOf("", "", "", "", "")

                }

                is NetworkResult.Loading -> {
                    // Show a loading spinner (optional)
                }
            }
        }
    }


    LaunchedEffect(Unit) {
        // val state by profileViewModel.profileState.collectAsState()


        //loginViewModel.setLoginTimer()


        /* profileViewModel.fetchUserProfile("")




         profileViewModel.userProfile.collectLatest { response ->

             when (response) {
                 is NetworkResult.Success -> {
                     Log.d("valid2", "Status is Success")
                     //  response.data?.profileId
                     val profileId = response.data?.profileData?.activeProfile?.id


                     Log.d("valid2", "Status is Success $profileId")
                     profileId?.let {
                        // dataStoreViewModel.saveUserProfileIdKey(profileId)
                         dataStoreViewModel.saveUserProfileIdFlow(profileId)
                     }


                 }

                 is NetworkResult.Error -> {

                     Log.d("valid2", "Status is Network Error ${response.message}")
                     Log.d("valid2", "Status is Network Error ${response.code}")
                     isValid = false
                     //  profileViewModel.status=ValidationStatus.Error
                     //  errorTrigger++
                     profileViewModel.triggerError()
                     //   profileViewModel.setError()


                     Toast.makeText(
                         context,
                         response.message ?: "Invalid OTP or refNumber",
                         Toast.LENGTH_LONG
                     ).show()

                 }

                 is NetworkResult.Loading -> {

                     Log.d("valid2", "Status is Loading..")

                 }
             }


         }*/


    }


    // Functions for onResendOtp and onEditPhoneNumber
    val onResendOtp = {
        profileViewModel.requestNewOtp()
        Toast.makeText(context, "کد تایید جدید ارسال شد", Toast.LENGTH_SHORT).show()
    }


    val onEditPhoneNumber = {
        navController.popBackStack()
    }

    // Force layout to LTR
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val timer by loginViewModel.loginTimer.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(16.dp)


            )
            {

                Text(
                    text = "نوبینو",
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
                Image(painterResource(R.drawable.nobino_logo), "")


            }

            // Logo


            // Title
            Text(
                text = "کد تایید",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center

            )
            {
                // Instructions
                Text(
                    text = "لطفاً کد ارسال شده به    ${
                        DigitHelper.digitByLocate(
                            userPhone.toString()
                        )
                    }   را وارد نمایید",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                )


            }


            // OTP Input Fields
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                //.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            )

            {


                repeat(otpLength) { i ->
                    NobinoValidationText(
                        otpValues,
                        i,
                        otpLength,
                        focusRequesters,
                        isEnabled,
                        profileViewModel,
                        loginViewModel,
                        refNumber,
                        profileId = profileId,
                        navController,
                        dataStoreViewModel,
                        isValid = isValid,
                        validationStatus = status,
                        mode = mode,
                        userPhone


                    )


                }


            }

            Spacer(modifier = Modifier.height(16.dp))

            // Validate OTP Button
            val otp = otpValues.joinToString("")
            Log.d("otp", "is enabled button  $isEnabled")

            Button(

                enabled = true,

                onClick = {

                    if (isEnabled) {
                        Log.d("otp", "otp is ${DigitHelper.digitByLocateFaToEn(otp)}")


                        profileViewModel.inputOtpState = DigitHelper.digitByLocateFaToEn(otp)



                        if (mode != "SubProfile" && mode != "Activate") {
                            profileViewModel.validateOtp(
                                refNumber = profileViewModel.inputRefSates,
                                otp = profileViewModel.inputOtpState,
                                mobile = userPhone,
                                onValidate = {}


                            )
                        } else if (mode == "Activate") {
                            Log.d("OTP_STEP", "profile Active ")
                            profileViewModel.setOtpCode(DigitHelper.digitByLocateFaToEn(otp))
                            profileViewModel.completeProfileActivation(
                                profileViewModel.inputRefSates,
                                profileId
                            )
                            //dataStoreViewModel.saveUserProfileIdKey(profileId)
                            dataStoreViewModel.saveUserProfileIdFlow(profileId)
                        } else (mode == "SubProfile")

                        {
                            // Update the OTP in the ViewModel
                            profileViewModel.setOtpCode(DigitHelper.digitByLocateFaToEn(otp))
                            // Call completeProfileCreation to trigger OTP verification and final user creation
                            profileViewModel.completeProfileCreation(auth = "Bearer $USER_TOKEN")

                            navController.popBackStack()


                        }


                    }
                },


                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),

                )


            {
                Text("تایید کد", color = Color.White)
            }



            Spacer(modifier = Modifier.height(16.dp))

            // Resend OTP Button
            Button(
                onClick = onResendOtp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "دریافت کد از طریق پیامک", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Edit Phone Number Option

            Row()
            {
                Text(text = stringResource(R.string.reminding_time_string))
                Spacer(modifier = Modifier.width(8.dp))
                Text(DigitHelper.formatMsToString(timer * 1000))


            }




            TextButton(
                onClick = {

                    otpValues.forEachIndexed { index, _ ->
                        otpValues[index] = ""

                    }


                },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(
                    text = "ویرایش شماره همراه", color = Color.Red,
                    modifier = Modifier.clickable {


                        navController.navigate(Screen.SignUp.route)


                    }


                )


            }
        }
    }
}

suspend fun updateUserData(
    navController: NavController,
    viewModel: ProfileViewModel,
    dataStoreViewModel: DataStoreViewModel
) {
    Log.d("OTP_STEP", "profile id id is ")
    viewModel.fetchUserProfile("")


    viewModel.userProfile.collect { profile ->

        val data = profile.data?.profileData?.activeProfile?.id
        Log.d("OTP_STEP", "profile id id is $data")
        // dataStoreViewModel.saveUserProfileIdKey(data!!)
        dataStoreViewModel.saveUserProfileIdFlow(data!!)


    }


}


@Composable
private fun OtpInputField(
    value: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester,
    isOtpInValid: Boolean = false

) {
    // A simple, stateless text field for a single OTP digit.
    OutlinedTextField(
        isError = isOtpInValid,
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .size(60.dp)
            .focusRequester(focusRequester),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedContainerColor = MaterialTheme.colorScheme.OtpValidationBoxColor,
            focusedContainerColor = MaterialTheme.colorScheme.OtpValidationBoxColor,


            unfocusedTextColor = Color.White,

            focusedBorderColor = Color.White,
            errorTextColor = Color.Red,
            errorBorderColor = Color.Red,
            errorContainerColor = MaterialTheme.colorScheme.OtpValidationBoxColor


        ),
        textStyle = TextStyle(
            fontFamily = nobino_vazir_fonts,
            // fontWeight = FontWeight.Bold,
            fontSize = 20.sp,


            ),
        // textStyle = MaterialTheme.typography.nobinoMedium,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        // ... other styling
    )
}


@SuppressLint("UnrememberedMutableState")
@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun NobinoValidationText(

    otpValues: MutableList<String>,
    i: Int,
    otpLength: Int,
    focusRequesters: List<FocusRequester>,
    isEnabled: Boolean,
    profileViewModel: ProfileViewModel,
    loginViewModel: LoginViewModel,
    refNumber: String,
    profileId: Int,
    navController: NavController,
    dataStoreViewModel: DataStoreViewModel,
    isValid: Boolean,
    validationStatus: ValidationStatus,
    mode: String,
    userPhone: String

) {

    Log.d("valid", "ivalue: $i")

    val st = getValidationStatus(profileViewModel)
    var color = Color.White
    val err = mutableStateOf("")
    when (st.value) {
        ValidationStatus.Default -> {
            Log.d("valid", "Default")
            color = Color.Gray
            err.value = otpValues[i]
        }

        ValidationStatus.Error -> {
            Log.d("valid", "Error")
            color = Color.Red
            err.value = ""
            otpValues.forEachIndexed() { index, _ ->
                otpValues[index] = ""

            }


        }

        ValidationStatus.Success -> {
            Log.d("valid", "Success")
            color = Color.Green
            err.value = ""
        }
    }


    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var color2 = Color.White
    LaunchedEffect(Unit) {
        Log.d("valid", "Launch..." + validationStatus.toString())

        profileViewModel.validationEvents.collectLatest {

            color2 = when (it) {
                ValidationStatus.Default -> Color.Gray
                ValidationStatus.Error -> Color.Red
                ValidationStatus.Success -> Color.White
            }


        }
    }


    val status by profileViewModel.validationStatus.collectAsState()


    val color1 = when (status) {
        ValidationStatus.Default -> Color.Gray
        ValidationStatus.Error -> Color.Red
        ValidationStatus.Success -> Color.White
    }
    val errorVlue = when (validationStatus) {
        ValidationStatus.Default -> otpValues[i]
        ValidationStatus.Error -> ""
        ValidationStatus.Success -> otpValues[i]
    }


    var isEnabled1 = isEnabled
    OutlinedTextField(
        value = err.value,
        onValueChange = { value ->
            if (value.length <= 1) {
                otpValues[i] = DigitHelper.digitByLocate(value)


                //  otpValues[i] = value


                if (value.isNotBlank() && i < otpLength - 1) {
                    // Move focus to the next field
                    focusRequesters[i + 1].requestFocus()
                } else if (value.isEmpty() && i > 0) {
                    // Move focus to the previous field
                    focusRequesters[i - 1].requestFocus()
                }
            }


            val otp = otpValues.joinToString("")
            Log.d("otp", otp)

            if (otp.isDigitsOnly() && otp.length == 5) {
                loginViewModel.stopLoginTimer()
                isEnabled1 = true
                //  isValid=true
                validateOtpCode(
                    profileViewModel = profileViewModel,
                    refNumber = refNumber,
                    otp = otp,
                    navController = navController,
                    dataStoreViewModel = dataStoreViewModel,
                    onValidate = { validationStatus },
                    mode = mode,
                    profileId = profileId,
                    userPhone = userPhone


                )


            }


        },


        singleLine = true,
        modifier = Modifier
            .size(70.dp)
            .padding(8.dp)
            .border(
                width = 2.dp,
                color = color,
                /* color = if(otpValues[i].isNotEmpty() && )

                color = when() {

                    validationStatus -> Color.Green

                    otpValues[i].isNotEmpty() -> Color.White
                    else -> Color.Gray
                },*/
                shape = RoundedCornerShape(8.dp)
            )
            .background(Color.Black, shape = RoundedCornerShape(8.dp))
            .focusRequester(focusRequesters[i])
            .onFocusChanged { focusState ->
                if (!focusState.isFocused && otpValues[i].isEmpty()) {

                    Log.d("color", "isvalid $isValid")


                    //  isValid = true // Reset validation state for empty fields
                }
            },
        textStyle = TextStyle(
            color = if (isValid) Color.White else Color.Red,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        visualTransformation = VisualTransformation.None,
        keyboardActions = KeyboardActions {
            if (i == otpLength - 1) {
                val otp = otpValues.joinToString("")





                profileViewModel.inputOtpState = DigitHelper.digitByLocateFaToEn(otp)
                if (refNumber == "SubProfile") {
                    profileViewModel.setOtpCode(DigitHelper.digitByLocateFaToEn(otp))
                    /* navController.navigate(Screen.Profile.route)
                     {
                         popUpTo(Screen.Profile.route) {
                             inclusive = true
                         }


                     }*/


                }


                //  profileViewModel.inputOtpState = otp
                else {
                    profileViewModel.validateOtp(
                        refNumber = dataStoreViewModel.getUserRefKey().toString(),
                        otp = profileViewModel.inputOtpState,
                        mobile = userPhone,
                        onValidate = { profileViewModel.status }


                    )

                    /*  navController.navigate(Screen.Profile.route)
                      {

                          popUpTo(Screen.Profile.route) {
                              inclusive = true
                          }

                      }*/

                }


            }
        },
        colors = TextFieldDefaults.colors(
            focusedTextColor = if (isValid) Color.White else Color.Red,
            cursorColor = Color.Green,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}


fun validateOtpCode(
    profileViewModel: ProfileViewModel,
    refNumber: String,
    profileId: Int,
    mode: String,
    otp: String,
    dataStoreViewModel: DataStoreViewModel,
    navController: NavController,
    userPhone: String,
    onValidate: () -> ValidationStatus

) {


    profileViewModel.inputOtpState = DigitHelper.digitByLocateFaToEn(otp)
    profileViewModel.setOtpCode(DigitHelper.digitByLocateFaToEn(otp))
    Log.d("profile", "refnumber is $refNumber ")
    Log.d(
        "profile",
        "otpstate  is ${profileViewModel.inputOtpState} OtpCode is ${profileViewModel.otpCode} "
    )
    Log.d("profile", "mode  is $mode ")





    if (mode != "SubProfile" && mode != "Activation") {
        Log.d("profile", "Main profile Login  ")
        profileViewModel.validateOtp(
            refNumber = profileViewModel.inputRefSates,
            otp = profileViewModel.inputOtpState,
            mobile = userPhone,
            onValidate = { onValidate() }

        )

        navController.navigate(Screen.Profile.route)
        {
            popUpTo(Screen.Profile.route) {
                inclusive = true
            }


        }


    } else if (mode == "Activation") {
        Log.d("profile", "profile Active ")
        Log.d("profile", "profile Active ${profileId}")

        profileViewModel.completeProfileActivation(profileViewModel.inputRefSates, profileId)
        // dataStoreViewModel.saveUserProfileIdKey(profileId)
        dataStoreViewModel.saveUserProfileIdFlow(profileId)
        navController.navigate(Screen.Profile.route)
        {
            popUpTo(Screen.Profile.route) {
                inclusive = true
            }


        }


    } else {
        Log.d("profile", "sub profile Creation  ")
        // Update the OTP in the ViewModel
        profileViewModel.setOtpCode(DigitHelper.digitByLocateFaToEn(otp))
        // Call completeProfileCreation to trigger OTP verification and final user creation
        profileViewModel.completeProfileCreation(auth = "Bearer $USER_TOKEN")
        navController.navigate(Screen.Profile.route)
        {
            popUpTo(Screen.Profile.route) {
                inclusive = true
            }


        }


    }


}

@Composable
fun NovinoValidationOutLineText() {


}

@Composable
fun getValidationStatus(profileViewModel: ProfileViewModel) =


    profileViewModel.validationStatus.collectAsState()






