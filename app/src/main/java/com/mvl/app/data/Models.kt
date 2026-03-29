package com.mvl.app.data

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val aqi: Int,
    val nickname: String = ""
)

data class BookingRequest(
    val a: LocationPayload,
    val b: LocationPayload
)

data class LocationPayload(
    val latitude: Double,
    val longitude: Double,
    val aqi: Int,
    val name: String
)

data class BookingResponse(
    val id: String,
    val a: LocationPayload,
    val b: LocationPayload,
    val price: Double
)

data class BookingHistoryItem(
    val id: String,
    val labelA: String,
    val labelB: String,
    val price: Double
)
