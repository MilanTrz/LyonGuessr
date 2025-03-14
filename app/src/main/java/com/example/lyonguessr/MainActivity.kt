package com.example.lyonguessr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.example.lyonguessr.ui.theme.LyonGuessrTheme
import com.google.android.gms.maps.model.*
import com.google.android.gms.maps.StreetViewPanoramaView
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlin.math.round
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LyonGuessrTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LyonGuesserGame(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun LyonGuesserGame(modifier: Modifier = Modifier) {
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
    var guessLocation by remember { mutableStateOf<LatLng?>(null) }
    var score by remember { mutableStateOf(0) }
    var roundScore by remember { mutableStateOf(0) }
    var isGuessing by remember { mutableStateOf(true) }
    var distance by remember { mutableStateOf(0.0) }
    var roundCount by remember { mutableStateOf(1) }
    var totalRounds by remember { mutableStateOf(5) }

    var isMapExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                StreetViewPanoramaView(ctx).apply {
                    onCreate(null)
                    getStreetViewPanoramaAsync { panorama ->
                        panorama.setPosition(currentLocation)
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

        // a trouver :clique où on peut traver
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
                    if (isGuessing) {
                        guessLocation = clickedLocation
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
                                .padding(start = 8.dp, bottom = 8.dp,end = 64.dp),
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
                                .padding(start = 8.dp, bottom = 8.dp,end = 64.dp),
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
                                        } else {
                                            currentLocation = randomLyonLocation(lyonBounds)
                                            guessLocation = null
                                            score = 0
                                            isGuessing = true
                                            roundCount = 1
                                            isMapExpanded = false
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(if (roundCount < totalRounds) "Prochaine manche" else "Nouvelle Partie")
                                }
                            }
                        }
                    }
                }
            }

            // Invisible clickable overlay to expand the map
            if (!isMapExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { isMapExpanded = true }
                            )
                        }
                        .background(Color.Transparent)
                )
            }
        }

        // résultats si map en petit
        if (!isMapExpanded && !isGuessing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .padding(end = 216.dp) // Leave space for minimap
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
                                    } else {
                                        currentLocation = randomLyonLocation(lyonBounds)
                                        guessLocation = null
                                        score = 0
                                        isGuessing = true
                                        roundCount = 1
                                    }
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(if (roundCount < totalRounds) "Prochaine manche" else "Nouvelle Partie")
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
        distance < 300 -> 4000
        distance < 800 -> 3000
        distance < 1500 -> 2000
        distance < 3000 -> 1000
        distance < 5000 -> 500
        else -> 100
    }
}