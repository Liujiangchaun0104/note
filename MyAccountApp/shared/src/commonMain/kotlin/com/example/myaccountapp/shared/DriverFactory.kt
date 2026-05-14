package com.example.myaccountapp.shared

import app.cash.sqldelight.db.SqlDriver

// Correct: The constructor parameter has no `val` or `var`.
expect class DriverFactory(context: Any) {
    fun createDriver(): SqlDriver
}
