package com.sandsort.puzzle.model

/**
 * 游戏进度数据类
 * 存储玩家的整体游戏进度
 * Requirements: 9.1, 9.2, 9.3
 */
data class GameProgress(
    val unlockedLevels: Set<Int> = setOf(1),      // 已解锁关卡ID集合
    val bestSteps: Map<Int, Int> = emptyMap(),    // 每关最佳步数
    val stars: Map<Int, Int> = emptyMap(),        // 每关星级
    val soundEnabled: Boolean = true,              // 音效开关
    val tutorialCompleted: Boolean = false,        // 教程是否完成
    val currentProgress: CurrentLevelProgress? = null  // 当前关卡进度
)

/**
 * 当前关卡进度数据类
 * 存储正在进行中的关卡状态
 * Requirements: 9.2
 */
data class CurrentLevelProgress(
    val levelId: Int,                    // 关卡ID
    val moveCount: Int,                  // 当前步数
    val bottles: List<Bottle>,           // 当前瓶子状态
    val hintUsed: Boolean,               // 是否使用过提示
    val hintsRemaining: Int              // 剩余提示次数
)
