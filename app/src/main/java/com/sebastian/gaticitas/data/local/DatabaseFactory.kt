package com.sebastian.gaticitas.data.local

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

object DatabaseFactory {
    private const val DATABASE_NAME = "gaticitas.db"

    fun create(context: Context): AppDatabase {
        val appContext = context.applicationContext
        return Room
            .databaseBuilder<AppDatabase>(
                context = appContext,
                name = appContext.getDatabasePath(DATABASE_NAME).absolutePath,
            ).setDriver(BundledSQLiteDriver())
            .build()
    }
}
