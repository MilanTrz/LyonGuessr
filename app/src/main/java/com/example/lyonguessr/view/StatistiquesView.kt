package com.example.lyonguessr.view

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

@Composable
fun StatistiquesView(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel) {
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

            Text(text = "Nombre de parties :")
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Points Moyen:")
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Nombre de points max :")
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Temps de jeu:")
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate("home") }
            ) {
                Text("Retour à l'accueil")
            }
        }
    }
}
