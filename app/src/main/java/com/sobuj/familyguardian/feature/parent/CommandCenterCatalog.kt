package com.sobuj.familyguardian.feature.parent

import androidx.annotation.StringRes
import com.sobuj.familyguardian.R

data class PlannedFeature(
    val id: String,
    @StringRes val titleRes: Int,
    val phase: Int,
)

/** Command center tiles and the roadmap phase in which each becomes real. */
object CommandCenterCatalog {
    val items: List<PlannedFeature> = listOf(
        PlannedFeature("live_map", R.string.feature_live_map, phase = 3),
        PlannedFeature("safe_zones", R.string.feature_safe_zones, phase = 4),
        PlannedFeature("controls", R.string.feature_controls, phase = 5),
        PlannedFeature("screen_time", R.string.feature_screen_time, phase = 5),
        PlannedFeature("bedtime", R.string.feature_bedtime, phase = 5),
        PlannedFeature("automation", R.string.feature_automation, phase = 6),
        PlannedFeature("emergency", R.string.feature_emergency, phase = 7),
        PlannedFeature("security", R.string.feature_security, phase = 8),
        PlannedFeature("reports", R.string.feature_reports, phase = 9),
    )
}
