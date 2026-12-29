package com.hectorzaga.tarjeterodigital.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CardGroupEntity::class, BusinessCardEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TarjeteroDatabase : RoomDatabase() {
    abstract fun dao(): TarjeteroDao

    companion object {
        @Volatile
        private var INSTANCE: TarjeteroDatabase? = null

        fun getInstance(context: Context): TarjeteroDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TarjeteroDatabase::class.java,
                    "tarjetero_digital.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
