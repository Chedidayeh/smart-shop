package com.example.smartshop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.smartshop.ui.screens.AddProductScreen
import com.example.smartshop.ui.screens.EditProductScreen
import com.example.smartshop.ui.screens.LoginScreen
import com.example.smartshop.ui.screens.MainScreen
import com.example.smartshop.ui.screens.RegisterScreen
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
        composable(Routes.Register.route) {
            RegisterScreen(navController)
        }
        composable(Routes.Main.route) {
            MainScreen(mainNavController = navController, productViewModel = productViewModel)
        }
        composable(Routes.AddProduct.route) {
            AddProductScreen(navController, productViewModel)
        }
        composable(
            route = Routes.EditProduct.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            EditProductScreen(navController, id, productViewModel)
        }
    }
}
