package com.mvl.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mvl.app.data.*
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class VButtonState { SET_A, SET_B, BOOK }

data class MapUiState(
    val currentAqi: Int = 0,
    val locationA: LocationInfo? = null,
    val locationB: LocationInfo? = null,
    val vButtonState: VButtonState = VButtonState.SET_A,
    val isLoading: Boolean = false,
    val markerPosition: LatLng = LatLng(37.5665, 126.9780) // Seoul default
)

data class BookingUiState(
    val bookingResponse: BookingResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class HistoryUiState(
    val bookings: List<BookingHistoryItem> = emptyList(),
    val totalCount: Int = 0,
    val totalPrice: Double = 0.0
)

class MVLViewModel : ViewModel() {

    private val bookingService: BookingService = MockBookingService()

    private val _mapState = MutableStateFlow(MapUiState())
    val mapState: StateFlow<MapUiState> = _mapState.asStateFlow()

    private val _bookingState = MutableStateFlow(BookingUiState())
    val bookingState: StateFlow<BookingUiState> = _bookingState.asStateFlow()

    private val _historyState = MutableStateFlow(HistoryUiState())
    val historyState: StateFlow<HistoryUiState> = _historyState.asStateFlow()

    fun onMarkerMoved(latLng: LatLng) {
        _mapState.value = _mapState.value.copy(markerPosition = latLng)
        fetchAqiForCurrentMarker(latLng)
    }

    private fun fetchAqiForCurrentMarker(latLng: LatLng) {
        viewModelScope.launch {
            val aqi = AqiRepository.getAqi(latLng.latitude, latLng.longitude)
            _mapState.value = _mapState.value.copy(currentAqi = aqi)
        }
    }

    fun onVButtonClicked() {
        val state = _mapState.value
        when (state.vButtonState) {
            VButtonState.SET_A -> fetchAndSetLocation("A")
            VButtonState.SET_B -> fetchAndSetLocation("B")
            VButtonState.BOOK -> postBooking()
        }
    }

    private fun fetchAndSetLocation(label: String) {
        val state = _mapState.value
        val latLng = state.markerPosition
        _mapState.value = state.copy(isLoading = true)

        viewModelScope.launch {
            val aqi = AqiRepository.getAqi(latLng.latitude, latLng.longitude)
            val name = GeocodingRepository.getAddressName(latLng.latitude, latLng.longitude)
            val locationInfo = LocationInfo(
                latitude = latLng.latitude,
                longitude = latLng.longitude,
                name = name,
                aqi = aqi
            )
            if (label == "A") {
                _mapState.value = _mapState.value.copy(
                    locationA = locationInfo,
                    currentAqi = aqi,
                    vButtonState = VButtonState.SET_B,
                    isLoading = false
                )
            } else {
                _mapState.value = _mapState.value.copy(
                    locationB = locationInfo,
                    currentAqi = aqi,
                    vButtonState = VButtonState.BOOK,
                    isLoading = false
                )
            }
        }
    }

    fun updateNickname(label: String, nickname: String) {
        val trimmed = nickname.take(20)
        val state = _mapState.value
        if (label == "A") {
            _mapState.value = state.copy(
                locationA = state.locationA?.copy(nickname = trimmed)
            )
        } else {
            _mapState.value = state.copy(
                locationB = state.locationB?.copy(nickname = trimmed)
            )
        }
    }

    fun getLocation(label: String): LocationInfo? {
        return if (label == "A") _mapState.value.locationA else _mapState.value.locationB
    }

    private fun postBooking() {
        val state = _mapState.value
        val locA = state.locationA ?: return
        val locB = state.locationB ?: return

        _bookingState.value = BookingUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val request = BookingRequest(
                    a = LocationPayload(locA.latitude, locA.longitude, locA.aqi, locA.name),
                    b = LocationPayload(locB.latitude, locB.longitude, locB.aqi, locB.name)
                )
                val response = bookingService.postBooking(request)
                _bookingState.value = BookingUiState(bookingResponse = response)

                // Add to history
                val newItem = BookingHistoryItem(
                    id = response.id,
                    labelA = locA.nickname.ifEmpty { locA.name },
                    labelB = locB.nickname.ifEmpty { locB.name },
                    price = response.price
                )
                val currentHistory = _historyState.value.bookings + newItem
                _historyState.value = HistoryUiState(
                    bookings = currentHistory,
                    totalCount = currentHistory.size,
                    totalPrice = currentHistory.sumOf { it.price }
                )

                // Reset map state for next booking
                _mapState.value = MapUiState(
                    currentAqi = state.currentAqi,
                    markerPosition = state.markerPosition
                )
            } catch (e: Exception) {
                _bookingState.value = BookingUiState(error = e.message)
            }
        }
    }

    fun resetBookingState() {
        _bookingState.value = BookingUiState()
    }
}
