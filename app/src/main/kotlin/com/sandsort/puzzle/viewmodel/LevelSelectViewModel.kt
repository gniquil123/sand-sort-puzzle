package com.sandsort.puzzle.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sandsort.puzzle.data.GameRepository
import com.sandsort.puzzle.data.LevelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 关卡选择ViewModel
 * Requirements: 3.2, 3.3, 8.5
 */
class LevelSelectViewModel(
    private val levelRepository: LevelRepository,
    private val gameRepository: GameRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LevelSelectUiState())
    val uiState: StateFlow<LevelSelectUiState> = _uiState.asStateFlow()
    
    init {
        loadLevels()
    }
    
    /**
     * 加载关卡列表
     * Requirements: 3.2, 3.3
     */
    fun loadLevels() {
        viewModelScope.launch {
            val levels = levelRepository.getAllLevels()
            val progress = gameRepository.loadProgress()
            
            _uiState.value = LevelSelectUiState(
                levels = levels.map { level ->
                    LevelItem(
                        levelId = level.id,
                        isUnlocked = level.id in progress.unlockedLevels,
                        bestSteps = progress.bestSteps[level.id],
                        stars = progress.stars[level.id]
                    )
                },
                hasSavedProgress = progress.currentProgress != null,
                soundEnabled = progress.soundEnabled,
                currentLevelIdToContinue = progress.currentProgress?.levelId,
                isLoading = false
            )
        }
    }
    
    /**
     * 切换音效开关
     * Requirements: 8.5
     */
    fun toggleSound() {
        viewModelScope.launch {
            val newState = !_uiState.value.soundEnabled
            val progress = gameRepository.loadProgress().copy(soundEnabled = newState)
            gameRepository.saveProgress(progress)
            _uiState.value = _uiState.value.copy(soundEnabled = newState)
        }
    }
    
    /**
     * 刷新数据
     */
    fun refresh() {
        loadLevels()
    }
}

/**
 * 关卡选择UI状态
 */
data class LevelSelectUiState(
    val levels: List<LevelItem> = emptyList(),
    val hasSavedProgress: Boolean = false,
    val soundEnabled: Boolean = true,
    val currentLevelIdToContinue: Int? = null,
    val isLoading: Boolean = true
)

/**
 * 关卡项
 */
data class LevelItem(
    val levelId: Int,
    val isUnlocked: Boolean,
    val bestSteps: Int?,
    val stars: Int?
)

/**
 * LevelSelectViewModel工厂
 */
class LevelSelectViewModelFactory(
    private val levelRepository: LevelRepository,
    private val gameRepository: GameRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LevelSelectViewModel::class.java)) {
            return LevelSelectViewModel(levelRepository, gameRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
