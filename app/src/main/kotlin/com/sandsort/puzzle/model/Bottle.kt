package com.sandsort.puzzle.model

/**
 * 瓶子数据类 - 不可变
 * 每个瓶子最多容纳4层沙子
 * Requirements: 1.3, 1.4, 2.2
 */
data class Bottle(
    val layers: List<SandColor> = emptyList()  // 从底部到顶部
) {
    companion object {
        const val MAX_CAPACITY = 4
    }

    /**
     * 瓶子是否为空
     */
    val isEmpty: Boolean 
        get() = layers.isEmpty()

    /**
     * 瓶子是否已满（4层）
     */
    val isFull: Boolean 
        get() = layers.size >= MAX_CAPACITY

    /**
     * 顶部沙子颜色，空瓶返回null
     */
    val topColor: SandColor? 
        get() = layers.lastOrNull()

    /**
     * 剩余容量
     */
    val remainingCapacity: Int 
        get() = MAX_CAPACITY - layers.size

    /**
     * 获取顶部连续同色层数
     * 用于计算一次倒沙操作可以倒出多少层
     */
    fun topConsecutiveCount(): Int {
        if (layers.isEmpty()) return 0
        var count = 0
        val topColor = layers.last()
        for (i in layers.indices.reversed()) {
            if (layers[i] == topColor) count++ else break
        }
        return count
    }

    /**
     * 判断是否为完成瓶
     * 完成瓶：空瓶 或 满4层且只有单一颜色
     * Requirements: 2.2
     */
    fun isCompleted(): Boolean = isEmpty || (isFull && layers.distinct().size == 1)
}
