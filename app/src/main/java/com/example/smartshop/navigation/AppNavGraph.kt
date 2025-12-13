package com.example.smartshop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import com.example.smartshop.ui.screens.AddProductScreen
import com.example.smartshop.ui.screens.EditProductScreen

import com.example.smartshop.ui.screens.LoginScreen
import com.example.smartshop.ui.screens.HomeScreen
import com.example.smartshop.ui.screens.ProductListScreen
import com.example.smartshop.ui.screens.StatisticsScreen
import com.example.smartshop.ui.viewmodel.ProductViewModel


@Composable
fun AppNavGraph(
    navController: NavHostController,
    productViewModel: ProductViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Login.route
    ) {

        composable(Routes.Login.route) {
            LoginScreen(navController)
        }

        composable(Routes.Home.route) {
            HomeScreen(navController)
        }

        composable(Routes.ProductList.route) {
            ProductListScreen(navController, productViewModel)
        }

        composable(Routes.AddProduct.route) {
            AddProductScreen(navController, productViewModel)
        }

        composable(Routes.EditProduct.route) { backStack ->
            val id = backStack.arguments?.getString("id")!!.toInt()
            EditProductScreen(navController, productViewModel, id)
        }

        composable(Routes.Stats.route) {
            StatisticsScreen(productViewModel)
        }
    }
}

