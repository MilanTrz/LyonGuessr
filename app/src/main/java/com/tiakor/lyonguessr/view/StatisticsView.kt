package com.tiakor.lyonguessr.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import com.tiakor.lyonguessr.model.AuthViewModel
import com.tiakor.lyonguessr.R
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight

@Composable
fun StatisticsView(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel) {
    val db = Firebase.firestore
    var nbParties by remember{mutableStateOf("0")}
    var nbPointsMoyen by remember{mutableStateOf("0")}
    var nbPointsMax by remember{mutableStateOf("0")}
    val document = db.collection("statistiques").document(authViewModel.getID().toString())
    Log.d("ProblemeIden","Identifiant :" + authViewModel.getID().toString() )
    document.get().addOnCompleteListener{ task ->
        if (task.isSuccessful){
            val doc = task.result
            nbParties = (doc.get("NbParties") ?: "0").toString()
            nbPointsMoyen = (doc.get("PointsMoyen") ?: "0").toString()
            nbPointsMax = (doc.get("NombrePointsMax") ?: "0").toString()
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
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Vos Statistiques",
                fontSize = 32.sp,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.padding(bottom = 24.dp),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            StatItem(title = "Nombre de parties :", value = nbParties)
            StatItem(title = "Points moyen :", value = nbPointsMoyen)
            StatItem(title = "Nombre de points max :", value = nbPointsMax)


            Button(
                onClick = { navController.navigate("home") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Retour à l'accueil", fontSize = 18.sp)
            }
        }
    }
}
@Composable
fun StatItem(title: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Text(text = title, fontSize = 18.sp, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
