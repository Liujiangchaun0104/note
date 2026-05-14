package com.example.myaccountapp.android

import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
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

        // 延迟一段时间后打开通知监听设置
        window.decorView.post {
            if (!isNotificationListenerEnabled()) {
                Log.d(TAG, "UI ready, notification listener NOT enabled; opening settings...")
                openNotificationListenerSettings()
            } else {
                Log.d(TAG, "UI ready, notification listener already enabled; skip settings")
            }
        }

        Log.d(TAG, "✅ onCreate completed")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "📱 onResume called")
        // 在应用恢复时再次检查通知监听权限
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

    private fun openNotificationListenerSettings() {
        Log.d(TAG, "🔔 Attempting to open notification listener settings...")
        try {
            // 尝试打开通知监听设置
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            Log.d(TAG, "✅ Opened notification listener settings (ACTION_NOTIFICATION_LISTENER_SETTINGS)")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to open notification listener settings: ${e.localizedMessage}")
            // 尝试备选方案 - 打开应用通知设置
            try {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                intent.putExtra(Settings.EXTRA_CHANNEL_ID, "expense_listener_service")
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                Log.d(TAG, "✅ Opened app notification settings (ACTION_APP_NOTIFICATION_SETTINGS)")
            } catch (e2: Exception) {
                Log.e(TAG, "❌ Backup method also failed: ${e2.localizedMessage}")
                // 最后的备选方案 - 打开应用权限设置
                try {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    intent.data = android.net.Uri.fromParts("package", packageName, null)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    Log.d(TAG, "✅ Opened app details settings (ACTION_APPLICATION_DETAILS_SETTINGS)")
                } catch (e3: Exception) {
                    Log.e(TAG, "❌ All methods failed: ${e3.localizedMessage}")
                }
            }
        }
    }

    private fun checkAndEnableNotificationListener() {
        try {
            Log.d(TAG, "🔎 Checking notification listener service status...")

            if (!isNotificationListenerEnabled()) {
                Log.d(TAG, "❌ Notification listener service NOT enabled")
                Log.d(TAG, "ℹ️ Current listeners: ${Settings.Secure.getString(contentResolver, "enabled_notification_listeners")}")
                Log.d(TAG, "📍 Please manually enable: Settings → Apps → Special App Access → Notification Access → Enable '串串小记'")
                // 再次尝试打开设置
                openNotificationListenerSettings()
            } else {
                Log.d(TAG, "✅ Notification listener service is ENABLED and active")
                val componentName = ComponentName(this, NotificationService::class.java)
                Log.d(TAG, "🔄 Requesting notification listener rebind: ${componentName.flattenToString()}")
                NotificationListenerService.requestRebind(componentName)
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error checking notification listener service: ${e.localizedMessage}", e)
        }
    }

    private fun isNotificationListenerEnabled(): Boolean {
        val componentName = ComponentName(this, NotificationService::class.java)
        val cn = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return cn?.contains(componentName.flattenToString()) == true
    }
}
