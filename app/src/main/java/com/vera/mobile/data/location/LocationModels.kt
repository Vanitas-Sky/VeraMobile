package com.vera.mobile.data.location

/**
 * Datos obtenidos del sensor de geolocalización (GPS).
 */
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float = 0.0f,
    val altitude: Double = 0.0,
    val provider: String = "GPS",
    val timestamp: Long = System.currentTimeMillis(),
    val addressName: String = "Ubicación detectada por GPS"
)

/**
 * Estado UI para la pantalla de Geolocalización y Permisos.
 */
sealed class LocationUiState {
    object Idle : LocationUiState()
    object RequestingPermission : LocationUiState()
    data class PermissionDenied(val message: String) : LocationUiState()
    object LoadingLocation : LocationUiState()
    data class Success(
        val location: LocationData,
        val isCheckedIn: Boolean = false,
        val checkInMessage: String? = null
    ) : LocationUiState()
    data class Error(val message: String) : LocationUiState()
}
