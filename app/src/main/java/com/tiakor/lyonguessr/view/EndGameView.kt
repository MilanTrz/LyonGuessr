package com.tiakor.lyonguessr.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lyonguessr.R
import androidx.compose.runtime.LaunchedEffect
import com.tiakor.lyonguessr.model.AuthViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@Composable
fun EndGame(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel,
    score: Int = 0
) {

    LaunchedEffect(key1 = score) {
        val userId = authViewModel.getID().toString()
        val db = Firebase.firestore
        val statsRef = db.collection("statistiques").document(userId)

        // Get current stats to update them
        statsRef.get().addOnSuccessListener { document ->
            if (document != null && document.exists()) {
                // Update existing stats
                val currentNbParties = document.getLong("NbParties")?.toInt() ?: 0
                val currentPointsMoyen = document.getLong("PointsMoyen")?.toInt() ?: 0
                val currentMaxPoints = document.getLong("NombrePointsMax")?.toInt() ?: 0

                // Calculate new values
                val newNbParties = currentNbParties + 1
                val newPointsMoyen = ((currentPointsMoyen * currentNbParties) + score) / newNbParties
                val newMaxPoints = if (score > currentMaxPoints) score else currentMaxPoints

                // Update the document
                val updates = hashMapOf<String, Any>(
                    "NbParties" to newNbParties,
                    "PointsMoyen" to newPointsMoyen,
                    "NombrePointsMax" to newMaxPoints
                )

                statsRef.update(updates)
                    .addOnSuccessListener {
                        Log.d("EndGame", "Statistics successfully updated!")
                    }
                    .addOnFailureListener { e ->
                        Log.e("EndGame", "Error updating statistics", e)
                    }
            } else {
                // Create new stats document
                val newStats = hashMapOf(
                    "NbParties" to 1,
                    "PointsMoyen" to score,
                    "NombrePointsMax" to score
                )

                statsRef.set(newStats)
                    .addOnSuccessListener {
                        Log.d("EndGame", "Statistics successfully created!")
                    }
                    .addOnFailureListener { e ->
                        Log.e("EndGame", "Error creating statistics", e)
                    }
            }
        }.addOnFailureListener { e ->
            Log.e("EndGame", "Error getting current statistics", e)
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.fondlyonaccueil),
            contentDescription = "Arrière-plan de l'application",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Partie terminée !",
                fontSize = 32.sp,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Votre score: $score",
                fontSize = 24.sp,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Image(
                painter = painterResource(id = R.drawable.logomobile),
                contentDescription = "Logo de l'application",
                modifier = Modifier.padding(16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { navController.navigate("createGame") }
            ) {
                Text("Rejouer")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate("home") }
            ) {
                Text("Retour au menu")
            }
        }
    }
}