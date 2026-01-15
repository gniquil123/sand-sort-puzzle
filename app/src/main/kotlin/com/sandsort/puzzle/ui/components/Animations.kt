package com.sandsort.puzzle.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sandsort.puzzle.model.SandColor
import com.sandsort.puzzle.ui.theme.GameColors
import com.sandsort.puzzle.viewmodel.Animation
import com.sandsort.puzzle.viewmodel.PourAnimation
import com.sandsort.puzzle.viewmodel.ShakeAnimation
import com.sandsort.puzzle.viewmodel.UndoAnimation
import com.sandsort.puzzle.viewmodel.VictoryAnimation
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 动画控制器
 * Requirements: 7.3, 6.6, 1.5
 */
@Composable
fun AnimationOverlay(
    animation: Animation?,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (animation) {
        is PourAnimation -> {
            PourAnimationView(
                animation = animation,
                onComplete = onAnimationComplete,
                modifier = modifier
            )
        }
        is UndoAnimation -> {
            UndoAnimationView(
                animation = animation,
                onComplete = onAnimationComplete,
                modifier = modifier
            )
        }
        is ShakeAnimation -> {
            // 震动动画在BottleView中处理
            LaunchedEffect(animation) {
                kotlinx.coroutines.delay(animation.durationMs.toLong())
                onAnimationComplete()
            }
        }
        is VictoryAnimation -> {
            VictoryAnimationView(
                onComplete = onAnimationComplete,
                modifier = modifier
            )
        }
        null -> { /* 无动画 */ }
    }
}

/**
 * 倒沙动画视图
 * Requirements: 7.3
 */
@Composable
private fun PourAnimationView(
    animation: PourAnimation,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    
    LaunchedEffect(animation) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = animation.durationMs,
                easing = FastOutSlowInEasing
            )
        )
        onComplete()
    }
    
    // 简化的动画效果 - 实际动画在状态变化中体现
    Box(modifier = modifier)
}

/**
 * 撤销动画视图
 * Requirements: 6.6
 */
@Composable
private fun UndoAnimationView(
    animation: UndoAnimation,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    
    LaunchedEffect(animation) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = animation.durationMs,
                easing = FastOutSlowInEasing
            )
        )
        onComplete()
    }
    
    Box(modifier = modifier)
}

/**
 * 胜利动画视图（烟花效果）
 * Requirements: 2.3
 */
@Composable
private fun VictoryAnimationView(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val particles = remember { generateFireworkParticles() }
    
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            )
        )
        onComplete()
    }
    
    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val maxRadius = size.minDimension / 2
        
        particles.forEach { particle ->
            val currentProgress = progress.value
            val particleProgress = (currentProgress * 1.5f - particle.delay).coerceIn(0f, 1f)
            
            if (particleProgress > 0f) {
                val radius = maxRadius * particleProgress * particle.speed
                val alpha = (1f - particleProgress).coerceIn(0f, 1f)
                
                val x = centerX + radius * cos(particle.angle)
                val y = centerY + radius * sin(particle.angle)
                
                drawCircle(
                    color = particle.color.copy(alpha = alpha),
                    radius = 8.dp.toPx() * (1f - particleProgress * 0.5f),
                    center = Offset(x, y)
                )
            }
        }
    }
}

/**
 * 烟花粒子数据
 */
private data class FireworkParticle(
    val angle: Float,
    val speed: Float,
    val delay: Float,
    val color: androidx.compose.ui.graphics.Color
)

/**
 * 生成烟花粒子
 */
private fun generateFireworkParticles(): List<FireworkParticle> {
    val colors = listOf(
        GameColors.GoldStar,
        GameColors.HintSource,
        GameColors.HintTarget,
        GameColors.getSandColor(SandColor.RED),
        GameColors.getSandColor(SandColor.ORANGE),
        GameColors.getSandColor(SandColor.YELLOW)
    )
    
    return (0 until 30).map {
        FireworkParticle(
            angle = Random.nextFloat() * 2 * Math.PI.toFloat(),
            speed = 0.5f + Random.nextFloat() * 0.5f,
            delay = Random.nextFloat() * 0.3f,
            color = colors.random()
        )
    }
}
