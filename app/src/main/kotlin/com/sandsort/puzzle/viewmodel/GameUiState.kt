package com.sandsort.puzzle.viewmodel

import com.sandsort.puzzle.model.GameState
import com.sandsort.puzzle.model.PourAction
import com.sandsort.puzzle.model.SandColor

/**
 * 游戏UI状态
 */
data class GameUiState(
    val gameState: GameState = GameState(emptyList()),
    val levelId: Int = 0,
    val optimalSteps: Int = 0,
    val hintsRemaining: Int = 3,
    val isLocked: Boolean = false,
    val isLoading: Boolean = true,
    val showLoading: Boolean = false,
    val currentAnimation: Animation? = null,
    val showInvalidMoveAnimation: Int? = null,
    val hintHighlight: HintHighlight? = null,
    val showVictory: Boolean = false,
    val stars: Int = 0,
    val showNoSolutionDialog: Boolean = false,
    val showResetConfirmDialog: Boolean = false,
    val showMessage: String? = null,
    val hintUsed: Boolean = false,
    val isLastLevel: Boolean = false
)

/**
 * 动画基类
 */
sealed class Animation {
    abstract val durationMs: Int
}

/**
 * 倒沙动画
 */
data class PourAnimation(
    val fromIndex: Int,
    val toIndex: Int,
    val layerCount: Int,
    val color: SandColor,
    override val durationMs: Int = 300
) : Animation()

/**
 * 撤销动画
 */
data class UndoAnimation(
    val action: PourAction,
    override val durationMs: Int = 200
) : Animation()

/**
 * 震动动画
 */
data class ShakeAnimation(
    val bottleIndex: Int,
    override val durationMs: Int = 100
) : Animation()

/**
 * 胜利动画
 */
object VictoryAnimation : Animation() {
    override val durationMs: Int = 1000
}

/**
 * 提示高亮
 */
data class HintHighlight(
    val sourceIndex: Int,
    val targetIndex: Int
)

/**
 * 历史记录条目，用于撤销功能
 */
data class HistoryEntry(
    val state: GameState,
    val action: PourAction
)
