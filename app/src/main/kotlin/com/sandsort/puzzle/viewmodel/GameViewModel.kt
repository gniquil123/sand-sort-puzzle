package com.sandsort.puzzle.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sandsort.puzzle.data.GameRepository
import com.sandsort.puzzle.data.LevelRepository
import com.sandsort.puzzle.engine.GameEngine
import com.sandsort.puzzle.engine.Solver
import com.sandsort.puzzle.model.Bottle
import com.sandsort.puzzle.model.CurrentLevelProgress
import com.sandsort.puzzle.model.GameState
import com.sandsort.puzzle.model.LevelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 游戏ViewModel
 * Requirements: 1.1-1.9, 2.1-2.9, 5.1-5.11, 6.1-6.6
 */
class GameViewModel(
    private val engine: GameEngine,
    private val solver: Solver,
    private val gameRepository: GameRepository,
    private val levelRepository: LevelRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    
    private val historyStack = ArrayDeque<HistoryEntry>(100)
    private var currentLevel: LevelConfig? = null
    private var hintsRemaining = 3
    private var hintUsed = false
    
    /**
     * 加载关卡
     * Requirements: 3.1
     */
    fun loadLevel(levelId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val level = levelRepository.getLevel(levelId)
            currentLevel = level
            hintsRemaining = 3
            hintUsed = false
            historyStack.clear()
            
            val isLastLevel = levelId >= levelRepository.getLevelCount()
            
            _uiState.value = GameUiState(
                gameState = level.initialState,
                levelId = levelId,
                optimalSteps = level.optimalSteps,
                hintsRemaining = hintsRemaining,
                isLoading = false,
                isLastLevel = isLastLevel
            )
        }
    }
    
    /**
     * 从保存的进度恢复
     */
    fun loadFromProgress(progress: CurrentLevelProgress) {
        viewModelScope.launch {
            val level = levelRepository.getLevel(progress.levelId)
            currentLevel = level
            hintsRemaining = progress.hintsRemaining
            hintUsed = progress.hintUsed
            historyStack.clear()
            
            val gameState = GameState(
                bottles = progress.bottles,
                moveCount = progress.moveCount
            )
            
            val isLastLevel = progress.levelId >= levelRepository.getLevelCount()
            
            _uiState.value = GameUiState(
                gameState = gameState,
                levelId = progress.levelId,
                optimalSteps = level.optimalSteps,
                hintsRemaining = hintsRemaining,
                hintUsed = hintUsed,
                isLoading = false,
                isLastLevel = isLastLevel
            )
        }
    }

    
    /**
     * 点击瓶子处理
     * Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8
     */
    fun onBottleClick(index: Int) {
        val state = _uiState.value
        if (state.isLocked || state.gameState.isWin()) return
        
        val gameState = state.gameState
        
        if (gameState.selectedBottleIndex == null) {
            // 选中瓶子 - Requirements: 1.1, 1.2
            if (!gameState.bottles[index].isEmpty) {
                _uiState.value = state.copy(
                    gameState = gameState.copy(selectedBottleIndex = index),
                    hintHighlight = null  // 清除提示高亮
                )
            }
            // 空瓶忽略 - Requirements: 1.2
        } else if (gameState.selectedBottleIndex == index) {
            // 取消选中 - Requirements: 1.7, 1.8
            _uiState.value = state.copy(
                gameState = gameState.copy(selectedBottleIndex = null)
            )
        } else {
            // 尝试倒沙
            val fromIndex = gameState.selectedBottleIndex!!
            if (engine.canPour(gameState, fromIndex, index)) {
                // 执行倒沙 - Requirements: 1.3, 1.4
                executePour(fromIndex, index)
            } else {
                // 无效操作 - Requirements: 1.5, 1.6
                _uiState.value = state.copy(
                    showInvalidMoveAnimation = index,
                    gameState = gameState.copy(selectedBottleIndex = null),
                    currentAnimation = ShakeAnimation(index)
                )
            }
        }
    }
    
    /**
     * 执行倒沙操作
     * Requirements: 1.9, 1.10
     */
    private fun executePour(fromIndex: Int, toIndex: Int) {
        val state = _uiState.value
        val gameState = state.gameState
        
        // 保存历史 - Requirements: 6.2
        val (newState, action) = engine.pour(gameState, fromIndex, toIndex)
        
        if (historyStack.size >= 100) {
            historyStack.removeFirst()
        }
        historyStack.addLast(HistoryEntry(gameState, action))
        
        _uiState.value = state.copy(
            gameState = newState,
            isLocked = true,
            currentAnimation = PourAnimation(fromIndex, toIndex, action.layerCount, action.color),
            hintHighlight = null
        )
    }
    
    /**
     * 动画完成回调
     * Requirements: 1.9, 2.1, 2.2
     */
    fun onAnimationComplete() {
        val state = _uiState.value
        val newState = state.copy(
            isLocked = false,
            currentAnimation = null,
            showInvalidMoveAnimation = null
        )
        
        if (state.gameState.isWin()) {
            // 胜利 - Requirements: 2.2, 2.3, 2.4, 2.5, 2.6
            val stars = calculateStars(state.gameState.moveCount, state.optimalSteps)
            _uiState.value = newState.copy(
                showVictory = true,
                stars = stars,
                currentAnimation = VictoryAnimation
            )
            saveProgress(stars)
        } else {
            _uiState.value = newState
        }
    }

    
    /**
     * 撤销操作
     * Requirements: 6.1, 6.3, 6.6
     */
    fun undo() {
        if (historyStack.isEmpty() || _uiState.value.isLocked) return
        
        val entry = historyStack.removeLast()
        val restoredState = entry.state.copy(
            moveCount = _uiState.value.gameState.moveCount - 1
        )
        
        _uiState.value = _uiState.value.copy(
            gameState = restoredState,
            isLocked = true,
            currentAnimation = UndoAnimation(entry.action),
            hintHighlight = null
        )
    }
    
    /**
     * 检查是否可以撤销
     */
    fun canUndo(): Boolean = historyStack.isNotEmpty() && !_uiState.value.isLocked
    
    /**
     * 显示重置确认对话框
     * Requirements: 6.4
     */
    fun showResetConfirm() {
        if (_uiState.value.isLocked) return
        _uiState.value = _uiState.value.copy(showResetConfirmDialog = true)
    }
    
    /**
     * 隐藏重置确认对话框
     */
    fun hideResetConfirm() {
        _uiState.value = _uiState.value.copy(showResetConfirmDialog = false)
    }
    
    /**
     * 重置关卡
     * Requirements: 6.5
     */
    fun reset() {
        currentLevel?.let { level ->
            historyStack.clear()
            hintsRemaining = 3
            hintUsed = false
            _uiState.value = _uiState.value.copy(
                gameState = level.initialState,
                hintsRemaining = hintsRemaining,
                hintUsed = false,
                showResetConfirmDialog = false,
                hintHighlight = null
            )
        }
    }
    
    /**
     * 获取提示
     * Requirements: 5.1, 5.2, 5.4, 5.5, 5.6, 5.7, 5.8
     */
    fun getHint() {
        if (hintsRemaining <= 0 || _uiState.value.isLocked) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLocked = true, showLoading = true)
            
            val result = withContext(Dispatchers.Default) {
                solver.solve(_uiState.value.gameState, currentLevel?.solution)
            }
            
            when (result) {
                is Solver.SolveResult.Solved -> {
                    if (result.solution.isNotEmpty()) {
                        val nextMove = result.solution.first()
                        hintsRemaining--
                        hintUsed = true
                        _uiState.value = _uiState.value.copy(
                            isLocked = false,
                            showLoading = false,
                            hintHighlight = HintHighlight(nextMove.fromIndex, nextMove.toIndex),
                            hintsRemaining = hintsRemaining,
                            hintUsed = true
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLocked = false,
                            showLoading = false
                        )
                    }
                }
                is Solver.SolveResult.Timeout -> {
                    val nextMove = result.fallbackSolution.firstOrNull()
                    if (nextMove != null) {
                        hintsRemaining--
                        hintUsed = true
                        _uiState.value = _uiState.value.copy(
                            isLocked = false,
                            showLoading = false,
                            hintHighlight = HintHighlight(nextMove.fromIndex, nextMove.toIndex),
                            hintsRemaining = hintsRemaining,
                            hintUsed = true,
                            showMessage = "已找到解法（可能不是最优）"
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLocked = false,
                            showLoading = false,
                            showNoSolutionDialog = true
                        )
                    }
                }
                is Solver.SolveResult.NoSolution -> {
                    _uiState.value = _uiState.value.copy(
                        isLocked = false,
                        showLoading = false,
                        showNoSolutionDialog = true
                    )
                }
            }
        }
    }

    
    /**
     * 隐藏无解对话框
     */
    fun hideNoSolutionDialog() {
        _uiState.value = _uiState.value.copy(showNoSolutionDialog = false)
    }
    
    /**
     * 隐藏胜利对话框
     */
    fun hideVictoryDialog() {
        _uiState.value = _uiState.value.copy(showVictory = false)
    }
    
    /**
     * 清除消息
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(showMessage = null)
    }
    
    /**
     * 清除提示高亮
     */
    fun clearHintHighlight() {
        _uiState.value = _uiState.value.copy(hintHighlight = null)
    }
    
    /**
     * 计算星级
     * Requirements: 2.6
     */
    private fun calculateStars(steps: Int, optimal: Int): Int {
        return when {
            steps <= optimal -> 3
            steps <= (optimal * 1.5).toInt() -> 2
            else -> 1
        }
    }
    
    /**
     * 保存进度
     * Requirements: 2.5, 9.1
     */
    private fun saveProgress(stars: Int) {
        viewModelScope.launch {
            currentLevel?.let { level ->
                gameRepository.saveLevelComplete(
                    levelId = level.id,
                    steps = _uiState.value.gameState.moveCount,
                    stars = stars,
                    hintUsed = hintUsed
                )
                // 解锁下一关
                if (level.id < levelRepository.getLevelCount()) {
                    gameRepository.unlockLevel(level.id + 1)
                }
            }
        }
    }
    
    /**
     * 保存当前进度（退出时调用）
     * Requirements: 9.2
     */
    fun saveCurrentProgress() {
        viewModelScope.launch {
            val state = _uiState.value
            if (!state.gameState.isWin() && state.gameState.bottles.isNotEmpty()) {
                val progress = CurrentLevelProgress(
                    levelId = state.levelId,
                    moveCount = state.gameState.moveCount,
                    bottles = state.gameState.bottles,
                    hintUsed = hintUsed,
                    hintsRemaining = hintsRemaining
                )
                val gameProgress = gameRepository.loadProgress().copy(
                    currentProgress = progress
                )
                gameRepository.saveCurrentLevelProgress(gameProgress)
            }
        }
    }
}

/**
 * GameViewModel工厂
 */
class GameViewModelFactory(
    private val engine: GameEngine,
    private val solver: Solver,
    private val gameRepository: GameRepository,
    private val levelRepository: LevelRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            return GameViewModel(engine, solver, gameRepository, levelRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
