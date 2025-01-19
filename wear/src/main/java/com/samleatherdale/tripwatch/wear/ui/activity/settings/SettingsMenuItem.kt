package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController


data class SettingsMenuItem(
    val name: String,
    val icon: ImageVector,
    val clickHandler: () -> Unit
) {
    companion object {
        @Composable
        fun create(
            navController: NavHostController,
            menuNameResource: Int,
            screen: SettingsScreenRoute,
            icon: ImageVector
        ) = SettingsMenuItem(
            name = stringResource(menuNameResource),
            icon = icon,
            clickHandler = { navController.navigate(screen) }
        )

        fun create(
            navController: NavHostController,
            name: String,
            screen: SettingsScreenRoute,
            icon: ImageVector
        ) = SettingsMenuItem(
            name = name,
            icon = icon,
            clickHandler = { navController.navigate(screen) }
        )

        @Composable
        fun create(
            menuNameResource: Int,
            icon: ImageVector,
            clickHandler: () -> Unit,
        ) = SettingsMenuItem(
            name = stringResource(menuNameResource),
            icon = icon,
            clickHandler = clickHandler
        )
    }
}
