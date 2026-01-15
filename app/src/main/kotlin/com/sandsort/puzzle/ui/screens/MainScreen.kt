package com.sandsort.puzzle.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sandsort.puzzle.ui.theme.GameColors

/**
 * 主界面
 * Requirements: 9.3
 */
@Composable
fun MainScreen(
    hasSavedProgress: Boolean,
    savedLevelId: Int?,
    onContinue: (Int) -> Unit,
    onSelectLevel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GameColors.BackgroundGradientStart,
                        GameColors.BackgroundGradientEnd
                    )
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 游戏标题
        Text(
            text = "沙瓶排序",
            color = GameColors.GoldStar,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = "Sand Sort Puzzle",
            color = GameColors.TextSecondary,
            fontSize = 16.sp
        )
        
        Spacer(modifier = Modifier.height(60.dp))
        
        // 继续游戏按钮（如有进度）
        if (hasSavedProgress && savedLevelId != null) {
            Button(
                onClick = { onContinue(savedLevelId) },
                modifier = Modifier.width(200.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GameColors.ButtonPrimary
                )
            ) {
                Text(
                    text = "继续游戏",
                    fontSize = 18.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // 选择关卡按钮
        OutlinedButton(
            onClick = onSelectLevel,
            modifier = Modifier.width(200.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = GameColors.TextPrimary
            )
        ) {
            Text(
                text = "选择关卡",
                fontSize = 18.sp
            )
        }
    }
}
