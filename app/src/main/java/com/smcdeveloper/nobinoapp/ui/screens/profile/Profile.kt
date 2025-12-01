package com.smcdeveloper.nobinoapp.ui.screens.profile


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Scaffold
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import coil3.util.DebugLogger
import coil3.util.Logger
import com.smcdeveloper.nobinoapp.R
import com.smcdeveloper.nobinoapp.data.model.profile.ActiveUserProfile
import com.smcdeveloper.nobinoapp.data.remote.NetworkResult
import com.smcdeveloper.nobinoapp.navigation.Screen
import com.smcdeveloper.nobinoapp.ui.theme.ageSelectedButton
import com.smcdeveloper.nobinoapp.ui.theme.divider
import com.smcdeveloper.nobinoapp.ui.theme.filterBackGround
import com.smcdeveloper.nobinoapp.ui.theme.nobinoLarge
import com.smcdeveloper.nobinoapp.ui.theme.nobinoMedium
import com.smcdeveloper.nobinoapp.ui.theme.nobinoMediumLight
import com.smcdeveloper.nobinoapp.ui.theme.nobinoMediumLightWithColor
import com.smcdeveloper.nobinoapp.ui.theme.roundedShape
import com.smcdeveloper.nobinoapp.util.Constants.DEFAULT_REQUEST_ID
import com.smcdeveloper.nobinoapp.viewmodel.DataStoreViewModel
import com.smcdeveloper.nobinoapp.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavHostController,
    profileViewModel: ProfileViewModel ,
    dataStore: DataStoreViewModel
  //  loginViewModel: LoginViewModel


) {








    //profileViewModel.updateState(ProfileScreenState.LOGIN_STATE)
    ProfilePage(
        navController = navController,
        dataStore = dataStore,
        viewModel = profileViewModel,
       // loginViewModel = loginViewModel
    )



    fun test(): Boolean {
        return false

    }









    Box(
        contentAlignment = Alignment.CenterStart


    )
    {


    }


}


@Composable
fun GetProfileId(
    profileViewModel: ProfileViewModel, context: Context,
    dataStore: DataStoreViewModel
)
{
   // val scope = rememberCoroutineScope()

    profileViewModel.fetchUserProfile("")

   LaunchedEffect(Unit) {

       profileViewModel.userProfile.collect { profileResponse ->

           if (profileResponse is NetworkResult.Success) {


               val profileId =
                   profileResponse.data?.profileData?.activeProfile?.id
               if (profileId != null && profileId != 1) {
                   // STEP 3a: Save the Profile ID
                   dataStore.saveUserProfileIdFlow(profileId)

                   // STEP 4: EVERYTHING IS SAVED. NOW, AND ONLY NOW, NAVIGATE.
                   // The timer's job is done. It's okay that its scope is cancelled now.
                   /* navController.navigate(Screen.Profile.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }*/

                   return@collect // Stop collecting after successful navigation
               } else {
                   Toast.makeText(
                       context,
                       "Login successful, but no active profile found.",
                       Toast.LENGTH_LONG
                   ).show()
                   return@collect

               }
           }
           else if (profileResponse is NetworkResult.Error) {
               Toast.makeText(
                   context,
                   "Login successful, but could not load profile data.",
                   Toast.LENGTH_LONG
               ).show()
               return@collect

           }

       }

   }





















}






















@Composable
fun Profile1() {
}

@Composable
fun ProfilePage2() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Profile Picture
        Image(
            painter = painterResource(id = R.drawable.profile_image),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(2.dp, Color.Gray, CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Name
        Text(
            text = "John Doe",
            style = MaterialTheme.typography.nobinoLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )

        // Bio/Description
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Android Developer | Tech Enthusiast | Open Source Contributor",
            style = MaterialTheme.typography.nobinoLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = { /* Follow Action */ }) {
                Text("Follow")
            }
            OutlinedButton(onClick = { /* Message Action */ }) {
                Text("Message")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Details List
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfileDetailItem(icon = Icons.Default.LocationOn, detail = "San Francisco, CA")
            ProfileDetailItem(icon = Icons.Default.Face, detail = "Works at Google")
            ProfileDetailItem(icon = Icons.Default.Email, detail = "johndoe@example.com")
        }
    }
}


