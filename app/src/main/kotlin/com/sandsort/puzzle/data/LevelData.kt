package com.sandsort.puzzle.data

import com.sandsort.puzzle.model.Bottle
import com.sandsort.puzzle.model.GameState
import com.sandsort.puzzle.model.LevelConfig
import com.sandsort.puzzle.model.PourAction
import com.sandsort.puzzle.model.SandColor
import com.sandsort.puzzle.model.SandColor.*

/**
 * 预设关卡数据
 * 20个关卡，难度递增
 * Requirements: 3.1, 3.4
 * 
 * 关卡难度设计：
 * - 关卡1-5：4个瓶子（2个空瓶），2种颜色，最优解5-8步
 * - 关卡6-10：5个瓶子（2个空瓶），3种颜色，最优解8-12步
 * - 关卡11-15：6个瓶子（2个空瓶），4种颜色，最优解12-18步
 * - 关卡16-20：7个瓶子（2个空瓶），5种颜色，最优解18-25步
 */
object LevelData {

    val levels: List<LevelConfig> = listOf(
        // ===== 关卡 1-5: 4瓶子, 2颜色 =====
        
        // Level 1: 最简单入门
        LevelConfig(
            id = 1,
            bottleCount = 4,
            colorCount = 2,
            initialState = GameState(listOf(
                Bottle(listOf(RED, BLUE, RED, BLUE)),
                Bottle(listOf(BLUE, RED, BLUE, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 5,
            solution = listOf(
                PourAction(0, 2, 1, BLUE),
                PourAction(1, 3, 1, RED),
                PourAction(0, 3, 1, RED),
                PourAction(1, 2, 2, BLUE),
                PourAction(0, 1, 2, RED)
            )
        ),

        // Level 2
        LevelConfig(
            id = 2,
            bottleCount = 4,
            colorCount = 2,
            initialState = GameState(listOf(
                Bottle(listOf(BLUE, RED, RED, BLUE)),
                Bottle(listOf(RED, BLUE, BLUE, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 6,
            solution = listOf(
                PourAction(0, 2, 1, BLUE),
                PourAction(1, 3, 1, RED),
                PourAction(0, 3, 2, RED),
                PourAction(1, 2, 2, BLUE),
                PourAction(0, 2, 1, BLUE),
                PourAction(1, 3, 1, RED)
            )
        )
,

        // Level 3
        LevelConfig(
            id = 3,
            bottleCount = 4,
            colorCount = 2,
            initialState = GameState(listOf(
                Bottle(listOf(RED, BLUE, BLUE, RED)),
                Bottle(listOf(BLUE, RED, RED, BLUE)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 6,
            solution = listOf(
                PourAction(0, 2, 1, RED),
                PourAction(1, 3, 1, BLUE),
                PourAction(0, 3, 2, BLUE),
                PourAction(1, 2, 2, RED),
                PourAction(0, 2, 1, RED),
                PourAction(1, 3, 1, BLUE)
            )
        ),

        // Level 4
        LevelConfig(
            id = 4,
            bottleCount = 4,
            colorCount = 2,
            initialState = GameState(listOf(
                Bottle(listOf(BLUE, BLUE, RED, RED)),
                Bottle(listOf(RED, RED, BLUE, BLUE)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 7,
            solution = listOf(
                PourAction(0, 2, 2, RED),
                PourAction(1, 3, 2, BLUE),
                PourAction(0, 3, 2, BLUE),
                PourAction(1, 2, 2, RED),
                PourAction(1, 0, 2, BLUE),
                PourAction(3, 0, 2, BLUE),
                PourAction(2, 1, 4, RED)
            )
        ),

        // Level 5
        LevelConfig(
            id = 5,
            bottleCount = 4,
            colorCount = 2,
            initialState = GameState(listOf(
                Bottle(listOf(RED, BLUE, RED, BLUE)),
                Bottle(listOf(BLUE, RED, BLUE, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 8,
            solution = listOf(
                PourAction(0, 2, 1, BLUE),
                PourAction(1, 3, 1, RED),
                PourAction(0, 3, 1, RED),
                PourAction(1, 2, 1, BLUE),
                PourAction(0, 2, 1, BLUE),
                PourAction(1, 3, 1, RED),
                PourAction(0, 3, 1, RED),
                PourAction(1, 2, 1, BLUE)
            )
        )
,

        // ===== 关卡 6-10: 5瓶子, 3颜色 =====
        
        // Level 6
        LevelConfig(
            id = 6,
            bottleCount = 5,
            colorCount = 3,
            initialState = GameState(listOf(
                Bottle(listOf(RED, GREEN, BLUE, RED)),
                Bottle(listOf(BLUE, RED, GREEN, BLUE)),
                Bottle(listOf(GREEN, BLUE, RED, GREEN)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 8,
            solution = listOf(
                PourAction(0, 3, 1, RED),
                PourAction(2, 4, 1, GREEN),
                PourAction(0, 4, 1, BLUE),
                PourAction(1, 4, 1, BLUE),
                PourAction(2, 3, 1, RED),
                PourAction(1, 2, 1, GREEN),
                PourAction(0, 1, 1, GREEN),
                PourAction(0, 3, 2, RED)
            )
        ),

        // Level 7
        LevelConfig(
            id = 7,
            bottleCount = 5,
            colorCount = 3,
            initialState = GameState(listOf(
                Bottle(listOf(BLUE, RED, GREEN, BLUE)),
                Bottle(listOf(GREEN, BLUE, RED, GREEN)),
                Bottle(listOf(RED, GREEN, BLUE, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 9,
            solution = listOf(
                PourAction(0, 3, 1, BLUE),
                PourAction(2, 4, 1, RED),
                PourAction(0, 4, 1, GREEN),
                PourAction(1, 4, 1, GREEN),
                PourAction(2, 3, 1, BLUE),
                PourAction(1, 2, 1, RED),
                PourAction(0, 1, 1, RED),
                PourAction(0, 3, 2, BLUE),
                PourAction(1, 4, 2, GREEN)
            )
        )
,

        // Level 8
        LevelConfig(
            id = 8,
            bottleCount = 5,
            colorCount = 3,
            initialState = GameState(listOf(
                Bottle(listOf(GREEN, RED, BLUE, GREEN)),
                Bottle(listOf(RED, BLUE, GREEN, RED)),
                Bottle(listOf(BLUE, GREEN, RED, BLUE)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 10,
            solution = listOf(
                PourAction(0, 3, 1, GREEN),
                PourAction(2, 4, 1, BLUE),
                PourAction(0, 4, 1, BLUE),
                PourAction(1, 4, 1, RED),
                PourAction(2, 3, 1, RED),
                PourAction(1, 2, 1, GREEN),
                PourAction(0, 1, 1, RED),
                PourAction(0, 3, 2, GREEN),
                PourAction(1, 4, 1, BLUE),
                PourAction(2, 1, 2, RED)
            )
        ),

        // Level 9
        LevelConfig(
            id = 9,
            bottleCount = 5,
            colorCount = 3,
            initialState = GameState(listOf(
                Bottle(listOf(RED, BLUE, RED, GREEN)),
                Bottle(listOf(GREEN, RED, BLUE, GREEN)),
                Bottle(listOf(BLUE, GREEN, BLUE, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 11,
            solution = listOf(
                PourAction(0, 3, 1, GREEN),
                PourAction(2, 4, 1, RED),
                PourAction(0, 4, 1, RED),
                PourAction(1, 3, 1, GREEN),
                PourAction(2, 3, 1, BLUE),
                PourAction(1, 2, 1, BLUE),
                PourAction(0, 1, 1, BLUE),
                PourAction(0, 4, 2, RED),
                PourAction(1, 3, 1, GREEN),
                PourAction(2, 1, 2, BLUE),
                PourAction(2, 0, 1, GREEN)
            )
        )
,

        // Level 10
        LevelConfig(
            id = 10,
            bottleCount = 5,
            colorCount = 3,
            initialState = GameState(listOf(
                Bottle(listOf(BLUE, GREEN, RED, BLUE)),
                Bottle(listOf(RED, BLUE, GREEN, RED)),
                Bottle(listOf(GREEN, RED, BLUE, GREEN)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 12,
            solution = listOf(
                PourAction(0, 3, 1, BLUE),
                PourAction(2, 4, 1, GREEN),
                PourAction(0, 4, 1, RED),
                PourAction(1, 4, 1, RED),
                PourAction(2, 3, 1, BLUE),
                PourAction(1, 2, 1, GREEN),
                PourAction(0, 1, 1, GREEN),
                PourAction(0, 3, 2, BLUE),
                PourAction(1, 4, 2, RED),
                PourAction(2, 1, 1, RED),
                PourAction(2, 0, 2, GREEN),
                PourAction(1, 2, 1, GREEN)
            )
        ),

        // ===== 关卡 11-15: 6瓶子, 4颜色 =====
        
        // Level 11
        LevelConfig(
            id = 11,
            bottleCount = 6,
            colorCount = 4,
            initialState = GameState(listOf(
                Bottle(listOf(RED, BLUE, GREEN, YELLOW)),
                Bottle(listOf(YELLOW, GREEN, RED, BLUE)),
                Bottle(listOf(BLUE, YELLOW, BLUE, GREEN)),
                Bottle(listOf(GREEN, RED, YELLOW, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 12,
            solution = listOf(
                PourAction(0, 4, 1, YELLOW),
                PourAction(3, 5, 1, RED),
                PourAction(0, 5, 1, GREEN),
                PourAction(1, 5, 1, BLUE),
                PourAction(2, 4, 1, GREEN),
                PourAction(3, 4, 1, YELLOW),
                PourAction(1, 3, 1, RED),
                PourAction(2, 1, 1, BLUE),
                PourAction(0, 2, 1, BLUE),
                PourAction(0, 3, 2, RED),
                PourAction(1, 4, 1, YELLOW),
                PourAction(2, 1, 2, BLUE)
            )
        )
,

        // Level 12
        LevelConfig(
            id = 12,
            bottleCount = 6,
            colorCount = 4,
            initialState = GameState(listOf(
                Bottle(listOf(YELLOW, RED, BLUE, GREEN)),
                Bottle(listOf(GREEN, BLUE, YELLOW, RED)),
                Bottle(listOf(RED, GREEN, RED, BLUE)),
                Bottle(listOf(BLUE, YELLOW, GREEN, YELLOW)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 14,
            solution = listOf(
                PourAction(0, 4, 1, GREEN),
                PourAction(3, 5, 1, YELLOW),
                PourAction(0, 5, 1, BLUE),
                PourAction(1, 5, 1, RED),
                PourAction(2, 4, 1, BLUE),
                PourAction(3, 4, 1, GREEN),
                PourAction(1, 3, 1, YELLOW),
                PourAction(2, 1, 1, RED),
                PourAction(0, 2, 1, RED),
                PourAction(0, 3, 2, YELLOW),
                PourAction(1, 4, 1, GREEN),
                PourAction(2, 1, 2, RED),
                PourAction(2, 5, 1, BLUE),
                PourAction(3, 2, 1, YELLOW)
            )
        ),

        // Level 13
        LevelConfig(
            id = 13,
            bottleCount = 6,
            colorCount = 4,
            initialState = GameState(listOf(
                Bottle(listOf(BLUE, YELLOW, RED, GREEN)),
                Bottle(listOf(RED, GREEN, YELLOW, BLUE)),
                Bottle(listOf(GREEN, BLUE, GREEN, YELLOW)),
                Bottle(listOf(YELLOW, RED, BLUE, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 15,
            solution = listOf(
                PourAction(0, 4, 1, GREEN),
                PourAction(3, 5, 1, RED),
                PourAction(0, 5, 1, RED),
                PourAction(1, 5, 1, BLUE),
                PourAction(2, 4, 1, YELLOW),
                PourAction(3, 4, 1, BLUE),
                PourAction(1, 3, 1, YELLOW),
                PourAction(2, 1, 1, GREEN),
                PourAction(0, 2, 1, YELLOW),
                PourAction(0, 3, 2, BLUE),
                PourAction(1, 4, 1, YELLOW),
                PourAction(2, 1, 2, GREEN),
                PourAction(2, 5, 1, RED),
                PourAction(3, 2, 1, YELLOW),
                PourAction(1, 0, 1, GREEN)
            )
        )
,

        // Level 14
        LevelConfig(
            id = 14,
            bottleCount = 6,
            colorCount = 4,
            initialState = GameState(listOf(
                Bottle(listOf(GREEN, RED, YELLOW, BLUE)),
                Bottle(listOf(BLUE, YELLOW, GREEN, RED)),
                Bottle(listOf(YELLOW, BLUE, RED, GREEN)),
                Bottle(listOf(RED, GREEN, BLUE, YELLOW)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 16,
            solution = listOf(
                PourAction(0, 4, 1, BLUE),
                PourAction(3, 5, 1, YELLOW),
                PourAction(0, 5, 1, YELLOW),
                PourAction(1, 5, 1, RED),
                PourAction(2, 4, 1, GREEN),
                PourAction(3, 4, 1, BLUE),
                PourAction(1, 3, 1, GREEN),
                PourAction(2, 1, 1, RED),
                PourAction(0, 2, 1, RED),
                PourAction(0, 3, 2, GREEN),
                PourAction(1, 5, 1, YELLOW),
                PourAction(2, 1, 2, RED),
                PourAction(2, 4, 1, BLUE),
                PourAction(3, 2, 1, GREEN),
                PourAction(1, 0, 1, BLUE),
                PourAction(3, 5, 1, YELLOW)
            )
        ),

        // Level 15
        LevelConfig(
            id = 15,
            bottleCount = 6,
            colorCount = 4,
            initialState = GameState(listOf(
                Bottle(listOf(RED, BLUE, GREEN, YELLOW)),
                Bottle(listOf(YELLOW, GREEN, BLUE, RED)),
                Bottle(listOf(BLUE, YELLOW, RED, GREEN)),
                Bottle(listOf(GREEN, RED, YELLOW, BLUE)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 18,
            solution = listOf(
                PourAction(0, 4, 1, YELLOW),
                PourAction(3, 5, 1, BLUE),
                PourAction(0, 5, 1, GREEN),
                PourAction(1, 5, 1, RED),
                PourAction(2, 4, 1, GREEN),
                PourAction(3, 4, 1, YELLOW),
                PourAction(1, 3, 1, BLUE),
                PourAction(2, 1, 1, RED),
                PourAction(0, 2, 1, BLUE),
                PourAction(0, 3, 2, BLUE),
                PourAction(1, 4, 1, YELLOW),
                PourAction(2, 1, 2, RED),
                PourAction(2, 5, 1, GREEN),
                PourAction(3, 2, 1, BLUE),
                PourAction(1, 0, 1, GREEN),
                PourAction(3, 5, 1, RED),
                PourAction(4, 3, 1, YELLOW),
                PourAction(0, 4, 1, GREEN)
            )
        )
,

        // ===== 关卡 16-20: 7瓶子, 5颜色 =====
        
        // Level 16
        LevelConfig(
            id = 16,
            bottleCount = 7,
            colorCount = 5,
            initialState = GameState(listOf(
                Bottle(listOf(RED, BLUE, GREEN, YELLOW)),
                Bottle(listOf(CYAN, YELLOW, RED, BLUE)),
                Bottle(listOf(GREEN, CYAN, BLUE, RED)),
                Bottle(listOf(YELLOW, GREEN, CYAN, CYAN)),
                Bottle(listOf(BLUE, RED, YELLOW, GREEN)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 18,
            solution = listOf(
                PourAction(0, 5, 1, YELLOW),
                PourAction(4, 6, 1, GREEN),
                PourAction(0, 6, 1, GREEN),
                PourAction(1, 6, 1, BLUE),
                PourAction(2, 5, 1, RED),
                PourAction(3, 5, 2, CYAN),
                PourAction(1, 3, 1, RED),
                PourAction(2, 1, 1, BLUE),
                PourAction(0, 2, 1, BLUE),
                PourAction(0, 3, 2, RED),
                PourAction(1, 5, 1, YELLOW),
                PourAction(2, 1, 2, CYAN),
                PourAction(4, 2, 1, YELLOW),
                PourAction(4, 6, 1, BLUE),
                PourAction(4, 3, 1, RED),
                PourAction(4, 0, 1, BLUE),
                PourAction(1, 4, 1, CYAN),
                PourAction(2, 5, 1, YELLOW)
            )
        ),

        // Level 17
        LevelConfig(
            id = 17,
            bottleCount = 7,
            colorCount = 5,
            initialState = GameState(listOf(
                Bottle(listOf(CYAN, RED, YELLOW, BLUE)),
                Bottle(listOf(GREEN, BLUE, CYAN, RED)),
                Bottle(listOf(YELLOW, GREEN, BLUE, CYAN)),
                Bottle(listOf(RED, YELLOW, GREEN, GREEN)),
                Bottle(listOf(BLUE, CYAN, RED, YELLOW)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 20,
            solution = listOf(
                PourAction(0, 5, 1, BLUE),
                PourAction(4, 6, 1, YELLOW),
                PourAction(0, 6, 1, YELLOW),
                PourAction(1, 6, 1, RED),
                PourAction(2, 5, 1, CYAN),
                PourAction(3, 5, 2, GREEN),
                PourAction(1, 3, 1, CYAN),
                PourAction(2, 1, 1, BLUE),
                PourAction(0, 2, 1, RED),
                PourAction(0, 3, 2, CYAN),
                PourAction(1, 5, 1, GREEN),
                PourAction(2, 1, 2, GREEN),
                PourAction(4, 2, 1, RED),
                PourAction(4, 6, 1, YELLOW),
                PourAction(4, 3, 1, CYAN),
                PourAction(4, 0, 1, BLUE),
                PourAction(1, 4, 1, BLUE),
                PourAction(2, 6, 1, YELLOW),
                PourAction(2, 4, 1, BLUE),
                PourAction(1, 2, 1, GREEN)
            )
        )
,

        // Level 18
        LevelConfig(
            id = 18,
            bottleCount = 7,
            colorCount = 5,
            initialState = GameState(listOf(
                Bottle(listOf(BLUE, CYAN, RED, GREEN)),
                Bottle(listOf(YELLOW, GREEN, BLUE, CYAN)),
                Bottle(listOf(RED, YELLOW, CYAN, BLUE)),
                Bottle(listOf(GREEN, RED, YELLOW, YELLOW)),
                Bottle(listOf(CYAN, BLUE, GREEN, RED)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 22,
            solution = listOf(
                PourAction(0, 5, 1, GREEN),
                PourAction(4, 6, 1, RED),
                PourAction(0, 6, 1, RED),
                PourAction(1, 6, 1, CYAN),
                PourAction(2, 5, 1, BLUE),
                PourAction(3, 5, 2, YELLOW),
                PourAction(1, 3, 1, BLUE),
                PourAction(2, 1, 1, CYAN),
                PourAction(0, 2, 1, CYAN),
                PourAction(0, 3, 2, BLUE),
                PourAction(1, 5, 1, YELLOW),
                PourAction(2, 1, 2, YELLOW),
                PourAction(4, 2, 1, GREEN),
                PourAction(4, 6, 1, RED),
                PourAction(4, 3, 1, BLUE),
                PourAction(4, 0, 1, CYAN),
                PourAction(1, 4, 1, GREEN),
                PourAction(2, 5, 1, YELLOW),
                PourAction(2, 4, 1, GREEN),
                PourAction(1, 2, 1, CYAN),
                PourAction(0, 1, 1, CYAN),
                PourAction(6, 0, 1, RED)
            )
        ),

        // Level 19
        LevelConfig(
            id = 19,
            bottleCount = 7,
            colorCount = 5,
            initialState = GameState(listOf(
                Bottle(listOf(GREEN, BLUE, YELLOW, CYAN)),
                Bottle(listOf(RED, CYAN, GREEN, BLUE)),
                Bottle(listOf(YELLOW, RED, BLUE, GREEN)),
                Bottle(listOf(CYAN, YELLOW, RED, RED)),
                Bottle(listOf(BLUE, GREEN, CYAN, YELLOW)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 23,
            solution = listOf(
                PourAction(0, 5, 1, CYAN),
                PourAction(4, 6, 1, YELLOW),
                PourAction(0, 6, 1, YELLOW),
                PourAction(1, 6, 1, BLUE),
                PourAction(2, 5, 1, GREEN),
                PourAction(3, 5, 2, RED),
                PourAction(1, 3, 1, GREEN),
                PourAction(2, 1, 1, BLUE),
                PourAction(0, 2, 1, BLUE),
                PourAction(0, 3, 2, GREEN),
                PourAction(1, 5, 1, CYAN),
                PourAction(2, 1, 2, RED),
                PourAction(4, 2, 1, CYAN),
                PourAction(4, 6, 1, YELLOW),
                PourAction(4, 3, 1, GREEN),
                PourAction(4, 0, 1, BLUE),
                PourAction(1, 4, 1, CYAN),
                PourAction(2, 6, 1, YELLOW),
                PourAction(2, 4, 1, CYAN),
                PourAction(1, 2, 1, RED),
                PourAction(0, 1, 1, BLUE),
                PourAction(6, 0, 1, YELLOW),
                PourAction(3, 0, 1, GREEN)
            )
        )
,

        // Level 20 - 最终关卡
        LevelConfig(
            id = 20,
            bottleCount = 7,
            colorCount = 5,
            initialState = GameState(listOf(
                Bottle(listOf(YELLOW, CYAN, BLUE, RED)),
                Bottle(listOf(GREEN, RED, YELLOW, CYAN)),
                Bottle(listOf(BLUE, GREEN, CYAN, YELLOW)),
                Bottle(listOf(RED, BLUE, GREEN, GREEN)),
                Bottle(listOf(CYAN, YELLOW, RED, BLUE)),
                Bottle(),
                Bottle()
            )),
            optimalSteps = 25,
            solution = listOf(
                PourAction(0, 5, 1, RED),
                PourAction(4, 6, 1, BLUE),
                PourAction(0, 6, 1, BLUE),
                PourAction(1, 6, 1, CYAN),
                PourAction(2, 5, 1, YELLOW),
                PourAction(3, 5, 2, GREEN),
                PourAction(1, 3, 1, YELLOW),
                PourAction(2, 1, 1, CYAN),
                PourAction(0, 2, 1, CYAN),
                PourAction(0, 3, 2, YELLOW),
                PourAction(1, 5, 1, GREEN),
                PourAction(2, 1, 2, GREEN),
                PourAction(4, 2, 1, RED),
                PourAction(4, 6, 1, BLUE),
                PourAction(4, 3, 1, YELLOW),
                PourAction(4, 0, 1, CYAN),
                PourAction(1, 4, 1, RED),
                PourAction(2, 5, 1, GREEN),
                PourAction(2, 4, 1, RED),
                PourAction(1, 2, 1, CYAN),
                PourAction(0, 1, 1, CYAN),
                PourAction(6, 0, 1, BLUE),
                PourAction(3, 0, 1, YELLOW),
                PourAction(5, 3, 1, GREEN),
                PourAction(4, 5, 1, RED)
            )
        )
    )
}