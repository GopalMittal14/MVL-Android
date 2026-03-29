package com.mvl.app.data

import kotlinx.coroutines.delay
import java.util.UUID

interface BookingService {
    suspend fun postBooking(request: BookingRequest): BookingResponse
}

// Mock implementation — no real server needed
class MockBookingService : BookingService {
    override suspend fun postBooking(request: BookingRequest): BookingResponse {
        delay(800) // simulate network delay
        return BookingResponse(
            id = UUID.randomUUID().toString(),
            a = request.a,
            b = request.b,
            price = 10000.0
        )
    }
}

// AQI fetching — mocked since no real API key provided
object AqiRepository {
    suspend fun getAqi(latitude: Double, longitude: Double): Int {
        delay(300) // simulate network
        // Return a realistic mock AQI value based on coordinates
        return (20 + (latitude * longitude).toInt().and(0xFF) % 160).coerceIn(0, 300)
    }
}

// Reverse geocoding — uses a mock since Maps API key needed at runtime
object GeocodingRepository {
    suspend fun getAddressName(latitude: Double, longitude: Double): String {
        delay(400) // simulate geocoding
        // Mock response — in production, use Geocoder or Maps API
        val streetNames = listOf(
            "Balam Rd", "Circuit Rd", "Main Street", "Park Avenue",
            "Harbor View", "Maple Lane", "Oak Drive", "River Walk"
        )
        val idx = ((latitude * 1000).toInt() + (longitude * 1000).toInt()).and(0x7) % streetNames.size
        return streetNames[idx]
    }
}
