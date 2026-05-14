package com.example.myaccountapp.shared

import android.content.Context
import android.util.Log
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.myaccountapp.db.AppDatabase

// Correct: constructor parameter `context` has no `val` or `var`.
actual class DriverFactory actual constructor(context: Any) {
    private val androidContext = context as Context

    actual fun createDriver(): SqlDriver {
        try {
            // AndroidSqliteDriver 会自动根据 Schema 创建或迁移数据库
            val driver = AndroidSqliteDriver(AppDatabase.Schema, androidContext, "app.db")
            Log.d("DriverFactory", "✅ Database driver created successfully")
            return driver
        } catch (e: Exception) {
            Log.e("DriverFactory", "❌ Critical error creating driver", e)
            throw e
        }
    }
}
