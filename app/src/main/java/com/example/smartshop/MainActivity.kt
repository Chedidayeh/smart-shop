package com.example.smartshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.smartshop.data.AppDatabase
import com.example.smartshop.data.ProductRepository
import com.example.smartshop.navigation.AppNavGraph
import com.example.smartshop.ui.theme.SmartShopTheme
import com.example.smartshop.ui.viewmodel.ProductViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "smartshop.db"
        ).build()
        val repository = ProductRepository(db.productDao())
        val productViewModel = ProductViewModel(repository)
        setContent {
            SmartShopTheme {
                val navController = rememberNavController()
                AppNavGraph(navController, productViewModel)
            }
        }
    }
}
