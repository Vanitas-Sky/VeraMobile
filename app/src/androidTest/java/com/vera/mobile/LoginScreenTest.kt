package com.vera.mobile

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vera.mobile.data.repository.AuthRepository
import com.vera.mobile.ui.login.LoginScreen
import com.vera.mobile.ui.login.LoginViewModel
import com.vera.mobile.ui.theme.VeraTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_initialState_displaysInputsAndLoginButton() {
        val viewModel = LoginViewModel(FakeAuthRepository())

        composeTestRule.setContent {
            VeraTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {}
                )
            }
        }

        // Verifica que se muestren los campos de correo y contraseña
        composeTestRule.onNodeWithTag("email_input")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("password_input")
            .assertIsDisplayed()

        // Verifica que el botón de login esté deshabilitado mientras no hay texto
        composeTestRule.onNodeWithTag("login_button")
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }

    @Test
    fun loginScreen_enterCredentials_enablesLoginButton() {
        val viewModel = LoginViewModel(FakeAuthRepository())

        composeTestRule.setContent {
            VeraTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {}
                )
            }
        }

        // Ingresar correo y contraseña
        composeTestRule.onNodeWithTag("email_input")
            .performTextInput("admin@vera.com")

        composeTestRule.onNodeWithTag("password_input")
            .performTextInput("Secret123!")

        // El botón debe estar habilitado ahora
        composeTestRule.onNodeWithTag("login_button")
            .assertIsEnabled()
    }

    private class FakeAuthRepository : AuthRepository()
}
