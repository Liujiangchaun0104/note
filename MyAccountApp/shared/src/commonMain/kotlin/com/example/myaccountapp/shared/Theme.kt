package com.example.myaccountapp.shared

import androidx.compose.material.MaterialTheme
import androidx.compose.material.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AppTypography = Typography(
    h1 = androidx.compose.ui.text.TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 30.sp,
        fontWeight = FontWeight.ExtraBold
    ),
    body1 = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
    )
)

@Composable
fun MyAccountTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = androidx.compose.material.lightColors(
            primary = DesignColors.Primary,
            primaryVariant = DesignColors.PrimaryContainer,
            secondary = DesignColors.Secondary,
            background = DesignColors.Surface,
            surface = DesignColors.SurfaceContainerLowest,
            onSurface = DesignColors.OnSurface,
            error = DesignColors.Error
        ),
        typography = AppTypography,
        shapes = androidx.compose.material.Shapes(
                small = androidx.compose.foundation.shape.RoundedCornerShape(DesignDimens.CornerSmall.dp),
                medium = androidx.compose.foundation.shape.RoundedCornerShape(DesignDimens.CornerMedium.dp)
            ),
        content = content
    )
}
