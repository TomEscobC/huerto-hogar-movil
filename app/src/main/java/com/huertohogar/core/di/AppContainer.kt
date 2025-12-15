package com.huertohogar.core.di

import android.content.Context
import com.huertohogar.core.database.AppDatabase
import com.huertohogar.core.firebase.FirebaseUtil
import com.huertohogar.data.repositories.*

/**
 * Simple dependency injection container for the app
 * This provides all the necessary repositories and services
 * Estructura bajo patrón MVVM
 */
object AppContainer {

    private lateinit var applicationContext: Context

    /**
     * Must be called from Application.onCreate()
     */
    fun initialize(context: Context) {
        applicationContext = context.applicationContext
    }

    // Database
    private val database by lazy {
        AppDatabase.getDatabase(applicationContext)
    }

    // DAOs
    private val productDao by lazy { database.productDao() }
    private val cartItemDao by lazy { database.cartItemDao() }
    private val orderDao by lazy { database.orderDao() }

    // Firebase Auth Repository
    val authRepository: FirebaseAuthRepository by lazy {
        FirebaseAuthRepository(FirebaseUtil.getAuth())
    }

    // Local Product Repository
    private val localProductRepository by lazy {
        ProductRepositoryImpl(productDao, cartItemDao, orderDao)
    }

    // Firebase Product Repository
    private val firebaseProductRepository by lazy {
        FirebaseProductRepositoryImpl(FirebaseUtil.getFirestore())
    }

    // Combined Product Repository (uses both local and Firebase)
    val productRepository: CombinedProductRepository by lazy {
        CombinedProductRepository(localProductRepository, firebaseProductRepository)
    }

    // Firebase User Repository
    val userRepository: UserRepository by lazy {
        FirebaseUserRepository(FirebaseUtil.getFirestore())
    }

    // Review Repository (Microservicio de Reseñas)
    val reviewRepository: ReviewRepository by lazy {
        ReviewRepository(FirebaseUtil.getFirestore())
    }

    // Notification Repository (Microservicio de Notificaciones)
    val notificationRepository: NotificationRepository by lazy {
        NotificationRepository(FirebaseUtil.getFirestore())
    }
}
