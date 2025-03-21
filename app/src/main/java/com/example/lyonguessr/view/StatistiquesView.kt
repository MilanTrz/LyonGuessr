package com.example.lyonguessr.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lyonguessr.AuthViewModel
import com.example.lyonguessr.R
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
@Composable
fun StatistiquesView(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel) {
    val db = Firebase.firestore
    var nbParties by remember{mutableStateOf("")}
    var nbPointsMoyen by remember{mutableStateOf("")}
    var nbPointsMax by remember{mutableStateOf("")}
    var TempsJeu by remember{mutableStateOf("")}
    val document = db.collection("statistiques").document(authViewModel.getID().toString())
    Log.d("ProblemeIden","Identifiant :" + authViewModel.getID().toString() )
    document.get().addOnCompleteListener{ task ->
        if (task.isSuccessful){
            val doc = task.result
            nbParties = doc.get("NbParties").toString()
            nbPointsMoyen = doc.get("PointsMoyen").toString()
            nbPointsMax = doc.get("NombrePointsMax").toString()
            TempsJeu = doc.get("Temps de jeu").toString()
            Log.d("FirebaseStat", "Cached document data: ${doc?.data}")
        } else {
            Log.e("FirebaseStat", "Cached get failed: ", task.exception)
        }
        }
    Box( modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondlyonaccueil),
            contentDescription = "Arriere-plan de l'application",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Vos Statistiques", fontSize = 32.sp, fontFamily = FontFamily.SansSerif)
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Nombre de parties :" +  nbParties)
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Points Moyen:" + nbPointsMoyen)
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Nombre de points max :" + nbPointsMax)
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Temps de jeu:" + TempsJeu)
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate("home") }
            ) {
                Text("Retour à l'accueil")
            }
        }
    }
}
