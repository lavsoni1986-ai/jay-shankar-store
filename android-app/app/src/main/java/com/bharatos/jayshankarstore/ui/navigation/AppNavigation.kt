package com.bharatos.jayshankarstore.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bharatos.jayshankarstore.ui.screens.CatalogScreen
import com.bharatos.jayshankarstore.ui.screens.CategoriesBrandsScreen
import com.bharatos.jayshankarstore.ui.screens.HomeScreen
import com.bharatos.jayshankarstore.ui.screens.ProductDetailScreen
import com.bharatos.jayshankarstore.ui.screens.SavedBasketScreen
import com.bharatos.jayshankarstore.ui.screens.StoreInfoScreen
import com.bharatos.jayshankarstore.ui.theme.MidnightCharcoal
import com.bharatos.jayshankarstore.ui.theme.MutedCopper
import com.bharatos.jayshankarstore.ui.theme.MutedText
import com.bharatos.jayshankarstore.ui.theme.WarmIvory
import com.bharatos.jayshankarstore.ui.theme.WarmSurfaceCard
import com.bharatos.jayshankarstore.ui.viewmodel.StoreViewModel

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab("home", "Home", Icons.Outlined.Home),
    BottomTab("catalog", "Catalogue", Icons.Outlined.Inventory2),
    BottomTab("browse", "Categories", Icons.Outlined.Category),
    BottomTab("store", "Store", Icons.Outlined.Storefront)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(storeViewModel: StoreViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showMainChrome = bottomTabs.any { it.route == currentRoute }
    val basketCount by storeViewModel.basketCount.collectAsState()

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = WarmIvory,
        topBar = {
            if (showMainChrome) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Jay Shankar Store",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("saved_basket") }) {
                            BadgedBox(
                                badge = {
                                    if (basketCount > 0) {
                                        Badge(containerColor = MutedCopper, contentColor = Color.White) {
                                            Text(text = if (basketCount > 99) "99+" else basketCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ShoppingBag,
                                    contentDescription = "Saved & Enquiry Basket"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MidnightCharcoal,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            if (showMainChrome) {
                NavigationBar(containerColor = WarmSurfaceCard) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                if (tab.route == "store" && basketCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = MutedCopper, contentColor = Color.White) {
                                                Text(text = if (basketCount > 99) "99+" else basketCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MidnightCharcoal,
                                selectedTextColor = MidnightCharcoal,
                                indicatorColor = MutedCopper.copy(alpha = 0.2f),
                                unselectedIconColor = MutedText,
                                unselectedTextColor = MutedText
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = storeViewModel,
                    onSearchSubmit = { query ->
                        storeViewModel.applyCatalogFilters(category = null, brand = null, query = query)
                        navigateToTab("catalog")
                    },
                    onCategoryClick = { slug ->
                        storeViewModel.applyCatalogFilters(category = slug, brand = null, query = "")
                        navigateToTab("catalog")
                    },
                    onBrandClick = { slug ->
                        storeViewModel.applyCatalogFilters(category = null, brand = slug, query = "")
                        navigateToTab("catalog")
                    },
                    onProductClick = { slug ->
                        navController.navigate("product/${Uri.encode(slug)}")
                    },
                    onOpenCatalog = {
                        navigateToTab("catalog")
                    }
                )
            }

            composable("catalog") {
                CatalogScreen(
                    viewModel = storeViewModel,
                    onProductClick = { slug ->
                        navController.navigate("product/${Uri.encode(slug)}")
                    }
                )
            }

            composable("browse") {
                CategoriesBrandsScreen(
                    viewModel = storeViewModel,
                    onCategorySelected = { slug ->
                        storeViewModel.applyCatalogFilters(category = slug, brand = null, query = "")
                        navigateToTab("catalog")
                    },
                    onBrandSelected = { slug ->
                        storeViewModel.applyCatalogFilters(category = null, brand = slug, query = "")
                        navigateToTab("catalog")
                    }
                )
            }

            composable("store") {
                StoreInfoScreen()
            }

            composable("saved_basket") {
                SavedBasketScreen(
                    viewModel = storeViewModel,
                    onProductClick = { slug ->
                        navController.navigate("product/${Uri.encode(slug)}")
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "product/{slug}",
                arguments = listOf(navArgument("slug") { type = NavType.StringType })
            ) { backStackEntry ->
                val slug = backStackEntry.arguments?.getString("slug").orEmpty()
                ProductDetailScreen(
                    slug = slug,
                    viewModel = storeViewModel,
                    onOpenBasket = { navController.navigate("saved_basket") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
