import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.google.common.base.Strings.isNullOrEmpty
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.screens.profile.RegisterUiState
import com.smcdeveloper.nobinoapp.ui.theme.disabledButtonColor
import com.smcdeveloper.nobinoapp.ui.theme.nobinoLarge
import com.smcdeveloper.nobinoapp.ui.theme.nobinoMedium
import com.smcdeveloper.nobinoapp.ui.theme.nobinoSmall
import com.smcdeveloper.nobinoapp.ui.theme.nobinoSmall_12
import com.smcdeveloper.nobinoapp.ui.theme.nobino_vazir_fonts
import com.smcdeveloper.nobinoapp.ui.theme.productDescription
import com.smcdeveloper.nobinoapp.ui.theme.roundedShape
import com.smcdeveloper.nobinoapp.util.Constants.NOBINO_LOG_TAG
import com.smcdeveloper.nobinoapp.util.DigitHelper
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProfileViewModel
import okhttp3.Response


@Composable
fun RegisterScreen(

    // State to display
    uiState: RegisterUiState,
    //isAgreementChecked: Boolean,// Events to report up
    onPhoneNumberChange: (String) -> Unit,
    onAgreementCheckedChange: (Boolean) -> Unit,
    onGetOtpClick: () -> Unit

)
{
    var isAgreementChecked by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier.fillMaxSize(),
        //  .background(Color.Green),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    )
    {

        Column(
            modifier = Modifier
                .fillMaxWidth()

                //  .background(Color.Blue)
                .padding(horizontal = 16.dp)
                .padding(vertical = 16.dp),


            horizontalAlignment = Alignment.Start


        )
        {


            Column(
                modifier = Modifier.fillMaxSize(),
                //  .background(Color.Green),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            )

            {





                // Top Bar


                // Logo and title


                Column(
                    modifier = Modifier
                        .fillMaxWidth()

                        //  .background(Color.Blue)
                        .padding(horizontal = 16.dp)
                        .padding(vertical = 16.dp),


                    horizontalAlignment = Alignment.Start


                )

                {

                    Row(
                        modifier = Modifier.padding(bottom = 8.dp, start = 16.dp)


                    )

                    {

                        Text(
                            "ورود", style = MaterialTheme.typography.nobinoLarge


                        )


                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp)

                    ) {

                        Text(
                            DigitHelper.digitByLocate(stringResource(R.string.input_phone_please)),
                            style = MaterialTheme.typography.nobinoMedium


                        )


                    }

                    // Pass state and events down
                    ShowInputForms(
                        uiState = uiState,
                        isAgreementChecked = isAgreementChecked,
                        onPhoneNumberChange = onPhoneNumberChange,
                        onGetOtpClick = onGetOtpClick
                    )



                    // ShowInputForms(profileViewModel, dataStoreViewModel, isUserCheckedAgreement)


                }


                // Phone input and buttons


                Text(
                    text = "کاربر گرامی شما می‌توانید پس از تکمیل ثبت‌نام، از سایر " +
                            "محصولات شرکت ارمغان راه طلایی نیز بدون نیاز به ثبت‌نام مجدد،" +
                            " استفاده نمایید.",
                    color =   MaterialTheme.colorScheme.productDescription,
                    fontSize = 14.sp,
                  //  textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp),
                    style = TextStyle(
                       lineBreak = LineBreak.Simple // This strategy is good for most cases.
                    ),
                    fontFamily = nobino_vazir_fonts,

                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                )
                {
                    Checkbox(
                        checked = isAgreementChecked,
                        onCheckedChange = {
                            isAgreementChecked = it



                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color.Red,




                            )



                    )

                    Row(modifier = Modifier.fillMaxWidth()

                    ){
                        Agreement()
                    }


                }

            }


        }














    }


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(top = 100.dp)

        ,

        // .background(Color.Green)


        contentAlignment = Alignment.Center


    )


    {

        Image(
            painter = painterResource(id = R.drawable.nobino_logo_title_large), // Replace with your logo resource
            contentDescription = null,
            // tint = Color.Red,
            // modifier = Modifier.size(64.dp)
        )


    }






}






