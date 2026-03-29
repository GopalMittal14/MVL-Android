package com.mvl.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            // Bordered card showing A and B location info
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .border(1.5.dp, Color(0xFF64B5F6), RoundedCornerShape(4.dp))
            ) {
                // Location A
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "A",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.width(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = mapLocA?.let { it.nickname.ifEmpty { it.name } }
                            ?: locA?.name ?: "location name",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                LocationInfoRow(
                    label = "aqi",
                    value = (locA?.aqi ?: mapLocA?.aqi ?: 0).toString()
                )
                LocationInfoRow(
                    label = "nickname",
                    value = mapLocA?.nickname?.ifEmpty { "home" } ?: "home"
                )

                SectionDivider()

                // Location B
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "B",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.width(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = mapLocB?.let { it.nickname.ifEmpty { it.name } }
                            ?: locB?.name ?: "location name",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                LocationInfoRow(
                    label = "aqi",
                    value = (locB?.aqi ?: mapLocB?.aqi ?: 0).toString()
                )
                LocationInfoRow(
                    label = "nickname",
                    value = mapLocB?.nickname?.ifEmpty { "office" } ?: "office"
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Price row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "price",
                    fontSize = 15.sp,
                    color = TextSecondary
                )
                Text(
                    text = price.toInt().toString(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }

            // V Button
            VButton(
                text = "V",
                onClick = {
                    viewModel.resetBookingState()
                    onNavigateToHistory()
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}
