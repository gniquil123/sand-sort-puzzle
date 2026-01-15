package com.sandsort.puzzle.engine

import com.sandsort.puzzle.model.GameState
import com.sandsort.puzzle.model.PourAction

/**
 * IDA*求解器
 * 使用迭代加深A*算法搜索最短解法
 * Requirements: 4.5, 4.6, 5.1, 5.4
 */
class Solver(private val engine: GameEngine) {

    private val visited = mutableSetOf<String>()
    private var timeoutMillis = 2000L
    private var startTime = 0L

    /**
     * 启发式函数
     * h(s) = 未完成瓶子数×2 + 顶部颜色不匹配数
     * Requirements: 4.5
     */
    private fun heuristic(state: GameState): Int {
        var h = 0

        for (bottle in state.bottles) {
            if (bottle.isCompleted()) {
                continue
            } else if (!bottle.isEmpty) {
                // 瓶子中不同颜色数量越多，需要的操作越多
                val distinctColors = bottle.layers.distinct().size
                h += (distinctColors - 1) * 2
                // 非顶部颜色需要移出
                h += bottle.layers.size - bottle.topConsecutiveCount()
            }
        }

        // 剩余需要完成的瓶子数
        h += state.bottles.count { !it.isEmpty && !it.isCompleted() } * 2

        return h
    }

    /**
     * IDA*搜索主入口
     * Requirements: 4.5, 4.6, 5.1
     * 
     * @param initialState 初始状态
     * @param fallbackSolution 保底解法（超时时返回）
     * @return 求解结果
     */
    fun solve(initialState: GameState, fallbackSolution: List<PourAction>? = null): SolveResult {
        visited.clear()
        startTime = System.currentTimeMillis()

        if (initialState.isWin()) {
            return SolveResult.Solved(emptyList())
        }

        var bound = heuristic(initialState)
        val path = mutableListOf<PourAction>()

        while (bound <= 50) {  // 最大搜索深度50
            val result = search(initialState, 0, bound, path)

            if (System.currentTimeMillis() - startTime > timeoutMillis) {
                return if (fallbackSolution != null) {
                    SolveResult.Timeout(fallbackSolution)
                } else {
                    SolveResult.NoSolution
                }
            }

            when (result) {
                is SearchResult.Found -> return SolveResult.Solved(result.path)
                is SearchResult.NotFound -> {
                    if (result.minBound == Int.MAX_VALUE) {
                        return SolveResult.NoSolution
                    }
                    bound = result.minBound
                }
            }
        }

        return fallbackSolution?.let { SolveResult.Timeout(it) } ?: SolveResult.NoSolution
    }

    /**
     * 递归搜索
     */
    private fun search(
        state: GameState,
        g: Int,
        bound: Int,
        path: MutableList<PourAction>
    ): SearchResult {
        val f = g + heuristic(state)

        if (f > bound) return SearchResult.NotFound(f)
        if (state.isWin()) return SearchResult.Found(path.toList())
        if (System.currentTimeMillis() - startTime > timeoutMillis) {
            return SearchResult.NotFound(Int.MAX_VALUE)
        }

        val hash = state.hash()
        if (hash in visited) return SearchResult.NotFound(Int.MAX_VALUE)
        visited.add(hash)

        var min = Int.MAX_VALUE

        for ((from, to) in engine.getValidMoves(state)) {
            val (newState, action) = engine.pour(state, from, to)
            path.add(action)

            val result = search(newState, g + 1, bound, path)

            when (result) {
                is SearchResult.Found -> return result
                is SearchResult.NotFound -> min = minOf(min, result.minBound)
            }

            path.removeLast()
        }

        visited.remove(hash)
        return SearchResult.NotFound(min)
    }

    /**
     * 内部搜索结果
     */
    private sealed class SearchResult {
        data class Found(val path: List<PourAction>) : SearchResult()
        data class NotFound(val minBound: Int) : SearchResult()
    }

    /**
     * 求解结果
     */
    sealed class SolveResult {
        /** 找到解法 */
        data class Solved(val solution: List<PourAction>) : SolveResult()
        /** 超时，返回保底解法 */
        data class Timeout(val fallbackSolution: List<PourAction>) : SolveResult()
        /** 无解 */
        object NoSolution : SolveResult()
    }
}
