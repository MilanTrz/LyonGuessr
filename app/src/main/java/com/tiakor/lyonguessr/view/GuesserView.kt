package com.tiakor.lyonguessr.view

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.google.android.gms.maps.StreetViewPanoramaView
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.StreetViewPanoramaLocation
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.tiakor.lyonguessr.R
import kotlin.math.round
import kotlin.random.Random

@Composable
fun LyonGuesserGame(
    modifier: Modifier = Modifier,
    navController: NavController,
    showStreetNames: Boolean = true,
    allowStreetMovement: Boolean = true,
    allowStreetRotation: Boolean = true,
    allowStreetZoom: Boolean = true) {
    // bordure de lyon
    val lyonBounds = remember {
        val minLat = 45.70
        val maxLat = 45.80
        val minLng = 4.80
        val maxLng = 4.90
        Pair(
            LatLng(minLat, minLng),
            LatLng(maxLat, maxLng)
        )
    }

    var currentLocation by remember { mutableStateOf(randomLyonLocation(lyonBounds)) }
    var streetViewPanorama by remember { mutableStateOf<com.google.android.gms.maps.StreetViewPanorama?>(null) }
    var hasInitialLocationBeenSet by remember { mutableStateOf(false) }
    var guessLocation by remember { mutableStateOf<LatLng?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var roundScore by remember { mutableIntStateOf(0) }
    var isGuessing by remember { mutableStateOf(true) }
    var distance by remember { mutableDoubleStateOf(0.0) }
    var roundCount by remember { mutableIntStateOf(1) }
    val totalRounds by remember { mutableIntStateOf(5) }

    var isMapExpanded by remember { mutableStateOf(false) }

    // StreetView
    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                StreetViewPanoramaView(ctx).apply {
                    onCreate(null)
                    getStreetViewPanoramaAsync { panorama ->
                        streetViewPanorama = panorama
                        panorama.setPosition(currentLocation)
                        panorama.isStreetNamesEnabled = showStreetNames
                        panorama.isUserNavigationEnabled = allowStreetMovement
                        panorama.isPanningGesturesEnabled = allowStreetRotation
                        panorama.isZoomGesturesEnabled = allowStreetZoom
                        panorama.setOnStreetViewPanoramaChangeListener { location: StreetViewPanoramaLocation? ->
                            if (location != null) {
                                if(!hasInitialLocationBeenSet) {
                                    currentLocation = location.position
                                    hasInitialLocationBeenSet = true
                                    Log.d("StreetView", "Good location set")
                                }
                            } else {
                                Log.d("StreetView", "Location not found")
                                currentLocation = randomLyonLocation(lyonBounds)
                                panorama.setPosition(currentLocation)
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                if (isGuessing) {
                    view.getStreetViewPanoramaAsync { panorama ->
                        panorama.setPosition(currentLocation)
                    }
                }
            }
        )

        Button(
            onClick = {
                streetViewPanorama?.setPosition(currentLocation)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(48.dp)
                .zIndex(11f),
            contentPadding = PaddingValues(0.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.baseline_place_24),
                contentDescription = "Retour position initiale",
                modifier = Modifier.size(30.dp),
                tint = Color.White
            )
        }

        // gère la reduction de map si elle est grande
        if (isMapExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(9f)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { isMapExpanded = false }
                        )
                    }
            )
        }

        // Map (petit/grand)
        Box(
            modifier = Modifier
                .align(if (isMapExpanded) Alignment.BottomCenter else Alignment.BottomEnd)
                .padding(16.dp)
                .size(if (isMapExpanded) 360.dp else 200.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(2.dp, Color.White, RoundedCornerShape(8.dp))
                .zIndex(10f)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(
                        LatLng(
                            (lyonBounds.first.latitude + lyonBounds.second.latitude) / 2,
                            (lyonBounds.first.longitude + lyonBounds.second.longitude) / 2
                        ),
                        12f
                    )
                },
                properties = MapProperties(
                    mapType = MapType.NORMAL,
                    isMyLocationEnabled = false
                ),
                onMapClick = { clickedLocation ->
                    if(isMapExpanded) {
                        if (isGuessing) {
                            guessLocation = clickedLocation
                        }
                    } else {
                        isMapExpanded = true
                    }
                }
            ) {
                guessLocation?.let { location ->
                    Marker(
                        state = MarkerState(position = location),
                        title = "Ton Marqueur",
                    )
                }

                if (!isGuessing) {
                    Marker(
                        state = MarkerState(position = currentLocation),
                        title = "Emplacement actuel",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    )

                    guessLocation?.let { guess ->
                        Polyline(
                            points = listOf(currentLocation, guess),
                            color = Color.Red,
                            width = 5f
                        )
                    }
                }
            }

            // controls
            if (isMapExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    if (isGuessing) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, bottom = 8.dp, end = 64.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xDD000000))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = "Manche $roundCount/$totalRounds, Score: $score",
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "placez le marqueur sur la carte",
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        guessLocation?.let {
                                            distance = distance(currentLocation, it)
                                            roundScore = score(distance)
                                            score += roundScore
                                            isGuessing = false
                                        }
                                    },
                                    enabled = guessLocation != null,
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Valider")
                                }
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, bottom = 8.dp, end = 64.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xDD000000))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    "Distance: ${round(distance).toInt()} mètres",
                                    color = Color.White
                                )
                                Text(
                                    "Score de la manche: $roundScore",
                                    color = Color.White
                                )
                                Text(
                                    "Score total: $score",
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        if (roundCount < totalRounds) {
                                            currentLocation = randomLyonLocation(lyonBounds)
                                            guessLocation = null
                                            isGuessing = true
                                            roundCount++
                                            isMapExpanded = false
                                            hasInitialLocationBeenSet = false
                                        } else {
                                            navController.navigate("endGame/$score")
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(if (roundCount < totalRounds) "Prochaine manche" else "Fin de la partie")
                                }
                            }
                        }
                    }
                }
            }
        }

        // résultats si map en petit
        if (!isMapExpanded && !isGuessing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .padding(end = 216.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0x99000000))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            "Distance: ${round(distance).toInt()} mètres",
                            color = Color.White
                        )
                        Text(
                            "Score de la manche: $roundScore",
                            color = Color.White
                        )
                        Text(
                            "Score total: $score",
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (roundCount < totalRounds) {
                                    currentLocation = randomLyonLocation(lyonBounds)
                                    guessLocation = null
                                    isGuessing = true
                                    roundCount++
                                    hasInitialLocationBeenSet = false
                                } else {
                                    navController.navigate("endGame/$score")
                                }
                            },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(if (roundCount < totalRounds) "Prochaine manche" else "Fin de la partie")
                        }
                    }
                }
            }
        }
    }
}

