package com.mvl.app.ui

sealed class Screen(val route: String) {
    object Map : Screen("map")
    object LocationDetail : Screen("location_detail/{label}") {
        fun createRoute(label: String) = "location_detail/$label"
    }
    object Booking : Screen("booking")
    object History : Screen("history")
}
