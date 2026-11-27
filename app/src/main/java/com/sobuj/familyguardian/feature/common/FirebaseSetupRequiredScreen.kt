package com.sobuj.familyguardian.feature.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.ScreenHeader
import com.sobuj.familyguardian.core.designsystem.component.StatusCard
import com.sobuj.familyguardian.core.designsystem.component.StatusTone

/** Shown when the APK was built without google-services.json. Honest, and keeps 999 reachable. */
@Composable
fun FirebaseSetupRequiredScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.app_tagline),
        )
        StatusCard(
            title = stringResource(R.string.firebase_missing_title),
            body = stringResource(R.string.firebase_missing_body),
            tone = StatusTone.WARNING,
        )
        EmergencyCallButton()
    }
}