fun randomLyonLocation(bounds: Pair<LatLng, LatLng>): LatLng {
    val minLat = bounds.first.latitude
    val maxLat = bounds.second.latitude
    val minLng = bounds.first.longitude
    val maxLng = bounds.second.longitude

    val randomLat = minLat + Random.nextDouble() * (maxLat - minLat)
    val randomLng = minLng + Random.nextDouble() * (maxLng - minLng)

    return LatLng(randomLat, randomLng)
}

fun distance(point1: LatLng, point2: LatLng): Double {
    val r = 6371e3 // Rayon terre en mètres
    val lat1 = Math.toRadians(point1.latitude)
    val lat2 = Math.toRadians(point2.latitude)
    val diflat = Math.toRadians(point2.latitude - point1.latitude)
    val diflong = Math.toRadians(point2.longitude - point1.longitude)

    val a = kotlin.math.sin(diflat / 2) * kotlin.math.sin(diflat / 2) +
            kotlin.math.cos(lat1) * kotlin.math.cos(lat2) *
            kotlin.math.sin(diflong / 2) * kotlin.math.sin(diflong / 2)
    val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))

    return r * c
}

fun score(distance: Double): Int {
    return when {
        distance < 100 -> 5000
        else -> (5000 - (distance - 100)).toInt().coerceAtLeast(0)
    }
}