package com.example.myaccountapp.shared

import android.os.Environment
import java.io.File

/**
 * Android 实现：获取导出目录的优先级列表
 * 使用 Android Context API 获取真实的外部存储路径
 */
actual fun getExportDirectoriesList(): List<String> {
    val dirSet = linkedSetOf<String>()  // 使用 Set 自动去重，保持插入顺序
    
    // 1. 首先尝试公共文档目录（用户可直接访问）
    try {
        val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        if (documentsDir != null) {
            val path = documentsDir.absolutePath
            dirSet.add(path)
            println("[DEBUG] Added public DOCUMENTS: $path")
        }
    } catch (e: Exception) {
        println("[DEBUG] Failed to get public DOCUMENTS: ${e.message}")
    }
    
    // 2. 尝试下载目录
    try {
        val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (downloadDir != null) {
            val path = downloadDir.absolutePath
            dirSet.add(path)
            println("[DEBUG] Added public DOWNLOADS: $path")
        }
    } catch (e: Exception) {
        println("[DEBUG] Failed to get public DOWNLOADS: ${e.message}")
    }
    
    // 3. 直接添加 /storage/emulated/0/Documents（确保能找到）
    try {
        val storageDocuments = File("/storage/emulated/0/Documents")
        if (storageDocuments.exists()) {
            val path = storageDocuments.absolutePath
            dirSet.add(path)
            println("[DEBUG] Added /storage/emulated/0/Documents: $path")
        }
    } catch (e: Exception) {
        println("[DEBUG] Failed to add /storage/emulated/0/Documents: ${e.message}")
    }
    
    // 4. 尝试应用私有数据目录（作为备选）
    dirSet.add("/sdcard/Android/data/com.example.myaccountapp.android.dev/files")
    dirSet.add("/sdcard/Android/data/com.example.myaccountapp/files")
    
    val result = dirSet.toList()
    println("[DEBUG] Directory list built with ${result.size} unique paths")
    result.forEachIndexed { idx, path -> println("[DEBUG]   [$idx] $path") }
    
    return result
}
