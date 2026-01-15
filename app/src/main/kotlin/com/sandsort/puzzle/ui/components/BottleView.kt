package com.sandsort.puzzle.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sandsort.puzzle.model.Bottle
import com.sandsort.puzzle.ui.theme.GameColors

/**
 * 瓶子视图组件
 * Requirements: 7.1, 7.7
 */
@Composable
fun BottleView(
    bottle: Bottle,
    isSelected: Boolean,
    isHintSource: Boolean = false,
    isHintTarget: Boolean = false,
    isInvalid: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 选中状态上移动画 - Requirements: 1.1
    val offsetY by animateDpAsState(
        targetValue = if (isSelected) (-8).dp else 0.dp,
        animationSpec = tween(150),
        label = "selectedOffset"
    )
    
    // 震动动画 - Requirements: 1.5
    val shakeOffset by animateFloatAsState(
        targetValue = if (isInvalid) 1f else 0f,
        animationSpec = if (isInvalid) {
            keyframes {
                durationMillis = 100
                0f at 0
                -5f at 25
                5f at 50
                -5f at 75
                0f at 100
            }
        } else {
            tween(0)
        },
        label = "shakeOffset"
    )
    
    // 边框颜色 - Requirements: 5.2
    val borderColor = when {
        isHintSource -> GameColors.HintSource
        isHintTarget -> GameColors.HintTarget
        else -> Color.Transparent
    }
    
    val borderWidth = if (isHintSource || isHintTarget) 2.dp else 0.dp
    
    val isCompleted = bottle.isCompleted() && !bottle.isEmpty
    
    Box(
        modifier = modifier
            .offset(y = offsetY, x = shakeOffset.dp)
            .width(60.dp)
            .height(180.dp)
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(borderWidth, borderColor, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
            .clickable(onClick = onClick)
    ) {
        // 瓶子背景和沙子
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBottle(bottle)
        }
        
        // 完成星星 - Requirements: 7.7
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Completed",
                tint = GameColors.GoldStar,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = (-12).dp)
            )
        }
    }
}


/**
 * 绘制瓶子和沙子
 */
private fun DrawScope.drawBottle(bottle: Bottle) {
    val width = size.width
    val height = size.height
    val cornerRadius = 16.dp.toPx()
    val strokeWidth = 2.dp.toPx()
    val sandLayerHeight = (height - cornerRadius - strokeWidth * 2) / 4
    
    // 绘制瓶子背景（玻璃效果）
    drawRoundRect(
        color = GameColors.BottleFill,
        topLeft = Offset(strokeWidth, strokeWidth),
        size = Size(width - strokeWidth * 2, height - strokeWidth * 2),
        cornerRadius = CornerRadius(cornerRadius, cornerRadius)
    )
    
    // 绘制沙子层（从底部开始）
    bottle.layers.forEachIndexed { index, sandColor ->
        val layerTop = height - cornerRadius - (index + 1) * sandLayerHeight
        val layerBottom = height - cornerRadius - index * sandLayerHeight
        
        val sandPath = Path().apply {
            if (index == 0) {
                // 底层有圆角
                moveTo(strokeWidth * 2, layerBottom)
                lineTo(strokeWidth * 2, layerTop)
                lineTo(width - strokeWidth * 2, layerTop)
                lineTo(width - strokeWidth * 2, layerBottom)
                // 底部圆角
                quadraticBezierTo(
                    width - strokeWidth * 2, height - strokeWidth,
                    width - cornerRadius, height - strokeWidth
                )
                lineTo(cornerRadius, height - strokeWidth)
                quadraticBezierTo(
                    strokeWidth * 2, height - strokeWidth,
                    strokeWidth * 2, layerBottom
                )
            } else {
                // 其他层是矩形
                moveTo(strokeWidth * 2, layerTop)
                lineTo(width - strokeWidth * 2, layerTop)
                lineTo(width - strokeWidth * 2, layerBottom)
                lineTo(strokeWidth * 2, layerBottom)
            }
            close()
        }
        
        drawPath(
            path = sandPath,
            color = GameColors.getSandColor(sandColor)
        )
    }
    
    // 绘制瓶子边框
    drawRoundRect(
        color = GameColors.BottleOutline,
        topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
        size = Size(width - strokeWidth, height - strokeWidth),
        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
        style = Stroke(width = strokeWidth)
    )
    
    // 绘制瓶口（顶部开口）
    drawLine(
        color = GameColors.Background,
        start = Offset(strokeWidth, 0f),
        end = Offset(width - strokeWidth, 0f),
        strokeWidth = strokeWidth * 2
    )
}
