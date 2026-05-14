/**
 * 应用尺寸和间距定义
 *
 * 集中管理所有 UI 元素的尺寸和间距，便于一致性维护
 */

package com.example.myaccountapp.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 圆角半径定义
 */
object CornerRadius {
    val Small = 4.dp
    val Medium = 8.dp
    val Large = 12.dp
    val ExtraLarge = 20.dp
}

/**
 * 间距定义（遵循 8dp 基础网格系统）
 */
object Spacing {
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val ExtraLarge = 24.dp
    val Huge = 32.dp
}

/**
 * 字体大小定义
 */
object FontSizes {
    val ExtraSmall = 9.sp
    val Small = 12.sp
    val Medium = 13.sp
    val Large = 14.sp
    val ExtraLarge = 16.sp
    val Heading = 18.sp
    val Title = 22.sp
}

/**
 * 组件尺寸定义
 */
object ComponentSizes {
    val SmallIcon = 16.dp
    val MediumIcon = 28.dp
    val LargeIcon = 40.dp
    val AvatarSize = 48.dp
    val BarHeight = 40.dp
    val MinTouchTarget = 48.dp
}

/**
 * 高度定义
 */
object Heights {
    val TopBar = 70.dp
    val BottomBar = 56.dp
}
