package com.sandsort.puzzle.model

/**
 * 游戏状态 - 不可变快照
 * 表示当前所有瓶子中沙子配置的状态
 * Requirements: 1.10, 2.1, 2.2
 */
data class GameState(
    val bottles: List<Bottle>,
    val moveCount: Int = 0,
    val selectedBottleIndex: Int? = null
) {
    /**
     * 使用lazy缓存哈希值，避免重复计算
     * 用于求解器中避免重复搜索
     */
    private val _hash: String by lazy {
        buildString {
            for (bottle in bottles) {
                append('[')
                for (color in bottle.layers) {
                    append(color.ordinal)
                }
                append(']')
            }
        }
    }

    /**
     * 获取状态哈希值
     * Requirements: 4.7
     */
    fun hash(): String = _hash

    /**
     * 判断是否胜利
     * 所有瓶子都是完成瓶（空瓶或满4层且单一颜色）
     * Requirements: 2.1, 2.2
     */
    fun isWin(): Boolean = bottles.all { it.isCompleted() }
}
