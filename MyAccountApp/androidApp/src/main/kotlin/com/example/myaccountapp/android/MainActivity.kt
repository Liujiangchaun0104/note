package com.example.myaccountapp.android

import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.util.Log
import com.example.myaccountapp.shared.App

class MainActivity : ComponentActivity() {

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
        private const val TAG = "MainActivity"
    }

    /**
     * 标记是否已经在本次会话中提示过用户去开启通知监听权限。
     * 避免每次 onResume 都跳转设置页，导致用户陷入死循环。
     */
    private var hasPromptedForNotificationAccess = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(TAG, "🚀 onCreate called")

        // 初始化应用
        val app = application as MyAccountApplication
        val expenseRepository = app.repository
        val userProfileRepository = app.userProfileRepository
        val checkInTaskRepository = app.checkInTaskRepository

        setContent {
            App(expenseRepository = expenseRepository, userProfileRepository = userProfileRepository, checkInTaskRepository = checkInTaskRepository)
        }

        // 立即请求所有权限（不等待UI）
        Log.d(TAG, "立即请求权限...")
        requestStoragePermissions()

        Log.d(TAG, "✅ onCreate completed")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "📱 onResume called")
        // 在应用恢复时检查通知监听权限。
        // 仅当未授权且本次会话尚未提示过时，才跳转设置页，避免无限循环。
        window.decorView.post {
            checkAndEnableNotificationListener()
        }
    }

    private fun requestStoragePermissions() {
        Log.d(TAG, "📋 Checking storage and notification permissions...")

        val permissionsToRequest = mutableListOf<String>()

        // Android 13+ 需要 POST_NOTIFICATIONS 权限来发送通知
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Log.d(TAG, "❌ POST_NOTIFICATIONS not granted, requesting...")
                permissionsToRequest.add(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                Log.d(TAG, "✅ POST_NOTIFICATIONS already granted")
            }

            // Android 13+ 使用新的媒体权限
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.READ_MEDIA_IMAGES
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_IMAGES)
            }
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.READ_MEDIA_VIDEO
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_VIDEO)
            }
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.READ_MEDIA_AUDIO
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_AUDIO)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Android 12 及以下使用旧的存储权限
                if (ContextCompat.checkSelfPermission(
                        this,
                        android.Manifest.permission.READ_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    Log.d(TAG, "❌ READ_EXTERNAL_STORAGE not granted")
                    permissionsToRequest.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                } else {
                    Log.d(TAG, "✅ READ_EXTERNAL_STORAGE already granted")
                }

                if (ContextCompat.checkSelfPermission(
                        this,
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    Log.d(TAG, "❌ WRITE_EXTERNAL_STORAGE not granted")
                    permissionsToRequest.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    Log.d(TAG, "✅ WRITE_EXTERNAL_STORAGE already granted")
                }
            }

        // 如果有未授予的权限，立即请求
        if (permissionsToRequest.isNotEmpty()) {
            Log.d(TAG, "🔔 Requesting ${permissionsToRequest.size} permissions: $permissionsToRequest")
            try {
                ActivityCompat.requestPermissions(
                    this,
                    permissionsToRequest.toTypedArray(),
                    PERMISSION_REQUEST_CODE
                )
                Log.d(TAG, "📢 Permission request dialog shown")
            } catch (e: Exception) {
                Log.e(TAG, "❌ Error requesting permissions", e)
            }
        } else {
            Log.d(TAG, "✨ All storage permissions already granted")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        Log.d(TAG, "onRequestPermissionsResult: requestCode=$requestCode")

        if (requestCode == PERMISSION_REQUEST_CODE) {
            for (i in permissions.indices) {
                val permission = permissions[i]
                val result = if (i < grantResults.size) grantResults[i] else PackageManager.PERMISSION_DENIED

                if (result == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "✅ GRANTED: $permission")
                } else {
                    Log.d(TAG, "❌ DENIED: $permission")
                }
            }
        }
    }

    /**
     * 打开系统的"通知使用权"设置页。
     *
     * 注意：不要使用 FLAG_ACTIVITY_CLEAR_TASK，否则会清空 App 自身的任务栈，
     * 用户从设置页返回时会被带到桌面而不是 App 内部，造成"App 一打开就消失"的体验。
     */
    private fun openNotificationListenerSettings() {
        Log.d(TAG, "🔔 Attempting to open notification listener settings...")
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            startActivity(intent)
            Log.d(TAG, "✅ Opened notification listener settings (ACTION_NOTIFICATION_LISTENER_SETTINGS)")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to open notification listener settings: ${e.localizedMessage}")
            // 备选方案：打开应用详情页
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = android.net.Uri.fromParts("package", packageName, null)
                startActivity(intent)
                Log.d(TAG, "✅ Opened app details settings as fallback")
            } catch (e2: Exception) {
                Log.e(TAG, "❌ All methods failed: ${e2.localizedMessage}")
            }
        }
    }

    /**
     * 判断当前应用的 NotificationListenerService 是否已被用户授权。
     */
    private fun isNotificationListenerEnabled(): Boolean {
        return try {
            val componentName = ComponentName(this, NotificationService::class.java)
            val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
            val enabled = flat != null && (flat.contains(componentName.flattenToString()) ||
                flat.contains(componentName.flattenToShortString()))
            Log.d(TAG, "🔎 Notification listener enabled = $enabled (flat=$flat)")
            enabled
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error reading enabled_notification_listeners: ${e.localizedMessage}", e)
            false
        }
    }

    private fun checkAndEnableNotificationListener() {
        try {
            Log.d(TAG, "🔎 Checking notification listener service status...")

            if (isNotificationListenerEnabled()) {
                Log.d(TAG, "✅ Notification listener service is ENABLED and active")
                // 主动请求系统重新绑定监听器，确保服务被立即拉起（API 24+）
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        android.service.notification.NotificationListenerService.requestRebind(
                            ComponentName(this, NotificationService::class.java)
                        )
                        Log.d(TAG, "🔄 requestRebind() called")
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "⚠️ requestRebind failed: ${e.localizedMessage}")
                }
                hasPromptedForNotificationAccess = false
                return
            }

            Log.d(TAG, "❌ Notification listener service NOT enabled")
            // 仅在本次会话中第一次发现未授权时跳转一次，避免死循环
            if (!hasPromptedForNotificationAccess) {
                hasPromptedForNotificationAccess = true
                Log.d(TAG, "📍 Prompting user to enable notification access (one-shot)")
                openNotificationListenerSettings()
            } else {
                Log.d(TAG, "ℹ️ Already prompted this session; not re-opening settings to avoid loop")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error checking notification listener service: ${e.localizedMessage}", e)
        }
    }
}
