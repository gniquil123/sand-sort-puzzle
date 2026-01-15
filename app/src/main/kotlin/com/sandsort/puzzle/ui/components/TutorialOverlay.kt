package com.sandsort.puzzle.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandsort.puzzle.ui.theme.GameColors

/**
 * 新手教程覆盖层
 * Requirements: 7.8, 7.9, 7.10
 */
@Composable
fun TutorialOverlay(
    onComplete: () -> Unit,
    onSkip: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) }
    
    val tutorialSteps = listOf(
        TutorialStep(
            title = "选择瓶子",
            description = "点击一个有沙子的瓶子来选中它",
            arrowDirection = ArrowDirection.DOWN
        ),
        TutorialStep(
            title = "倒入沙子",
            description = "点击另一个瓶子，将沙子倒入\n只能倒入空瓶或相同颜色的瓶子",
            arrowDirection = ArrowDirection.RIGHT
        ),
        TutorialStep(
            title = "太棒了！",
            description = "继续练习，让每个瓶子只有一种颜色",
            arrowDirection = null
        )
    )
    
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GameColors.TutorialOverlay)
                .clickable(enabled = false) { }
        ) {
            // 教程内容
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val step = tutorialSteps[currentStep]
                
                // 箭头指示
                step.arrowDirection?.let { direction ->
                    when (direction) {
                        ArrowDirection.DOWN -> {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = GameColors.GoldStar,
                                modifier = Modifier
                                    .size(48.dp)
                                    .offset(y = (-20).dp)
                            )
                        }
                        ArrowDirection.RIGHT -> {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = GameColors.GoldStar,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 教程卡片
                Column(
                    modifier = Modifier
                        .width(280.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GameColors.DialogBackground)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = step.title,
                        color = GameColors.GoldStar,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = step.description,
                        color = GameColors.TextPrimary,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // 步骤指示器
                    Row(
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(tutorialSteps.size) { index ->
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (index == currentStep) GameColors.GoldStar
                                        else GameColors.ButtonDisabled
                                    )
                            )
                            if (index < tutorialSteps.size - 1) {
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // 按钮
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 跳过按钮 - Requirements: 7.9
                        OutlinedButton(
                            onClick = onSkip,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = GameColors.TextSecondary
                            )
                        ) {
                            Text("跳过")
                        }
                        
                        // 下一步/完成按钮
                        Button(
                            onClick = {
                                if (currentStep < tutorialSteps.size - 1) {
                                    currentStep++
                                } else {
                                    onComplete()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GameColors.ButtonPrimary
                            )
                        ) {
                            Text(
                                if (currentStep < tutorialSteps.size - 1) "下一步" else "开始游戏"
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 教程步骤数据
 */
private data class TutorialStep(
    val title: String,
    val description: String,
    val arrowDirection: ArrowDirection?
)

/**
 * 箭头方向
 */
private enum class ArrowDirection {
    DOWN, RIGHT
}
