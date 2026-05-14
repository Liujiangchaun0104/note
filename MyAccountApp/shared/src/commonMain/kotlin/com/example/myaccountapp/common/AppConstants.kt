/**
 * 应用全局常量定义
 *
 * 按照阿里巴巴开发手册规范，所有常量定义在此文件中
 * 常量使用全大写形式，单词间使用下划线分隔
 */

package com.example.myaccountapp.common

/**
 * 支出分类常量
 */
object CategoryConstants {
    const val CATEGORY_DINING = "餐饮"
    const val CATEGORY_TRANSPORT = "交通"
    const val CATEGORY_SHOPPING = "购物"
    const val CATEGORY_ENTERTAINMENT = "娱乐"
    const val CATEGORY_OTHER = "其他"

    val ALL_CATEGORIES = listOf(
        CATEGORY_DINING,
        CATEGORY_TRANSPORT,
        CATEGORY_ENTERTAINMENT,
        CATEGORY_OTHER
    )
}

/**
 * 支出来源常量
 */
object SourceConstants {
    const val SOURCE_MANUAL = "Manual"
    const val SOURCE_ALIPAY = "Alipay"
    const val SOURCE_WECHAT = "WeChat"
}

/**
 * 时间格式常量
 */
object TimeFormatConstants {
    const val FORMAT_DATE_TIME = "yyyy-MM-dd HH:mm"
    const val FORMAT_TIME_ONLY = "HH:mm"
    const val FORMAT_DATE_ONLY = "yyyy-MM-dd"
    const val TIMEZONE_SHANGHAI = "Asia/Shanghai"
}

/**
 * UI 相关常量
 */
object UIConstants {
    const val NAVIGATION_SNACKBAR_DURATION_SHORT = 3000L
    const val ANIMATION_DURATION_MS = 250
    const val ANIMATION_DURATION_SHORT_MS = 120
}

/**
 * 莫兰迪色系 - 低饱和度柔和配色
 * 用于统计页面的图表色彩
 */
object MorandiColors {
    const val COLOR_1 = 0xFFC9B5A8    // 暖灰驼色
    const val COLOR_2 = 0xFF9DB4AA    // 柔和青灰
    const val COLOR_3 = 0xFFC2A399    // 柔和棕
    const val COLOR_4 = 0xFFA8A8C3    // 柔和紫灰
    const val COLOR_5 = 0xFFB8A8B8    // 柔和紫
    const val COLOR_6 = 0xFFC99BA4    // 柔和粉棕
    const val COLOR_7 = 0xFF98B8A8    // 柔和绿灰
}
