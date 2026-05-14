package com.example.myaccountapp.shared

import kotlinx.serialization.Serializable
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus

@Serializable
data class CheckInTask(
    val id: String,
    val name: String,
    val createdAt: Long,
    val lastCompletedAt: Long?,
    val completionStreak: Int,
    val isCompletedToday: Boolean
)

// 扩展函数：判断昨天是否完成以维持连胜
fun CheckInTask.isStreakMaintained(currentTimestamp: Long): Boolean {
    if (lastCompletedAt == null) return false
    
    val lastCompletedDate = Instant.fromEpochMilliseconds(lastCompletedAt)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    
    val previousDate = Instant.fromEpochMilliseconds(currentTimestamp)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
        .minus(DatePeriod(days = 1))
    
    return lastCompletedDate == previousDate
}

// 扩展函数：获取任务状态描述
fun CheckInTask.getStatusText(): String {
    return when {
        isCompletedToday -> "已完成"
        completionStreak > 0 -> "未完成"
        else -> "未开始"
    }
}
