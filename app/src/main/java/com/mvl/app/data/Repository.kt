package com.mvl.app.data

import kotlinx.coroutines.delay
import java.util.UUID

interface BookingService {
    suspend fun postBooking(request: BookingRequest): BookingResponse
}

class MockBookingService : BookingService {
    override suspend fun postBooking(request: BookingRequest): BookingResponse {
        delay(800)
        return BookingResponse(
            id = UUID.randomUUID().toString(),
            a = request.a,
            b = request.b,
            price = 10000.0
        )
    }
}

object AqiRepository {
    suspend fun getAqi(latitude: Double, longitude: Double): Int {
        delay(300)
        return (20 + (latitude * longitude).toInt().and(0xFF) % 160).coerceIn(0, 300)
    }
}

object GeocodingRepository {
    suspend fun getAddressName(latitude: Double, longitude: Double): String {
        delay(400)
        val streetNames = listOf(
            "Balam Rd", "Circuit Rd", "Main Street", "Park Avenue",
            "Harbor View", "Maple Lane", "Oak Drive", "River Walk"
        )
        val idx = ((latitude * 1000).toInt() + (longitude * 1000).toInt()).and(0x7) % streetNames.size
        return streetNames[idx]
    }
}
