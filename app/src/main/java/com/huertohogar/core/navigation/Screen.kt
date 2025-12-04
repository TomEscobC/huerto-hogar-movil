package com.huertohogar.core.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")  // Product list
    object ProductDetail : Screen("productdetail/{productId}") {
        fun createRoute(productId: Long) = "productdetail/$productId"
    }
    object Cart : Screen("cart")
    object Orders : Screen("orders")
    object Settings : Screen("settings")
    object Admin : Screen("admin")
    object Notifications : Screen("notifications")
    object Camera : Screen("camera")
    object Gallery : Screen("gallery")
}