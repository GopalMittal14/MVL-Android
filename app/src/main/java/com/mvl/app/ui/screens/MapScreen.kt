package com.mvl.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.mvl.app.ui.components.*
import com.mvl.app.ui.theme.*
import com.mvl.app.viewmodel.MVLViewModel
import com.mvl.app.viewmodel.VButtonState
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun MapScreen(
    viewModel: MVLViewModel,
    onNavigateToLocationDetail: (String) -> Unit,
    onNavigateToBooking: () -> Unit
) {
    val mapState by viewModel.mapState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        MapsInitializer.initialize(context)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(mapState.markerPosition, 15f)
    }

    val markerState = remember { MarkerState(mapState.markerPosition) }
    var isUserDraggingMarker by remember { mutableStateOf(false) }

    LaunchedEffect(mapState.markerPosition) {
        if (!isUserDraggingMarker && markerState.position != mapState.markerPosition) {
            markerState.position = mapState.markerPosition
            cameraPositionState.animate(CameraUpdateFactory.newLatLng(mapState.markerPosition))
        }
    }

    var locationGranted by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationGranted = granted
    }

    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            locationGranted = true
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(markerState) {
        snapshotFlow { markerState.dragState }
            .distinctUntilChanged()
            .collect { dragState ->
                isUserDraggingMarker = dragState != DragState.END
                if (dragState == DragState.END) {
                    viewModel.onMarkerMoved(markerState.position)
                }
            }
    }

    var markerIcon by remember { mutableStateOf<BitmapDescriptor?>(null) }
    LaunchedEffect(context) {
        markerIcon = bitmapDescriptorFromVector(context, com.mvl.app.R.drawable.ic_map_marker)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = locationGranted),
            uiSettings = MapUiSettings(myLocationButtonEnabled = false, zoomControlsEnabled = false)
        ) {
            Marker(
                state = markerState,
                draggable = true,
                icon = markerIcon
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "aqi", fontSize = 14.sp, color = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = mapState.currentAqi.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    MapLocationRow(
                        label = "A",
                        locationName = mapState.locationA?.let { it.nickname.ifEmpty { it.name } },
                        onClick = { onNavigateToLocationDetail("A") }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    MapLocationRow(
                        label = "B",
                        locationName = mapState.locationB?.let { it.nickname.ifEmpty { it.name } },
                        onClick = { onNavigateToLocationDetail("B") }
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Button(
                    onClick = {
                        if (mapState.vButtonState == VButtonState.BOOK) {
                            viewModel.onVButtonClicked()
                            onNavigateToBooking()
                        } else {
                            viewModel.onVButtonClicked()
                        }
                    },
                    modifier = Modifier
                        .height(124.dp)
                        .width(72.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary, contentColor = Black),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "V", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (mapState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = YellowPrimary
            )
        }
    }
}

private fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor? {
    MapsInitializer.initialize(context)
    val drawable = ContextCompat.getDrawable(context, vectorResId) ?: return null
    if (drawable.intrinsicWidth <= 0 || drawable.intrinsicHeight <= 0) return null
    drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
    val bitmap = Bitmap.createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}
