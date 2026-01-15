package com.sandsort.puzzle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandsort.puzzle.ui.theme.GameColors
import com.sandsort.puzzle.viewmodel.LevelItem
import com.sandsort.puzzle.viewmodel.LevelSelectViewModel

/**
 * 关卡选择界面
 * Requirements: 3.2, 3.3, 9.5
 */
@Composable
fun LevelSelectScreen(
    viewModel: LevelSelectViewModel,
    onLevelClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GameColors.Background)
            .padding(16.dp)
    ) {
        // 顶部栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = GameColors.TextPrimary
                )
            }
            
            Text(
                text = "选择关卡",
                color = GameColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            // 音效开关 - Requirements: 8.5
            IconButton(onClick = { viewModel.toggleSound() }) {
                Icon(
                    imageVector = if (uiState.soundEnabled) 
                        Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = "音效",
                    tint = GameColors.TextPrimary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GameColors.TextPrimary)
            }
        } else {
            // 关卡网格 5×4 - Requirements: 3.2
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.levels) { level ->
                    LevelButton(
                        level = level,
                        onClick = { 
                            if (level.isUnlocked) {
                                onLevelClick(level.levelId)
                            }
                        }
                    )
                }
            }
        }
    }
}


/**
 * 关卡按钮
 * Requirements: 3.2, 3.3, 9.5
 */
@Composable
private fun LevelButton(
    level: LevelItem,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (level.isUnlocked) GameColors.ButtonPrimary 
                else GameColors.ButtonDisabled
            )
            .clickable(enabled = level.isUnlocked, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (level.isUnlocked) {
                // 关卡号
                Text(
                    text = level.levelId.toString(),
                    color = GameColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                
                // 星级显示 - Requirements: 9.5
                if (level.stars != null && level.stars > 0) {
                    Row {
                        repeat(3) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < level.stars) 
                                    GameColors.GoldStar 
                                else 
                                    GameColors.ButtonDisabled.copy(alpha = 0.5f),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                
                // 最佳步数
                if (level.bestSteps != null) {
                    Text(
                        text = "${level.bestSteps}步",
                        color = GameColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
            } else {
                // 锁定图标 - Requirements: 3.3
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "锁定",
                    tint = GameColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
