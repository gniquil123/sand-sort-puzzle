package com.sandsort.puzzle.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * 游戏主题配色方案
 * Requirements: 7.2
 */
private val GameColorScheme = darkColorScheme(
    primary = GameColors.ButtonPrimary,
    secondary = GameColors.GoldStar,
    tertiary = GameColors.SelectedHighlight,
    background = GameColors.Background,
    surface = GameColors.Background,
    onPrimary = GameColors.TextPrimary,
    onSecondary = GameColors.TextPrimary,
    onTertiary = GameColors.TextPrimary,
    onBackground = GameColors.TextPrimary,
    onSurface = GameColors.TextPrimary
)

/**
 * Sand Sort游戏主题
 * Requirements: 7.2
 */
@Composable
fun SandSortTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = GameColors.BackgroundGradientEnd.toArgb()
            window.navigationBarColor = GameColors.BackgroundGradientEnd.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = GameColorScheme,
        content = content
    )
}
