package com.example.lyonguessr

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tiakor.lyonguessr.R
import com.tiakor.lyonguessr.model.AuthState
import com.tiakor.lyonguessr.model.AuthViewModel


@Composable
fun RegisterView(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel){
    var email by remember { mutableStateOf("") }
    var mdp by remember { mutableStateOf("") }
    var pseudo by remember { mutableStateOf("") }
    val authState = authViewModel.authState.observeAsState()
    val context = LocalContext.current


    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Authentificated -> navController.navigate("home")
            is AuthState.Error -> Toast.makeText(context,
                (authState.value as AuthState.Error).message,Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.fondlyonaccueil),
            contentDescription = "Arriere-plan de l'application",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Page d'inscription", fontSize = 32.sp, fontFamily = FontFamily.SansSerif)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = pseudo,
                onValueChange = { pseudo = it },
                colors =  OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = androidx.compose.ui.graphics.Color.Cyan
                ),
                label = { Text(text = "Pseudonyme",fontFamily = FontFamily.SansSerif) })
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                colors =  OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = androidx.compose.ui.graphics.Color.Cyan
                ),
                label = { Text(text = "Email",fontFamily = FontFamily.SansSerif) })
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = mdp,
                onValueChange = { mdp = it },
                colors =  OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = androidx.compose.ui.graphics.Color.Cyan
                ),
                visualTransformation = PasswordVisualTransformation(),
                label = { Text(text = "Mot De Passe") })
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                if(email.isEmpty() || mdp.isEmpty() || pseudo.isEmpty()){
                    Toast.makeText(context, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                } else {
                    authViewModel.signup(email, mdp, pseudo)
                }
            }) {
                Text(text = "Inscription")
            }
            TextButton(onClick = { navController.navigate("login") }) {
                Text(text = "Déja un compte? Connecter-vous")
            }
        }
    }
}