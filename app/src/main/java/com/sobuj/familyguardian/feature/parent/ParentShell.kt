package com.sobuj.familyguardian.feature.parent

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.navigation.compose.composable
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.feature.common.PlannedFeatureScreen
import com.sobuj.familyguardian.feature.settings.SettingsScreen
import com.sobuj.familyguardian.ui.navigation.TopLevelDestination
import com.sobuj.familyguardian.ui.navigation.TopLevelScaffold

object ParentRoutes {
    const val HOME = "parent/home"
    const val MAP = "parent/map"
    const val CONTROLS = "parent/controls"
    const val ALERTS = "parent/alerts"
    const val SETTINGS = "parent/settings"
}

private val parentDestinations = listOf(
    TopLevelDestination(ParentRoutes.HOME, R.string.nav_home, Icons.Filled.Home),
    TopLevelDestination(ParentRoutes.MAP, R.string.nav_map, Icons.Filled.Place),
    TopLevelDestination(ParentRoutes.CONTROLS, R.string.nav_controls, Icons.Filled.Lock),
    TopLevelDestination(ParentRoutes.ALERTS, R.string.nav_alerts, Icons.Filled.Notifications),
    TopLevelDestination(ParentRoutes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings),
)

@Composable
fun ParentShell(onExitPreview: () -> Unit) {
    TopLevelScaffold(destinations = parentDestinations) {
        composable(ParentRoutes.HOME) { ParentHomeScreen() }
        composable(ParentRoutes.MAP) {
            PlannedFeatureScreen(
                titleRes = R.string.feature_live_map,
                bodyRes = R.string.planned_map_body,
                phase = 3,
            )
        }
        composable(ParentRoutes.CONTROLS) {
            PlannedFeatureScreen(
                titleRes = R.string.feature_controls,
                bodyRes = R.string.planned_controls_body,
                phase = 5,
            )
        }
        composable(ParentRoutes.ALERTS) {
            PlannedFeatureScreen(
                titleRes = R.string.nav_alerts,
                bodyRes = R.string.planned_alerts_body,
                phase = 4,
            )
        }
        composable(ParentRoutes.SETTINGS) { SettingsScreen(onExitPreview = onExitPreview) }
    }
}
