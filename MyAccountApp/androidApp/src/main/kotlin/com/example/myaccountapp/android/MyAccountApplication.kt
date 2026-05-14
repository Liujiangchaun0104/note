package com.example.myaccountapp.android

import android.app.Application
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.preference.PreferenceManager
import android.util.Log
import com.example.myaccountapp.shared.DriverFactory
import com.example.myaccountapp.shared.Expense
import com.example.myaccountapp.shared.ExpenseRepository
import com.example.myaccountapp.shared.UserProfileRepository
import com.example.myaccountapp.shared.CheckInTaskRepository
import com.example.myaccountapp.shared.createDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject

// 全局应用实例（用于文件操作）
var appContext: android.app.Application? = null

class MyAccountApplication : Application() {
    lateinit var repository: ExpenseRepository
    lateinit var userProfileRepository: UserProfileRepository
    lateinit var checkInTaskRepository: CheckInTaskRepository

    override fun onCreate() {
        super.onCreate()
        Log.d("MyAccountApplication", "🚀 Application onCreate() started")
        
        try {
            // 设置全局应用实例
            appContext = this
            Log.d("MyAccountApplication", "✅ Global app context set")
            
            val driverFactory = DriverFactory(applicationContext)
            Log.d("MyAccountApplication", "✅ DriverFactory created")
            
            val database = createDatabase(driverFactory.createDriver())
            Log.d("MyAccountApplication", "✅ Database created")
            
            repository = ExpenseRepository(database)
            userProfileRepository = UserProfileRepository(database)
            checkInTaskRepository = CheckInTaskRepository(database)
            Log.d("MyAccountApplication", "✅ All repositories initialized")
            
            Log.d("MyAccountApplication", "ℹ️ NotificationService will be started by system when user enables notification access")
            Log.d("MyAccountApplication", "✅ Application initialization complete")
        } catch (e: Exception) {
            Log.e("MyAccountApplication", "❌ Error in onCreate: ${e.localizedMessage}", e)
            throw RuntimeException("Failed to initialize MyAccountApplication", e)
        }
    }
    
    private fun importBackupDataSync() {
        try {
            // 从 Assets 读取 all_expenses_merged.jsonl 文件
            val inputStream = assets.open("all_expenses_merged.jsonl")
            val content = inputStream.bufferedReader().use { it.readText() }
            inputStream.close()
            
            var importCount = 0
            var errorCount = 0
            
            content.split("\n").forEach { line ->
                if (line.trim().isNotEmpty()) {
                    try {
                        val jsonObj = JSONObject(line.trim())
                        
                        // 将不符合新分类的转换为"其他"
                        val category = when {
                            jsonObj.has("category") -> when (jsonObj.getString("category")) {
                                "衣", "食", "住", "行", "其他" -> jsonObj.getString("category")
                                else -> {
                                    println("[DEBUG_MYACC] Unknown category: ${jsonObj.getString("category")}, converting to 其他")
                                    "其他"
                                }
                            }
                            else -> "其他"
                        }
                        
                        val expense = Expense(
                            id = jsonObj.getString("id"),
                            amount = jsonObj.getDouble("amount"),
                            timestamp = jsonObj.getLong("timestamp"),
                            source = jsonObj.getString("source"),
                            category = category,
                            note = jsonObj.optString("note", "")
                        )
                        
                        // 同步插入
                        runBlocking {
                            repository.insertExpense(expense)
                        }
                        importCount++
                    } catch (e: Exception) {
                        errorCount++
                        println("[DEBUG_MYACC] Failed to import record: ${e.localizedMessage}")
                    }
                }
            }
            
            println("[DEBUG_MYACC] Data import completed. Total: $importCount records imported, $errorCount errors")
        } catch (e: Exception) {
            println("[DEBUG_MYACC] Data import error: ${e.localizedMessage}")
            e.printStackTrace()
        }
    }
    
    @Deprecated("Use importBackupDataSync instead")
    private suspend fun importBackupData(prefs: SharedPreferences) {
        try {
            // 从 Assets 读取 expenses.jsonl 文件
            val inputStream = assets.open("expenses.jsonl")
            val content = inputStream.bufferedReader().use { it.readText() }
            inputStream.close()
            
            var importCount = 0
            content.split("\n").forEach { line ->
                if (line.trim().isNotEmpty()) {
                    try {
                        val jsonObj = JSONObject(line.trim())
                        
                        // 将不符合新分类的转换为"其他"
                        val category = when (jsonObj.getString("category")) {
                            "衣", "食", "住", "行", "其他" -> jsonObj.getString("category")
                            else -> "其他"
                        }
                        
                        val expense = Expense(
                            id = jsonObj.getString("id"),
                            amount = jsonObj.getDouble("amount"),
                            timestamp = jsonObj.getLong("timestamp"),
                            source = jsonObj.getString("source"),
                            category = category,
                            note = jsonObj.getString("note")
                        )
                        repository.insertExpense(expense)
                        importCount++
                    } catch (e: Exception) {
                        println("[DEBUG_MYACC] Failed to import record: ${'$'}e")
                    }
                }
            }
            
            // 标记已导入
            prefs.edit().putBoolean("data_imported", true).apply()
            println("[DEBUG_MYACC] Data import completed. Total: $importCount records")
        } catch (e: Exception) {
            println("[DEBUG_MYACC] Data import error: ${e.localizedMessage}")
        }
    }
}

