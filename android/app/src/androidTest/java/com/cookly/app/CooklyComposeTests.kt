package com.cookly.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.cookly.app.core.theme.CooklyTheme
import com.cookly.app.presentation.screens.AuthLandingScreen
import com.cookly.app.presentation.viewmodels.AuthUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CooklyComposeTests {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun authLandingDisplaysLoginAndCreateAccountActions() {
        var loginClicked = false
        var registerClicked = false

        composeRule.setContent {
            CooklyTheme {
                AuthLandingScreen(
                    uiState = AuthUiState(),
                    onGoLogin = { loginClicked = true },
                    onGoRegister = { registerClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Your next favourite meal starts here.").assertIsDisplayed()
        composeRule.onNodeWithText("Log In").performClick()
        assertTrue(loginClicked)

        composeRule.onNodeWithText("Create Account").performClick()
        assertTrue(registerClicked)
    }
}
