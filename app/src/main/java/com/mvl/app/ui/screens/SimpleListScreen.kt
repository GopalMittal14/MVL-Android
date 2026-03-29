package com.mvl.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvl.app.ui.components.SectionDivider
import com.mvl.app.ui.theme.*
import com.mvl.app.viewmodel.MVLViewModel

@Composable
fun SimpleListScreen(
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
        if (historyState.bookings.isEmpty()) {
            // Placeholder design matching screen 5 mockup
            val placeholders = listOf("A", "B", "C", "D", "E", "F")
            placeholders.forEachIndexed { index, label ->
                if (index > 0 && index % 2 == 0) SectionDivider()
                SimpleListRow(label = label, locationName = "location name")
            }
        } else {
            historyState.bookings.forEachIndexed { bookingIndex, booking ->
                if (bookingIndex > 0) SectionDivider()
                val labelA = ('A' + bookingIndex * 2).toString()
                val labelB = ('A' + bookingIndex * 2 + 1).toString()
                SimpleListRow(label = labelA, locationName = booking.labelA)
                SimpleListRow(label = labelB, locationName = booking.labelB)
            }
        }
    }
}

@Composable
fun SimpleListRow(label: String, locationName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.width(28.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = locationName,
            fontSize = 15.sp,
            color = TextPrimary
        )
    }
}
