package com.sandsort.puzzle.model

import kotlinx.serialization.Serializable

/**
 * 序列化用的游戏进度数据类
 * 用于JSON序列化存储到SharedPreferences
 * Requirements: 9.6
 */
@Serializable
data class SavedGameProgress(
    val unlockedLevels: List<Int> = listOf(1),
    val bestSteps: Map<Int, Int> = emptyMap(),
    val stars: Map<Int, Int> = emptyMap(),
    val soundEnabled: Boolean = true,
    val tutorialCompleted: Boolean = false,
    val currentProgress: SavedLevelProgress? = null
) {
    /**
     * 转换为GameProgress领域模型
     */
    fun toGameProgress(): GameProgress {
        return GameProgress(
            unlockedLevels = unlockedLevels.toSet(),
            bestSteps = bestSteps,
            stars = stars,
            soundEnabled = soundEnabled,
            tutorialCompleted = tutorialCompleted,
            currentProgress = currentProgress?.toCurrentLevelProgress()
        )
    }
}

/**
 * 序列化用的关卡进度数据类
 * Requirements: 9.6
 */
@Serializable
data class SavedLevelProgress(
    val levelId: Int,
    val moveCount: Int,
    val bottles: List<List<String>>,  // 颜色名称列表
    val hintUsed: Boolean,
    val hintsRemaining: Int
) {
    /**
     * 转换为CurrentLevelProgress领域模型
     */
    fun toCurrentLevelProgress(): CurrentLevelProgress {
        return CurrentLevelProgress(
            levelId = levelId,
            moveCount = moveCount,
            bottles = bottles.map { colorNames ->
                Bottle(colorNames.map { SandColor.valueOf(it) })
            },
            hintUsed = hintUsed,
            hintsRemaining = hintsRemaining
        )
    }
}

/**
 * GameProgress扩展函数：转换为可序列化格式
 */
fun GameProgress.toSavedProgress(): SavedGameProgress {
    return SavedGameProgress(
        unlockedLevels = unlockedLevels.toList(),
        bestSteps = bestSteps,
        stars = stars,
        soundEnabled = soundEnabled,
        tutorialCompleted = tutorialCompleted,
        currentProgress = currentProgress?.toSavedProgress()
    )
}

/**
 * CurrentLevelProgress扩展函数：转换为可序列化格式
 */
fun CurrentLevelProgress.toSavedProgress(): SavedLevelProgress {
    return SavedLevelProgress(
        levelId = levelId,
        moveCount = moveCount,
        bottles = bottles.map { bottle ->
            bottle.layers.map { it.name }
        },
        hintUsed = hintUsed,
        hintsRemaining = hintsRemaining
    )
}
