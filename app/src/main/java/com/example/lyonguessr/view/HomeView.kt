package com.example.lyonguessr.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.lyonguessr.AuthState
import com.example.lyonguessr.AuthViewModel

@Composable
fun HomeView(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel){
    val authState = authViewModel.authState.observeAsState()
    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Unauthentificated-> navController.navigate("login")
            else -> Unit

        }
    }
}