@Composable
fun RegisterScreen1(
    navController: NavHostController,
    profileViewModel: ProfileViewModel ,
    dataStoreViewModel: DataStoreViewModel


)
{
    val context = LocalContext.current
    val getOtpResponse by profileViewModel.loginResponse.collectAsState()
   // val phoneNumber by dataStoreViewModel.userPhoneFlow.collectAsState(initial = "")



    // Observe loginResponse from ProfileViewModel

         LaunchedEffect(getOtpResponse) {
             when (val loginResponse = getOtpResponse) {
                 is NetworkResult.Success -> {

                     Log.d(NOBINO_LOG_TAG, "refnun is" + loginResponse.data?.refNumber.toString())
                     Log.d(NOBINO_LOG_TAG, "data is" + loginResponse.data?.toString())
                     if (loginResponse.data?.refNumber.isNullOrEmpty())
                         return@LaunchedEffect



                     loginResponse.data?.let { user ->
                         val refNumber =
                             user.refNumber // Assuming `refNumber` is part of the response
                         if (refNumber.isNotEmpty() && refNumber.isNotBlank() && refNumber != "")
                             refNumber.let {
                                 navController.navigate(Screen.OtpValidation.withArgs(refNumber))
                                 {
                                     launchSingleTop = true
                                 }
                             }

                     }
                     Toast.makeText(
                         context,
                         "RefNumber retrieved successfully!",
                         Toast.LENGTH_SHORT
                     )

                         .show()
                     profileViewModel.loadingState = false
                 }

                 is NetworkResult.Error -> {
                     Toast.makeText(
                         context, loginResponse.message ?: "Error occurred", Toast.LENGTH_LONG
                     ).show()
                     profileViewModel.loadingState = false
                 }

                 is NetworkResult.Loading -> {
                     // Optionally handle loading state
                 }

             }
         }



    // Display Login UI
    LoginScreen(profileViewModel, navController, dataStoreViewModel = dataStoreViewModel)
}

@Composable
fun LoginScreen(
    profileViewModel: ProfileViewModel,
    navController: NavHostController,
    dataStoreViewModel: DataStoreViewModel
)

{
    // Main container
  //  var isUserCheckedAgreement by remember { mutableStateOf(false) }





    Column(
        modifier = Modifier.fillMaxSize(),
        //  .background(Color.Green),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    )

    {


        // Top Bar


        // Logo and title


        Column(
            modifier = Modifier
                .fillMaxWidth()

                //  .background(Color.Blue)
                .padding(horizontal = 16.dp)
                .padding(vertical = 16.dp),


            horizontalAlignment = Alignment.Start


        )

        {

            Row(
                modifier = Modifier.padding(
                    top = 16.dp,
                    bottom = 8.dp,
                    start = 16.dp

                )


            )

            {

                Text(
                    "ورود", style = MaterialTheme.typography.nobinoLarge


                )


            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, top = 10.dp, bottom = 10.dp)

            ) {

                Text(
                    DigitHelper.digitByLocate(stringResource(R.string.input_phone_please)),
                    style = MaterialTheme.typography.nobinoMedium


                )


            }


          //  ShowInputForms(profileViewModel, dataStoreViewModel, isUserCheckedAgreement)


        }


        // Phone input and buttons


        Text(
            text = "کاربر گرامی شما می‌توانید پس از تکمیل ثبت‌نام، از سایر محصولات شرکت ارمغان راه طلایی نیز بدون نیاز به ثبت‌نام مجدد، استفاده نمایید.",
            color =  MaterialTheme.colorScheme.productDescription,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
        )
        {
           /* Checkbox(
                checked = isUserCheckedAgreement,
                onCheckedChange = {
                    isUserCheckedAgreement = it


                },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color.Red,




                )



            )*/




        }
        Row(modifier = Modifier.fillMaxWidth()
            .background(Color.Gray)
        ){
            Agreement()
        }

    }



        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            // .background(Color.Green)


            contentAlignment = Alignment.Center


        )


        {

            Image(
                painter = painterResource(id = R.drawable.nobino_logo_title_large), // Replace with your logo resource
                contentDescription = null,
                // tint = Color.Red,
                // modifier = Modifier.size(64.dp)
            )


        }


       // Footer text

}






