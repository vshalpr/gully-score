package com.example.gullyscore.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MatchEntity::class, OverEntity::class, DeliveryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase: RoomDatabase() {

    abstract fun matchDao(): MatchDao
    abstract fun overDao(): OverDao
    abstract fun deliveryDao(): DeliveryDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    klass = AppDatabase::class.java,
                    name ="gully_score.db"
                ).build().also { database ->
                    INSTANCE = database
                }
            }
        }
    }
}