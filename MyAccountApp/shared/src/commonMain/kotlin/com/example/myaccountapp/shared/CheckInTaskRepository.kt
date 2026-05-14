package com.example.myaccountapp.shared

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.example.myaccountapp.db.AppDatabase
import com.example.myaccountapp.db.CheckInTaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant

class CheckInTaskRepository(database: AppDatabase) {
    private val queries = database.appDatabaseQueries

    suspend fun insertOrUpdateCheckInTask(task: CheckInTask) = withContext(Dispatchers.IO) {
        try {
            println("[DEBUG_MYACC] insertOrUpdateCheckInTask PRE id=${task.id} name=${task.name}")
            queries.insertOrUpdateCheckInTask(
                id = task.id,
                name = task.name,
                createdAt = task.createdAt,
                lastCompletedAt = task.lastCompletedAt,
                completionStreak = task.completionStreak.toLong(),
                isCompletedToday = if (task.isCompletedToday) 1 else 0
            )
            println("[DEBUG_MYACC] insertOrUpdateCheckInTask DONE id=${task.id}")
        } catch (e: Throwable) {
            println("[DEBUG_MYACC] insertOrUpdateCheckInTask ERROR id=${task.id} e=${e.localizedMessage}")
            throw e
        }
    }

    fun getAllCheckInTasks(): Flow<List<CheckInTask>> {
        return queries.selectAllCheckInTasks()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { tasks -> tasks.map { it.toCheckInTask() } }
    }

    suspend fun getCheckInTaskById(id: String): CheckInTask? = withContext(Dispatchers.IO) {
        return@withContext try {
            queries.selectCheckInTaskById(id)
                .executeAsOneOrNull()
                ?.toCheckInTask()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun completeCheckInTask(id: String) = withContext(Dispatchers.IO) {
        try {
            val task = getCheckInTaskById(id) ?: return@withContext
            val now = Clock.System.now().toEpochMilliseconds()
            
            // 检查是否应该继续保持连胜
            val newStreak = if (task.isStreakMaintained(now)) {
                task.completionStreak + 1
            } else {
                1
            }
            
            println("[DEBUG_MYACC] completeCheckInTask id=$id streak=$newStreak")
            queries.updateCheckInTaskCompletion(
                lastCompletedAt = now,
                completionStreak = newStreak.toLong(),
                isCompletedToday = 1,
                id = id
            )
        } catch (e: Exception) {
            println("[DEBUG_MYACC] completeCheckInTask ERROR id=$id e=${e.localizedMessage}")
            throw e
        }
    }

    suspend fun deleteCheckInTask(id: String) = withContext(Dispatchers.IO) {
        try {
            println("[DEBUG_MYACC] deleteCheckInTask id=$id")
            queries.deleteCheckInTaskById(id)
        } catch (e: Exception) {
            println("[DEBUG_MYACC] deleteCheckInTask ERROR id=$id e=${e.localizedMessage}")
            throw e
        }
    }

    suspend fun resetDailyStatus() = withContext(Dispatchers.IO) {
        try {
            val now = Clock.System.now()
            val today = now.toLocalDateTime(TimeZone.currentSystemDefault()).date
            val todayStartMillis = today.atTime(0, 0, 0)
                .toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            
            println("[DEBUG_MYACC] resetDailyStatus todayStart=$todayStartMillis today=$today")
            
            // 将所有lastCompletedAt在今天之前的任务的isCompletedToday重置为0
            queries.resetCheckInTaskDaily(todayStartMillis)
        } catch (e: Exception) {
            println("[DEBUG_MYACC] resetDailyStatus ERROR e=${e.localizedMessage}")
            throw e
        }
    }

    private fun CheckInTaskEntity.toCheckInTask(): CheckInTask {
        return CheckInTask(
            id = id,
            name = name,
            createdAt = createdAt,
            lastCompletedAt = lastCompletedAt,
            completionStreak = completionStreak.toInt(),
            isCompletedToday = isCompletedToday == 1L
        )
    }
}
