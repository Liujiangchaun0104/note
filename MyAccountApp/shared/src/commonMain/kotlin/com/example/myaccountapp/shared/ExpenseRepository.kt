package com.example.myaccountapp.shared

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.example.myaccountapp.db.AppDatabase
import com.example.myaccountapp.db.ExpenseEntity
import com.example.myaccountapp.db.SumByCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit

class ExpenseRepository(database: AppDatabase) {
    private val queries = database.appDatabaseQueries

    suspend fun insertExpense(expense: Expense) = withContext(Dispatchers.IO) {
        try {
            println("[DEBUG_MYACC] insertExpense PRE id=${expense.id} amount=${expense.amount}")
            queries.insertExpense(
                id = expense.id,
                amount = expense.amount,
                timestamp = expense.timestamp,
                source = expense.source,
                category = expense.category,
                note = expense.note
            )
            println("[DEBUG_MYACC] insertExpense DONE id=${expense.id}")
        } catch (e: Throwable) {
            println("[DEBUG_MYACC] insertExpense ERROR id=${expense.id} e=${e.localizedMessage}")
            throw e
        }
    }

    fun getGroupedExpenses(): Flow<Map<LocalDate, List<Expense>>> {
        return queries.selectAllExpenses()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { expenses ->
                expenses.map { it.toExpense() }
                    .groupBy {
                        Instant.fromEpochMilliseconds(it.timestamp)
                            .toLocalDateTime(TimeZone.currentSystemDefault()).date
                    }
            }
    }

    fun getTotalExpenses(): Flow<Double> {
        return queries.sumAllExpenses()
            .asFlow()
            .mapToOne(Dispatchers.IO)
            .map { it.total ?: 0.0 }
    }

    fun getCategoryTotals(): Flow<List<SumByCategory>> {
        return queries.sumByCategory()
            .asFlow()
            .mapToList(Dispatchers.IO)
    }

    fun getAllExpenses(): Flow<List<Expense>> {
        return queries.selectAllExpenses()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { expenses -> expenses.map { it.toExpense() } }
    }

    // 按日期分组的每日支出总额（用于趋势图）
    fun getDailyTotals(): Flow<List<Pair<LocalDate, Double>>> {
        return getAllExpenses()
            .map { expenses ->
                expenses.groupBy {
                    Instant.fromEpochMilliseconds(it.timestamp)
                        .toLocalDateTime(TimeZone.currentSystemDefault()).date
                }.map { (date, dayExpenses) ->
                    date to dayExpenses.sumOf { it.amount }
                }.sortedBy { it.first }
            }
    }

    // 当前周的每日支出（完整的周一到周日，缺失日期用0.0表示）
    fun getWeeklyTotals(): Flow<List<Pair<LocalDate, Double>>> {
        return getDailyTotals().map { dailyTotals ->
            if (dailyTotals.isEmpty()) {
                return@map emptyList()
            }
            
            // 获取最新的日期（最后一条记录）
            val latestDate = dailyTotals.last().first
            val dataMap = dailyTotals.associate { it.first to it.second }
            
            // 生成完整的周一到周日日期
            val weekDates = generateWeekDates(latestDate)
            
            // 用dataMap填充，缺失的日期用0.0
            weekDates.map { date -> date to (dataMap[date] ?: 0.0) }
        }
    }

    // 上一周的总支出
    fun getPreviousWeekTotal(): Flow<Double> {
        return getDailyTotals().map { dailyTotals ->
            if (dailyTotals.isEmpty()) {
                return@map 0.0
            }
            
            // 获取最新的日期
            val latestDate = dailyTotals.last().first
            val dayOfWeek = latestDate.dayOfWeek.value
            val daysToMonday = dayOfWeek - 1
            
            // 计算本周周一
            var year = latestDate.year
            var month = latestDate.monthNumber
            var day = latestDate.dayOfMonth - daysToMonday
            
            while (day <= 0) {
                month--
                if (month <= 0) {
                    year--
                    month = 12
                }
                day += daysInMonth(year, month)
            }
            
            val thisWeekMonday = LocalDate(year, month, day)
            
            // 计算上周周一（往前推7天）
            var prevDay = thisWeekMonday.dayOfMonth - 7
            var prevMonth = thisWeekMonday.monthNumber
            var prevYear = thisWeekMonday.year
            
            while (prevDay <= 0) {
                prevMonth--
                if (prevMonth <= 0) {
                    prevYear--
                    prevMonth = 12
                }
                prevDay += daysInMonth(prevYear, prevMonth)
            }
            
            val prevWeekMonday = LocalDate(prevYear, prevMonth, prevDay)
            
            // 计算上周的周日
            var prevWeekSundayDay = prevWeekMonday.dayOfMonth + 6
            var prevWeekSundayMonth = prevWeekMonday.monthNumber
            var prevWeekSundayYear = prevWeekMonday.year
            
            val daysInPrevMonth = daysInMonth(prevWeekSundayYear, prevWeekSundayMonth)
            if (prevWeekSundayDay > daysInPrevMonth) {
                prevWeekSundayDay -= daysInPrevMonth
                prevWeekSundayMonth++
                if (prevWeekSundayMonth > 12) {
                    prevWeekSundayMonth = 1
                    prevWeekSundayYear++
                }
            }
            
            val prevWeekSunday = LocalDate(prevWeekSundayYear, prevWeekSundayMonth, prevWeekSundayDay)
            
            // 求和上周的所有支出
            dailyTotals
                .filter { it.first >= prevWeekMonday && it.first <= prevWeekSunday }
                .sumOf { it.second }
        }
    }

