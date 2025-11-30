package com.smcdeveloper.nobinoapp.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.smcdeveloper.nobinoapp.ui.theme.OtpValidationBoxColor
import com.smcdeveloper.nobinoapp.ui.theme.ageSelectedButton
import com.smcdeveloper.nobinoapp.ui.theme.disabledButtonColor
import com.smcdeveloper.nobinoapp.ui.theme.iconColor
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_14
import com.smcdeveloper.nobinoapp.ui.theme.nobinoVazir_20
import com.smcdeveloper.nobinoapp.ui.theme.roundedShape
import okhttp3.internal.wait

@Composable
fun ShowError(
    errorCode: Int,
  //  onDismissRequest: () -> Unit


)


{
    var showDialog by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {

        when (errorCode) {
            401 -> {
                if (showDialog)
                ShowErrorDialog(errorCode = errorCode, onDismissRequest = {

                    showDialog = false


                })
            }


            else -> {
                Text("Failed to load data. Please try again $errorCode.", color = Color.Red)

            }

        }


    }


}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowErrorDialog(
    onDismissRequest: () -> Unit,
    errorCode: Int
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest

    )
    {
        Box(
            modifier = Modifier
                .width(200.dp)
                .height(250.dp)
                .background(
                    color = MaterialTheme.colorScheme.ageSelectedButton,
                    shape = MaterialTheme.roundedShape.medium
                )
                .padding(16.dp),

            contentAlignment = Alignment.Center


        )

        {
            Column(modifier = Modifier.fillMaxSize())
            {
                Row()
                {
                    Text(
                        "لطفا مجدد وارد برنامه شوید",
                        style = MaterialTheme.typography.nobinoVazir_20,
                      //  color = MaterialTheme.colorScheme.iconColor




                    )

                }
                Spacer(Modifier.height(16.dp))

                Text(
                    "برای دیدن هزاران فیلم و سریال و کودکانه\u200Cهای نوبینو، لطفاً مجدد وارد برنامه شوید.",
                    style = MaterialTheme.typography.nobinoVazir_14,
                    color = MaterialTheme.colorScheme.iconColor


                )

                Spacer(Modifier.height(32.dp))


                Button(
                    modifier = Modifier.fillMaxWidth()
                       ,
                    shape = MaterialTheme.roundedShape.large,
                    colors =  ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ),







                    onClick = onDismissRequest


                )
                {


                    Text(
                        text = "بستن",
                        style = MaterialTheme.typography.nobinoVazir_14,



                    )
                }


            }


        }


    }


}