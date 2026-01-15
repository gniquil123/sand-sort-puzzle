package com.sandsort.puzzle.model

/**
 * 关卡配置数据类
 * 包含关卡的所有配置信息，包括预计算的最优解法
 * Requirements: 3.1
 */
data class LevelConfig(
    val id: Int,                        // 关卡ID
    val bottleCount: Int,               // 瓶子数量
    val colorCount: Int,                // 颜色数量
    val initialState: GameState,        // 初始状态
    val optimalSteps: Int,              // 最优步数
    val solution: List<PourAction>      // 预计算的解法
)
