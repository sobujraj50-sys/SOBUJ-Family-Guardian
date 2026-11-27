package com.sobuj.familyguardian.feature.member

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.navigation.compose.composable
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.feature.common.PlannedFeatureScreen
import com.sobuj.familyguardian.feature.settings.SettingsScreen
import com.sobuj.familyguardian.ui.navigation.TopLevelDestination
import com.sobuj.familyguardian.ui.navigation.TopLevelScaffold
import com.sobuj.familyguardian.ui.navigation.navigateToTopLevel

object MemberRoutes {
    const val HOME = "member/home"
    const val SAFETY = "member/safety"
    const val SCHEDULE = "member/schedule"
    const val SOS = "member/sos"
    const val PROFILE = "member/profile"
}

private val memberDestinations = listOf(
    TopLevelDestination(MemberRoutes.HOME, R.string.nav_home, Icons.Filled.Home),
    TopLevelDestination(MemberRoutes.SAFETY, R.string.nav_safety, Icons.Filled.CheckCircle),
    TopLevelDestination(MemberRoutes.SCHEDULE, R.string.nav_schedule, Icons.Filled.DateRange),
    TopLevelDestination(MemberRoutes.SOS, R.string.nav_sos, Icons.Filled.Warning),
    TopLevelDestination(MemberRoutes.PROFILE, R.string.nav_profile, Icons.Filled.Person),
)

@Composable
fun MemberShell(onExitPreview: () -> Unit) {
    TopLevelScaffold(destinations = memberDestinations) { navController ->
        composable(MemberRoutes.HOME) {
            MemberHomeScreen(onOpenSos = { navController.navigateToTopLevel(MemberRoutes.SOS) })
        }
        composable(MemberRoutes.SAFETY) {
            PlannedFeatureScreen(
                titleRes = R.string.nav_safety,
                bodyRes = R.string.planned_safety_body,
                phase = 7,
            )
        }
        composable(MemberRoutes.SCHEDULE) {
            PlannedFeatureScreen(
                titleRes = R.string.nav_schedule,
                bodyRes = R.string.planned_schedule_body,
                phase = 9,
            )
        }
        composable(MemberRoutes.SOS) { SosScreen() }
        composable(MemberRoutes.PROFILE) { SettingsScreen(onExitPreview = onExitPreview) }
    }
}
