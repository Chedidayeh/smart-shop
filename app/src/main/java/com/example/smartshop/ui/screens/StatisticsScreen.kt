package com.example.smartshop.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartshop.data.Product
import com.example.smartshop.ui.theme.* 
import com.example.smartshop.ui.viewmodel.ProductViewModel
import java.io.File
import java.io.FileWriter
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: ProductViewModel = hiltViewModel()) {
    val totalProducts by viewModel.totalProducts.collectAsState(initial = 0)
    val totalStockValue by viewModel.totalStockValue.collectAsState(initial = 0.0)
    val products by viewModel.products.collectAsState(initial = emptyList())
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Stats Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    label = "Total Products",
                    value = totalProducts.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Stock Value",
                    value = formatCurrency(totalStockValue),
                    modifier = Modifier.weight(1f)
                )
            }

            // Bar Chart
            OverviewBarChart(
                total = totalProducts,
                value = totalStockValue
            )

            // Pie Chart for Product Value Distribution
            if (products.isNotEmpty()) {
                ProductValuePieChart(products = products)
            }

            // Export Button
            Button(
                onClick = { exportToCSV(context, products) },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(
                    Icons.Filled.Archive,
                    contentDescription = "Export Icon",
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text("Export to CSV")
            }
        }
    }
}

@Composable
fun ProductValuePieChart(products: List<Product>) {
    val topN = 5
    val sortedProducts = products.sortedByDescending { it.price * it.quantity }
    val topProducts = sortedProducts.take(topN)
    val otherProductsValue = sortedProducts.drop(topN).sumOf { it.price * it.quantity }
    val totalValue = products.sumOf { it.price * it.quantity }

    val chartData = topProducts.map { it.name to (it.price * it.quantity) } + if (otherProductsValue > 0) listOf("Other" to otherProductsValue) else emptyList()
    val percentages = chartData.map { (_, value) -> (value / totalValue).toFloat() }
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.primaryContainer.copy(alpha=0.6f),
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha=0.8f),
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha=0.7f)
    )

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Inventory Value Distribution", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PieChart(percentages = percentages, colors = colors, modifier = Modifier.size(150.dp))
                Spacer(Modifier.width(24.dp))
                ChartLegend(chartData = chartData, colors = colors)
            }
        }
    }
}


@Composable
fun PieChart(percentages: List<Float>, colors: List<Color>, modifier: Modifier = Modifier) {
    var animationPlayed by remember { mutableStateOf(false) }
    val animateSweep by animateFloatAsState(
        targetValue = if (animationPlayed) 360f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "pieChartAnimation"
    )

    LaunchedEffect(Unit) { animationPlayed = true }

    Canvas(modifier = modifier) {
        var startAngle = -90f
        percentages.forEachIndexed { index, percentage ->
            val sweep = percentage * animateSweep
            drawArc(
                color = colors[index],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 60f, cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

@Composable
fun ChartLegend(chartData: List<Pair<String, Double>>, colors: List<Color>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chartData.forEachIndexed { index, data ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(colors[index]))
                Spacer(Modifier.width(8.dp))
                Text(data.first, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, elevation = CardDefaults.cardElevation(4.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OverviewBarChart(total: Int, value: Double) {
    val maxValue = maxOf(total.toFloat(), value.toFloat(), 1f)
    var startAnimation by remember { mutableStateOf(false) }
    val productHeight by animateFloatAsState(
        targetValue = if (startAnimation) (total / maxValue) else 0f,
        animationSpec = tween(1000),
        label = "productHeight"
    )
    val valueHeight by animateFloatAsState(
        targetValue = if (startAnimation) (value.toFloat() / maxValue) else 0f,
        animationSpec = tween(1000),
        label = "valueHeight"
    )

    LaunchedEffect(Unit) { startAnimation = true }

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Inventory Overview", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                Bar(productHeight, MaterialTheme.colorScheme.primary, "Products", total.toString())
                Bar(valueHeight, MaterialTheme.colorScheme.secondary, "Value", formatCurrency(value))
            }
        }
    }
}

@Composable
fun RowScope.Bar(heightFraction: Float, color: Color, label: String, value: String) {
    val barWidth = 60.dp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.height(200.dp)
    ) {
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(barWidth)
                .fillMaxHeight(heightFraction)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(color)
        )
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 12.sp)
    }
}

private fun formatCurrency(value: Double): String {
    return NumberFormat.getCurrencyInstance(Locale("fr", "TN")).format(value)
}

private fun exportToCSV(context: Context, products: List<Product>) {
    val fileName = "products.csv"
    val file = File(context.cacheDir, fileName)
    try {
        FileWriter(file).use { writer ->
            writer.append("ID,Name,Quantity,Price\n")
            products.forEach { product ->
                val escapedName = product.name.replace("\"", "\"\"")
                writer.append("${product.id},\"$escapedName\",${product.quantity},${product.price}\n")
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share CSV file"))
    } catch (e: Exception) {
        Toast.makeText(context, "Error exporting to CSV: ${e.message}", Toast.LENGTH_LONG).show()
        e.printStackTrace()
    }
}

