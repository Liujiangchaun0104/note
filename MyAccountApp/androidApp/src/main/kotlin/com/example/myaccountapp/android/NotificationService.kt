package com.example.myaccountapp.android

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.myaccountapp.shared.Expense
import com.example.myaccountapp.shared.ExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import java.util.UUID

class NotificationService : NotificationListenerService() {

    private lateinit var repository: ExpenseRepository
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private val CHANNEL_ID = "expense_listener_service"
    private var notificationCount = 0  // 用于追踪接收的通知数量

    override fun onCreate() {
        super.onCreate()
        Log.d("NotificationService", "✅ Service onCreate() called")
        
        try {
            val app = application as? MyAccountApplication
            if (app == null) {
                Log.e("NotificationService", "❌ Application context is not MyAccountApplication")
                return
            }
            repository = app.repository
            Log.d("NotificationService", "✅ Repository obtained successfully")
        } catch (e: Exception) {
            Log.e("NotificationService", "❌ Failed to get repository from application: ${e.localizedMessage}", e)
        }
    }

    override fun onStartCommand(intent: android.content.Intent?, flags: Int, startId: Int): Int {
        Log.d("NotificationService", "📍 onStartCommand() called")
        return START_STICKY
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotificationService", "✅ onListenerConnected() - 通知监听服务已连接，可以开始捕获通知！")
        Log.d("NotificationService", "📊 Active notifications count: ${activeNotifications?.size ?: 0}")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Log.d("NotificationService", "⚠️ onListenerDisconnected() - 通知监听服务已断开连接")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "支出记录监听服务",
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "监听支付相关通知并自动记录"
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
            Log.d("NotificationService", "Notification channel created")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("NotificationService", "Service onDestroy() called")
        serviceScope.cancel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        notificationCount++
        Log.d("NotificationService", "========== 通知 #$notificationCount ==========")
        Log.d("NotificationService", "📱 包名: ${sbn.packageName}")
        
        // 打印所有通知，用于诊断
        Log.d("NotificationService", "🔍 所有通知摘要:")
        activeNotifications?.forEach { notification ->
            Log.d("NotificationService", "   - ${notification.packageName}")
        }
        
        if (!::repository.isInitialized) {
            Log.w("NotificationService", "⚠️ Repository not initialized, skipping notification. Package=${sbn.packageName}")
            return
        }

        val packageName = sbn.packageName
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val subText = extras.getCharSequence("android.subText")?.toString() ?: ""
        val bigText = extras.getCharSequence("android.bigText")?.toString() ?: ""

        Log.d("NotificationService", "📨 通知内容:")
        Log.d("NotificationService", "   Title: '$title'")
        Log.d("NotificationService", "   Text: '$text'")
        Log.d("NotificationService", "   SubText: '$subText'")
        Log.d("NotificationService", "   BigText: '$bigText'")

        // 首先，打印所有收到的通知包名用于诊断
        Log.d("NotificationService", "🔍 通知来源应用判断:")

        val source = when (packageName) {
            "com.eg.android.AlipayGphone" -> {
                Log.d("NotificationService", "✅ 识别为支付宝 (com.eg.android.AlipayGphone)")
                "支付宝"
            }
            "com.tencent.mm" -> {
                Log.d("NotificationService", "✅ 识别为微信 (com.tencent.mm)")
                "微信"
            }
            "com.alipay.android.app" -> {
                Log.d("NotificationService", "✅ 识别为支付宝 (com.alipay.android.app)")
                "支付宝"
            }
            "com.wechat.android" -> {
                Log.d("NotificationService", "✅ 识别为微信 (com.wechat.android)")
                "微信"
            }
            else -> {
                Log.d("NotificationService", "⏭️ 未识别的应用，跳过: $packageName")
                return
            }
        }

        val combinedContent = "Title: $title | Text: $text | SubText: $subText | BigText: $bigText"
        Log.d("NotificationService", "📝 组合内容: $combinedContent")

        // Step 1: 明确忽略退款
        if (combinedContent.contains("退款")) {
            Log.d("NotificationService", "⏭️ 步骤1: 忽略退款通知")
            return
        }
        Log.d("NotificationService", "✅ 步骤1: 通过（不是退款）")

        // Step 2: 明确确认这是一个支出通知
        val isExpense = combinedContent.contains("支出") || combinedContent.contains("付款") || combinedContent.contains("支付") || 
                       combinedContent.contains("已支付") || combinedContent.contains("支付成功") || combinedContent.contains("付款成功")
        if (!isExpense) {
            Log.d("NotificationService", "⏭️ 步骤2: 不是支出通知，忽略")
            Log.d("NotificationService", "   检查内容: 支出=${combinedContent.contains("支出")}, 付款=${combinedContent.contains("付款")}, 支付=${combinedContent.contains("支付")}")
            return
        }
        Log.d("NotificationService", "✅ 步骤2: 通过（是支出）")

        // Step 3: 仅在确认是有效支出后，尝试解析金额
        Log.d("NotificationService", "🔍 步骤3: 开始解析金额...")
        // 如果在文本中找到成功，立即返回
        if (findAndSaveAmount(text, source, combinedContent)) {
            return
        }
        // 如果文本失败，则尝试标题
        if (findAndSaveAmount(title, source, combinedContent)) {
            return
        }
        // 尝试 subText
        if (findAndSaveAmount(subText, source, combinedContent)) {
            return
        }
        // 尝试 bigText
        if (findAndSaveAmount(bigText, source, combinedContent)) {
            return
        }

        Log.d("NotificationService", "❌ 步骤3: 无法从支出通知中提取金额 ($source)")
        Log.d("NotificationService", "========== 通知处理结束 ==========")
    }

