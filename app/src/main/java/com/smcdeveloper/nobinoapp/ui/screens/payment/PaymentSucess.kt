package com.smcdeveloper.nobinoapp.ui.screens.payment

import android.content.Intent

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentRequest
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentRequestWithoutDiscount
import com.smcdeveloper.nobinoapp.data.model.payment.PaymentResponse
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.theme.ageSelectedButton
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_14
import com.smcdeveloper.nobinoapp.viewmodel.ProfileViewModel
import com.smcdeveloper.nobinoapp.viewmodel.SubsCriptionViewModel
import timber.log.Timber

@Composable
fun PaymentResultScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    planId: Int,
    discountCode: String,
    id: String,
    result: Boolean? = null,
    navController: NavHostController


)
{

    val context = LocalContext.current


    var showPaymentResultDialog by remember { mutableStateOf(false) }
    Log.d("payment", "show payment dialog $showPaymentResultDialog")




    LaunchedEffect(Unit) {

        if (planId == 1234)
            showPaymentResultDialog = true
        Log.d("payment", "payment with $id $planId $discountCode")
        val plan = PaymentRequest.Plan(planId)

        if(discountCode.isNotEmpty())
        {
            val discount = PaymentRequest.Discount(discountCode)
            val paymentRequest = PaymentRequest(plan = plan, discount = discount)
            viewModel.postPayment(paymentRequest = paymentRequest)
        }
        else{
            val paymentRequest = PaymentRequest(plan = plan)
            viewModel.postPayment(paymentRequest = paymentRequest)



        }




        val paymentRequestWithoutDiscount = PaymentRequestWithoutDiscount(plan = plan)


       /* if(discountCode.isNotEmpty())

        viewModel.postPayment(paymentRequest = paymentRequest)
        else
            viewModel.postPaymentWithoutDiscount(paymentRequest = paymentRequestWithoutDiscount)*/



    }


    val paymentResponse: NetworkResult<PaymentResponse> by viewModel.paymentResponse.collectAsState()
    var code by remember { mutableStateOf(1) }
    var message by remember { mutableStateOf("") }




    LaunchedEffect(paymentResponse) {

        when (val response = paymentResponse) {
            is NetworkResult.Loading -> {
                Log.d("payment", "payment is loading")


            }

            is NetworkResult.Error -> {

               code=response.code?: 1
               message=response.message.toString()

               showPaymentResultDialog = true


                Log.d("payment", "payment is Error")
                Log.d("payment", "error code is ${paymentResponse.message}")
                // Log.d("payment","error code is ${paymentResponse.data.

                /*ShowPaymentResultDialog("404",
                    onDismissRequest = {showPaymentResultDialog=false}

                    )*/


            }

            is NetworkResult.Success -> {
              //  code=response.code?:1
                message=response.message.toString()

                showPaymentResultDialog = true

                // paymentResponse.data.paymentResponse.payment

                Log.d("payment", "payment is Success")
                Log.d(
                    "payment",
                    "payment response ${paymentResponse.data?.paymentResponse?.payment?.redirect}"
                )
                Log.d(
                    "payment",
                    "payment response ${paymentResponse.data?.paymentResponse?.payment.toString()}"
                )
                val redirect = response.data?.paymentResponse?.payment?.redirect
                if (redirect != null) {
                    //  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(redirect))
                    context.startActivity(intent)
                }
                else{

                    code=1000


                }


                if (result != null) {

                }
            }


        }


    }

    if (showPaymentResultDialog) {
        ShowPaymentResultDialog(
            message = message,
            code = code,
            paymentId = if (id == "success") "1" else "400", // Pass a success or failure ID
            onDismissRequest = {
                // When the user dismisses, simply set the flag to false.
                showPaymentResultDialog = false
                navController.popBackStack()

                // Optionally, navigate home here:
                // navController.navigate(Screen.Home.route) { popUpTo(0) }
            }
        )
    }


}



@Composable
fun PaymentResultProcess(
    navController: NavHostController,
    isSuccess: Boolean,
    paymentId: String?
) {
    Scaffold(
        backgroundColor = Color.Black,



    )



    { paddingValues ->

        Box(
            modifier = Modifier.fillMaxSize()

                .padding(32.dp)

            ,
            contentAlignment = Alignment.Center



        )
        {

            Column(
                modifier = Modifier.wrapContentSize()
                    .clip(RoundedCornerShape(16.dp))

                    .background(MaterialTheme.colorScheme.ageSelectedButton)
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isSuccess) {
                    // --- SUCCESS STATE ---
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF4CAF50), // A success green color
                        modifier = Modifier.size(120.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "پرداخت موفق",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "پرداخت شما با موفقیت انجام شد. از خرید شما سپاسگزاریم.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (paymentId != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "کد پیگیری: $paymentId",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                } else {
                    // --- FAILURE STATE ---
                    Icon(
                        imageVector = Icons.Filled.Error,
                        contentDescription = "Failure",
                        tint = Color.Red,
                        modifier = Modifier.size(120.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "پرداخت ناموفق",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "متاسفانه در مراحل پرداخت خطایی رخ داده است. لطفا مجددا تلاش کنید.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.nobinoVazir_14
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red),
                    onClick = {
                        // Navigate to the home screen and clear the back stack
                        // to prevent the user from navigating back to the payment result.
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = true
                            }
                        }
                    }
                ) {
                    Text(
                        text = "بازگشت به صفحه اصلی",
                        style = MaterialTheme.typography.nobinoVazir_14


                    )
                }
            }
        }
    }
}







@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowPaymentResultDialog(
    paymentId: String,
    onDismissRequest: () -> Unit,
    message: String="",
    code: Int=1

) {
    Timber.tag("payment1").d("ShowPaymentResultDialog $message $code")
   Log.d("payment1","ShowPaymentResultDialog $message $code")


    BasicAlertDialog(
        onDismissRequest = onDismissRequest

    ) {


        Column(
            modifier = Modifier
                .size(200.dp, 300.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.ageSelectedButton)

                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            // Success Icon
            Box(
                modifier = Modifier
                    .size(80.dp),


                contentAlignment = Alignment.Center
            )
            {
                Image(
                    painter = if (code == 1000) painterResource(id = R.drawable.success) else painterResource(
                        id = R.drawable.error
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    // tint = if (paymentId == "1") Color.White else Color.Red
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Success Message
            Text(
                text =
                    if (code == 1000)
                        "پرداخت با موفقیت انجام شد"

                    else {message},

                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text =
                    if(code==1000)"کاربر گرامی،  شما فعال شد."
                            else{
                                "پرداخت ناموفق بود"
                            },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Action Button
            Button(
                onClick = onDismissRequest,
                colors = ButtonDefaults.buttonColors(backgroundColor = Color.Green),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "بازگشت به خانه",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }


    }


}