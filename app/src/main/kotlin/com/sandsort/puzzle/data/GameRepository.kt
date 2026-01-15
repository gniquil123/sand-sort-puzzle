package com.sandsort.puzzle.data

import android.content.Context
import com.sandsort.puzzle.model.GameProgress
import com.sandsort.puzzle.model.SavedGameProgress
import com.sandsort.puzzle.model.toSavedProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * 游戏进度仓库接口
 * Requirements: 9.1, 9.2, 9.3, 9.7
 */
interface GameRepository {
    suspend fun loadProgress(): GameProgress
    suspend fun saveProgress(progress: GameProgress)
    suspend fun saveLevelComplete(levelId: Int, steps: Int, stars: Int, hintUsed: Boolean)
    suspend fun unlockLevel(levelId: Int)
    suspend fun saveCurrentLevelProgress(progress: GameProgress)
    suspend fun clearCurrentLevelProgress()
}

/**
 * 游戏进度仓库实现
 * 使用SharedPreferences存储游戏进度
 */
class GameRepositoryImpl(private val context: Context) : GameRepository {
    
    companion object {
        private const val PREFS_NAME = "game_progress"
        private const val KEY_PROGRESS = "progress"
    }
    
    private val prefs by lazy { 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) 
    }
    
    private val json = Json { 
        ignoreUnknownKeys = true 
        encodeDefaults = true
    }
    
    /**
     * 加载游戏进度
     * Requirements: 9.3, 9.7
     */
    override suspend fun loadProgress(): GameProgress {
        return withContext(Dispatchers.IO) {
            try {
                val jsonStr = prefs.getString(KEY_PROGRESS, null)
                if (jsonStr != null) {
                    json.decodeFromString<SavedGameProgress>(jsonStr).toGameProgress()
                } else {
                    GameProgress()
                }
            } catch (e: Exception) {
                // 数据损坏，重置为初始状态
                // Requirements: 9.7
                GameProgress()
            }
        }
    }
    
    /**
     * 保存游戏进度
     * Requirements: 9.1
     */
    override suspend fun saveProgress(progress: GameProgress) {
        withContext(Dispatchers.IO) {
            val saved = progress.toSavedProgress()
            val jsonStr = json.encodeToString(SavedGameProgress.serializer(), saved)
            prefs.edit().putString(KEY_PROGRESS, jsonStr).apply()
        }
    }
    
    /**
     * 保存关卡完成信息
     * Requirements: 9.1
     */
    override suspend fun saveLevelComplete(levelId: Int, steps: Int, stars: Int, hintUsed: Boolean) {
        withContext(Dispatchers.IO) {
            val progress = loadProgress()
            val newBestSteps = progress.bestSteps.toMutableMap()
            val newStars = progress.stars.toMutableMap()
            
            // 只保存更好的成绩
            val currentBest = newBestSteps[levelId] ?: Int.MAX_VALUE
            if (steps < currentBest) {
                newBestSteps[levelId] = steps
            }
            
            val currentStars = newStars[levelId] ?: 0
            if (stars > currentStars) {
                newStars[levelId] = stars
            }
            
            saveProgress(progress.copy(
                bestSteps = newBestSteps, 
                stars = newStars,
                currentProgress = null  // 清除当前进度
            ))
        }
    }
    
    /**
     * 解锁关卡
     * Requirements: 2.5, 3.6
     */
    override suspend fun unlockLevel(levelId: Int) {
        withContext(Dispatchers.IO) {
            val progress = loadProgress()
            if (levelId <= 20 && levelId !in progress.unlockedLevels) {
                saveProgress(progress.copy(
                    unlockedLevels = progress.unlockedLevels + levelId
                ))
            }
        }
    }
    
    /**
     * 保存当前关卡进度
     * Requirements: 9.2
     */
    override suspend fun saveCurrentLevelProgress(progress: GameProgress) {
        saveProgress(progress)
    }
    
    /**
     * 清除当前关卡进度
     */
    override suspend fun clearCurrentLevelProgress() {
        withContext(Dispatchers.IO) {
            val progress = loadProgress()
            saveProgress(progress.copy(currentProgress = null))
        }
    }
}