@Composable
fun Agreement()
{
    val annotatedString = buildAnnotatedString {
        append("من ")
        withLink(
            LinkAnnotation.Url("https://nobino.ir/terms",

            TextLinkStyles(style = SpanStyle(color = Color.White))

        )
        )
        {
            append(" شرایط ")

        }
        append("و ضوابط استفاده از نوبینو را می پذیرم")

    }

    Text(text = annotatedString,
        color = MaterialTheme.colorScheme.productDescription,
        style = MaterialTheme.typography.nobinoSmall



    )





}

@Composable
fun ShowInputForms(
    uiState: RegisterUiState,
    isAgreementChecked: Boolean,
    onPhoneNumberChange: (String) -> Unit,
    onGetOtpClick: () -> Unit
)
{


   // var isPhoneValid by remember { mutableStateOf(false) }
  //  val phoneNumber by dataStoreViewModel.userPhoneFlow.collectAsState(initial = "")
    PhoneInputField(
        phoneNumber = uiState.phoneNumber,
        isPhoneValid = uiState.isPhoneValid,
        onPhoneNumberChange = onPhoneNumberChange
    )






/*
    PhoneInputField(
        profileViewModel = profileViewModel,
        dataStoreViewModel = dataStoreViewModel,

        onPhoneDataChanged = {

            isPhoneValid=it

        },
        isUserCheckedValidation = true,
        phoneNumber = phoneNumber


    )*/


    Spacer(modifier = Modifier.height(16.dp))

    Button(


        onClick =onGetOtpClick,

        shape = MaterialTheme.roundedShape.medium,

        enabled = uiState.isPhoneValid && isAgreementChecked && !uiState.isLoading,

        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Red,
            disabledContentColor = Color.Blue,
            disabledContainerColor = MaterialTheme.colorScheme.disabledButtonColor.copy(alpha = 0.8f)


        )
    )


    {
        if (uiState.isLoading)
        {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
        }
        else {


            Text(text = "دریافت کد از طریق پیامک", color = Color.White, fontSize = 16.sp)
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedButton(
        onClick = {
            // Optional: Handle voice message code retrieval
        },
        border = BorderStroke(1.dp, Color.Red),
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),
        shape = MaterialTheme.roundedShape.medium


    ) {
        Text(text = "دریافت کد از طریق پیام صوتی", color = Color.Red)
    }


}


fun validate(phoneNumber: String): Boolean = phoneNumber.length == 11




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneInputField(
    phoneNumber: String,
    isPhoneValid: Boolean,
    onPhoneNumberChange: (String) -> Unit

)
{
    CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {

      //  var isPhoneValid by remember { mutableStateOf(false) }
      //  val phoneNumber by dataStoreViewModel.userPhoneFlow.collectAsState(initial = "")


        // profileViewModel.inputPhoneState

        OutlinedTextField(
           // enabled = isUserCheckedValidation,

           // value = DigitHelper.digitByLocate(profileViewModel.inputPhoneState),
            value = DigitHelper.digitByLocate(phoneNumber),



            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),



            onValueChange = { newValue ->

                if (newValue.all { it.isDigit() } && newValue.length <= 11



                )
                { // ✅ Only digits, max 11

                    Log.d("phone", "phone is: " + newValue)
                    onPhoneNumberChange(newValue)

                  //  profileViewModel.inputPhoneState = newValue
                   // dataStoreViewModel.saveUserPhoneFlow(newValue)







                }


            },
            leadingIcon = { Icon(painterResource(R.drawable.phone_regular), "") },
            trailingIcon = {
                Icon(
                    painterResource(R.drawable.eye), "", modifier = Modifier.size(32.dp)


                )
            },


            placeholder = {

                Text(
                    text = DigitHelper.digitByLocate("09123456789"),
                    color = Color.Gray,
                    textAlign = TextAlign.Left


                )
            },
            modifier = Modifier
                .fillMaxWidth()


                .background(Color.Black, RoundedCornerShape(8.dp)),
            // .padding(horizontal = 16.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                //   containerColor = Color.Black,
                focusedIndicatorColor =   if(isPhoneValid) Color.Green else Color.Red,

                unfocusedIndicatorColor = Color.Gray
            ),

            shape = MaterialTheme.roundedShape.medium


        )


    }
}


