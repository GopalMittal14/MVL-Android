package com.mvl.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.mvl.app.ui.components.*
import com.mvl.app.ui.theme.*
import com.mvl.app.viewmodel.MVLViewModel
import com.mvl.app.viewmodel.VButtonState
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.shadow
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

@Composable
fun MapScreen(
    viewModel: MVLViewModel,
    onNavigateToLocationDetail: (String) -> Unit,
    onNavigateToBooking: () -> Unit
) {
    val mapState by viewModel.mapState.collectAsState()
    val context = LocalContext.current

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(mapState.markerPosition, 15f)
    }

    // Location permission
    var locationGranted by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationGranted = granted
        if (granted) {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            try {
                fusedClient.lastLocation.addOnSuccessListener { location ->
                    location?.let {
                        val latLng = LatLng(it.latitude, it.longitude)
                        viewModel.onMarkerMoved(latLng)
                    }
                }
            } catch (_: SecurityException) {}
        }
    }

    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            locationGranted = true
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            try {
                val location = fusedClient.lastLocation.await()
                location?.let {
                    val latLng = LatLng(it.latitude, it.longitude)
                    viewModel.onMarkerMoved(latLng)
                    cameraPositionState.animate(
                        CameraUpdateFactory.newLatLngZoom(latLng, 15f)
                    )
                }
            } catch (_: Exception) {}
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Detect map camera movement to update marker position and AQI
    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            val center = cameraPositionState.position.target
            viewModel.onMarkerMoved(center)
        }
    }

    val vButtonLabel = when (mapState.vButtonState) {
        VButtonState.SET_A -> "Set A"
        VButtonState.SET_B -> "Set B"
        VButtonState.BOOK -> "Book"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-screen map
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = locationGranted
            ),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = false,
                zoomControlsEnabled = false
            )
        )

        // Center pin marker (fixed in the center of the screen)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CenterMarker()
        }

        // AQI badge — top right
        AqiBadge(
            aqi = mapState.currentAqi,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 16.dp)
                .statusBarsPadding()
                .shadow(2.dp, RoundedCornerShape(4.dp))
        )

        // Bottom panel: A/B labels + V button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
        ) {
            // A Label
            LocationLabel(
                label = "A",
                locationName = mapState.locationA?.let {
                    it.nickname.ifEmpty { it.name }
                },
                onClick = { onNavigateToLocationDetail("A") }
            )

            SectionDivider()

            // B Label
            LocationLabel(
                label = "B",
                locationName = mapState.locationB?.let {
                    it.nickname.ifEmpty { it.name }
                },
                onClick = { onNavigateToLocationDetail("B") }
            )

            // V Button
            VButton(
                text = vButtonLabel,
                onClick = {
                    if (mapState.vButtonState == VButtonState.BOOK) {
                        viewModel.onVButtonClicked()
                        onNavigateToBooking()
                    } else {
                        viewModel.onVButtonClicked()
                    }
                },
                enabled = !mapState.isLoading,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        // Loading indicator
        if (mapState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-100).dp),
                color = YellowPrimary
            )
        }
    }
}

@Composable
fun CenterMarker() {
    // Black pin marker centered on map
    Box(contentAlignment = Alignment.Center) {
        // Outer circle
        Surface(
            modifier = Modifier.size(24.dp),
            shape = androidx.compose.foundation.shape.CircleShape,
            color = Black
        ) {}
        // Inner white dot
        Surface(
            modifier = Modifier.size(10.dp),
            shape = androidx.compose.foundation.shape.CircleShape,
            color = Color.White
        ) {}
        // Stem - offset below circle
        Box(
            modifier = Modifier
                .size(width = 2.dp, height = 12.dp)
                .offset(y = 18.dp)
                .background(Black)
        )
    }
}
