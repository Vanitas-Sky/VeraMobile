package com.vera.mobile

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vera.mobile.ui.location.LocationScreen
import com.vera.mobile.ui.location.LocationViewModel
import com.vera.mobile.ui.theme.VeraTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocationScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun locationScreen_initialState_displaysHeaderAndPermissionCard() {
        val viewModel = LocationViewModel()

        composeTestRule.setContent {
            VeraTheme {
                LocationScreen(
                    viewModel = viewModel,
                    onBack = {}
                )
            }
        }

        // Verifica que se muestre el encabezado del sensor
        composeTestRule.onNodeWithTag("location_screen_header")
            .assertIsDisplayed()
            .assertTextContains("Sensor de Geolocalización")

        // Verifica que se muestre la tarjeta de permisos y su estado
        composeTestRule.onNodeWithTag("permission_card")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("permission_status_text")
            .assertIsDisplayed()
    }

    @Test
    fun locationScreen_simulateDemoLocation_displaysCoordinatesAndCheckInButton() {
        val viewModel = LocationViewModel()

        composeTestRule.setContent {
            VeraTheme {
                LocationScreen(
                    viewModel = viewModel,
                    onBack = {}
                )
            }
        }

        // Hacer clic en el botón de GPS Demo
        composeTestRule.onNodeWithTag("demo_location_button")
            .performClick()

        // Verificar que aparezcan los detalles de ubicación
        composeTestRule.onNodeWithTag("location_details_card")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("latitude_value")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("longitude_value")
            .assertIsDisplayed()

        // Verificar que el botón de chequeo con GPS está disponible
        composeTestRule.onNodeWithTag("checkin_button")
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun locationScreen_clickCheckIn_showsSuccessCard() {
        val viewModel = LocationViewModel()

        composeTestRule.setContent {
            VeraTheme {
                LocationScreen(
                    viewModel = viewModel,
                    onBack = {}
                )
            }
        }

        // Cargar ubicación demo
        composeTestRule.onNodeWithTag("demo_location_button")
            .performClick()

        // Hacer clic en Registrar Chequeo de Asistencia
        composeTestRule.onNodeWithTag("checkin_button")
            .performClick()

        // Verificar tarjeta y mensaje de confirmación de chequeo con GPS
        composeTestRule.onNodeWithTag("checkin_success_card")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("checkin_success_message")
            .assertIsDisplayed()
            .assertTextContains("Chequeo registrado", substring = true)
    }
}
