package com.mvl.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mvl.app.ui.components.*
import com.mvl.app.ui.theme.*
import com.mvl.app.viewmodel.MVLViewModel

@Composable
fun BookingScreen(
    viewModel: MVLViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val mapState by viewModel.mapState.collectAsState()
    val bookingState by viewModel.bookingState.collectAsState()

    val locA = bookingState.bookingResponse?.a
    val locB = bookingState.bookingResponse?.b
    val price = bookingState.bookingResponse?.price ?: 0.0
    val mapLocA = mapState.locationA
    val mapLocB = mapState.locationB

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (bookingState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YellowPrimary)
            }
        } else {
            // Location A Block (Screen 3)
            ScreenHeader(
                label = "A",
                locationName = mapLocA?.let { it.nickname.ifEmpty { it.name } } ?: locA?.name ?: "location name"
            )
            LocationInfoRow(label = "aqi", value = (locA?.aqi ?: mapLocA?.aqi ?: 0).toString())
            LocationInfoRow(label = "nickname", value = mapLocA?.nickname?.ifEmpty { "home" } ?: "home")

            Spacer(modifier = Modifier.height(16.dp))
            SectionDivider()

            // Location B Block
            ScreenHeader(
                label = "B",
                locationName = mapLocB?.let { it.nickname.ifEmpty { it.name } } ?: locB?.name ?: "location name"
            )
            LocationInfoRow(label = "aqi", value = (locB?.aqi ?: mapLocB?.aqi ?: 0).toString())
            LocationInfoRow(label = "nickname", value = mapLocB?.nickname?.ifEmpty { "office" } ?: "office")

            Spacer(modifier = Modifier.weight(1f))

            // Price row
            LocationInfoRow(
                label = "price",
                value = price.toInt().toString(),
                isBold = true
            )

            // V Button
            VButton(
                text = "V",
                onClick = {
                    viewModel.resetBookingState()
                    onNavigateToHistory()
                },
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
