package com.smcdeveloper.nobinoapp.ui.screens.home

import androidx.collection.emptyLongSet
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.get
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.theme.ageSelectedButton
import com.smcdeveloper.nobinoapp.ui.theme.backgroundDark
import com.smcdeveloper.nobinoapp.ui.theme.iconColor
import com.smcdeveloper.nobinoapp.ui.theme.nobinoExLarge
import com.smcdeveloper.nobinoapp.ui.theme.nobinoLarge
import com.smcdeveloper.nobinoapp.ui.theme.nobinoLarge_Kids
import com.smcdeveloper.nobinoapp.ui.theme.nobino_fonts
import com.smcdeveloper.nobinoapp.ui.theme.nobino_vazir_fonts
import com.smcdeveloper.nobinoapp.ui.theme.primaryContainerLight
import com.smcdeveloper.nobinoapp.ui.theme.selectedBottomBar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobinoTop(navController: NavHostController) {
    var selectedTab by remember { mutableStateOf("نوینو") }

    //val colors = MaterialTheme.colorScheme // Get the theme colors


    TopAppBar(


        title = {},
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Green,
            scrolledContainerColor = Color.Green,
            navigationIconContentColor = Color.Green,
            titleContentColor = Color.Green,
            actionIconContentColor = Color.Green




        ),


        navigationIcon = { // ✅ Add an icon at the start
            IconButton(onClick = { /* Handle icon click */ }) {
                Image (
                    painterResource(R.drawable.logo), // Replace with your desired icon
                    contentDescription = "Menu",
                    Modifier.size(32.dp)
                    //tint = Color.White
                )
            }
        },









        actions = {
            Spacer(modifier = Modifier.width(40.dp)) // ✅ Add spacing to avoid overlap


            Row(
                modifier = Modifier.fillMaxWidth()
                   // .background(Color.Green)

                ,

                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically

            )

            {
                val tabs = listOf("نوبینو", "فیلم", "سریال", "آموزش", "کودک")
                tabs.forEachIndexed { index, tab ->

                    val style = MaterialTheme.typography.nobinoLarge
                    AppBarItem(


                        label = tab,
                        //  style = if (index==1) MaterialTheme.typography.nobinoLarge else MaterialTheme.typography.titleSmall,
                        isSelected = tab == selectedTab,
                       style = if (index == 0) style else MaterialTheme.typography.titleSmall,

                        //isBold = index == 0, // ✅ First tab is bold
                        //fontSize = if (index == 0) 20.sp else 16.sp, // ✅ First tab is larger

                        onClick = {
                            val route = when (tab) {
                                "نوینو" -> Screen.Home.route
                                "فیلم" -> Screen.Movies.route
                                "سریال" -> Screen.Series.route
                                "آموزش" -> Screen.Training.route
                                "کودک" -> Screen.Kids.route
                                else -> Screen.Home.route
                            }
                            // Check if the selected tab is already active









                            if (selectedTab != tab) {
                                selectedTab = tab
                                navController.navigate(route) {
                                    launchSingleTop = true
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    restoreState = true
                                }
                            }
                        }


                        //  restoreState = true


                    )
                }
            }


        },




       /* colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            titleContentColor = MaterialTheme.colorScheme.error




        ),*/


    )


}







@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NobinoTop1(
    navController: NavHostController,
    topAppbarContentColor: Color=Color.Transparent,
    onTabSelected: (String) -> Unit,
    selectedTab: String,
    isKidsPage: Boolean = false

) {
  //  var selectedTab by remember { mutableStateOf("نوینو") }

    //val colors = MaterialTheme.colorScheme // Get the theme colors


    TopAppBar(


        title = {},
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = topAppbarContentColor,
            scrolledContainerColor = Color.Green,
            navigationIconContentColor = Color.Green,
            titleContentColor = Color.Green,
            actionIconContentColor = Color.Green



        )
,


        navigationIcon = { // ✅ Add an icon at the start
            IconButton(onClick = {
                navController.navigate(Screen.Home.route)
            },
                modifier = Modifier.width(90.dp)
                    .padding(start = 15.dp)


                ) {
                Image (
                    painterResource(R.drawable.topbar_logo), // Replace with your desired icon
                    contentDescription = "Menu",
                    Modifier.size(300.dp)
                    //tint = Color.White
                )

            }
        },









        actions = {
            Spacer(modifier = Modifier.width(80.dp)) // ✅ Add spacing to avoid overlap


            LazyRow (
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 40.dp),
                  //  .background(backgroundDark),




                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalAlignment = Alignment.CenterVertically

            )

            {
                val tabs = listOf("فیلم", "سریال", "آموزش", "کودک")
                 items(tabs.size)
                 {
                     index->

                     val style = MaterialTheme.typography.nobinoLarge
                     val kidsStyle = MaterialTheme.typography.nobinoLarge_Kids




                     AppBarItem(

                         isKidsPage = isKidsPage,
                         label = tabs[index],
                         //  style = if (index==1) MaterialTheme.typography.nobinoLarge else MaterialTheme.typography.titleSmall,
                         isSelected = tabs[index] == selectedTab,
                         style =
                             if (index == 0 && !isKidsPage) style
                             else if (isKidsPage) kidsStyle
                             else
                             MaterialTheme.typography.nobinoLarge,

                         //isBold = index == 0, // ✅ First tab is bold
                         //fontSize = if (index == 0) 20.sp else 16.sp, // ✅ First tab is larger

                         onClick = {
                             onTabSelected(tabs[index])

                            /* val route = when (tabs[index]) {

                                 "فیلم" -> Screen.Movies.route
                                 "سریال" -> Screen.Series.route
                                 "آموزش" -> Screen.Training.route
                                 "کودک" -> Screen.Kids.route
                                 else -> Screen.Home.route
                             }
                             // Check if the selected tab is already active

                             if (selectedTab != tabs[index]) {
                                 selectedTab = tabs[index]
                                 navController.navigate(route) {
                                     launchSingleTop = true
                                     popUpTo(navController.graph.findStartDestination().id) {
                                         saveState = true
                                     }
                                     restoreState = true
                                 }
                             }*/
                         }


                         //  restoreState = true


                     )











                 }





                }



        },




        /* colors = TopAppBarDefaults.topAppBarColors(
             containerColor = MaterialTheme.colorScheme.onBackground,
             navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
             titleContentColor = MaterialTheme.colorScheme.error




         ),*/


    )


}



















@Composable
fun AppBarItem(
    label: String,
    isSelected: Boolean,
    style: TextStyle ,
    isKidsPage: Boolean = false
    ,
    onClick: () -> Unit) {
    TextButton(onClick = onClick)
    {

        //style= if (isSelected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall

        Text(
           text = label,
           //color = if (isSelected) Color.White else MaterialTheme.colorScheme.iconColor,

           //style = if (isSelected) MaterialTheme.typography.nobinoLarge else MaterialTheme.typography.titleSmall
            style = if (isKidsPage)
                TextStyle(
                    color = if (isSelected) Color.Black else Color(0x80000000),

                    fontFamily = nobino_vazir_fonts,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                   fontSize =20.sp,



                )
            else
            TextStyle(
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.iconColor,
                fontFamily = nobino_vazir_fonts,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 20.sp,



            )











       )
    }
}



































