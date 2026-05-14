package com.example.myaccountapp.shared

import app.cash.sqldelight.db.SqlDriver
import com.example.myaccountapp.db.AppDatabase

fun createDatabase(driver: SqlDriver): AppDatabase {
    return AppDatabase(driver)
}
