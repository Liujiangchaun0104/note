/**
 * 应用颜色定义
 *
 * 遵循 Material Design 3 颜色系统
 * 所有颜色常量在此集中定义和管理
 */

package com.example.myaccountapp.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 应用主色系
 */
object AppColors {
    // 主色调 - 深青蓝
    val Primary = Color(0xFF004D5B)
    val PrimaryContainer = Color(0xFF006778)
    val OnPrimary = Color(0xFFFFFFFF)

    // 次色调
    val Secondary = Color(0xFF0053CF)
    val SecondaryContainer = Color(0xFF004BA4)
    val OnSecondary = Color(0xFFFFFFFF)

    // 背景和表面
    val Background = Color(0xFFF8F9FA)
    val Surface = Color(0xFFFFFFFF)
    val OnSurface = Color(0xFF191C1D)
    val OnSurfaceVariant = Color(0xFF6F797C)

    // 错误色
    val Error = Color(0xFFBA1A1A)
    val ErrorContainer = Color(0xFFFFDAD6)
    val OnError = Color(0xFFFFFFFF)

    // 中性色
    val Outline = Color(0xFF79747E)
    val Muted = Color(0xFF6F797C)

    // 透明变体
    val PrimaryAlpha12 = Primary.copy(alpha = 0.12f)
    val PrimaryAlpha06 = Primary.copy(alpha = 0.06f)
    val PrimaryAlpha30 = Primary.copy(alpha = 0.3f)
    val PrimaryAlpha10 = Primary.copy(alpha = 0.1f)
    val OnSurfaceAlpha60 = OnSurface.copy(alpha = 0.6f)
}

/**
 * 莫兰迪色系 - 低饱和度柔和配色
 * 主要用于统计页面的图表展示
 */
object MorandiColorPalette {
    val Color1 = Color(0xFFC9B5A8)    // 暖灰驼色
    val Color2 = Color(0xFF9DB4AA)    // 柔和青灰
    val Color3 = Color(0xFFC2A399)    // 柔和棕
    val Color4 = Color(0xFFA8A8C3)    // 柔和紫灰
    val Color5 = Color(0xFFB8A8B8)    // 柔和紫
    val Color6 = Color(0xFFC99BA4)    // 柔和粉棕
    val Color7 = Color(0xFF98B8A8)    // 柔和绿灰

    val ColorList = listOf(Color1, Color2, Color3, Color4, Color5, Color6, Color7)
}
