package com.sandsort.puzzle.engine

import com.sandsort.puzzle.model.Bottle
import com.sandsort.puzzle.model.GameState
import com.sandsort.puzzle.model.LevelConfig
import com.sandsort.puzzle.model.PourAction
import com.sandsort.puzzle.model.SandColor
import kotlin.random.Random

/**
 * 关卡生成器
 * 使用逆向生成法创建关卡：从完成状态开始，随机执行合法的逆向操作进行打乱
 * Requirements: 4.1, 4.2, 4.3, 4.4
 */
class LevelGenerator(private val engine: GameEngine) {

    /**
     * 生成关卡
     * Requirements: 4.1, 4.2, 4.3, 4.4
     * 
     * @param bottleCount 瓶子数量
     * @param colorCount 颜色数量 (= bottleCount - 2)
     * @param minSteps 最小打乱步数
     * @param maxSteps 最大打乱步数
     * @return 生成的关卡配置
     */
    fun generateLevel(
        bottleCount: Int,
        colorCount: Int,
        minSteps: Int,
        maxSteps: Int
    ): LevelConfig {
        // 1. 创建完成状态
        val completedState = createCompletedState(bottleCount, colorCount)

        // 2. 逆向打乱
        val (shuffledState, reverseActions) = shuffle(completedState, minSteps, maxSteps)

        // 3. 解法为逆向操作的逆序
        val solution = reverseActions.reversed().map { action ->
            PourAction(action.toIndex, action.fromIndex, action.layerCount, action.color)
        }

        return LevelConfig(
            id = 0,  // 由调用者设置
            bottleCount = bottleCount,
            colorCount = colorCount,
            initialState = shuffledState,
            optimalSteps = solution.size,
            solution = solution
        )
    }

    /**
     * 创建完成状态
     * 每种颜色填满一个瓶子，剩余为空瓶
     */
    fun createCompletedState(bottleCount: Int, colorCount: Int): GameState {
        val colors = SandColor.values().take(colorCount)
        val bottles = mutableListOf<Bottle>()

        // 每种颜色填满一个瓶子
        for (color in colors) {
            bottles.add(Bottle(List(4) { color }))
        }

        // 添加空瓶（bottleCount - colorCount个）
        repeat(bottleCount - colorCount) {
            bottles.add(Bottle())
        }

        return GameState(bottles)
    }

    /**
     * 逆向打乱
     * Requirements: 4.2, 4.4
     * 
     * @param state 完成状态
     * @param minSteps 最小步数
     * @param maxSteps 最大步数
     * @return Pair<打乱后状态, 执行的操作列表>
     */
    fun shuffle(
        state: GameState,
        minSteps: Int,
        maxSteps: Int
    ): Pair<GameState, List<PourAction>> {
        var currentState = state
        val actions = mutableListOf<PourAction>()
        val targetSteps = Random.nextInt(minSteps, maxSteps + 1)

        repeat(targetSteps * 3) {  // 多次尝试以确保足够打乱
            val moves = engine.getValidMoves(currentState)
            if (moves.isEmpty()) return@repeat

            val (from, to) = moves.random()
            val (newState, action) = engine.pour(currentState, from, to)

            // 避免立即撤销上一步
            if (actions.isNotEmpty()) {
                val lastAction = actions.last()
                if (action.fromIndex == lastAction.toIndex &&
                    action.toIndex == lastAction.fromIndex) {
                    return@repeat
                }
            }

            currentState = newState
            actions.add(action)
        }

        return currentState.copy(moveCount = 0) to actions
    }
}
