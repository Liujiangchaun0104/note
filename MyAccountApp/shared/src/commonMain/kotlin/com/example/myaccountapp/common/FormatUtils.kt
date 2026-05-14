/**
 * 格式化工具类
 *
 * 提供时间戳、数字等格式化方法
 * 按照阿里巴巴开发手册规范，工具类使用 Utils 后缀
 */

package com.example.myaccountapp.common

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 时间和日期格式化工具类
 */
object FormatUtils {
    /**
     * 格式化时间戳为完整日期时间格式 (yyyy-MM-dd HH:mm)
     *
     * @param timestamp 时间戳（毫秒）
     * @return 格式化后的日期时间字符串
     */
    fun formatDateTime(timestamp: Long): String {
        val dateFormatter = SimpleDateFormat(TimeFormatConstants.FORMAT_DATE_TIME, Locale.getDefault())
        return dateFormatter.format(Date(timestamp))
    }

    /**
     * 格式化时间戳为仅时间格式 (HH:mm)
     *
     * @param timestamp 时间戳（毫秒）
     * @return 格式化后的时间字符串
     */
    fun formatTime(timestamp: Long): String {
        val timeFormatter = SimpleDateFormat(TimeFormatConstants.FORMAT_TIME_ONLY, Locale.getDefault())
        return timeFormatter.format(Date(timestamp))
    }

    /**
     * 格式化时间戳为日期格式 (yyyy-MM-dd)
     *
     * @param timestamp 时间戳（毫秒）
     * @return 格式化后的日期字符串
     */
    fun formatDate(timestamp: Long): String {
        val dateFormatter = SimpleDateFormat(TimeFormatConstants.FORMAT_DATE_ONLY, Locale.getDefault())
        return dateFormatter.format(Date(timestamp))
    }

    /**
     * 格式化金额为人民币显示格式
     *
     * @param amount 金额数值
     * @return 格式化后的金额字符串 (¥XX.XX)
     */
    fun formatCurrency(amount: Double): String {
        return "¥${String.format("%.2f", amount)}"
    }

    /**
     * 格式化金额为简化显示格式（无小数位）
     *
     * @param amount 金额数值
     * @return 格式化后的金额字符串 (¥XX)
     */
    fun formatCurrencySimple(amount: Double): String {
        return "¥${String.format("%.0f", amount)}"
    }
}
