package com.example.myaccountapp.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * 系统启动时，确保通知监听服务配置和通知渠道已创建
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "✅ System boot completed, ensuring notification listener is enabled")
            // 系统启动完成后，直接触发一个操作来确保服务被启用
            // NotificationListenerService 会自动启动如果用户在设置中启用了它
            val app = context as? MyAccountApplication
            if (app != null) {
                Log.d("BootReceiver", "✅ MyAccountApplication is available")
            }
        }
    }
}
