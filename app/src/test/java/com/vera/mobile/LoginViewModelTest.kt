package com.vera.mobile

import com.vera.mobile.data.remote.AuthActionResponse
import com.vera.mobile.data.remote.LoginResponse
import com.vera.mobile.data.repository.AuthRepository
import com.vera.mobile.ui.login.AuthUiState
import com.vera.mobile.ui.login.LoginViewModel
import com.vera.mobile.ui.login.PasswordResetState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val fakeRepository = FakeAuthRepository()
        viewModel = LoginViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun login_withEmptyEmail_showsErrorState() {
        viewModel.login(email = "", pass = "123456")

        val state = viewModel.loginState.value
        assertTrue("Debe retornar estado Error si el email está vacío", state is AuthUiState.Error)
        if (state is AuthUiState.Error) {
            assertEquals("Por favor completa todos los campos.", state.message)
        }
    }

    @Test
    fun login_withEmptyPassword_showsErrorState() {
        viewModel.login(email = "test@vera.com", pass = "")

        val state = viewModel.loginState.value
        assertTrue("Debe retornar estado Error si la contraseña está vacía", state is AuthUiState.Error)
        if (state is AuthUiState.Error) {
            assertEquals("Por favor completa todos los campos.", state.message)
        }
    }

    @Test
    fun register_withoutAcceptingTerms_showsErrorState() {
        viewModel.register(
            name = "Juan Perez",
            email = "juan@vera.com",
            pass = "Password123!",
            confirmPass = "Password123!",
            terms = false
        )

        val state = viewModel.loginState.value
        assertTrue("Debe requerir aceptar términos", state is AuthUiState.Error)
        if (state is AuthUiState.Error) {
            assertEquals("Debes aceptar los Términos y Condiciones.", state.message)
        }
    }

    @Test
    fun sendPasswordReset_withEmptyEmail_showsResetErrorState() {
        viewModel.sendPasswordReset(email = "")

        val state = viewModel.passwordResetState.value
        assertTrue("Debe retornar error al enviar reset con email vacío", state is PasswordResetState.Error)
        if (state is PasswordResetState.Error) {
            assertEquals("Ingresa tu correo registrado.", state.message)
        }
    }

    @Test
    fun confirmPasswordReset_mismatchedPasswords_showsResetErrorState() {
        viewModel.confirmPasswordReset(
            email = "juan@vera.com",
            token = "123456",
            newPass = "Pass1",
            confirmPass = "Pass2"
        )

        val state = viewModel.passwordResetState.value
        assertTrue("Debe validar coincidencia de contraseñas", state is PasswordResetState.Error)
        if (state is PasswordResetState.Error) {
            assertEquals("Las contraseñas no coinciden.", state.message)
        }
    }

    @Test
    fun resetLoginState_resetsStateToIdle() {
        viewModel.login("", "")
        viewModel.resetLoginState()

        assertTrue("El estado debe reiniciarse a AuthUiState.Idle", viewModel.loginState.value is AuthUiState.Idle)
    }

    private class FakeAuthRepository : AuthRepository() {
        override suspend fun login(email: String, pass: String): Result<LoginResponse> {
            return Result.failure(Exception("Credenciales incorrectas"))
        }

        override suspend fun register(
            name: String,
            email: String,
            pass: String,
            confirmPass: String,
            terms: Boolean
        ): Result<LoginResponse> {
            return Result.failure(Exception("Error de registro"))
        }

        override suspend fun forgotPassword(email: String): Result<AuthActionResponse> {
            return Result.success(AuthActionResponse(success = true, message = "Correo enviado"))
        }

        override suspend fun resetPassword(
            email: String,
            token: String,
            newPass: String,
            confirmPass: String
        ): Result<AuthActionResponse> {
            return Result.success(AuthActionResponse(success = true, message = "Contraseña restablecida"))
        }

        override suspend fun logout(): Result<Unit> {
            return Result.success(Unit)
        }
    }
}