@Composable
fun ProfileDetailItem(icon: ImageVector, detail: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.Gray)
        Text(
            text = detail,
            style = MaterialTheme.typography.nobinoMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilePagePreview() {
    // ProfilePage()
}

@Composable
fun ProfilePage(
    navController: NavHostController,
    viewModel: ProfileViewModel,
    dataStore: DataStoreViewModel,
    //loginViewModel: LoginViewModel


) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val isUserLoggedIn by dataStore.userLoginStatusFlow.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
   // val currentProfileId by dataStore.userProfileIdFlow.collectAsState()



    // 2. Trigger data fetch every time the screen comes to the foreground
    LaunchedEffect(lifecycleOwner.lifecycle) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.getUserProfile()
            viewModel.getGetCurrentProfileId()





            // dataStore.getUserCurrentProfileId()
           // dataStore.getUserCurrentProfileId()

        }
    }


    if(uiState.activeProfileId==1 && isUserLoggedIn )
    {
        GetProfileId(viewModel, context = LocalContext.current, dataStore)


    }



















    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.filterBackGround)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    )


    {
        ProfileSection(
            uiState =  uiState,
            onProfileClick = viewModel::selectProfileId,
            onAgeSelected =   viewModel::updateProfileAgeSelection,
            onDeleteProfileClick = viewModel::deleteCurrentUserProfile,
            navController=navController,
            viewModel = viewModel,







           // loginViewModel = loginViewModel,
           // isUserLoggedIn = isUserLoggedIn,
            dataStore = dataStore,

          //  currentProfileId = uiState.activeProfileId

        )

        HorizontalDivider(color = Color.Gray, thickness = 1.dp)
        ProfileScreen1(
            navController = navController,
            dataStore = dataStore,
          //  loginViewModel = loginViewModel,
            profileViewModel = viewModel,
            onLogoutClick =  viewModel::exitUserProfile,
            state = uiState,
            isUserLoggedIn = isUserLoggedIn


        )
    }
}

