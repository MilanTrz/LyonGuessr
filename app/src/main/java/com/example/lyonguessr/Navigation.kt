package com.example.lyonguessr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lyonguessr.view.HomeView
import com.example.lyonguessr.view.LoginView
import com.example.lyonguessr.view.StatistiquesView

@Composable
fun Navigation(modifier: Modifier = Modifier,authViewModel: AuthViewModel){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login", builder = {
        composable("login"){
            LoginView(modifier,navController,authViewModel)
        }
        composable("signup"){
            Inscription(modifier,navController,authViewModel)
        }
        composable("home"){
            HomeView(modifier,navController,authViewModel)
        }
        composable("statistiques"){
            StatistiquesView(modifier,navController,authViewModel)
        }

    }  )
}
