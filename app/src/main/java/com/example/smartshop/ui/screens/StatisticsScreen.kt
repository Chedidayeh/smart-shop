package com.example.smartshop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartshop.ui.viewmodel.ProductViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun StatisticsScreen(viewModel: ProductViewModel) {

    val total = viewModel.totalProducts.collectAsState(initial = 0).value
    val value = viewModel.totalStockValue.collectAsState(initial = 0.0).value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Statistiques",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Nombre total de produits : $total")
                Text("Valeur totale du stock : $value DT")
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        SimpleBarChart(total = total, value = value)
    }
}

@Composable
fun SimpleBarChart(total: Int, value: Double) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Text("Graphique (simple)", fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(20.dp))

        // Bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {

            // Bar 1: Total Products
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height((total * 10).dp)
                    .background(MaterialTheme.colorScheme.primary)
            )

            // Bar 2: Stock Value / 10 (scaled)
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height((value / 10).dp)
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Produits")
            Text("Valeur/10")
        }
    }
}
