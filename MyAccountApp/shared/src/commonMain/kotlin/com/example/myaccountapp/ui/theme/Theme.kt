/**
 * Jetpack Compose 主题定义
 *
 * 定义应用的全局主题和样式
 */

package com.example.myaccountapp.ui.theme

import androidx.compose.material.MaterialTheme
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable

/**
 * 应用配色方案
 */
private val ColorScheme = lightColors(
    primary = AppColors.Primary,
    primaryVariant = AppColors.PrimaryContainer,
    secondary = AppColors.Secondary,
    secondaryVariant = AppColors.SecondaryContainer,
    background = AppColors.Background,
    surface = AppColors.Surface,
    error = AppColors.Error,
    onPrimary = AppColors.OnPrimary,
    onSecondary = AppColors.OnSecondary,
    onBackground = AppColors.OnSurface,
    onSurface = AppColors.OnSurface
)

/**
 * 应用主题组件
 *
 * 提供统一的视觉风格和组件样式
 */
@Composable
fun MyAccountTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = ColorScheme,
        content = content
    )
}
