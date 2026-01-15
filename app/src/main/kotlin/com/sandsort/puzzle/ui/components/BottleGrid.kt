package com.sandsort.puzzle.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sandsort.puzzle.model.Bottle
import com.sandsort.puzzle.viewmodel.HintHighlight

/**
 * 瓶子网格组件
 * Requirements: 7.1
 */
@Composable
fun BottleGrid(
    bottles: List<Bottle>,
    selectedIndex: Int?,
    hintHighlight: HintHighlight?,
    invalidMoveIndex: Int?,
    onBottleClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val columns = 4  // 每行最多4个瓶子
    val rows = (bottles.size + columns - 1) / columns
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in 0 until rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)  // 瓶子间距16dp
            ) {
                for (col in 0 until columns) {
                    val index = row * columns + col
                    if (index < bottles.size) {
                        BottleView(
                            bottle = bottles[index],
                            isSelected = selectedIndex == index,
                            isHintSource = hintHighlight?.sourceIndex == index,
                            isHintTarget = hintHighlight?.targetIndex == index,
                            isInvalid = invalidMoveIndex == index,
                            onClick = { onBottleClick(index) }
                        )
                    } else {
                        // 占位空间保持布局一致
                        Spacer(modifier = Modifier.width(60.dp))
                    }
                }
            }
            if (row < rows - 1) {
                Spacer(modifier = Modifier.height(16.dp))  // 行间距16dp
            }
        }
    }
}
