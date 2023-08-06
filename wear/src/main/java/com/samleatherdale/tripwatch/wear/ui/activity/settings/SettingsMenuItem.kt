package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController

@Composable
fun createSettingsMenuItem(
    navController: NavHostController,
    menuNameResource: Int,
    screen: SettingsScreenRoute,
    icon: ImageVector
) = SettingsMenuItem(
    name = stringResource(menuNameResource),
    icon = icon,
    clickHandler = { navController.navigate(screen.route) }
)

fun createSettingsMenuItem(
    navController: NavHostController,
    name: String,
    route: String,
    icon: ImageVector
) = SettingsMenuItem(
    name = name,
    icon = icon,
    clickHandler = { navController.navigate(route) }
)

data class SettingsMenuItem(val name: String, val icon: ImageVector, val clickHandler: () -> Unit)