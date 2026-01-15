package com.sandsort.puzzle.engine

import com.sandsort.puzzle.model.Bottle
import com.sandsort.puzzle.model.GameState
import com.sandsort.puzzle.model.PourAction

/**
 * 游戏引擎 - 核心游戏逻辑
 * 负责验证和执行倒沙操作
 * Requirements: 1.3, 1.4, 1.5, 1.6, 1.10
 */
class GameEngine {

    /**
     * 验证倒沙操作是否合法
     * Requirements: 1.3, 1.4, 1.5, 1.6
     * 
     * @param state 当前游戏状态
     * @param fromIndex 源瓶子索引
     * @param toIndex 目标瓶子索引
     * @return 操作是否合法
     */
    fun canPour(state: GameState, fromIndex: Int, toIndex: Int): Boolean {
        // 不能倒给自己
        if (fromIndex == toIndex) return false
        
        // 索引越界检查
        if (fromIndex < 0 || fromIndex >= state.bottles.size) return false
        if (toIndex < 0 || toIndex >= state.bottles.size) return false
        
        val from = state.bottles[fromIndex]
        val to = state.bottles[toIndex]
        
        // 源瓶子为空，无法倒出
        if (from.isEmpty) return false
        
        // 目标瓶子已满，无法倒入
        if (to.isFull) return false
        
        // 目标瓶子非空时，顶部颜色必须相同
        if (!to.isEmpty && to.topColor != from.topColor) return false
        
        return true
    }

    /**
     * 执行倒沙操作，返回新状态和操作详情
     * Requirements: 1.4, 1.10
     * 
     * @param state 当前游戏状态
     * @param fromIndex 源瓶子索引
     * @param toIndex 目标瓶子索引
     * @return Pair<新状态, 操作详情>
     */
    fun pour(state: GameState, fromIndex: Int, toIndex: Int): Pair<GameState, PourAction> {
        val from = state.bottles[fromIndex]
        val to = state.bottles[toIndex]
        
        val topColor = from.topColor!!
        val consecutiveCount = from.topConsecutiveCount()
        // 倒入数量 = min(源瓶子顶部连续同色层数, 目标瓶子剩余容量)
        val pourCount = minOf(consecutiveCount, to.remainingCapacity)
        
        // 创建新的瓶子状态
        val newFromLayers = from.layers.dropLast(pourCount)
        val newToLayers = to.layers + List(pourCount) { topColor }
        
        val newBottles = state.bottles.toMutableList().apply {
            this[fromIndex] = Bottle(newFromLayers)
            this[toIndex] = Bottle(newToLayers)
        }
        
        val action = PourAction(fromIndex, toIndex, pourCount, topColor)
        val newState = state.copy(
            bottles = newBottles,
            moveCount = state.moveCount + 1,
            selectedBottleIndex = null
        )
        
        return newState to action
    }

    /**
     * 获取所有合法操作
     * 用于求解器搜索
     * 
     * @param state 当前游戏状态
     * @return 所有合法的(源索引, 目标索引)对
     */
    fun getValidMoves(state: GameState): List<Pair<Int, Int>> {
        val moves = mutableListOf<Pair<Int, Int>>()
        for (i in state.bottles.indices) {
            for (j in state.bottles.indices) {
                if (canPour(state, i, j)) {
                    moves.add(i to j)
                }
            }
        }
        return moves
    }
}
