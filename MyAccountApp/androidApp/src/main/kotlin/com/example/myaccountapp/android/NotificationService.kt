package com.example.myaccountapp.android

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.myaccountapp.shared.Expense
import com.example.myaccountapp.shared.ExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import java.util.UUID

class NotificationService : NotificationListenerService() {

    private var repository: ExpenseRepository? = null
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private val CHANNEL_ID = "expense_listener_service"
    private var notificationCount = 0  // 用于追踪接收的通知数量

    /** 用于去重，防止同一通知被反复处理（部分 ROM 会重复回调 onNotificationPosted） */
    private val recentlyProcessedKeys = ArrayDeque<String>()
    private val maxRecentKeys = 64

    companion object {
        private const val TAG = "NotificationService"

        // 已知的支付通知来源包名 → 显示名称
        private val SUPPORTED_PACKAGES = mapOf(
            "com.eg.android.AlipayGphone" to "支付宝",
            "com.alipay.android.app" to "支付宝",
            "com.tencent.mm" to "微信",
            "com.wechat.android" to "微信",
            "com.unionpay" to "云闪付",
            "com.unionpay.tsmservice" to "云闪付",
            "com.jingdong.app.mall" to "京东",
            "com.taobao.taobao" to "淘宝"
        )

        // 支出关键字（命中其一即视为支出通知）
        private val EXPENSE_KEYWORDS = listOf(
            "支出", "付款", "支付", "已支付", "支付成功", "付款成功",
            "扫码付款", "扫码支付", "向商家付款", "向", "已付款"
        )

        // 排除关键字（命中其一即忽略，不计为支出）
        private val EXCLUDE_KEYWORDS = listOf(
            "退款", "已退款", "退款成功", "退回", "收款", "收到", "到账",
            "账单还款", "信用卡还款", "余额提醒", "账单提醒"
        )
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "✅ Service onCreate() called")
        createNotificationChannel()

