package com.smcdeveloper.nobinoapp.ui.screens.profile

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.smcdeveloper.nobinoapp.data.model.profile.DiscountStatus
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_14
import com.smcdeveloper.nobinoapp.util.DigitHelper
import com.smcdeveloper.nobinoapp.viewmodel.ProfileViewModel
import com.smcdeveloper.nobinoapp.viewmodel.SubsCriptionViewModel


@Composable
fun SubscriptionConfirmationPage(
    navController: NavHostController,
    viewModel: SubsCriptionViewModel = hiltViewModel(),
    planid: String,
    profileViewModel: ProfileViewModel= hiltViewModel(),
    //onDiscountCode: (String) -> Unit,




)

{


    val currentPlan by viewModel.currentPlan.collectAsState()
    val planState by viewModel.paymentCardUiState.collectAsState()
   // val disCountState by profileViewModel.discountUiState.collectAsState()
    val context = LocalContext.current

/*
    if(planState.discountStatus.name=="INVALID")
    {
        Toast.makeText( context,
              "Invalid Discount Code", Toast.LENGTH_SHORT).show()
    }

    else if(planState.discountStatus.name=="VALID"){

        Toast.makeText( context,
            "Valid Discount Code", Toast.LENGTH_SHORT).show()

    }*/







    LaunchedEffect(Unit) {

        Log.d("plan","by plan screen..")
        viewModel.fetchCurrentSubsCriptionPlan(planid)



    }

   /* if (planState.isLoading)
    {
        Log.d("plan","loading..")

    }
    else if (planState.error != null)
    {
        Log.d("plan","error..")

    }*/
   if (planState.isNetworkCallSuccessful)
    {
        Log.d("planstate","error..")

        SubscriptionDetailsCard(
            imagePath =  planState.imagePath,
            subscriptionType = planState.subscriptionType,
            actualPrice = planState.price,
            totalPrice = planState.totalPrice,
            vat =  planState.vat,
            viewModel = viewModel,
            navController=navController,
            planId = planState.planId,
           // onDiscountCodeChanged = viewModel::updateDiscountTextValue ,
           // discountCode = planState.discountCode,
          //  discountText = disCountState.discountText,



            onApplyDiscount = viewModel::applyDiscount




        )




    }












    when (currentPlan) {
        is NetworkResult.Error -> {}

        is NetworkResult.Loading -> {}
        is NetworkResult.Success -> {

            Log.d("plan", "current plan is..:" + currentPlan.data?.planData?.name.toString())
           // currentPlan.data.planData.name.toString()


          /*  SubscriptionDetailsCard(
                imagePath = IMAGE_BASE_URL + currentPlan.data?.planData?.logo.toString(),
                subscriptionType = currentPlan.data?.planData?.name.toString(),
                price = currentPlan.data?.planData?.price?.totalAmount.toString(),
                vat =  currentPlan.data?.planData?.price?.vat.toString(),
                viewModel = profileViewModel,
                navController=navController,
                planId = planid,
                onDiscountCode = {},
                onPurchase = {}

            )*/








         /*   SubscriptionDetailsCard(
                imagePath = IMAGE_BASE_URL + "POSTER/2024-9/1726055836659_IMAGES_POSTER.png",
                subscriptionType = "طلایی",
                price = "۹۰۰ هزار تومان",
                vat = "۹۰ هزار تومان"
            )

*/









        }
    }


}











