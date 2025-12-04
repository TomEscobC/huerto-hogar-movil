package com.huertohogar.core.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.huertohogar.core.database.dao.ProductDao
import com.huertohogar.core.database.dao.CartItemDao
import com.huertohogar.core.database.dao.OrderDao
import com.huertohogar.data.models.Product
import com.huertohogar.data.models.CartItem
import com.huertohogar.data.models.Order
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

@Database(
    entities = [Product::class, CartItem::class, Order::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartItemDao(): CartItemDao
    abstract fun orderDao(): OrderDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "huerto_hogar_database"
                )
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}