        try {
            val app = application as? MyAccountApplication
            if (app == null) {
                Log.e(TAG, "❌ Application context is not MyAccountApplication")
                return
            }
            repository = app.repository
            Log.d(TAG, "✅ Repository obtained successfully")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to get repository from application: ${e.localizedMessage}", e)
        }
    }

    override fun onStartCommand(intent: android.content.Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "📍 onStartCommand() called")
        return START_STICKY
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d(TAG, "✅ onListenerConnected() - 通知监听服务已连接，可以开始捕获通知！")

        // 在 onCreate 时 application 可能尚未初始化完成 repository；
        // onListenerConnected 时再次尝试取一遍，确保后续可用。
        if (repository == null) {
            try {
                val app = application as? MyAccountApplication
                repository = app?.repository
                Log.d(TAG, if (repository != null) "✅ Repository (re)acquired in onListenerConnected"
                            else "⚠️ Repository still null in onListenerConnected")
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to acquire repository on listener connect: ${e.localizedMessage}", e)
            }
        }
        Log.d(TAG, "📊 Active notifications count: ${activeNotifications?.size ?: 0}")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Log.d(TAG, "⚠️ onListenerDisconnected() - 通知监听服务已断开连接，请求重连…")
        // 主动请求系统重新绑定，提升弱网/系统抖动后的恢复能力（API 24+）
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                NotificationListenerService.requestRebind(
                    android.content.ComponentName(this, NotificationService::class.java)
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "⚠️ requestRebind failed: ${e.localizedMessage}")
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "支出记录监听服务",
                    NotificationManager.IMPORTANCE_LOW
                )
                channel.description = "监听支付相关通知并自动记录"
                val manager = getSystemService(NotificationManager::class.java)
                manager?.createNotificationChannel(channel)
                Log.d(TAG, "Notification channel created")
            } catch (e: Exception) {
                Log.w(TAG, "⚠️ createNotificationChannel failed: ${e.localizedMessage}")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy() called")
        serviceScope.cancel()
    }

    /**
     * 兼容地从 Notification.extras 中读取字符串字段。
     * 支付宝 / 微信常用 SpannableString 等 CharSequence 作为 title / text，
     * 直接调用 getString() 会返回 null，必须用 getCharSequence().toString() 兜底。
     */
    private fun extraString(extras: android.os.Bundle, key: String): String {
        val s = extras.getString(key)
        if (!s.isNullOrEmpty()) return s
        val cs = extras.getCharSequence(key)
        return cs?.toString().orEmpty()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        notificationCount++
        Log.d(TAG, "========== 通知 #$notificationCount ==========")
        Log.d(TAG, "📱 包名: ${sbn.packageName}")

        // 包名快速过滤：不在白名单内的应用直接忽略
        val source = SUPPORTED_PACKAGES[sbn.packageName]
        if (source == null) {
            Log.d(TAG, "⏭️ 未识别的应用，跳过: ${sbn.packageName}")
            return
        }
        Log.d(TAG, "✅ 识别为 $source (${sbn.packageName})")

        // 去重：同一 key 在短时间内只处理一次
        val key = sbn.key ?: "${sbn.packageName}|${sbn.id}|${sbn.postTime}"
        if (recentlyProcessedKeys.contains(key)) {
            Log.d(TAG, "⏭️ 去重：通知 key 已在最近处理过，跳过 ($key)")
            return
        }
        recentlyProcessedKeys.addLast(key)
        while (recentlyProcessedKeys.size > maxRecentKeys) {
            recentlyProcessedKeys.removeFirst()
        }

        val repo = repository
        if (repo == null) {
            Log.w(TAG, "⚠️ Repository not initialized, skipping notification.")
            return
        }

        val extras = sbn.notification?.extras
        if (extras == null) {
            Log.d(TAG, "⏭️ extras 为空，跳过")
            return
        }

        val title = extraString(extras, Notification.EXTRA_TITLE)
        val text = extraString(extras, Notification.EXTRA_TEXT)
        val subText = extraString(extras, Notification.EXTRA_SUB_TEXT)
        val bigText = extraString(extras, Notification.EXTRA_BIG_TEXT)
        val infoText = extraString(extras, Notification.EXTRA_INFO_TEXT)
        val summaryText = extraString(extras, Notification.EXTRA_SUMMARY_TEXT)

        Log.d(TAG, "📨 通知内容:")
        Log.d(TAG, "   Title:   '$title'")
        Log.d(TAG, "   Text:    '$text'")
        Log.d(TAG, "   SubText: '$subText'")
        Log.d(TAG, "   BigText: '$bigText'")
        Log.d(TAG, "   Info:    '$infoText'")
        Log.d(TAG, "   Summary: '$summaryText'")

        val combinedContent = buildString {
            append("Title: ").append(title)
            append(" | Text: ").append(text)
            append(" | SubText: ").append(subText)
            append(" | BigText: ").append(bigText)
            if (infoText.isNotEmpty()) append(" | Info: ").append(infoText)
            if (summaryText.isNotEmpty()) append(" | Summary: ").append(summaryText)
        }
        Log.d(TAG, "📝 组合内容: $combinedContent")

        // Step 1: 排除非支出通知（退款/收款/账单提醒等）
        val matchedExclude = EXCLUDE_KEYWORDS.firstOrNull { combinedContent.contains(it) }
        if (matchedExclude != null) {
            Log.d(TAG, "⏭️ 步骤1: 命中排除关键字 \"$matchedExclude\"，忽略")
            return
        }
        Log.d(TAG, "✅ 步骤1: 通过（非排除类）")

        // Step 2: 必须命中支出关键字
        val matchedExpense = EXPENSE_KEYWORDS.firstOrNull { combinedContent.contains(it) }
        if (matchedExpense == null) {
            Log.d(TAG, "⏭️ 步骤2: 不是支出通知，忽略")
            return
        }
        Log.d(TAG, "✅ 步骤2: 通过（命中关键字 \"$matchedExpense\"）")

        // Step 3: 解析金额（按优先级在多个字段中查找）
        Log.d(TAG, "🔍 步骤3: 开始解析金额...")
        val candidates = listOf(text, bigText, title, subText, infoText, summaryText)
        for (candidate in candidates) {
            if (findAndSaveAmount(candidate, source, combinedContent, repo)) return
        }

        Log.d(TAG, "❌ 步骤3: 无法从支出通知中提取金额 ($source)")
        Log.d(TAG, "========== 通知处理结束 ==========")
    }

    private fun findAndSaveAmount(
        content: String,
        source: String,
        fullNote: String,
        repo: ExpenseRepository
    ): Boolean {
        if (content.isEmpty()) return false

        Log.d(TAG, "🔎 开始在内容中查找金额: '$content'")

        // 支持：¥12.34 / ￥12.34 / RMB 12.34 / 12.34 元 / 人民币 12.34 元
        val regex = """(?:¥|￥|RMB\s*|人民币\s*)\s*([\d,]+(?:\.\d{1,2})?)|([\d,]+(?:\.\d{1,2})?)\s*元"""
            .toRegex(RegexOption.IGNORE_CASE)
        val matchResult = regex.find(content) ?: run {
            Log.d(TAG, "❌ 正则表达式没有匹配: '$content'")
            return false
        }

        val rawAmount = (matchResult.groupValues[1].takeIf { it.isNotEmpty() }
            ?: matchResult.groupValues[2]).replace(",", "")
        val amount = rawAmount.toDoubleOrNull()
        Log.d(TAG, "💰 提取到金额: $amount (raw='$rawAmount')")

        if (amount == null || amount <= 0) {
            Log.d(TAG, "❌ 金额无效")
            return false
        }

        saveToDb(amount, source, fullNote, repo)
        return true
    }

    private fun saveToDb(amount: Double, source: String, note: String, repo: ExpenseRepository) {
        val expense = Expense(
            id = UUID.randomUUID().toString(),
            amount = amount,
            timestamp = System.currentTimeMillis(),
            source = source,
            category = "其他",
            note = note
        )

        Log.d(TAG, "💾 准备保存到数据库: amount=¥$amount, source=$source, id=${expense.id}")

        try {
            // 使用 runBlocking 确保同步完成数据库操作，避免 Service 销毁时数据丢失
            runBlocking {
                repo.insertExpense(expense)
            }
            Log.d(TAG, "✅ 数据库保存成功!")
        } catch (e: Exception) {
            Log.e(TAG, "❌ 数据库写入失败: ${e.localizedMessage}", e)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {}
}
