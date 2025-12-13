package com.example.smartshop.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartshop.navigation.BottomNavItem
import com.example.smartshop.ui.viewmodel.ProductViewModel

/* =========================================================
   LOCAL STYLES (CSS-like, scoped to this file only)
   ========================================================= */

private object MainDimens {
    val contentPadding = 0.dp
    val navElevation = 8.dp
    val navIconSize = 24.dp
}

private object MainColors {
    @Composable
    fun navContainer() = MaterialTheme.colorScheme.surface

    @Composable
    fun selected() = MaterialTheme.colorScheme.primary

    @Composable
    fun unselected() = MaterialTheme.colorScheme.onSurfaceVariant
}

private object MainText {
    @Composable
    fun navLabel() = MaterialTheme.typography.labelSmall
}

private object MainModifiers {
    fun contentPadding(innerPadding: PaddingValues) =
        Modifier.padding(innerPadding)
}

/* =========================================================
   MAIN SCREEN
   ========================================================= */

@Composable
fun MainScreen(
    mainNavController: NavController,
    productViewModel: ProductViewModel
) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { innerPadding ->
        Box(
            modifier = MainModifiers.contentPadding(innerPadding)
        ) {
            BottomNavGraph(
                mainNavController = mainNavController,
                navController = navController,
                productViewModel = productViewModel
            )
        }
    }
}

/* =========================================================
   BOTTOM NAV BAR
   ========================================================= */

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Stats
    )

    NavigationBar(
        containerColor = MainColors.navContainer(),
        tonalElevation = MainDimens.navElevation
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            val selected = currentRoute == item.route

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        navController.graph.startDestinationRoute?.let { route ->
                            popUpTo(route) { saveState = true }
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MainText.navLabel()
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MainColors.selected(),
                    selectedTextColor = MainColors.selected(),
                    unselectedIconColor = MainColors.unselected(),
                    unselectedTextColor = MainColors.unselected(),
                    indicatorColor = MainColors.selected().copy(alpha = 0.12f)
                )
            )
        }
    }
}

/* =========================================================
   NAV GRAPH
   ========================================================= */

@Composable
fun BottomNavGraph(
    mainNavController: NavController,
    navController: NavHostController,
    productViewModel: ProductViewModel
) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Home.route
    ) {
        composable(BottomNavItem.Home.route) {
            HomeScreen(
                navController = mainNavController,
                productViewModel = productViewModel
            )
        }
        composable(BottomNavItem.Stats.route) {
            StatisticsScreen()
        }
    }
}