    private fun findAndSaveAmount(content: String, source: String, fullNote: String): Boolean {
        if (content.isEmpty()) {
            Log.d("NotificationService", "⏭️ findAndSaveAmount: 内容为空")
            return false
        }

        Log.d("NotificationService", "🔎 开始在内容中查找金额: '$content'")

        val regex = """(?:¥|￥)\s*([\d,]+\.?\d*)|([\d,]+\.?\d*)\s*元""".toRegex()
        val matchResult = regex.find(content)
        
        if (matchResult != null) {
            Log.d("NotificationService", "✅ 正则表达式匹配成功")
            Log.d("NotificationService", "   groupValues[1]: '${matchResult.groupValues[1]}'")
            Log.d("NotificationService", "   groupValues[2]: '${matchResult.groupValues[2]}'")
        } else {
            Log.d("NotificationService", "❌ 正则表达式没有匹配: '$content'")
            return false
        }
        
        val amountStr = (matchResult.groupValues[1].takeIf { it.isNotEmpty() } 
                         ?: matchResult.groupValues[2]).replace(",", "")
        
        Log.d("NotificationService", "💲 提取的金额字符串: '$amountStr'")
        
        if (amountStr.isNotEmpty()) {
            val amount = amountStr.toDoubleOrNull()
            Log.d("NotificationService", "💰 转换后的金额: $amount")
            
            if (amount != null && amount > 0) {
                Log.d("NotificationService", "✅ 金额有效: ¥$amount (来自 $source)")
                saveToDb(amount, source, fullNote)
                return true
            } else {
                Log.d("NotificationService", "❌ 金额无效: amount=$amount (需要 > 0)")
            }
        }
        return false
    }

    private fun saveToDb(amount: Double, source: String, note: String) {
        val expense = Expense(
            id = UUID.randomUUID().toString(),
            amount = amount,
            timestamp = System.currentTimeMillis(),
            source = source,
            category = "其他",
            note = note
        )
        
        Log.d("NotificationService", "💾 准备保存到数据库:")
        Log.d("NotificationService", "   ID: ${expense.id}")
        Log.d("NotificationService", "   金额: ¥${expense.amount}")
        Log.d("NotificationService", "   来源: ${expense.source}")
        Log.d("NotificationService", "   时间: ${expense.timestamp}")
        Log.d("NotificationService", "   备注: ${expense.note}")
        
        try {
            // 使用 runBlocking 确保同步完成数据库操作，避免 Service 销毁时数据丢失
            runBlocking {
                repository.insertExpense(expense)
            }
            Log.d("NotificationService", "✅ 数据库保存成功!")
            Log.d("NotificationService", "📨 ========== 通知处理成功完成 ==========")
        } catch (e: Exception) {
            Log.e("NotificationService", "❌ 数据库写入失败: ${e.localizedMessage}", e)
            e.printStackTrace()
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {}
}