@SuppressLint("UnrememberedMutableState")
@Composable
fun ProfileSection(


    uiState: ProfileUiState,
    onProfileClick: (Int) -> Unit,
    onAgeSelected: (String) -> Unit,

    onDeleteProfileClick: (Int) -> Unit,

    navController: NavHostController,
    viewModel: ProfileViewModel,
    //loginViewModel: LoginViewModel,
    //isUserLoggedIn: Boolean,
   // currentProfileId: Int,
    dataStore: DataStoreViewModel

)
{




    var enableAddNewProfile = mutableStateOf(false)
    var showDialog by remember { mutableStateOf(false) }
    var isProfileActive by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var selectedActiveIndex by remember { mutableIntStateOf(-1) }
  //  val datastore: DataStoreViewModel = hiltViewModel()

  val isUserLoggedIn by dataStore.userLoginStatusFlow.collectAsState()
  val currentProfileId by dataStore.userProfileIdFlow.collectAsState()




    //val profile by viewModel.activeUserProfile.collectAsState()
  //  var profileData: List<ActiveUserProfile> = emptyList()
   // val loginstate = loginViewModel.isUserLogin.collectAsState()
    val coroutineScope = rememberCoroutineScope()
  //  val currentProfileId by datastore.userProfileIdFlow.collectAsState()


    Log.d("active_profile", "currentProfileId: $currentProfileId")

   /* LaunchedEffect(currentProfileId) {

        //viewModel.getUserProfile()



    }*/







  /*  when (profile) {
        is NetworkResult.Success -> {
            profileData = profile.data!!
            profileData.filter {
                it.isMain


            }.map {


            }
          *//*  if (profileData.size < 3)
                enableAddNewProfile.value = true*//*
            if(uiState.enableAddNewProfile)
                enableAddNewProfile.value = true


            Log.d("active_profile", profileData.toString())
            Log.d("active_profile", "name is ${profileData[0].image.toString()}")
            Log.d("active_profile", loginstate.value.toString())
            Log.d("active_profile", USER_LOGIN_STATUS.toString())


        }

        is NetworkResult.Loading -> {


        }

        is NetworkResult.Error -> {


        }


    }*/






    var profileData: List<ActiveUserProfile> =uiState.profileList
    if(uiState.enableAddNewProfile)
        enableAddNewProfile.value = true



    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    )
    {

        // Existing Profiles
        Row(verticalAlignment = Alignment.CenterVertically) {

            if (isUserLoggedIn) {
                if (showDialog)
                    ShowActiveProfileDialog(
                        index = selectedIndex,
                        onDismissRequest = {
                            showDialog = false

                        },
                        onActiveClick = {

                            Log.d("active_profile", "onActiveClick: ......")
                            Log.d("active_profile", "onActiveClick: ......${profileData[selectedIndex].toString()}")
                            
                            val currentId = profileData[selectedIndex].id
                            val selectedAge = profileData[selectedIndex].ageRange
                            Log.d("active_profile", "selectedAge: $selectedAge")
                            onAgeSelected(selectedAge)
                            onProfileClick(currentId)

                            Log.d("active_profile", "onActiveClick: $currentId")

                            coroutineScope.launch {

                                viewModel.activeProfileFlow("", currentId).collect {
                                    it

                                    when (it) {
                                        is NetworkResult.Error -> {
                                            Log.d(
                                                "active_profile",
                                                "onActiveClick Error: ${it.message}"
                                            )
                                        }

                                        is NetworkResult.Loading -> {
                                            Log.d("active_profile", "onActiveClick Loading")

                                        }

                                        is NetworkResult.Success -> {
                                            Log.d(
                                                "active_profile",
                                                "onActiveClick profile id: ${it.data?.profileId}"
                                            )
                                            Log.d(
                                                "active_profile",
                                                "onActiveClick request id: ${it.data?.requestId}"
                                            )
                                            val requestId = it.data?.requestId
                                            requestId.let { requestIdResult ->

                                                if (requestIdResult != DEFAULT_REQUEST_ID)
                                                    navController.navigate("${Screen.OtpValidation.route}/Activation/${requestIdResult.toString()}?profileId=${it.data?.profileId.toString()}")
                                                else {


                                                  //  datastore.saveUserProfileIdKey(it.data?.profileId!!.toInt())
                                                    dataStore.saveUserProfileIdFlow(it.data?.profileId!!.toInt())



                                                    Log.d(
                                                        "active_profile",
                                                        " else onActiveClick profile id: ${it.data.profileId}"
                                                    )

                                                }

                                            }


                                        }
                                    }


                                    /* if(it.data?.requestId!=DEFAULT_REQUEST_ID)
                                     {

                                         navController.navigate("${Screen.OtpValidation.route}/Activation/${requestId}")








                                     }*/


                                }


                            }


                        },




                        onDeleteClick = {
                            val currentId = profileData[selectedIndex].id
                            viewModel.deleteCurrentUserProfile(currentId)
                            //  viewModel.getUserProfile()
                            onDeleteProfileClick(currentId)


                            Log.d("active_profile", "onActiveClick: $currentId")
                        },

                        onProfileClick = {


                            Log.d("active_profile", "onProfileClick: $it")
                            selectedActiveIndex = it
                            // viewModel.


                        }


                    )


                profileData.forEachIndexed { index, activeUserProfile ->


                }

                uiState.profileList.forEachIndexed { index, activeUserProfile ->
                    Log.d("active_profileid", "ProfileAvatar: ${profileData[index].id}")
                    Log.d("active_profileid", "ProfileAvatar: $currentProfileId")
                    Log.d("active_profileid", "ProfileAvatar: ${uiState.activeProfileId}")


                    ProfileAvatar(

                        name = activeUserProfile.name.toString(),
                        image = if (profileData[index].image.isNullOrBlank()) "default" else profileData[index].image.toString(),
                        //  isActiveProfile = profileData[index].id == currentProfileId?.toInt(),
                        // isActiveProfile = uiState.activeProfileId == currentProfileId?.toInt(),

                        isActiveProfile = profileData[index].id == currentProfileId,
                        //activeUserProfile.isMain,
                        onProfileClick = {
                            showDialog = true
                            selectedIndex = index


                        }
                    )


                }


                /********/

                /* if (profileData.size == 3) {


                     ProfileAvatar(
                         name = "mainAccount",
                         image = if (profileData[0].image.isNullOrBlank()) "default" else profileData[0].image.toString() ,
                         isActiveProfile = isProfileActive,



                     )
                     {



                         showDialog=true


                     }



                     ProfileAvatar(name = "18+ years",
                         image =  if(profileData[2].image.isEmpty())"default" else profileData[2].image.toString(),
                                 isActiveProfile = isProfileActive,
                     )


                     {
                         showDialog=true

                     }

                     Spacer(modifier = Modifier.width(16.dp))


                     ProfileAvatar(name = "3-10 years",
                         image = profileData[2].image,
                                 isActiveProfile = isProfileActive,
                     )
                     {
                         showDialog=true


                     }


                 }
                 else if (profileData.size == 2) {
                     enableAddNewProfile.value = true

                     ProfileAvatar(name = "mainAccount",
                         image = profileData[0].image ?: "test",
                         isActiveProfile = isProfileActive,
                     )
                     {
                         showDialog=true

                     }



                     ProfileAvatar(name = "18+ years",
                         image = profileData[1].image,
                         isActiveProfile = isProfileActive,
                         )
                     {
                         showDialog=true

                     }


                 } else {
                     enableAddNewProfile.value = true
                     ProfileAvatar(name = "mainAccount",
                         image ="default",
                         isActiveProfile = isProfileActive,

                         )
                     {
                         showDialog=true

                     }
                 }*/

            }


        }

        // Add New Profile

        if (enableAddNewProfile.value) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { /* Handle click */ }
            ) {


                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color.Transparent, shape = CircleShape),
                    contentAlignment = Alignment.Center
                )


                {
                    Image(
                        painterResource(R.drawable.add_member), "",
                        Modifier
                            .clip(CircleShape)
                            .size(56.dp)
                            .clickable {

                                navController.navigate(Screen.NewMember.route)


                            }


                    )

                    Text("+", style = TextStyle(fontSize = 24.sp, color = Color.White))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("New Account", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ProfileAvatar2(name: String, image: String?, onProfileClick: () -> Unit) {


    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(80.dp),
            //  .background(Color.LightGray, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {


            Canvas(modifier = Modifier.size(150.dp)) {


                val colors = listOf(Color.Red, Color.Red, Color.Red, Color.Blue, Color.Red)
                val colors1 = listOf(Color.Red, Color.Black, Color.Red)


                val brush = Brush.linearGradient(colors1)
                drawRect(
                    brush = brush,
                    topLeft = Offset(0f, 0f),
                    //  size= Size(400f, 400f),
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
            }


            // Placeholder for Avatar Image
            if (image!!.isBlank() || image.isEmpty())


                Image(
                    painter = painterResource(id = android.R.drawable.ic_menu_gallery),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
            else {

                SvgImage(image, false)
                {


                }


            }


        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(name, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowActiveProfileDialog(
    index: Int = 0,
    onDismissRequest: () -> Unit,
    onActiveClick: () -> Unit,

    onProfileClick: (Int) -> Unit,
    onDeleteClick: () -> Unit,

    )


     {

    Log.d("active_profile", "ShowActiveProfileDialog")

    BasicAlertDialog(
        onDismissRequest = {

            onDismissRequest()


        },
        properties = DialogProperties(),

        )
    {
        Box(
            modifier = Modifier
                .wrapContentSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center

        )


        {


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,



                )



            {

                Image(
                    painter = painterResource(id = R.drawable.exit_icon),
                    modifier = Modifier.size(78.dp),
                    contentDescription = ""

                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "مدیریت حساب کاربر",
                    style = MaterialTheme.typography.nobinoMediumLightWithColor,
                    textAlign = TextAlign.Center,


                    )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                      horizontalArrangement = Arrangement.spacedBy(8.dp)

                )
                {


                    Button(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.roundedShape.large,




                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red,
                            contentColor = Color.White
                        ),
                        onClick = {


                            onDismissRequest()
                            onActiveClick()
                            onProfileClick(index)


                        },

                        ) {
                        Text("فعال کردن")

                        Spacer(modifier = Modifier.width(8.dp))


                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        border =( BorderStroke(1.dp, Color.Red)),

                        colors = ButtonDefaults.buttonColors(
                            // containerColor = Color.Red,
                            contentColor = Color.Red
                        ),
                        onClick = {
                            onDismissRequest()
                            onDeleteClick()


                        }

                    ) {
                        Text("حذف این حساب")


                    }
                }

            }


        }


    }


}


@Composable
fun ProfileAvatar(

    name: String,
    image: String,
    isActiveProfile: Boolean = false,
    onProfileClick: () -> Unit,



    ) {


    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(Color.Black, shape = CircleShape)
                .border(if (isActiveProfile) BorderStroke(width =  1.dp,
                    color =  Color.Red,) else BorderStroke(0.dp, Color.Transparent), shape = CircleShape)

                .clickable { onProfileClick() },
            contentAlignment = Alignment.Center

        )

        {


            // Placeholder for Avatar Image
            if (image == "default")


                Image(
                    painter = painterResource(id = R.drawable.mian_profile_image1),
                    contentDescription = null,
                    modifier = Modifier,
                       // .fillMaxSize()
                       /* .border(
                            border = if (isActiveProfile) BorderStroke(
                               width =  3.dp,
                               color =  Color.Red,

                            )

                            else BorderStroke(0.dp, Color.Transparent),
                            shape = CircleShape


                        ),*/
                    contentScale = ContentScale.Crop


                )
            else {

                SvgImage(image, isActiveProfile)
                {

                    onProfileClick()


                }


            }


        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(name, fontSize = 12.sp)
    }
}


@Composable
fun SvgImage(
    base64Svg: String, isSelected: Boolean = false,

    onClick: () -> Unit


) {
    val context = LocalContext.current


// Use Coil to load the byte array into the ImageView


    // Create an ImageLoader with SVG support using Coil 3
    val imageLoader = ImageLoader.Builder(context)
        .components {
            add(SvgDecoder.Factory())
        }.logger(DebugLogger(Logger.Level.Debug))
        .build()


    // Construct a valid Data URI for the SVG


    val imageByteArray = Base64.decode(base64Svg, Base64.DEFAULT)


    // Build the ImageRequest
    val imageRequest = ImageRequest.Builder(context)

        .data(imageByteArray)
        .crossfade(true)
        .build()

    Box(
        Modifier
            .clip(CircleShape)
           /* .border(
                if (isSelected) BorderStroke(
                    0.dp, Color.Red)
                else BorderStroke(
                    0.dp,
                    Color.Blue
                ), CircleShape
            )*/


    )
    {

        AsyncImage(
            model = imageRequest,
            contentDescription = "SVG Image",
            modifier =

                //.border(width = 5.dp, shape = RectangleShape, color = if(isSelected) Color.Red else Color.Gray)
                Modifier
                    .size(64.dp)
                   /* .border(
                        if (isSelected) BorderStroke(2.dp, Color.Red) else BorderStroke(
                            0.dp,
                            Color.Blue
                        ),
                    )*/

                    .clickable(onClick = onClick),

            // clipToBounds = true,
            contentScale = ContentScale.FillBounds,


            imageLoader = imageLoader
        )


    }


}


fun openUrl(context: Context, url: String) {

    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    context.startActivity(intent)








}






@Composable
fun MenuOptions() {
    val options = listOf(
        "Edit Profile" to android.R.drawable.ic_menu_edit,
        "Subscription" to android.R.drawable.ic_menu_manage,
        "Payment History" to android.R.drawable.ic_menu_view,
        "FAQs" to android.R.drawable.ic_menu_help,
        "Terms & Conditions" to android.R.drawable.ic_menu_info_details,
        "Contact Us" to android.R.drawable.ic_menu_call,
        "Logout" to android.R.drawable.ic_menu_close_clear_cancel
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        options.forEach { (label, icon) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { /* Handle click */ }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color.White
                )
                Spacer(
                    modifier = Modifier.width(16.dp)

                )
                Text(label, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}


@Composable
fun ProfileItem1(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 16.dp),
            fontSize = 18.sp,
            color = Color.White
        )
    }
}


@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun ProfileScreen1(
    navController: NavController,
    dataStore: DataStoreViewModel,
   // loginViewModel: LoginViewModel,
    profileViewModel: ProfileViewModel,
    onLogoutClick: () -> Unit,
    isUserLoggedIn: Boolean ,
    state:ProfileUiState


) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showExitDialog by remember { mutableStateOf(false) }

    val profileItems = mapOf(
        stringResource(id = R.string.edit_profile) to Screen.EditProfile,
        stringResource(id = R.string.buy_subscription) to Screen.BuySubscription,
        stringResource(id = R.string.payment_history) to Screen.PaymentHistory,
        stringResource(id = R.string.faq) to Screen.FAQ,
        stringResource(id = R.string.terms_conditions) to Screen.TermsAndConditions,
        stringResource(id = R.string.contact_us) to Screen.ContactUs,

        )

    LaunchedEffect(Unit) {

        profileViewModel.message.collect {
            snackbarHostState.showSnackbar(it.toString())


        }
    }


    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        backgroundColor = MaterialTheme.colorScheme.filterBackGround


    ) {

        if (showExitDialog) {

            ShowExitDialog(
                onExitClick = {
                    onLogoutClick()
                    dataStore.logout()
                   // dataStore.saveUserToken("")
                  // dataStore.saveUserTokenFlow("")
                   // dataStore.saveUserFirstName("")
                  //  dataStore.saveUserPhone("")
                 //   dataStore.saveUserLastName("")
                  //  dataStore.saveUserLoginStatus(false)
                //    dataStore.saveUserLoginStatusFlow(false)

                   // dataStore.saveUserProfileIdKey(1)
                 //   dataStore.saveUserProfileIdFlow(1)

                   // loginViewModel.updateLoging(false)





                    showExitDialog = false
                },
                onCancelClick = {
                    showExitDialog = false


                }


            )
        }



        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        )


        {


            item {


                ProfileItem2(
                    title = if (state.isProfileEnabled) stringResource(R.string.edit_profile) else "ورود/ثبت نام",
                    icon = painterResource(R.drawable.edit_profile)


                )
                {
                    if (isUserLoggedIn) {
                        navController.navigate(Screen.EditProfile.route)
                        {
                            launchSingleTop = true
                        }
                    } else {

                        navController.navigate(Screen.SignUp.route)


                        /*  coroutineScope.launch {
                              snackbarHostState.showSnackbar("ابتدا وارد شوید")

                          }*/


                    }


                }

            }



            item {


                ProfileItem2(
                    title = stringResource(R.string.buy_subscription),
                    icon = painterResource(R.drawable.buy_subscription)


                )
                {
                    navController.navigate(Screen.BuySubscription.route)
                    {
                        launchSingleTop = true
                    }


                }

            }
            item {


                ProfileItem2(
                    title = stringResource(R.string.payment_history),
                    icon = painterResource(R.drawable.payment_history)


                )
                {
                    navController.navigate(Screen.PaymentHistory.route)
                    {
                        launchSingleTop = true
                    }


                }

            }

            item {


                ProfileItem2(
                    title = stringResource(R.string.faq),
                    icon = painterResource(R.drawable.faq)


                )
                {
                    navController.navigate(Screen.FAQ.route)
                    {
                        launchSingleTop = true
                    }


                }

            }

            item {


                ProfileItem2  (

                    title = stringResource(R.string.terms_conditions),
                    icon = painterResource(R.drawable.terms)


                )
                {

                   openUrl(context = context, url = "https://nobino.ir/terms")




                }

            }

            item {




            }


            item {


                ProfileItem2(
                    title = stringResource(R.string.contact_us),
                    icon = painterResource(R.drawable.contact_us)


                )
                {
                    openUrl(context = context, url = "https://nobino.ir/terms#contactUs")



                }

            }


































            item {


                if (state.isProfileEnabled)
                    ProfileItem(stringResource(id = R.string.logout))
                    {
                        showExitDialog = true


                    }


            }
        }


    }


}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowExitDialog(
    onExitClick: () -> Unit,
    onCancelClick: () -> Unit,


    ) {
    BasicAlertDialog(

        onDismissRequest = {
            onCancelClick()


        },
        properties = DialogProperties(),
        content = {

            Box(
                modifier = Modifier
                    .height(273.dp)
                   // .wrapContentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.ageSelectedButton)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center


            )


            {


                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,



                ) {

                    Image(
                        painter = painterResource(id = R.drawable.exit_icon),
                        modifier = Modifier.size(78.dp),
                        contentDescription = ""
                    )
                    Text(
                        "آیا مطمئن هستید که می\u200Cخواهید خارج شوید؟",
                        style = MaterialTheme.typography.nobinoMediumLightWithColor,
                        textAlign = TextAlign.Center,


                        )
                    Spacer(Modifier.height(16.dp))

                    Row(
                      //  horizontalArrangement = Arrangement.spacedBy(8.dp)

                    )
                    {
                        Button(
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.roundedShape.large,




                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red,
                                contentColor = Color.White
                            ),
                            onClick = { onExitClick() }) {

                            Text("تائید")


                        }
                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            modifier = Modifier.weight(1f),
                            border =( BorderStroke(1.dp, Color.Red)),

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.Red
                            ),
                            onClick = { onCancelClick() }) {
                            Text("انصراف")


                        }


                    }


                }


            }


        }


    )


}


