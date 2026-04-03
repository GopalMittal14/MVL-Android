package com.mvl.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvl.app.ui.components.SectionDivider
import com.mvl.app.ui.components.StandardListRow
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
        // Summary Header (Screen 4)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total Count",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Text(
                    text = historyState.totalCount.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total Price",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Text(
                    text = historyState.totalPrice.toInt().toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
            }
        }

        SectionDivider()

        // List of bookings
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (historyState.bookings.isEmpty()) {
                val placeholders = listOf("A", "B", "C", "D", "E", "F")
                itemsIndexed(placeholders) { index, label ->
                    StandardListRow(label = label, locationName = "location name")
                    if (index % 2 == 1) SectionDivider()
                }
            } else {
                itemsIndexed(historyState.bookings) { index, booking ->
                    val labelA = ('A' + index * 2).toString()
                    val labelB = ('A' + index * 2 + 1).toString()
                    
                    StandardListRow(label = labelA, locationName = booking.labelA)
                    StandardListRow(label = labelB, locationName = booking.labelB)
                    SectionDivider()
                }
            }
        }
    }
}
