import com.android.build.api.dsl.LintOptions
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    alias(libs.plugins.kotlinAndroidKsp)
    alias(libs.plugins.hiltAndroid)



}


val properties = Properties()
 properties.load(project.rootProject.file("local.properties").inputStream())






android {
    namespace = "com.smcdeveloper.nobinoapp"
    compileSdk = 35

    lint {
        // Disables the specific 'NullSafeMutableLiveData' check
        disable.add("NullSafeMutableLiveData")


        // You can disable multiple checks by providing a list
        // disable "OldTargetApi", "UnusedResources"

        // Other common options:
        // abortOnError false // Don't stop the build on lint errors
        // checkReleaseBuilds false // Skip lint for release builds
    }



    defaultConfig {
        applicationId = "com.smcdeveloper.nobinoapp"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField(
            type = "String",
            name = "NOBINO_CLIENT_SECRET_KEY",
            value = properties.getProperty("NOBINO_CLIENT_SECRET_KEY") ?: "\"default_value\""


        )




    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        android.buildFeatures.buildConfig= true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.constraintlayout.compose)

    //Retrofit For Remote Api Call


    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.intercepter)

    //ButtomNavigation

    implementation(libs.androidx.navigation.compose)

    implementation (libs.androidx.material.icons.extended)

    





   // Hilt Di

    implementation(libs.hilt.android)
    implementation(libs.androidx.paging.common.android)
    implementation(libs.androidx.espresso.core)
    implementation(libs.androidx.compose.material3)
    // implementation(libs.androidx.media3.common.ktx)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navcompose)








    // Data Store
    implementation(libs.data.store)

    // Coil Image Library
   // implementation(libs.coile.image)
    implementation(libs.coil.network.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)


// Slider With View Pager
    implementation(libs.accompanist.pager)
    implementation(libs.accompanist.pager.indicators)

// Ui Controller

    implementation ("com.google.accompanist:accompanist-systemuicontroller:0.30.1")


// Pagination 3

    implementation (libs.androidx.paging.compose)

    // Timber for logging
    implementation(libs.timber)



    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
  //  debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.kotlinx.coroutines.test)



    // ExoPlayer

    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.exoplayer.hls)


    implementation (libs.androidx.media3.exoplayer.ima)





    // Animation

    //animation
    implementation (libs.lottie.compose)
    implementation ("com.github.SmartToolFactory:Compose-AnimatedList:0.6.1")


    //swipe refresh
    implementation(libs.accompanist.swiperefresh)

   // implementation(libs.androidx.material3.carousel) // Or the latest stable version









}