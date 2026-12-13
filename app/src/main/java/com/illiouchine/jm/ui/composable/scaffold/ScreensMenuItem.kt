package com.illiouchine.jm.ui.composable.scaffold

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.illiouchine.jm.R
import com.illiouchine.jm.ui.composable.scaffold.ScreensMenuItem.About
import com.illiouchine.jm.ui.navigator.Screens

enum class ScreensMenuItem(
    val screen: Screens,
    val resId: Int,
    val icon: ImageVector,
) {
    Home(screen = Screens.Home, resId = R.string.menu_home, icon = Icons.Default.Home),
    Settings(screen = Screens.Settings, resId = R.string.menu_settings, icon = Icons.Default.Settings),
    About(screen = Screens.About, resId = R.string.menu_about, icon = Icons.Default.Info)
}

fun Screens.toScreensMenuItem(): ScreensMenuItem {
    return when (this) {
        Screens.Home -> ScreensMenuItem.Home
        Screens.Settings -> ScreensMenuItem.Settings
        Screens.About -> About
        else -> ScreensMenuItem.Home
    }
}

fun ScreensMenuItem.toScreen(): Screens {
    return this.screen
}
