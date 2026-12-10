package com.vera.mobile

import com.vera.mobile.data.location.LocationUiState
import com.vera.mobile.ui.location.LocationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: LocationViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LocationViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialUiState_isIdle() {
        val state = viewModel.uiState.value
        assertTrue("El estado inicial debe ser LocationUiState.Idle", state is LocationUiState.Idle)
        assertFalse("hasPermission inicial debe ser false", viewModel.hasPermission.value)
    }

    @Test
    fun onPermissionResult_granted_updatesPermissionStateToTrue() {
        viewModel.onPermissionResult(isGranted = true)

        assertTrue("hasPermission debe ser true cuando se otorga el permiso", viewModel.hasPermission.value)
        assertTrue("uiState debe volver a Idle", viewModel.uiState.value is LocationUiState.Idle)
    }

    @Test
    fun onPermissionResult_denied_updatesUiStateToPermissionDenied() {
        viewModel.onPermissionResult(isGranted = false)

        assertFalse("hasPermission debe ser false", viewModel.hasPermission.value)
        val state = viewModel.uiState.value
        assertTrue("uiState debe ser PermissionDenied", state is LocationUiState.PermissionDenied)
        if (state is LocationUiState.PermissionDenied) {
            assertTrue("El mensaje de error debe indicar denegación", state.message.contains("denegado"))
        }
    }

    @Test
    fun simulateMockLocation_updatesUiStateToSuccessWithCoordinates() {
        val targetLat = 16.9063
        val targetLng = -92.0950
        val targetName = "Sucursal Ocosingo"

        viewModel.simulateMockLocation(latitude = targetLat, longitude = targetLng, name = targetName)

        assertTrue("hasPermission debe ser true en simulacion", viewModel.hasPermission.value)
        val state = viewModel.uiState.value
        assertTrue("uiState debe ser Success", state is LocationUiState.Success)
        
        if (state is LocationUiState.Success) {
            assertEquals("La latitud debe coincidir", targetLat, state.location.latitude, 0.0001)
            assertEquals("La longitud debe coincidir", targetLng, state.location.longitude, 0.0001)
            assertEquals("El nombre de ubicación debe coincidir", targetName, state.location.addressName)
            assertFalse("Inicialmente isCheckedIn debe ser false", state.isCheckedIn)
        }
    }

    @Test
    fun performLocationCheckIn_whenStateIsSuccess_registersCheckIn() {
        viewModel.simulateMockLocation(16.9063, -92.0950, "Sucursal Demo")
        
        viewModel.performLocationCheckIn()

        val state = viewModel.uiState.value
        assertTrue("El estado debe mantenerse en Success", state is LocationUiState.Success)
        if (state is LocationUiState.Success) {
            assertTrue("isCheckedIn debe cambiar a true", state.isCheckedIn)
            assertTrue("checkInMessage no debe ser nulo", state.checkInMessage != null)
            assertTrue("checkInMessage debe contener confirmación de chequeo", state.checkInMessage!!.contains("Chequeo registrado"))
        }
    }

    @Test
    fun resetState_resetsUiStateToIdle() {
        viewModel.simulateMockLocation()
        viewModel.resetState()

        assertTrue("Al reiniciar el estado debe volver a Idle", viewModel.uiState.value is LocationUiState.Idle)
    }
}
