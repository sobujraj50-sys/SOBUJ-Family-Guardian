package com.sobuj.familyguardian.feature.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.theme.FamilyGuardianTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AuthContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun string(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    @Test
    fun emailError_isShown() {
        composeRule.setContent {
            FamilyGuardianTheme {
                AuthContent(AuthUiState(emailError = true), {}, {}, {}, {}, {})
            }
        }
        composeRule.onNodeWithText(string(R.string.error_email_invalid)).assertIsDisplayed()
    }

    @Test
    fun registerLink_switchesMode() {
        var mode: AuthMode? = null
        composeRule.setContent {
            FamilyGuardianTheme {
                AuthContent(AuthUiState(), {}, {}, {}, { mode = it }, {})
            }
        }
        composeRule.onNodeWithText(string(R.string.auth_to_register)).performClick()
        assertEquals(AuthMode.REGISTER, mode)
    }

    @Test
    fun emergencyButton_isAlwaysPresent() {
        composeRule.setContent {
            FamilyGuardianTheme { AuthContent(AuthUiState(), {}, {}, {}, {}, {}) }
        }
        composeRule.onNodeWithText(string(R.string.emergency_call)).assertIsDisplayed()
        composeRule.onNodeWithTag("auth_submit").assertIsDisplayed()
    }
}
