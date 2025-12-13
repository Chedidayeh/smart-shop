package com.example.smartshop.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartshop.ui.viewmodel.ProductViewModel
import androidx.compose.ui.Alignment
import androidx.core.content.FileProvider
import com.example.smartshop.data.Product
import java.io.File
import java.io.FileWriter

@Composable
fun StatisticsScreen(viewModel: ProductViewModel) {

    val total = viewModel.totalProducts.collectAsState(initial = 0).value
    val value = viewModel.totalStockValue.collectAsState(initial = 0.0).value
    val products = viewModel.products.collectAsState(initial = emptyList()).value
    val context = LocalContext.current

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

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { exportToCSV(context, products) }) {
            Text("Export to CSV")
        }

        Spacer(modifier = Modifier.height(40.dp))

        SimpleBarChart(total = total, value = value)
    }
}

private fun exportToCSV(context: Context, products: List<Product>) {
    val fileName = "products.csv"
    val file = File(context.cacheDir, fileName)
    file.delete()

    try {
        val fileWriter = FileWriter(file)

        // Write header
        fileWriter.append("ID,Name,Quantity,Price\n")

        // Write product data
        products.forEach {
            fileWriter.append("${it.id},${it.name},${it.quantity},${it.price}\n")
        }

        fileWriter.flush()
        fileWriter.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share CSV"))

    } catch (e: Exception) {
        Toast.makeText(context, "Error exporting to CSV", Toast.LENGTH_SHORT).show()
        e.printStackTrace()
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
