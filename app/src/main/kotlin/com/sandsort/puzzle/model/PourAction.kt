package com.sandsort.puzzle.model

/**
 * 倒沙动作数据类
 * 记录一次倒沙操作的详细信息
 * Requirements: 1.10
 */
data class PourAction(
    val fromIndex: Int,      // 源瓶子索引
    val toIndex: Int,        // 目标瓶子索引
    val layerCount: Int,     // 倒入的层数
    val color: SandColor     // 倒入的颜色
)
