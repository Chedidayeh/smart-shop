package com.example.smartshop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController

import com.example.smartshop.ui.screens.LoginScreen
import com.example.smartshop.ui.screens.HomeScreen
import com.example.smartshop.ui.viewmodel.ProductViewModel


@Composable
fun AppNavGraph(navController: NavHostController, productViewModel: ProductViewModel) {
    NavHost(
        navController = navController,
        startDestination = Routes.Login.route
    ) {
        composable(Routes.Login.route) {
            LoginScreen(navController)
        }
        composable(Routes.Home.route) {
            HomeScreen()
        }
    }
}
