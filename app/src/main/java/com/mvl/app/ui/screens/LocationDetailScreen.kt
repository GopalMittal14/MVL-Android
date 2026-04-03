package com.mvl.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mvl.app.ui.components.*
import com.mvl.app.viewmodel.MVLViewModel

@Composable
fun LocationDetailScreen(
    label: String,
    viewModel: MVLViewModel,
    onNavigateBack: () -> Unit
) {
    val location = viewModel.getLocation(label)
    var nicknameInput by remember { mutableStateOf(location?.nickname ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            label = label,
            locationName = location?.name ?: "location name"
        )

        LocationInfoRow(
            label = "aqi",
            value = location?.aqi?.toString() ?: "0"
        )

        Spacer(modifier = Modifier.weight(1f))

        Column(modifier = Modifier.padding(16.dp)) {
            NicknameTextField(
                value = nicknameInput,
                onValueChange = { nicknameInput = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            VButton(
                text = "V",
                onClick = {
                    viewModel.updateNickname(label, nicknameInput)
                    onNavigateBack()
                }
            )
        }
    }
}
