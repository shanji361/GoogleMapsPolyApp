package com.example.googlemaptrailapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MapScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen() {
    var polylineColor by remember { mutableStateOf(Color.BLUE) }
    var polylineWidth by remember { mutableStateOf(10f) }
    var polygonColor by remember { mutableStateOf(Color.argb(100, 0, 255, 0)) }
    var polygonStrokeWidth by remember { mutableStateOf(5f) }
    var showCustomization by remember { mutableStateOf(false) }

    // BottomSheet states
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    var bottomSheetContent by remember { mutableStateOf<BottomSheetContentType>(BottomSheetContentType.None) }
    val scope = rememberCoroutineScope()

    // Trail coordinates
    val trailCoordinates = listOf(
        LatLng(37.7709, -122.4900),
        LatLng(37.7809, -122.4900),
        LatLng(37.7909, -122.4900),
        LatLng(37.8009, -122.4904),
        LatLng(37.8109, -122.4994)
    )

    // Park coordinates
    val parkCoordinates = listOf(
        LatLng(37.736038, -122.508388),
        LatLng(37.735941, -122.505816),
        LatLng(37.776818, -122.511451),
        LatLng(37.775753, -122.513289)
    )

    // Camera position state
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(trailCoordinates[0], 12f)
    }



    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,

        ) {
            // Add polyline trail
            Polyline(
                points = trailCoordinates,
                color = androidx.compose.ui.graphics.Color(polylineColor),
                width = polylineWidth,
                clickable = true,
                onClick = {
                    bottomSheetContent = BottomSheetContentType.Trail
                    showBottomSheet = true
                }
            )

            // Add polygon park
            Polygon(
                points = parkCoordinates,
                fillColor = androidx.compose.ui.graphics.Color(polygonColor),
                strokeColor = androidx.compose.ui.graphics.Color(Color.GREEN),
                strokeWidth = polygonStrokeWidth,
                clickable = true,
                onClick = {
                    bottomSheetContent = BottomSheetContentType.Park
                    showBottomSheet = true
                }
            )
        }

        // FAB for customization
        FloatingActionButton(
            onClick = { showCustomization = !showCustomization },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(11.dp)
        ) {
            Text("Customize Colors")
        }

        // Customization
        if (showCustomization) {
            Card(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .fillMaxWidth(0.9f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Customize Colors", style = MaterialTheme.typography.titleMedium)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Polyline color selector
                    Text("Trail Color")
                    Row {
                        ColorButton(Color.BLUE) { polylineColor = it }
                        ColorButton(Color.RED) { polylineColor = it }
                        ColorButton(Color.BLACK) { polylineColor = it }
                        ColorButton(Color.rgb(255, 165, 0)) { polylineColor = it }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Polyline width
                    Text("Trail Width: ${polylineWidth.toInt()}px")
                    Slider(
                        value = polylineWidth,
                        onValueChange = { polylineWidth = it },
                        valueRange = 5f..30f,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Polygon color selector
                    Text("Park Area Fill Color")
                    Row {
                        ColorButton(Color.argb(100, 0, 255, 0)) { polygonColor = it }
                        ColorButton(Color.argb(100, 255, 0, 0)) { polygonColor = it }
                        ColorButton(Color.argb(100, 0, 0, 255)) { polygonColor = it }
                        ColorButton(Color.argb(100, 255, 255, 0)) { polygonColor = it }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Polygon stroke width
                    Text("Park Border Width: ${polygonStrokeWidth.toInt()}px")
                    Slider(
                        value = polygonStrokeWidth,
                        onValueChange = { polygonStrokeWidth = it },
                        valueRange = 2f..15f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // BottomSheet for displaying information
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
            },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                when (bottomSheetContent) {
                    BottomSheetContentType.Trail -> {
                        Text(
                            text = "Underwater Trail",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(16.dp))


                        Text(
                            text = "Description",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "A trail with stunning underwater views. Walk with sharks!",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    BottomSheetContentType.Park -> {
                        Text(
                            text = "Ocean Beach Park",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(16.dp))


                        Text(
                            text = "Features",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "• Beautiful waters\n• Beach volleyball courts",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    BottomSheetContentType.None -> {}
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            showBottomSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}


@Composable
fun ColorButton(color: Int, onClick: (Int) -> Unit) {
    Button(
        onClick = { onClick(color) },
        modifier = Modifier
            .padding(4.dp)
            .size(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.Color(color)
        ),
        content = {}
    )
}

sealed class BottomSheetContentType {
    object None : BottomSheetContentType()
    object Trail : BottomSheetContentType()
    object Park : BottomSheetContentType()
}