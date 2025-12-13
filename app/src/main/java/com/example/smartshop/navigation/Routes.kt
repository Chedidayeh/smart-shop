package com.example.smartshop.navigation

sealed class Routes(val route: String) {
    data object Login : Routes("login")
    data object Home : Routes("home")

    data object Stats : Routes("stats")

    data object ProductList : Routes("product_list")
    data object AddProduct : Routes("add_product")
    data object EditProduct : Routes("edit_product/{id}") {
        fun withId(id: Int) = "edit_product/$id"
    }
}
