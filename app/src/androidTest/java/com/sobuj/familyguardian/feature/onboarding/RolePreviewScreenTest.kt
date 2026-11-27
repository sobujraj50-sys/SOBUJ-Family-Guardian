package com.sobuj.familyguardian.feature.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.theme.FamilyGuardianTheme
import com.sobuj.familyguardian.core.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RolePreviewScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun string(id: Int) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    @Test
    fun tappingGuardian_reportsGuardianRole() {
        var selected: UserRole? = null
        composeRule.setContent {
            FamilyGuardianTheme { RolePreviewScreen(onRoleSelected = { selected = it }) }
        }

        composeRule.onNodeWithText(string(R.string.role_guardian)).performClick()

        assertEquals(UserRole.GUARDIAN, selected)
    }

    @Test
    fun tappingFamilyMember_reportsMemberRole() {
        var selected: UserRole? = null
        composeRule.setContent {
            FamilyGuardianTheme { RolePreviewScreen(onRoleSelected = { selected = it }) }
        }

        composeRule.onNodeWithText(string(R.string.role_member)).performClick()

        assertEquals(UserRole.FAMILY_MEMBER, selected)
    }
}
