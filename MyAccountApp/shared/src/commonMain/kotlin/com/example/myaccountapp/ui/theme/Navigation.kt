package com.example.myaccountapp.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 导航相关的设计令牌
 */
object NavigationTokens {
    // 底部导航栏
    object BottomNav {
        val Height = 64.dp
        val BackgroundColor = Color(0xFFFFFFFF)  // 白色
        val ContentColor = Color(0xFF212121)      // 深灰色文字
        val SelectedColor = Color(0xFF004d5b)     // 主色调（深青蓝）
        val UnselectedColor = Color(0xFF757575)   // 未选择颜色
        val IconSize = 24.dp
        val TextSize = 10.sp                      // 12sp - Material Design 建议
    }

    // 顶部导航栏
    object TopBar {
        val Height = 70.dp
        val BackgroundColor = Color(0xFFFAFAFA)   // 浅灰背景
        val ContentColor = Color(0xFF212121)      // 深灰色
        val IconSize = 22.dp
        val SearchIconTint = Color(0xFF004d5b)    // 主色调
    }

    // FAB 按钮
    object FloatingButton {
        val Size = 56.dp
        val ExtendedWidth = 150.dp
        val BackgroundColor = Color(0xFF004d5b)   // 主色调
        val ContentColor = Color(0xFFFFFFFF)      // 白色文字
        val CornerRadius = 28.dp                  // 完整圆形
    }
}

/**
 * 屏幕导航配置
 */
data class ScreenConfig(
    val screen: String,                          // 屏幕标识
    val title: String,                           // 屏幕标题（中文）
    val icon: ImageVector,                       // 导航图标
    val primaryColor: Color,                     // 主色调
    val backgroundColor: Color,                  // 背景颜色（图标背景）
    val isBottomNavItem: Boolean = true          // 是否在底部导航显示
)

/**
 * 导航配置映射
 */
object NavigationConfig {
    val screenConfigs = mapOf(
        "Home" to ScreenConfig(
            screen = "Home",
            title = "记账本",
            icon = Icons.Default.Home,
            primaryColor = Color(0xFF004d5b),
            backgroundColor = Color(0xFF004d5b).copy(alpha = 0.12f),
            isBottomNavItem = true
        ),
        "CheckIn" to ScreenConfig(
            screen = "CheckIn",
            title = "打卡",
            icon = Icons.Default.Verified,
            primaryColor = Color(0xFF004d5b),
            backgroundColor = Color(0xFF004d5b).copy(alpha = 0.12f),
            isBottomNavItem = true
        ),
        "Calendar" to ScreenConfig(
            screen = "Calendar",
            title = "日历账本",
            icon = Icons.Default.DateRange,
            primaryColor = Color(0xFF006975),
            backgroundColor = Color(0xFF006975).copy(alpha = 0.12f),
            isBottomNavItem = true
        ),
        "Statistics" to ScreenConfig(
            screen = "Statistics",
            title = "统计",
            icon = Icons.Default.BarChart,
            primaryColor = Color(0xFF0097A7),
            backgroundColor = Color(0xFF0097A7).copy(alpha = 0.12f),
            isBottomNavItem = true
        ),
        "Settings" to ScreenConfig(
            screen = "Settings",
            title = "设置",
            icon = Icons.Default.Settings,
            primaryColor = Color(0xFF004d5b),
            backgroundColor = Color(0xFF004d5b).copy(alpha = 0.12f),
            isBottomNavItem = true
        ),
        "EditProfile" to ScreenConfig(
            screen = "EditProfile",
            title = "编辑资料",
            icon = Icons.Default.Person,
            primaryColor = Color(0xFF1E88E5),
            backgroundColor = Color(0xFF1E88E5).copy(alpha = 0.12f),
            isBottomNavItem = false
        ),
        "EditContact" to ScreenConfig(
            screen = "EditContact",
            title = "编辑联系方式",
            icon = Icons.Default.Phone,
            primaryColor = Color(0xFF7B1FA2),
            backgroundColor = Color(0xFF7B1FA2).copy(alpha = 0.12f),
            isBottomNavItem = false
        )
    )

    /**
     * 获取屏幕配置
     */
    fun getScreenConfig(screenName: String): ScreenConfig {
        return screenConfigs[screenName] ?: screenConfigs["Home"]!!
    }

    /**
     * 获取所有底部导航项
     */
    fun getBottomNavItems(): List<ScreenConfig> {
        return screenConfigs.values.filter { it.isBottomNavItem }
    }
}

// 为了方便导入，添加一个简化函数
fun getScreenConfig(screenName: String): ScreenConfig {
    return NavigationConfig.getScreenConfig(screenName)
}

fun getBottomNavItems(): List<ScreenConfig> {
    return NavigationConfig.getBottomNavItems()
}
