package com.sandsort.puzzle.ui.theme

import androidx.compose.ui.graphics.Color
import com.sandsort.puzzle.model.SandColor

/**
 * 游戏颜色常量
 * Requirements: 7.2
 */
object GameColors {
    // 背景颜色
    val Background = Color(0xFF1A237E)
    val BackgroundGradientStart = Color(0xFF1A237E)
    val BackgroundGradientEnd = Color(0xFF0D1442)
    
    // 瓶子颜色
    val BottleBorder = Color(0xFFFFFFFF)
    val BottleFill = Color(0x33FFFFFF)
    val BottleGlass = Color(0x22FFFFFF)
    val BottleOutline = Color(0x88FFFFFF)
    
    // 交互状态颜色
    val SelectedHighlight = Color(0xFF4CAF50)
    val HintSource = Color(0xFF4CAF50)  // 绿色边框
    val HintTarget = Color(0xFF2196F3)  // 蓝色边框
    val ErrorShake = Color(0xFFF44336)
    val GoldStar = Color(0xFFFFD700)
    val GrayStar = Color(0xFF666666)
    
    // 按钮颜色
    val ButtonPrimary = Color(0xFF2196F3)
    val ButtonSecondary = Color(0xFF455A64)
    val ButtonDisabled = Color(0xFF666666)
    val ButtonDanger = Color(0xFFF44336)
    
    // 文字颜色
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0BEC5)
    val TextHint = Color(0xFF78909C)
    
    // 对话框颜色
    val DialogBackground = Color(0xFF283593)
    val DialogOverlay = Color(0x88000000)
    
    // 教程遮罩
    val TutorialOverlay = Color(0xCC000000)
    
    /**
     * 沙子颜色映射 - 8种色盲友好高对比度颜色
     * Requirements: 7.2
     */
    val sandColors: Map<SandColor, Color> = mapOf(
        SandColor.RED to Color(0xFFE53935),
        SandColor.ORANGE to Color(0xFFFB8C00),
        SandColor.YELLOW to Color(0xFFFDD835),
        SandColor.GREEN to Color(0xFF43A047),
        SandColor.CYAN to Color(0xFF00ACC1),
        SandColor.BLUE to Color(0xFF1E88E5),
        SandColor.PURPLE to Color(0xFF8E24AA),
        SandColor.PINK to Color(0xFFD81B60)
    )
    
    /**
     * 获取沙子颜色
     */
    fun getSandColor(sandColor: SandColor): Color {
        return sandColors[sandColor] ?: Color.Gray
    }
}
