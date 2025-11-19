package com.smcdeveloper.nobinoapp.navigation


import android.graphics.drawable.Icon

import androidx.compose.ui.graphics.painter.Painter

data class BottomNavItem(

    val name : String,
    val route : String,
    val selectedIcon : Painter,
    val deSelectedIcon : Painter,
    val navDotIcon: Painter






)
