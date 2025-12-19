package com.example.smartshop.navigation

sealed class Routes(val route: String) {
    data object Login : Routes("login")
    data object Register : Routes("register")
    data object Main : Routes("main") // New route for the main screen

    data object AddProduct : Routes("add_product")
    data object EditProduct : Routes("edit_product/{id}") {
        fun withId(id: Int) = "edit_product/$id"
    }
}
