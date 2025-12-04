package com.huertohogar.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.huertohogar.core.di.AppContainer
import com.huertohogar.core.navigation.Screen
import com.huertohogar.ui.screens.dashboard.ProductListScreen
import com.huertohogar.ui.screens.dashboard.ProductListViewModel
import com.huertohogar.ui.screens.dashboard.ProductListViewModelFactory
import com.huertohogar.ui.screens.login.LoginScreen
import com.huertohogar.ui.screens.login.LoginViewModel
import com.huertohogar.ui.screens.login.LoginViewModelFactory
import com.huertohogar.ui.screens.productdetail.ProductDetailScreen
import com.huertohogar.ui.screens.productdetail.ProductDetailViewModel
import com.huertohogar.ui.screens.productdetail.ProductDetailViewModelFactory
import com.huertohogar.ui.screens.cart.CartScreen
import com.huertohogar.ui.screens.cart.CartViewModel
import com.huertohogar.ui.screens.cart.CartViewModelFactory
import com.huertohogar.ui.screens.orders.OrdersScreen
import com.huertohogar.ui.screens.orders.OrdersViewModel
import com.huertohogar.ui.screens.orders.OrdersViewModelFactory
import com.huertohogar.ui.screens.settings.SettingsScreen
import com.huertohogar.ui.screens.settings.SettingsViewModel
import com.huertohogar.ui.screens.settings.SettingsViewModelFactory
import com.huertohogar.ui.screens.admin.AdminScreen
import com.huertohogar.ui.screens.admin.AdminViewModel
import com.huertohogar.ui.screens.admin.AdminViewModelFactory
import com.huertohogar.ui.screens.notifications.NotificationsScreen
import com.huertohogar.ui.screens.notifications.NotificationsViewModel
import com.huertohogar.ui.screens.notifications.NotificationsViewModelFactory
import com.huertohogar.ui.screens.camera.CameraScreen
import com.huertohogar.ui.screens.gallery.GalleryScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(
                    AppContainer.authRepository,
                    AppContainer.userRepository
                )
            )
            LoginScreen(
                navController = navController,
                viewModel = loginViewModel
            )
        }
        composable(Screen.Dashboard.route) {
            val productListViewModel: ProductListViewModel = viewModel(
                factory = ProductListViewModelFactory(
                    AppContainer.productRepository,
                    AppContainer.authRepository,
                    AppContainer.userRepository
                )
            )
            ProductListScreen(
                navController = navController,
                viewModel = productListViewModel
            )
        }
        composable(Screen.ProductDetail.route) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")?.toLong() ?: -1
            val productDetailViewModel: ProductDetailViewModel = viewModel(
                factory = ProductDetailViewModelFactory(AppContainer.productRepository)
            )
            ProductDetailScreen(
                navController = navController,
                productId = productId,
                viewModel = productDetailViewModel
            )
        }
        composable(Screen.Cart.route) {
            val cartViewModel: CartViewModel = viewModel(
                factory = CartViewModelFactory(AppContainer.productRepository)
            )
            CartScreen(
                navController = navController,
                viewModel = cartViewModel
            )
        }
        composable(Screen.Orders.route) {
            // Get current user ID from Firebase Auth
            val userId = AppContainer.authRepository.currentUser()?.uid ?: ""
            val ordersViewModel: OrdersViewModel = viewModel(
                factory = OrdersViewModelFactory(AppContainer.productRepository, userId)
            )
            OrdersScreen(
                navController = navController,
                viewModel = ordersViewModel
            )
        }
        composable(Screen.Settings.route) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(AppContainer.authRepository)
            )
            SettingsScreen(
                navController = navController,
                viewModel = settingsViewModel
            )
        }
        composable(Screen.Admin.route) {
            val adminViewModel: AdminViewModel = viewModel(
                factory = AdminViewModelFactory(
                    AppContainer.productRepository,
                    AppContainer.userRepository
                )
            )
            AdminScreen(
                navController = navController,
                viewModel = adminViewModel
            )
        }

        // Pantalla de Notificaciones
        composable(Screen.Notifications.route) {
            val notificationsViewModel: NotificationsViewModel = viewModel(
                factory = NotificationsViewModelFactory(
                    AppContainer.notificationRepository,
                    AppContainer.authRepository
                )
            )
            NotificationsScreen(
                navController = navController,
                viewModel = notificationsViewModel
            )
        }

        // Pantalla de Cámara (CameraX API nativa)
        composable(Screen.Camera.route) {
            CameraScreen(
                navController = navController,
                onImageCaptured = { uri ->
                    // Manejar la imagen capturada
                }
            )
        }

        // Pantalla de Galería (API nativa)
        composable(Screen.Gallery.route) {
            GalleryScreen(
                navController = navController,
                onImageSelected = { uri ->
                    // Manejar la imagen seleccionada
                }
            )
        }
    }
}