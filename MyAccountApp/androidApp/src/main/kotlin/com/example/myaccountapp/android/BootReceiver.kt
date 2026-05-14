package com.example.myaccountapp.android

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.util.Log

/**
 * 系统启动完成后，主动请求重新绑定 NotificationListenerService。
 *
 * 虽然系统在用户授予"通知使用权"后会自动绑定监听服务，但部分 ROM（尤其是国内厂商）
 * 在重启后存在绑定延迟或不绑定的问题，这里主动调用 requestRebind() 提升可靠性。
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            Log.d("BootReceiver", "✅ Boot completed (action=$action), requesting NLS rebind")
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    NotificationListenerService.requestRebind(
                        ComponentName(context, NotificationService::class.java)
                    )
                    Log.d("BootReceiver", "🔄 requestRebind() invoked")
                }
            } catch (e: Exception) {
                Log.w("BootReceiver", "⚠️ requestRebind failed: ${e.localizedMessage}")
            }
        }
    }
}
