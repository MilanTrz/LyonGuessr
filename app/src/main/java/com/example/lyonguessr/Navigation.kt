package com.example.lyonguessr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lyonguessr.view.CreateGameView
import com.example.lyonguessr.view.EndGame
import com.example.lyonguessr.view.HomeView
import com.example.lyonguessr.view.LoginView
import com.example.lyonguessr.view.LyonGuesserGame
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
        composable("createGame"){
            CreateGameView(modifier,navController)
        }
        composable(route = "game/{showStreetNames}/{allowStreetMovement}/{allowStreetRotation}/{allowStreetZoom}",
            arguments = listOf(
                navArgument("showStreetNames") { type = NavType.BoolType; defaultValue = true },
                navArgument("allowStreetMovement") { type = NavType.BoolType; defaultValue = true },
                navArgument("allowStreetRotation") { type = NavType.BoolType; defaultValue = true },
                navArgument("allowStreetZoom") { type = NavType.BoolType; defaultValue = true }
            )
        ) { backStackEntry ->
                val showStreetNames = backStackEntry.arguments?.getBoolean("showStreetNames") ?: true
                val allowStreetMovement = backStackEntry.arguments?.getBoolean("allowStreetMovement") ?: true
                val allowStreetRotation = backStackEntry.arguments?.getBoolean("allowStreetRotation") ?: true
                val allowStreetZoom = backStackEntry.arguments?.getBoolean("allowStreetZoom") ?: true

                LyonGuesserGame(modifier,navController,showStreetNames,allowStreetMovement,allowStreetRotation,allowStreetZoom)
        }

        composable(route="endGame/{score}",
            arguments = listOf(
                navArgument("score") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            EndGame(modifier,navController, authViewModel,score)
        }

    }  )
}
