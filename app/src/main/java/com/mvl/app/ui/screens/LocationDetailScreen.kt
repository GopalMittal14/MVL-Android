package com.mvl.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mvl.app.ui.components.*
import com.mvl.app.ui.theme.*
import com.mvl.app.viewmodel.MVLViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDetailScreen(
    label: String,
    viewModel: MVLViewModel,
    onNavigateBack: () -> Unit
) {
    val mapState by viewModel.mapState.collectAsState()
    val location = viewModel.getLocation(label)

    var nicknameInput by remember {
        mutableStateOf(location?.nickname ?: "")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header row: label + location name
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.width(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = location?.name ?: "location name",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        // AQI row
        LocationInfoRow(
            label = "aqi",
            value = location?.aqi?.toString() ?: "0"
        )

        Spacer(modifier = Modifier.weight(1f))

        // Nickname input
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            NicknameTextField(
                value = nicknameInput,
                onValueChange = { nicknameInput = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // V Button
            VButton(
                text = "V",
                onClick = {
                    viewModel.updateNickname(label, nicknameInput)
                    onNavigateBack()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
