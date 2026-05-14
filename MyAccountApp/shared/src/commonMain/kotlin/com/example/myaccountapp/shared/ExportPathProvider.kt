package com.example.myaccountapp.shared

/**
 * 获取导出目录的列表
 * 这是一个 expect 函数，在不同的平台有不同的实现
 */
expect fun getExportDirectoriesList(): List<String>
