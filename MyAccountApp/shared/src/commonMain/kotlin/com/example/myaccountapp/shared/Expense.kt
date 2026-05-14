package com.example.myaccountapp.shared

import kotlinx.serialization.Serializable

@Serializable
data class Expense(
    val id: String,
    val amount: Double,
    val timestamp: Long,
    val source: String,
    val category: String,
    val note: String
)
