package com.mvl.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvl.app.ui.components.SectionDivider
import com.mvl.app.ui.theme.*
import com.mvl.app.viewmodel.MVLViewModel

@Composable
fun HistoryScreen(
    viewModel: MVLViewModel
) {
    val historyState by viewModel.historyState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Summary card — bordered with blue dashed look
        Column(
            modifier = Modifier
                .padding(16.dp)
                .border(1.5.dp, Color(0xFF64B5F6), RoundedCornerShape(4.dp))
        ) {
            // Total Count | Total Price header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Total Count",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = historyState.totalCount.toString(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                // Vertical divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(DividerColor)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Total Price",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = historyState.totalPrice.toInt().toString(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            SectionDivider()

            // Booking list — each booking has A and B rows
            if (historyState.bookings.isEmpty()) {
                // Show placeholder rows like the design (A-F)
                val placeholders = listOf("A", "B", "C", "D", "E", "F")
                placeholders.forEachIndexed { index, label ->
                    if (index > 0 && index % 2 == 0) SectionDivider()
                    BookingRow(label = label, locationName = "location name")
                }
            } else {
                historyState.bookings.forEachIndexed { bookingIndex, booking ->
                    if (bookingIndex > 0) SectionDivider()
                    val labelA = ('A' + bookingIndex * 2).toString()
                    val labelB = ('A' + bookingIndex * 2 + 1).toString()
                    BookingRow(label = labelA, locationName = booking.labelA)
                    BookingRow(label = labelB, locationName = booking.labelB)
                }
            }
        }
    }
}

@Composable
fun BookingRow(label: String, locationName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.width(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = locationName,
            fontSize = 15.sp,
            color = TextPrimary
        )
    }
}
