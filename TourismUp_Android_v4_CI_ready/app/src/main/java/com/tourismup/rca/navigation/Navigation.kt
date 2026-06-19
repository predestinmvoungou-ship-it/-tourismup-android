package com.tourismup.rca.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tourismup.rca.ui.screens.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Explore : Screen("explore")
    object Circuits : Screen("circuits")
    object CircuitDetail : Screen("circuit/{circuitId}") {
        fun createRoute(circuitId: String) = "circuit/$circuitId"
    }
    object Marketplace : Screen("marketplace")
    object ProductDetail : Screen("product/{productId}") {
        fun createRoute(productId: String) = "product/$productId"
    }
    object ArtisanDetail : Screen("artisan/{artisanId}") {
        fun createRoute(artisanId: String) = "artisan/$artisanId"
    }
    object GuideDetail : Screen("guide/{guideId}") {
        fun createRoute(guideId: String) = "guide/$guideId"
    }
    object Map : Screen("map")
    object Bookings : Screen("bookings")
    object Orders : Screen("orders")
    object Profile : Screen("profile")
    object Community : Screen("community")

    // AUTHENTICATION
    object Login : Screen("login")
    object Register : Screen("register")

    // CART & WALLET
    object Cart : Screen("cart")
    object Wallet : Screen("wallet")
}

@Composable
fun TourismUpNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(Screen.Explore.route) {
            ExploreScreen(navController)
        }
        composable(Screen.Circuits.route) {
            CircuitsScreen(navController)
        }
        composable(Screen.CircuitDetail.route) { backStackEntry ->
            val circuitId = backStackEntry.arguments?.getString("circuitId") ?: ""
            CircuitDetailScreen(navController, circuitId)
        }
        composable(Screen.Marketplace.route) {
            MarketplaceScreen(navController)
        }
        composable(Screen.ProductDetail.route) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ProductDetailScreen(navController, productId)
        }
        composable(Screen.ArtisanDetail.route) { backStackEntry ->
            val artisanId = backStackEntry.arguments?.getString("artisanId") ?: ""
            ArtisanDetailScreen(navController, artisanId)
        }
        composable(Screen.GuideDetail.route) { backStackEntry ->
            val guideId = backStackEntry.arguments?.getString("guideId") ?: ""
            GuideDetailScreen(navController, guideId)
        }
        composable(Screen.Map.route) {
            MapScreen(navController)
        }
        composable(Screen.Bookings.route) {
            BookingsScreen(navController)
        }
        composable(Screen.Orders.route) {
            OrdersScreen(navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
        composable(Screen.Community.route) {
            CommunityScreen(navController)
        }

        // AUTH
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController)
        }

        // CART & WALLET
        composable(Screen.Cart.route) {
            CartScreen(navController)
        }
        composable(Screen.Wallet.route) {
            WalletScreen(navController)
        }
    }
}
