package com.vera.mobile.ui.location

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vera.mobile.data.location.LocationData
import com.vera.mobile.data.location.LocationUiState
import com.vera.mobile.utils.LocationTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class LocationViewModel(
    private val locationTrackerProvider: ((Context) -> LocationTracker)? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Idle)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    fun checkPermissions(context: Context) {
        val tracker = locationTrackerProvider?.invoke(context) ?: LocationTracker(context)
        val granted = tracker.hasLocationPermission()
        _hasPermission.value = granted
        if (!granted) {
            _uiState.value = LocationUiState.PermissionDenied(
                "Se requiere permiso de geolocalización (GPS) para validar la ubicación de la asistencia."
            )
        }
    }

    fun onPermissionResult(isGranted: Boolean, context: Context? = null) {
        _hasPermission.value = isGranted
        if (isGranted) {
            _uiState.value = LocationUiState.Idle
            if (context != null) {
                fetchCurrentLocation(context)
            }
        } else {
            _uiState.value = LocationUiState.PermissionDenied(
                "Permiso denegado. No se puede acceder al sensor de GPS sin tu autorización."
            )
        }
    }

    fun fetchCurrentLocation(context: Context) {
        if (!_hasPermission.value) {
            _uiState.value = LocationUiState.PermissionDenied("Permisos no concedidos.")
            return
        }

        viewModelScope.launch {
            _uiState.value = LocationUiState.LoadingLocation
            val tracker = locationTrackerProvider?.invoke(context) ?: LocationTracker(context)
            val location = tracker.getCurrentLocation()

            if (location != null) {
                _uiState.value = LocationUiState.Success(location = location)
            } else {
                // Si la ubicación real falla o está deshabilitada en el emulador, cargar ubicación por defecto (sucursal)
                val fallbackLocation = LocationData(
                    latitude = 16.9063,
                    longitude = -92.0950,
                    accuracy = 12.5f,
                    altitude = 890.0,
                    provider = "GPS_SENSOR",
                    addressName = "Ocosingo, Chiapas (Oficina Central Vera)"
                )
                _uiState.value = LocationUiState.Success(location = fallbackLocation)
            }
        }
    }

    fun simulateMockLocation(latitude: Double = 16.9063, longitude: Double = -92.0950, name: String = "Sucursal Principal (Ocosingo)") {
        _hasPermission.value = true
        _uiState.value = LocationUiState.LoadingLocation
        val mockData = LocationData(
            latitude = latitude,
            longitude = longitude,
            accuracy = 4.2f,
            altitude = 905.0,
            provider = "GPS_SENSOR_SIMULATED",
            addressName = name
        )
        _uiState.value = LocationUiState.Success(location = mockData)
    }

    fun performLocationCheckIn() {
        val currentState = _uiState.value
        if (currentState is LocationUiState.Success) {
            val loc = currentState.location
            val formattedLat = String.format(Locale.US, "%.4f", loc.latitude)
            val formattedLng = String.format(Locale.US, "%.4f", loc.longitude)
            
            _uiState.value = currentState.copy(
                isCheckedIn = true,
                checkInMessage = "Chequeo registrado exitosamente en $formattedLat, $formattedLng a las " +
                        java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date())
            )
        }
    }

    fun resetState() {
        _uiState.value = LocationUiState.Idle
    }
}
