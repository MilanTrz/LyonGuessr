package com.example.lyonguessr.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.lyonguessr.AuthViewModel

@Composable
fun LoginView(modifier: Modifier = Modifier,navController: NavController,authViewModel: AuthViewModel){
    var email by remember { mutableStateOf("") }
    var mdp by remember { mutableStateOf("") }
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment =  Alignment.CenterHorizontally
    ) {
        Text(text = "Page de Connexion", fontSize = 32.sp)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(value = email, onValueChange = {email = it}, label = {Text(text = "Email")} )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(value = mdp, onValueChange = {mdp = it},label = {Text(text = "MotDePasse")} )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            authViewModel.login(email, mdp)
        }) {
            Text(text = "Login")
        }
        TextButton(onClick = {navController.navigate("signup") }) {
            Text(text = "Pas de Compte? Inscrivez Vous !")
        }
    }
}