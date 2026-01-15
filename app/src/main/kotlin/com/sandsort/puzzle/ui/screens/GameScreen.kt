package com.sandsort.puzzle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandsort.puzzle.ui.components.AnimationOverlay
import com.sandsort.puzzle.ui.components.BottleGrid
import com.sandsort.puzzle.ui.theme.GameColors
import com.sandsort.puzzle.viewmodel.GameUiState
import com.sandsort.puzzle.viewmodel.GameViewModel

/**
 * 游戏主界面
 * Requirements: 7.5, 7.6
 */
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onNextLevel: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GameColors.BackgroundGradientStart,
                        GameColors.BackgroundGradientEnd
                    )
                )
            )
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = GameColors.TextPrimary
            )
        } else {
            GameContent(
                uiState = uiState,
                onBack = onBack,
                onBottleClick = { viewModel.onBottleClick(it) },
                onUndo = { viewModel.undo() },
                onReset = { viewModel.showResetConfirm() },
                onHint = { viewModel.getHint() },
                onAnimationComplete = { viewModel.onAnimationComplete() }
            )
        }
        
        // 加载提示
        if (uiState.showLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GameColors.DialogOverlay),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = GameColors.TextPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("计算中...", color = GameColors.TextPrimary)
                }
            }
        }
        
        // 胜利对话框
        if (uiState.showVictory) {
            VictoryDialog(
                steps = uiState.gameState.moveCount,
                optimalSteps = uiState.optimalSteps,
                stars = uiState.stars,
                hintUsed = uiState.hintUsed,
                isLastLevel = uiState.isLastLevel,
                onNextLevel = { onNextLevel(uiState.levelId + 1) },
                onBackToMenu = onBack
            )
        }
        
        // 无解对话框
        if (uiState.showNoSolutionDialog) {
            NoSolutionDialog(
                onUndo = {
                    viewModel.hideNoSolutionDialog()
                    viewModel.undo()
                },
                onReset = {
                    viewModel.hideNoSolutionDialog()
                    viewModel.reset()
                },
                onDismiss = { viewModel.hideNoSolutionDialog() }
            )
        }
        
        // 重置确认对话框
        if (uiState.showResetConfirmDialog) {
            ResetConfirmDialog(
                onConfirm = { viewModel.reset() },
                onDismiss = { viewModel.hideResetConfirm() }
            )
        }
    }
}


/**
 * 游戏内容
 */
@Composable
private fun GameContent(
    uiState: GameUiState,
    onBack: () -> Unit,
    onBottleClick: (Int) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onHint: () -> Unit,
    onAnimationComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 顶部栏 - Requirements: 7.5
        TopBar(
            levelId = uiState.levelId,
            moveCount = uiState.gameState.moveCount,
            onBack = onBack
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 瓶子区域
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            BottleGrid(
                bottles = uiState.gameState.bottles,
                selectedIndex = uiState.gameState.selectedBottleIndex,
                hintHighlight = uiState.hintHighlight,
                invalidMoveIndex = uiState.showInvalidMoveAnimation,
                onBottleClick = onBottleClick
            )
            
            // 动画覆盖层
            AnimationOverlay(
                animation = uiState.currentAnimation,
                onAnimationComplete = onAnimationComplete
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 底部操作栏 - Requirements: 7.6
        BottomBar(
            hintsRemaining = uiState.hintsRemaining,
            isLocked = uiState.isLocked,
            onUndo = onUndo,
            onReset = onReset,
            onHint = onHint
        )
    }
}

/**
 * 顶部栏
 * Requirements: 7.5
 */
@Composable
private fun TopBar(
    levelId: Int,
    moveCount: Int,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 返回按钮
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "返回",
                tint = GameColors.TextPrimary
            )
        }
        
        // 关卡标题
        Text(
            text = "第 $levelId 关",
            color = GameColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        
        // 步数计数器
        Text(
            text = "步数: $moveCount",
            color = GameColors.TextSecondary,
            fontSize = 16.sp
        )
    }
}

/**
 * 底部操作栏
 * Requirements: 7.6
 */
@Composable
private fun BottomBar(
    hintsRemaining: Int,
    isLocked: Boolean,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onHint: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 撤销按钮
        ActionButton(
            icon = Icons.Default.Undo,
            contentDescription = "撤销",
            enabled = !isLocked,
            onClick = onUndo
        )
        
        Spacer(modifier = Modifier.width(24.dp))
        
        // 重置按钮
        ActionButton(
            icon = Icons.Default.Refresh,
            contentDescription = "重置",
            enabled = !isLocked,
            onClick = onReset
        )
        
        Spacer(modifier = Modifier.width(24.dp))
        
        // 提示按钮（带徽章）
        BadgedBox(
            badge = {
                if (hintsRemaining > 0) {
                    Badge(
                        containerColor = GameColors.GoldStar,
                        contentColor = GameColors.Background
                    ) {
                        Text(hintsRemaining.toString())
                    }
                }
            }
        ) {
            ActionButton(
                icon = Icons.Default.Lightbulb,
                contentDescription = "提示",
                enabled = !isLocked && hintsRemaining > 0,
                onClick = onHint
            )
        }
    }
}

/**
 * 操作按钮
 */
@Composable
private fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (enabled) GameColors.ButtonPrimary else GameColors.ButtonDisabled
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) GameColors.TextPrimary else GameColors.TextHint
        )
    }
}
