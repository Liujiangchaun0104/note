/**
 * 分类图标映射工具
 *
 * 根据支出分类返回对应的 Material Design 图标
 */

package com.example.myaccountapp.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 获取分类对应的图标
 *
 * @param category 支出分类名称
 * @return 对应的 Material Design 图标
 */
fun getCategoryIcon(category: String): ImageVector {
    return when (category) {
        CategoryConstants.CATEGORY_DINING -> Icons.Filled.Restaurant
        CategoryConstants.CATEGORY_TRANSPORT -> Icons.Filled.DirectionsCar
        CategoryConstants.CATEGORY_ENTERTAINMENT -> Icons.Filled.Movie
        CategoryConstants.CATEGORY_OTHER -> Icons.Filled.MoreHoriz
        else -> Icons.Filled.MoreHoriz
    }
}
