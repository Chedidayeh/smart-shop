package com.example.smartshop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.smartshop.ui.screens.AddProductScreen
import com.example.smartshop.ui.screens.EditProductScreen
import com.example.smartshop.ui.screens.LoginScreen
import com.example.smartshop.ui.screens.MainScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.Login.route
    ) {
        composable(Routes.Login.route) {
            LoginScreen(navController)
        }
        composable(Routes.Main.route) {
            MainScreen(mainNavController = navController)
        }
        composable(Routes.AddProduct.route) {
            AddProductScreen(navController)
        }
        composable(Routes.EditProduct.route) { backStack ->
            val id = backStack.arguments?.getString("id")!!.toInt()
            EditProductScreen(navController, id)
        }
    }
}