    // 根据给定日期生成该周的周一到周日
    private fun generateWeekDates(latestDate: LocalDate): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()
        val dayOfWeek = latestDate.dayOfWeek.value  // 1=Monday, 7=Sunday
        val daysToMonday = dayOfWeek - 1
        
        // 计算周一的日期
        var year = latestDate.year
        var month = latestDate.monthNumber
        var day = latestDate.dayOfMonth - daysToMonday
        
        // 处理跨月份的情况（往前推到周一可能跨月）
        while (day <= 0) {
            month--
            if (month <= 0) {
                year--
                month = 12
            }
            day += daysInMonth(year, month)
        }
        
        val mondayDate = LocalDate(year, month, day)
        
        // 从周一开始生成7天的日期
        var currentDate = mondayDate
        for (i in 0..6) {
            dates.add(currentDate)
            
            // 推进到下一天（同时处理月份和年份溢出）
            var nextDay = currentDate.dayOfMonth + 1
            var nextMonth = currentDate.monthNumber
            var nextYear = currentDate.year
            
            val daysInCurrentMonth = daysInMonth(nextYear, nextMonth)
            if (nextDay > daysInCurrentMonth) {
                nextDay = 1
                nextMonth++
                if (nextMonth > 12) {
                    nextMonth = 1
                    nextYear++
                }
            }
            
            currentDate = LocalDate(nextYear, nextMonth, nextDay)
        }
        
        return dates
    }
    
    // 获取指定年月的天数
    private fun daysInMonth(year: Int, month: Int): Int {
        return when (month) {
            2 -> if (isLeapYear(year)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
    }
    
    // 判断是否为闰年
    private fun isLeapYear(year: Int): Boolean {
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    }

    // 当前月的每日支出
    fun getMonthlySummary(): Flow<Double> {
        return getDailyTotals().map { dailyTotals ->
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            dailyTotals
                .filter { it.first.monthNumber == today.monthNumber && it.first.year == today.year }
                .sumOf { it.second }
        }
    }

    // 最近6个月的月度支出汇总
    fun getMonthlyTotals(): Flow<List<Pair<String, Double>>> {
        return getDailyTotals().map { dailyTotals ->
            if (dailyTotals.isEmpty()) {
                return@map emptyList()
            }

            // 获取最新日期
            val latestDate = dailyTotals.last().first
            
            // 生成最近6个月的日期范围
            val monthlyData = mutableMapOf<Pair<Int, Int>, Double>()
            
            // 计算6个月前的日期
            var year = latestDate.year
            var month = latestDate.monthNumber
            
            // 初始化6个月的数据
            for (i in 0..5) {
                monthlyData[Pair(year, month)] = 0.0
                month--
                if (month <= 0) {
                    month = 12
                    year--
                }
            }
            
            // 重置为6个月前
            year = latestDate.year
            month = latestDate.monthNumber
            for (i in 0..5) {
                month--
                if (month <= 0) {
                    month = 12
                    year--
                }
            }
            var startYear = year
            var startMonth = month + 1
            if (startMonth > 12) {
                startMonth = 1
                startYear++
            }
            
            // 累加每日支出到对应的月份
            dailyTotals.forEach { (date, amount) ->
                if (date.year >= startYear || (date.year == startYear && date.monthNumber >= startMonth)) {
                    val key = Pair(date.year, date.monthNumber)
                    monthlyData[key] = (monthlyData[key] ?: 0.0) + amount
                }
            }
            
            // 生成最近6个月的数据（从过去到现在）
            val result = mutableListOf<Pair<String, Double>>()
            year = startYear
            month = startMonth
            
            for (i in 0..5) {
                val monthTotal = monthlyData[Pair(year, month)] ?: 0.0
                val monthLabel = "${year}-${String.format("%02d", month)}"
                result.add(monthLabel to monthTotal)
                
                month++
                if (month > 12) {
                    month = 1
                    year++
                }
            }
            
            result
        }
    }

    // 本年12个月的月度支出汇总（1月到12月）
    fun getYearlyTotals(): Flow<List<Pair<String, Double>>> {
        return getDailyTotals().map { dailyTotals ->
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            val currentYear = today.year
            
            // 初始化12个月的数据
            val monthlyData = mutableMapOf<Int, Double>()
            for (month in 1..12) {
                monthlyData[month] = 0.0
            }
            
            // 累加本年的每日支出
            dailyTotals.forEach { (date, amount) ->
                if (date.year == currentYear) {
                    monthlyData[date.monthNumber] = (monthlyData[date.monthNumber] ?: 0.0) + amount
                }
            }
            
            // 生成结果
            val result = mutableListOf<Pair<String, Double>>()
            for (month in 1..12) {
                val monthLabel = "${month}月"
                result.add(monthLabel to (monthlyData[month] ?: 0.0))
            }
            
            result
        }
    }

    suspend fun deleteExpenseById(id: String) = withContext(Dispatchers.IO) {
        try {
            println("[DEBUG_MYACC] deleteExpenseById PRE id=${'$'}id")
            queries.deleteExpenseById(id)
            println("[DEBUG_MYACC] deleteExpenseById DONE id=${'$'}id")
        } catch (e: Throwable) {
            println("[DEBUG_MYACC] deleteExpenseById ERROR id=${'$'}id e=${'$'}{e.localizedMessage}")
            throw e
        }
    }

    private fun ExpenseEntity.toExpense(): Expense {
        return Expense(
            id = id,
            amount = amount,
            timestamp = timestamp,
            source = source,
            category = category, // Add category mapping
            note = note
        )
    }
}
