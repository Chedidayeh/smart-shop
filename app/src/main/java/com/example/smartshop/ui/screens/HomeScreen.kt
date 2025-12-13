package com.example.smartshop.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.smartshop.data.Product
import com.example.smartshop.navigation.Routes
import com.example.smartshop.ui.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, productViewModel: ProductViewModel = hiltViewModel()) {
    val products by productViewModel.products.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    val filteredProducts = products.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SmartShop Dashboard") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Routes.AddProduct.route) }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Product")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Dashboard Summary
            DashboardSummary(products = products)

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search Products") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                singleLine = true
            )

            if (filteredProducts.isEmpty()) {
                EmptyState(isSearchActive = searchQuery.isNotEmpty())
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        ProductListItem(
                            product = product,
                            onEdit = { navController.navigate(Routes.EditProduct.withId(product.id)) },
                            onDelete = { productToDelete = product }
                        )
                    }
                }
            }
        }
    }

    productToDelete?.let {
        DeleteConfirmationDialog(
            productName = it.name,
            onConfirm = {
                productViewModel.deleteProduct(it)
                productToDelete = null
            },
            onDismiss = { productToDelete = null }
        )
    }
}

@Composable
fun DashboardSummary(products: List<Product>) {
    val totalValue = products.sumOf { it.price * it.quantity }
    val lowStockCount = products.count { it.quantity <= 5 }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StatCard("Total Products", products.size.toString(), Modifier.weight(1f))
        StatCard("Total Value", formatCurrency(totalValue), Modifier.weight(1f))
        StatCard("Low Stock", lowStockCount.toString(), Modifier.weight(1f), isWarning = lowStockCount > 0)
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier, isWarning: Boolean = false) {
    val contentColor = if (isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}

@Composable
fun ProductListItem(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Inventory2, null, tint = MaterialTheme.colorScheme.secondary)
            Column(Modifier.padding(12.dp).weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                Text("${product.quantity} in stock | ${formatCurrency(product.price)} each", style = MaterialTheme.typography.bodyMedium)
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, "Actions")
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(text = { Text("Edit") }, onClick = { onEdit(); showMenu = false }, leadingIcon = { Icon(Icons.Default.Edit, null)})
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { onDelete(); showMenu = false }, leadingIcon = { Icon(Icons.Default.Delete, null)})
                }
            }
        }
    }
}

@Composable
fun EmptyState(modifier: Modifier = Modifier, isSearchActive: Boolean) {
    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val message = if(isSearchActive) "No products match your search." else "Tap the '+' button to add a product."
            Icon(Icons.Filled.ShoppingBag, "Empty state icon", modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
            Spacer(Modifier.height(16.dp))
            Text(text = "No Products Found", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(text = message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun DeleteConfirmationDialog(productName: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Product") },
        text = { Text("Are you sure you want to delete '$productName'? This action cannot be undone.") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Delete")
            }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun formatCurrency(value: Double): String {
    return NumberFormat.getCurrencyInstance(Locale("fr", "TN")).format(value)
}