@Composable
fun ProfileItem(title: String, onClick: () -> Unit) {


    Column(

    ) {

        //   Icon(icon,"")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clickable { onClick() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween

        )

        {
            Text(
                text = title,
                style = MaterialTheme.typography.nobinoMediumLight,


                modifier = Modifier.padding(start = 16.dp),
                fontSize = 18.sp,
                //color = Color.White
            )

        }


    }

}


@Composable
fun ProfileItem2(

    title: String,
    icon: Painter,
    onClick: () -> Unit,


) {

  // val context = LocalContext.current



    Column(

    ) {


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clickable { onClick() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween

        )


        {

            Row()
            {

                Icon(
                    icon, "",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)


                )


                Text(
                    text = title,
                    style = MaterialTheme.typography.nobinoMediumLight,


                    modifier = Modifier.padding(start = 16.dp),
                    fontSize = 18.sp,
                    //color = Color.White
                )


            }




            Icon(
                painterResource(R.drawable.left),


                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(32.dp),


                contentDescription = ""
            )


        }

        Spacer(
            Modifier
                .height(1.dp)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.divider)

        )


    }

}


@Composable
fun ProfileItemWithContext(
   // url: String,
    title: String,
    icon: Painter,
    onClick: () -> Unit,


    ) {

   //  val context = LocalContext.current



    Column(

    ) {


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clickable { onClick() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween

        )


        {

            Row()
            {

                Icon(
                    icon, "",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)


                )


                Text(
                    text = title,
                    style = MaterialTheme.typography.nobinoMediumLight,


                    modifier = Modifier.padding(start = 16.dp),
                    fontSize = 18.sp,
                    //color = Color.White
                )


            }




            Icon(
                painterResource(R.drawable.left),


                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(32.dp),


                contentDescription = ""
            )


        }

        Spacer(
            Modifier
                .height(1.dp)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.divider)

        )


    }

}





data class ProfileItemData(val titleResId: Int, val icon: ImageVector, val screen: Screen)