@Composable
fun SubscriptionConfirmationPage1(navController: NavHostController) {
    val discountCode = remember { mutableStateOf(TextFieldValue()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "خرید اشتراک",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Card(
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Icon and Subscription Type
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_agenda),
                    contentDescription = null,
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.CenterHorizontally),
                    tint = Color(0xFFFFC107)
                )
                Text(
                    text = "طلایی",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    ),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                // Price Details
                Text(
                    text = "قیمت: ۹۰,۰۰۰ تومان",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.Black
                    )
                )
                Text(
                    text = "مالیات بر ارزش افزوده: ۹,۰۰۰ تومان",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.Gray
                    )
                )

                // Discount Code Field
                Column {
                    Text(
                        text = "ثبت کد تخفیف:",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.Black
                        )
                    )
                    TextField(
                        value = discountCode.value,
                        onValueChange = { discountCode.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, shape = RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        textStyle = TextStyle(fontSize = 14.sp)
                    )
                }
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { /* Handle Confirm */ },
                colors = ButtonDefaults.buttonColors(Color.Green),
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) {
                Text(
                    text = "تایید خرید",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            Button(
                onClick = { /* Handle Cancel */ },
                colors = ButtonDefaults.buttonColors(Color.Red),
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) {
                Text(
                    text = "انصراف",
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


@Composable
fun SubscriptionDetailsCard(
    imagePath: String,
    subscriptionType: String,
    actualPrice: String,
    vat: String,
    totalPrice: String,


    viewModel: SubsCriptionViewModel,
    navController: NavHostController,
    planId:String,
   // discountCode:String?=null,
   // discountText:String?=null,

  //  onDiscountCodeChanged:(String)->Unit,

    onApplyDiscount: (String) -> Unit

)

{
    var discountCode by remember { mutableStateOf("") }
   // val paymentState by viewModel.paymentResponse.collectAsState(),
    val discountUiState by viewModel.discountUiState.collectAsState()


    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subscription Icon
            AsyncImage(
                model = imagePath,
                contentDescription = "Subscription Icon",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(80.dp)
                    .padding(bottom = 16.dp)
            )

            // Subscription Details
            Column(
              //  modifier = Modifier.fillMaxWidth(),
              //  horizontalAlignment = Alignment.End
            ) {

                    SubscriptionDetailItem(
                        label = "نوع اشتراک:", value = subscriptionType,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)




                    )



                    SubscriptionDetailItem(label = "قیمت:",
                        value = DigitHelper.formatWithCommas(actualPrice.toInt()),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)



                    )




                   SubscriptionDetailItem(
                       label = "مالیات بر ارزش افزوده:",
                       DigitHelper.formatWithCommas(vat.toInt()),
                               modifier = Modifier
                                   .fillMaxWidth()
                                   .padding(bottom = 10.dp)


                   )
                   SubscriptionDetailItem(label ="قیمت کل :" ,
                       DigitHelper.formatWithCommas(totalPrice.toInt()),
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(bottom = 10.dp)



                   )



            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.Gray, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Discount Code Input with Button Inside
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.DarkGray, shape = RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = discountCode.toString(),
                    onValueChange = {
                        discountCode = it
                        viewModel.updateDiscountTextValue(it)
                                    //onDiscountCodeChanged(it)
                    },
                    placeholder = {
                        Text(
                            text = "ثبت کد تخفیف:",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .background(Color.DarkGray, shape = RoundedCornerShape(8.dp))
                )

                Button(
                    onClick ={
                        viewModel.applyDiscount(discountCode.toString())

                     //   onPurchase(discountCode.toString())
                             Log.d("discountCode",discountCode.toString())



                             }












                    ,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (discountCode?.isNotEmpty()==true ) Color.Green else Color.Gray
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(4.dp)
                        .height(50.dp)
                ) {
                    Text(text = "اعمال", color = Color.White, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons (Purchase & Cancel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            )
            {






                Button(
                    onClick = {

                        navController.navigate(
                            Screen.PaymentResult.createRoute(
                                id = "",
                                planId = planId,
                                discountCode = discountCode







                        ))



                        /* Purchase Action */





                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "خرید اشتراک", color = Color.White, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {

                        Log.d("discountCode",discountCode.toString())
                        navController.popBackStack()



                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,



                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(width = 1.dp,color = Color.Red),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "انصراف", color = Color.White, fontSize = 14.sp)
                }



























            }

            when (discountUiState.status) {
                DiscountStatus.INVALID -> {
                    Text(
                        text = discountUiState.errorMessage ?: "کد نامعتبر",
                        style = MaterialTheme.typography.nobinoVazir_14,
                        // color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                DiscountStatus.VALID -> {
                    Text(
                        text = "کد تخفیف اعمال شد!",
                        style = MaterialTheme.typography.nobinoVazir_14,
                        color = Color.Green,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                else -> {



                } // Do nothing for IDLE or VALIDATING
            }




        }
    }
}

// Composable for Subscription Details
@Composable
fun SubscriptionDetailItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier

    ) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            //.background(Color.Gray)
            .padding(bottom = 8.dp)
            .padding(horizontal = 10.dp),

       horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
      //  Spacer(modifier = Modifier.width(8.dp))
        Text(
            text =value  ,
            color = Color.White,
            fontSize = 14.sp,
           // modifier= Modifier.weight(1f)

        )
    }
}
