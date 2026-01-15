# Design Document: Sand Sort Puzzle

## Overview

Sand Sort Puzzle是一款基于Jetpack Compose的Android益智游戏。玩家通过点击瓶子将彩色沙子在瓶子间转移，目标是让每个瓶子只包含单一颜色的沙子或保持空瓶状态。

本设计采用MVVM架构，使用Kotlin协程处理异步操作，IDA*算法求解最优解法。游戏数据使用SharedPreferences持久化存储。

## Architecture

```mermaid
graph TB
    subgraph UI Layer
        MainActivity[MainActivity]
        MainScreen[MainScreen]
        LevelSelectScreen[LevelSelectScreen]
        GameScreen[GameScreen]
        SettlementDialog[SettlementDialog]
        TutorialOverlay[TutorialOverlay]
    end
    
    subgraph ViewModel Layer
        GameViewModel[GameViewModel]
        LevelSelectViewModel[LevelSelectViewModel]
    end
    
    subgraph Domain Layer
        GameEngine[GameEngine]
        Solver[Solver - IDA*]
        LevelGenerator[LevelGenerator]
    end
    
    subgraph Data Layer
        GameRepository[GameRepository]
        LevelRepository[LevelRepository]
        SharedPrefsStorage[SharedPrefsStorage]
    end
    
    MainActivity --> MainScreen
    MainScreen --> LevelSelectScreen
    MainScreen --> GameScreen
    GameScreen --> SettlementDialog
    GameScreen --> TutorialOverlay
    
    GameScreen --> GameViewModel
    LevelSelectScreen --> LevelSelectViewModel
    
    GameViewModel --> GameEngine
    GameViewModel --> Solver
    GameViewModel --> GameRepository
    
    LevelSelectViewModel --> LevelRepository
    
    GameRepository --> SharedPrefsStorage
    LevelRepository --> SharedPrefsStorage
```

## Components and Interfaces

### 1. Data Models

```kotlin
// 沙子颜色枚举
enum class SandColor(val hexCode: String) {
    RED("#E53935"),
    ORANGE("#FB8C00"),
    YELLOW("#FDD835"),
    GREEN("#43A047"),
    CYAN("#00ACC1"),
    BLUE("#1E88E5"),
    PURPLE("#8E24AA"),
    PINK("#D81B60")
}

// 瓶子数据类 - 不可变
data class Bottle(
    val layers: List<SandColor> = emptyList()  // 从底部到顶部
) {
    val isEmpty: Boolean get() = layers.isEmpty()
    val isFull: Boolean get() = layers.size >= 4
    val topColor: SandColor? get() = layers.lastOrNull()
    val remainingCapacity: Int get() = 4 - layers.size
    
    // 获取顶部连续同色层数
    fun topConsecutiveCount(): Int {
        if (layers.isEmpty()) return 0
        var count = 0
        val topColor = layers.last()
        for (i in layers.indices.reversed()) {
            if (layers[i] == topColor) count++ else break
        }
        return count
    }
    
    // 判断是否为完成瓶
    fun isCompleted(): Boolean = isEmpty || (isFull && layers.distinct().size == 1)
}

// 游戏状态 - 不可变快照
data class GameState(
    val bottles: List<Bottle>,
    val moveCount: Int = 0,
    val selectedBottleIndex: Int? = null
) {
    // 使用lazy缓存哈希值，避免重复计算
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
    
    fun hash(): String = _hash
    
    // 判断是否胜利
    fun isWin(): Boolean = bottles.all { it.isCompleted() }
}

// 倒沙动作
data class PourAction(
    val fromIndex: Int,
    val toIndex: Int,
    val layerCount: Int,  // 倒入的层数
    val color: SandColor  // 倒入的颜色
)

// 关卡配置
data class LevelConfig(
    val id: Int,
    val bottleCount: Int,
    val colorCount: Int,
    val initialState: GameState,
    val optimalSteps: Int,
    val solution: List<PourAction>
)

// 游戏进度
data class GameProgress(
    val unlockedLevels: Set<Int> = setOf(1),
    val bestSteps: Map<Int, Int> = emptyMap(),
    val stars: Map<Int, Int> = emptyMap(),
    val soundEnabled: Boolean = true,
    val tutorialCompleted: Boolean = false,
    val currentProgress: CurrentLevelProgress? = null
)

data class CurrentLevelProgress(
    val levelId: Int,
    val moveCount: Int,
    val bottles: List<Bottle>,
    val hintUsed: Boolean,
    val hintsRemaining: Int
)
```

### 2. GameEngine - 游戏核心逻辑

```kotlin
class GameEngine {
    
    // 验证倒沙操作是否合法
    fun canPour(state: GameState, fromIndex: Int, toIndex: Int): Boolean {
        if (fromIndex == toIndex) return false
        val from = state.bottles[fromIndex]
        val to = state.bottles[toIndex]
        
        if (from.isEmpty) return false
        if (to.isFull) return false
        if (!to.isEmpty && to.topColor != from.topColor) return false
        
        return true
    }
    
    // 执行倒沙操作，返回新状态
    fun pour(state: GameState, fromIndex: Int, toIndex: Int): Pair<GameState, PourAction> {
        val from = state.bottles[fromIndex]
        val to = state.bottles[toIndex]
        
        val topColor = from.topColor!!
        val consecutiveCount = from.topConsecutiveCount()
        val pourCount = minOf(consecutiveCount, to.remainingCapacity)
        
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
    
    // 获取所有合法操作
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
```

### 3. Solver - IDA*求解器

```kotlin
class Solver(private val engine: GameEngine) {
    
    private val visited = mutableSetOf<String>()
    private var timeoutMillis = 2000L
    private var startTime = 0L
    
    // 启发式函数：优化版本
    private fun heuristic(state: GameState): Int {
        var h = 0
        var completedCount = 0
        
        for (bottle in state.bottles) {
            if (bottle.isCompleted()) {
                completedCount++
            } else if (!bottle.isEmpty) {
                // 瓶子中不同颜色数量越多，需要的操作越多
                val distinctColors = bottle.layers.distinct().size
                h += (distinctColors - 1) * 2
                // 非顶部颜色需要移出
                h += bottle.layers.size - bottle.topConsecutiveCount()
            }
        }
        
        // 剩余需要完成的瓶子数
        h += (state.bottles.count { !it.isEmpty && !it.isCompleted() }) * 2
        
        return h
    }
    
    // IDA*搜索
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
    
    sealed class SearchResult {
        data class Found(val path: List<PourAction>) : SearchResult()
        data class NotFound(val minBound: Int) : SearchResult()
    }
    
    sealed class SolveResult {
        data class Solved(val solution: List<PourAction>) : SolveResult()
        data class Timeout(val fallbackSolution: List<PourAction>) : SolveResult()
        object NoSolution : SolveResult()
    }
}
```

### 4. LevelGenerator - 关卡生成器

```kotlin
class LevelGenerator(private val engine: GameEngine) {
    
    // 生成关卡：从完成状态逆向打乱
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
            PourAction(action.toIndex, action.fromIndex, action.layerCount)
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
    
    private fun createCompletedState(bottleCount: Int, colorCount: Int): GameState {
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
    
    private fun shuffle(
        state: GameState, 
        minSteps: Int, 
        maxSteps: Int
    ): Pair<GameState, List<PourAction>> {
        var currentState = state
        val actions = mutableListOf<PourAction>()
        val targetSteps = (minSteps..maxSteps).random()
        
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
```

### 5. GameViewModel

```kotlin
class GameViewModel(
    private val engine: GameEngine,
    private val solver: Solver,
    private val repository: GameRepository,
    private val levelRepository: LevelRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    
    private val historyStack = ArrayDeque<GameState>(100)
    private var currentLevel: LevelConfig? = null
    private var hintsRemaining = 3
    private var hintUsed = false
    
    // 加载关卡
    fun loadLevel(levelId: Int) {
        viewModelScope.launch {
            val level = levelRepository.getLevel(levelId)
            currentLevel = level
            hintsRemaining = 3
            hintUsed = false
            historyStack.clear()
            
            _uiState.value = GameUiState(
                gameState = level.initialState,
                levelId = levelId,
                optimalSteps = level.optimalSteps,
                hintsRemaining = hintsRemaining,
                isLoading = false
            )
        }
    }
    
    // 点击瓶子
    fun onBottleClick(index: Int) {
        val state = _uiState.value
        if (state.isLocked || state.gameState.isWin()) return
        
        val gameState = state.gameState
        
        if (gameState.selectedBottleIndex == null) {
            // 选中瓶子
            if (!gameState.bottles[index].isEmpty) {
                _uiState.value = state.copy(
                    gameState = gameState.copy(selectedBottleIndex = index)
                )
            }
        } else if (gameState.selectedBottleIndex == index) {
            // 取消选中
            _uiState.value = state.copy(
                gameState = gameState.copy(selectedBottleIndex = null)
            )
        } else {
            // 尝试倒沙
            val fromIndex = gameState.selectedBottleIndex!!
            if (engine.canPour(gameState, fromIndex, index)) {
                executePour(fromIndex, index)
            } else {
                // 无效操作
                _uiState.value = state.copy(
                    showInvalidMoveAnimation = index,
                    gameState = gameState.copy(selectedBottleIndex = null)
                )
            }
        }
    }
    
    private fun executePour(fromIndex: Int, toIndex: Int) {
        val state = _uiState.value
        val gameState = state.gameState
        
        // 保存历史
        if (historyStack.size >= 100) {
            historyStack.removeFirst()
        }
        historyStack.addLast(gameState)
        
        // 执行倒沙
        val (newState, action) = engine.pour(gameState, fromIndex, toIndex)
        
        _uiState.value = state.copy(
            gameState = newState,
            isLocked = true,
            currentAnimation = PourAnimation(fromIndex, toIndex, action.layerCount)
        )
    }
    
    // 动画完成回调
    fun onAnimationComplete() {
        val state = _uiState.value
        val newState = state.copy(
            isLocked = false,
            currentAnimation = null,
            showInvalidMoveAnimation = null
        )
        
        if (state.gameState.isWin()) {
            // 胜利
            val stars = calculateStars(state.gameState.moveCount, state.optimalSteps)
            _uiState.value = newState.copy(
                showVictory = true,
                stars = stars
            )
            saveProgress(stars)
        } else {
            _uiState.value = newState
        }
    }
    
    // 撤销
    fun undo() {
        if (historyStack.isEmpty() || _uiState.value.isLocked) return
        
        val previousState = historyStack.removeLast()
        _uiState.value = _uiState.value.copy(
            gameState = previousState,
            isLocked = true,
            currentAnimation = UndoAnimation
        )
    }
    
    // 重置
    fun reset() {
        currentLevel?.let { level ->
            historyStack.clear()
            hintsRemaining = 3
            hintUsed = false
            _uiState.value = _uiState.value.copy(
                gameState = level.initialState,
                hintsRemaining = hintsRemaining
            )
        }
    }
    
    // 获取提示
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
                            hintsRemaining = hintsRemaining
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
                            showMessage = "已找到解法（可能不是最优）"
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
    
    private fun calculateStars(steps: Int, optimal: Int): Int {
        return when {
            steps <= optimal -> 3
            steps <= optimal * 1.5 -> 2
            else -> 1
        }
    }
    
    private fun saveProgress(stars: Int) {
        viewModelScope.launch {
            currentLevel?.let { level ->
                repository.saveLevelComplete(
                    levelId = level.id,
                    steps = _uiState.value.gameState.moveCount,
                    stars = stars,
                    hintUsed = hintUsed
                )
                repository.unlockLevel(level.id + 1)
            }
        }
    }
}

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
    val showMessage: String? = null
)

sealed class Animation
data class PourAnimation(val from: Int, val to: Int, val layers: Int) : Animation()
object UndoAnimation : Animation()

data class HintHighlight(val sourceIndex: Int, val targetIndex: Int)
```

### 6. UI Components (Jetpack Compose)

```kotlin
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A237E))
            .padding(16.dp)
    ) {
        // 顶部栏
        TopBar(
            levelId = uiState.levelId,
            moveCount = uiState.gameState.moveCount,
            onBack = onBack
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 瓶子区域
        BottleGrid(
            bottles = uiState.gameState.bottles,
            selectedIndex = uiState.gameState.selectedBottleIndex,
            hintHighlight = uiState.hintHighlight,
            invalidMoveIndex = uiState.showInvalidMoveAnimation,
            onBottleClick = { viewModel.onBottleClick(it) }
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        // 底部操作栏
        BottomBar(
            hintsRemaining = uiState.hintsRemaining,
            canUndo = !uiState.isLocked,
            onUndo = { viewModel.undo() },
            onReset = { viewModel.reset() },
            onHint = { viewModel.getHint() }
        )
    }
    
    // 胜利弹窗
    if (uiState.showVictory) {
        VictoryDialog(
            steps = uiState.gameState.moveCount,
            optimalSteps = uiState.optimalSteps,
            stars = uiState.stars,
            onNextLevel = { /* 下一关 */ },
            onBackToMenu = onBack
        )
    }
    
    // 无解提示
    if (uiState.showNoSolutionDialog) {
        NoSolutionDialog(
            onUndo = { viewModel.undo() },
            onReset = { viewModel.reset() }
        )
    }
}

@Composable
fun BottleGrid(
    bottles: List<Bottle>,
    selectedIndex: Int?,
    hintHighlight: HintHighlight?,
    invalidMoveIndex: Int?,
    onBottleClick: (Int) -> Unit
) {
    val columns = 4
    val rows = (bottles.size + columns - 1) / columns
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in 0 until rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (col in 0 until columns) {
                    val index = row * columns + col
                    if (index < bottles.size) {
                        BottleView(
                            bottle = bottles[index],
                            isSelected = selectedIndex == index,
                            isHintSource = hintHighlight?.sourceIndex == index,
                            isHintTarget = hintHighlight?.targetIndex == index,
                            isInvalid = invalidMoveIndex == index,
                            isCompleted = bottles[index].isCompleted() && !bottles[index].isEmpty,
                            onClick = { onBottleClick(index) }
                        )
                    } else {
                        Spacer(modifier = Modifier.width(60.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun BottleView(
    bottle: Bottle,
    isSelected: Boolean,
    isHintSource: Boolean,
    isHintTarget: Boolean,
    isInvalid: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val offsetY by animateDpAsState(
        targetValue = if (isSelected) (-8).dp else 0.dp,
        animationSpec = tween(150)
    )
    
    val shakeOffset by animateFloatAsState(
        targetValue = if (isInvalid) 1f else 0f,
        animationSpec = if (isInvalid) {
            keyframes {
                durationMillis = 100
                0f at 0
                -5f at 25
                5f at 50
                -5f at 75
                0f at 100
            }
        } else {
            tween(0)
        }
    )
    
    val borderColor = when {
        isHintSource -> Color(0xFF4CAF50)  // 绿色
        isHintTarget -> Color(0xFF2196F3)  // 蓝色
        else -> Color.Transparent
    }
    
    Box(
        modifier = Modifier
            .offset(y = offsetY, x = shakeOffset.dp)
            .width(60.dp)
            .height(180.dp)
            .border(2.dp, borderColor, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
            .clickable(onClick = onClick)
    ) {
        // 瓶子背景
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBottleShape(size)
        }
        
        // 沙子层
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            bottle.layers.forEach { color ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(Color(android.graphics.Color.parseColor(color.hexCode)))
                )
            }
        }
        
        // 完成星星
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Completed",
                tint = Color(0xFFFFD700),
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = (-12).dp)
            )
        }
    }
}
```


## Data Models

### Game State Serialization

```kotlin
@Serializable
data class SavedGameProgress(
    val unlockedLevels: List<Int> = listOf(1),
    val bestSteps: Map<Int, Int> = emptyMap(),
    val stars: Map<Int, Int> = emptyMap(),
    val soundEnabled: Boolean = true,
    val tutorialCompleted: Boolean = false,
    val currentProgress: SavedLevelProgress? = null
)

@Serializable
data class SavedLevelProgress(
    val levelId: Int,
    val moveCount: Int,
    val bottles: List<List<String>>,  // 颜色名称列表
    val hintUsed: Boolean,
    val hintsRemaining: Int
)
```

### Level Data (Hardcoded)

```kotlin
object LevelData {
    val levels: List<LevelConfig> = listOf(
        // Level 1: 4瓶子, 2颜色, 最优5步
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
            solution = listOf(/* 预计算的解法 */)
        ),
        // ... 更多关卡
    )
}
```

## Error Handling

### Error Types

```kotlin
sealed class GameError {
    object InvalidMove : GameError()
    object NoSolution : GameError()
    object SolverTimeout : GameError()
    data class DataCorruption(val message: String) : GameError()
}
```

### Error Recovery

1. **数据损坏恢复**: 当JSON解析失败时，重置为初始状态
2. **求解超时处理**: 返回保底解法并提示用户
3. **无解状态处理**: 显示对话框引导用户撤销或重置

```kotlin
class GameRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("game_progress", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    
    fun loadProgress(): GameProgress {
        return try {
            val jsonStr = prefs.getString("progress", null)
            if (jsonStr != null) {
                json.decodeFromString<SavedGameProgress>(jsonStr).toGameProgress()
            } else {
                GameProgress()
            }
        } catch (e: Exception) {
            // 数据损坏，重置
            GameProgress()
        }
    }
    
    fun saveProgress(progress: GameProgress) {
        val saved = progress.toSavedProgress()
        val jsonStr = json.encodeToString(saved)
        prefs.edit().putString("progress", jsonStr).apply()
    }
}
```

## Testing Strategy

### Unit Tests

使用JUnit5和MockK进行单元测试：

1. **GameEngine测试**
   - 测试canPour()的各种边界条件
   - 测试pour()的沙子数量计算
   - 测试getValidMoves()返回正确的合法操作

2. **Solver测试**
   - 测试简单关卡的求解
   - 测试超时处理
   - 测试无解状态检测

3. **LevelGenerator测试**
   - 测试生成的关卡是否有解
   - 测试颜色分布是否正确

### Property-Based Tests

使用Kotest进行属性测试：

1. **沙子守恒属性**: 任何操作后沙子总量不变
2. **倒沙往返属性**: 倒沙后立即逆向操作应恢复原状态
3. **解法有效性属性**: 生成的解法执行后应达到胜利状态


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Sand Conservation (Invariant)

*For any* valid GameState and *for any* valid Pour_Action executed on that state, the total number of sand layers across all bottles before the action must equal the total number of sand layers after the action.

**Validates: Requirements 1.10**

```kotlin
// Pseudocode
forAll { state: GameState, fromIdx: Int, toIdx: Int ->
    if (canPour(state, fromIdx, toIdx)) {
        val totalBefore = state.bottles.sumOf { it.layers.size }
        val (newState, _) = pour(state, fromIdx, toIdx)
        val totalAfter = newState.bottles.sumOf { it.layers.size }
        totalBefore == totalAfter
    } else true
}
```

### Property 2: Pour Validation (Combined)

*For any* valid GameState with a selected Source_Bottle and *for any* Target_Bottle index:
- If Target_Bottle is empty → pour succeeds
- If Target_Bottle is full (4 layers) → pour fails
- If Target_Bottle top color matches Source_Bottle top color and not full → pour succeeds
- If Target_Bottle top color differs from Source_Bottle top color → pour fails

**Validates: Requirements 1.3, 1.4, 1.5, 1.6**

```kotlin
// Pseudocode
forAll { state: GameState, fromIdx: Int, toIdx: Int ->
    val from = state.bottles[fromIdx]
    val to = state.bottles[toIdx]
    
    val expected = when {
        fromIdx == toIdx -> false
        from.isEmpty -> false
        to.isEmpty -> true
        to.isFull -> false
        to.topColor == from.topColor -> true
        else -> false
    }
    
    canPour(state, fromIdx, toIdx) == expected
}
```

### Property 3: Selection Behavior

*For any* valid GameState:
- Clicking an empty bottle when nothing selected → no selection change
- Clicking a non-empty bottle when nothing selected → that bottle becomes selected
- Clicking the selected bottle → deselects it

**Validates: Requirements 1.1, 1.2, 1.7**

```kotlin
// Pseudocode
forAll { state: GameState, clickIdx: Int ->
    val bottle = state.bottles[clickIdx]
    val wasSelected = state.selectedBottleIndex
    val newState = handleClick(state, clickIdx)
    
    when {
        wasSelected == null && bottle.isEmpty -> newState.selectedBottleIndex == null
        wasSelected == null && !bottle.isEmpty -> newState.selectedBottleIndex == clickIdx
        wasSelected == clickIdx -> newState.selectedBottleIndex == null
        else -> true // pour case handled separately
    }
}
```

### Property 4: Victory Condition Correctness

*For any* valid GameState, the isWin() function returns true if and only if every bottle is either empty or contains exactly 4 layers of the same color.

**Validates: Requirements 2.2**

```kotlin
// Pseudocode
forAll { state: GameState ->
    val allCompleted = state.bottles.all { bottle ->
        bottle.isEmpty || (bottle.isFull && bottle.layers.distinct().size == 1)
    }
    state.isWin() == allCompleted
}
```

### Property 5: Star Rating Calculation

*For any* step count and optimal step count where optimal > 0:
- steps ≤ optimal → 3 stars
- steps ≤ optimal × 1.5 → 2 stars
- steps > optimal × 1.5 → 1 star

**Validates: Requirements 2.6**

```kotlin
// Pseudocode
forAll { steps: Int, optimal: Int ->
    (steps > 0 && optimal > 0) implies {
        val stars = calculateStars(steps, optimal)
        when {
            steps <= optimal -> stars == 3
            steps <= optimal * 1.5 -> stars == 2
            else -> stars == 1
        }
    }
}
```

### Property 6: Level Color Balance

*For any* generated LevelConfig, the total number of sand layers must equal colorCount × 4 (each color fills exactly one bottle).

**Validates: Requirements 3.5**

```kotlin
// Pseudocode
forAll { level: LevelConfig ->
    val totalLayers = level.initialState.bottles.sumOf { it.layers.size }
    totalLayers == level.colorCount * 4
}
```

### Property 7: Solution Validity

*For any* generated LevelConfig with a non-empty solution, executing all actions in the solution starting from the initial state must result in a winning state.

**Validates: Requirements 4.3**

```kotlin
// Pseudocode
forAll { level: LevelConfig ->
    var state = level.initialState
    for (action in level.solution) {
        val (newState, _) = pour(state, action.fromIndex, action.toIndex)
        state = newState
    }
    state.isWin()
}
```

### Property 8: Undo Round-Trip

*For any* valid GameState and *for any* valid Pour_Action, executing the pour and then undoing should restore the exact original state.

**Validates: Requirements 6.1**

```kotlin
// Pseudocode
forAll { state: GameState, fromIdx: Int, toIdx: Int ->
    if (canPour(state, fromIdx, toIdx)) {
        val (afterPour, _) = pour(state, fromIdx, toIdx)
        val afterUndo = undo(afterPour, state) // undo restores previous state
        state.bottles == afterUndo.bottles
    } else true
}
```

### Property 9: Serialization Round-Trip

*For any* valid GameProgress, serializing to JSON and then deserializing should produce an equivalent object.

**Validates: Requirements 9.6**

```kotlin
// Pseudocode
forAll { progress: GameProgress ->
    val json = serialize(progress)
    val restored = deserialize(json)
    progress == restored
}
```

### Property 10: Pour Amount Calculation

*For any* valid pour operation, the number of layers poured must equal min(source consecutive same-color layers, target remaining capacity).

**Validates: Requirements 1.4**

```kotlin
// Pseudocode
forAll { state: GameState, fromIdx: Int, toIdx: Int ->
    if (canPour(state, fromIdx, toIdx)) {
        val from = state.bottles[fromIdx]
        val to = state.bottles[toIdx]
        val expectedPourCount = minOf(from.topConsecutiveCount(), to.remainingCapacity)
        val (_, action) = pour(state, fromIdx, toIdx)
        action.layerCount == expectedPourCount
    } else true
}
```


## Additional Components

### 7. Repository Implementations

```kotlin
interface GameRepository {
    suspend fun saveProgress(progress: GameProgress)
    suspend fun loadProgress(): GameProgress
    suspend fun saveLevelComplete(levelId: Int, steps: Int, stars: Int, hintUsed: Boolean)
    suspend fun unlockLevel(levelId: Int)
}

class GameRepositoryImpl(private val context: Context) : GameRepository {
    private val prefs = context.getSharedPreferences("game_progress", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    
    override suspend fun loadProgress(): GameProgress {
        return withContext(Dispatchers.IO) {
            try {
                val jsonStr = prefs.getString("progress", null)
                if (jsonStr != null) {
                    json.decodeFromString<SavedGameProgress>(jsonStr).toGameProgress()
                } else {
                    GameProgress()
                }
            } catch (e: Exception) {
                // 数据损坏，重置为初始状态
                GameProgress()
            }
        }
    }
    
    override suspend fun saveProgress(progress: GameProgress) {
        withContext(Dispatchers.IO) {
            val saved = progress.toSavedProgress()
            val jsonStr = json.encodeToString(saved)
            prefs.edit().putString("progress", jsonStr).apply()
        }
    }
    
    override suspend fun saveLevelComplete(levelId: Int, steps: Int, stars: Int, hintUsed: Boolean) {
        withContext(Dispatchers.IO) {
            val progress = loadProgress()
            val newBestSteps = progress.bestSteps.toMutableMap()
            val newStars = progress.stars.toMutableMap()
            
            // 只保存更好的成绩
            val currentBest = newBestSteps[levelId] ?: Int.MAX_VALUE
            if (steps < currentBest) {
                newBestSteps[levelId] = steps
            }
            
            val currentStars = newStars[levelId] ?: 0
            if (stars > currentStars) {
                newStars[levelId] = stars
            }
            
            saveProgress(progress.copy(bestSteps = newBestSteps, stars = newStars))
        }
    }
    
    override suspend fun unlockLevel(levelId: Int) {
        withContext(Dispatchers.IO) {
            val progress = loadProgress()
            if (levelId <= 20 && levelId !in progress.unlockedLevels) {
                saveProgress(progress.copy(
                    unlockedLevels = progress.unlockedLevels + levelId
                ))
            }
        }
    }
}

interface LevelRepository {
    fun getLevel(levelId: Int): LevelConfig
    fun getAllLevels(): List<LevelConfig>
}

class LevelRepositoryImpl : LevelRepository {
    override fun getLevel(levelId: Int): LevelConfig {
        return LevelData.levels.find { it.id == levelId }
            ?: throw IllegalArgumentException("Level $levelId not found")
    }
    
    override fun getAllLevels(): List<LevelConfig> = LevelData.levels
}
```

### 8. Audio Manager

```kotlin
class AudioManager(private val context: Context) {
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<String, Int>()
    private var enabled = true
    
    fun init() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()
        
        // 预加载音效
        soundIds["pour"] = soundPool?.load(context, R.raw.pour, 1) ?: 0
        soundIds["win"] = soundPool?.load(context, R.raw.win, 1) ?: 0
        soundIds["error"] = soundPool?.load(context, R.raw.error, 1) ?: 0
        soundIds["click"] = soundPool?.load(context, R.raw.click, 1) ?: 0
    }
    
    fun play(soundKey: String) {
        if (!enabled) return
        soundIds[soundKey]?.let { id ->
            soundPool?.play(id, 1f, 1f, 1, 0, 1f)
        }
    }
    
    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }
    
    fun isEnabled(): Boolean = enabled
    
    fun release() {
        soundPool?.release()
        soundPool = null
    }
}
```

### 9. Navigation

```kotlin
sealed class Screen(val route: String) {
    object Main : Screen("main")
    object LevelSelect : Screen("level_select")
    data class Game(val levelId: Int) : Screen("game/$levelId") {
        companion object {
            const val ROUTE = "game/{levelId}"
            fun createRoute(levelId: Int) = "game/$levelId"
        }
    }
}

@Composable
fun AppNavigation(
    gameRepository: GameRepository,
    levelRepository: LevelRepository,
    audioManager: AudioManager
) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = Screen.Main.route) {
        composable(Screen.Main.route) {
            MainScreen(
                onStartGame = { navController.navigate(Screen.LevelSelect.route) },
                onContinue = { levelId -> 
                    navController.navigate(Screen.Game.createRoute(levelId))
                }
            )
        }
        
        composable(Screen.LevelSelect.route) {
            LevelSelectScreen(
                levelRepository = levelRepository,
                gameRepository = gameRepository,
                onLevelClick = { levelId ->
                    navController.navigate(Screen.Game.createRoute(levelId))
                },
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.Game.ROUTE,
            arguments = listOf(navArgument("levelId") { type = NavType.IntType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 1
            val viewModel: GameViewModel = viewModel(
                factory = GameViewModelFactory(
                    GameEngine(),
                    Solver(GameEngine()),
                    gameRepository,
                    levelRepository
                )
            )
            
            LaunchedEffect(levelId) {
                viewModel.loadLevel(levelId)
            }
            
            GameScreen(
                viewModel = viewModel,
                audioManager = audioManager,
                onBack = { navController.popBackStack() },
                onNextLevel = { nextId ->
                    navController.navigate(Screen.Game.createRoute(nextId)) {
                        popUpTo(Screen.LevelSelect.route)
                    }
                }
            )
        }
    }
}
```

### 10. Theme and Colors

```kotlin
object GameColors {
    val Background = Color(0xFF1A237E)
    val BackgroundGradientStart = Color(0xFF1A237E)
    val BackgroundGradientEnd = Color(0xFF0D1442)
    
    val BottleBorder = Color(0xFFFFFFFF)
    val BottleFill = Color(0x33FFFFFF)
    val BottleGlass = Color(0x22FFFFFF)
    
    val SelectedHighlight = Color(0xFF4CAF50)
    val HintSource = Color(0xFF4CAF50)
    val HintTarget = Color(0xFF2196F3)
    val ErrorShake = Color(0xFFF44336)
    val GoldStar = Color(0xFFFFD700)
    
    val ButtonPrimary = Color(0xFF2196F3)
    val ButtonDisabled = Color(0xFF666666)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0BEC5)
    
    // 沙子颜色映射
    val sandColors = mapOf(
        SandColor.RED to Color(0xFFE53935),
        SandColor.ORANGE to Color(0xFFFB8C00),
        SandColor.YELLOW to Color(0xFFFDD835),
        SandColor.GREEN to Color(0xFF43A047),
        SandColor.CYAN to Color(0xFF00ACC1),
        SandColor.BLUE to Color(0xFF1E88E5),
        SandColor.PURPLE to Color(0xFF8E24AA),
        SandColor.PINK to Color(0xFFD81B60)
    )
}

@Composable
fun SandSortTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = GameColors.Background,
            surface = GameColors.Background,
            primary = GameColors.ButtonPrimary,
            onPrimary = GameColors.TextPrimary,
            onBackground = GameColors.TextPrimary,
            onSurface = GameColors.TextPrimary
        ),
        content = content
    )
}
```

### 11. History Entry for Undo

```kotlin
// 历史记录条目，用于撤销功能
data class HistoryEntry(
    val state: GameState,
    val action: PourAction,
    val previousMoveCount: Int  // 撤销前的步数
)

// 在GameViewModel中使用
private val historyStack = ArrayDeque<HistoryEntry>(100)

private fun executePour(fromIndex: Int, toIndex: Int) {
    val state = _uiState.value
    val gameState = state.gameState
    
    // 保存历史（包含操作信息和当前步数）
    val (newState, action) = engine.pour(gameState, fromIndex, toIndex)
    
    if (historyStack.size >= 100) {
        historyStack.removeFirst()
    }
    historyStack.addLast(HistoryEntry(gameState, action, gameState.moveCount))
    
    _uiState.value = state.copy(
        gameState = newState,
        isLocked = true,
        currentAnimation = PourAnimation(fromIndex, toIndex, action.layerCount, action.color)
    )
}

fun undo() {
    if (historyStack.isEmpty() || _uiState.value.isLocked) return
    
    val entry = historyStack.removeLast()
    // 恢复状态并正确设置步数
    val restoredState = entry.state.copy(moveCount = entry.previousMoveCount)
    
    _uiState.value = _uiState.value.copy(
        gameState = restoredState,
        isLocked = true,
        currentAnimation = UndoAnimation(entry.action)
    )
}
```

### 12. Complete Animation Classes

```kotlin
sealed class Animation {
    abstract val durationMs: Int
}

data class PourAnimation(
    val fromIndex: Int,
    val toIndex: Int,
    val layerCount: Int,
    val color: SandColor,
    override val durationMs: Int = 300
) : Animation()

data class UndoAnimation(
    val action: PourAction,
    override val durationMs: Int = 200
) : Animation()

data class ShakeAnimation(
    val bottleIndex: Int,
    override val durationMs: Int = 100
) : Animation()

object VictoryAnimation : Animation() {
    override val durationMs: Int = 1000
}
```


### 13. Android Application Components

```kotlin
class SandSortApplication : Application() {
    lateinit var gameRepository: GameRepository
        private set
    
    lateinit var levelRepository: LevelRepository
        private set
    
    lateinit var audioManager: AudioManager
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        gameRepository = GameRepositoryImpl(this)
        levelRepository = LevelRepositoryImpl()
        audioManager = AudioManager(this).apply { init() }
    }
    
    override fun onTerminate() {
        super.onTerminate()
        audioManager.release()
    }
}

class MainActivity : ComponentActivity() {
    private val app by lazy { application as SandSortApplication }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            SandSortTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = GameColors.Background
                ) {
                    AppNavigation(
                        gameRepository = app.gameRepository,
                        levelRepository = app.levelRepository,
                        audioManager = app.audioManager
                    )
                }
            }
        }
    }
}
```

### 14. LevelSelectViewModel

```kotlin
class LevelSelectViewModel(
    private val levelRepository: LevelRepository,
    private val gameRepository: GameRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LevelSelectUiState())
    val uiState: StateFlow<LevelSelectUiState> = _uiState.asStateFlow()
    
    init {
        loadLevels()
    }
    
    private fun loadLevels() {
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
                currentLevelIdToContinue = progress.currentProgress?.levelId
            )
        }
    }
    
    fun toggleSound() {
        viewModelScope.launch {
            val newState = !_uiState.value.soundEnabled
            val progress = gameRepository.loadProgress().copy(soundEnabled = newState)
            gameRepository.saveProgress(progress)
            _uiState.value = _uiState.value.copy(soundEnabled = newState)
        }
    }
}

data class LevelSelectUiState(
    val levels: List<LevelItem> = emptyList(),
    val hasSavedProgress: Boolean = false,
    val soundEnabled: Boolean = true,
    val currentLevelIdToContinue: Int? = null
)

data class LevelItem(
    val levelId: Int,
    val isUnlocked: Boolean,
    val bestSteps: Int?,
    val stars: Int?
)
```

### 15. MainScreen and LevelSelectScreen

```kotlin
@Composable
fun MainScreen(
    hasSavedProgress: Boolean,
    onStartGame: () -> Unit,
    onContinue: (Int) -> Unit,
    savedLevelId: Int?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GameColors.BackgroundGradientStart,
                        GameColors.BackgroundGradientEnd
                    )
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "沙瓶排序",
            style = MaterialTheme.typography.displayLarge,
            color = GameColors.TextPrimary
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        if (hasSavedProgress && savedLevelId != null) {
            Button(
                onClick = { onContinue(savedLevelId) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GameColors.ButtonPrimary
                ),
                modifier = Modifier.width(200.dp)
            ) {
                Text("继续游戏")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        Button(
            onClick = onStartGame,
            colors = ButtonDefaults.buttonColors(
                containerColor = GameColors.ButtonPrimary
            ),
            modifier = Modifier.width(200.dp)
        ) {
            Text("选择关卡")
        }
    }
}

@Composable
fun LevelSelectScreen(
    viewModel: LevelSelectViewModel,
    onLevelClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GameColors.Background)
            .padding(16.dp)
    ) {
        // 顶部栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = GameColors.TextPrimary
                )
            }
            
            Text(
                text = "选择关卡",
                style = MaterialTheme.typography.titleLarge,
                color = GameColors.TextPrimary
            )
            
            IconButton(onClick = { viewModel.toggleSound() }) {
                Icon(
                    imageVector = if (uiState.soundEnabled) 
                        Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = "音效",
                    tint = GameColors.TextPrimary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 关卡网格 5x4
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.levels) { level ->
                LevelButton(
                    levelId = level.levelId,
                    isUnlocked = level.isUnlocked,
                    stars = level.stars,
                    onClick = { 
                        if (level.isUnlocked) onLevelClick(level.levelId) 
                    }
                )
            }
        }
    }
}

@Composable
fun LevelButton(
    levelId: Int,
    isUnlocked: Boolean,
    stars: Int?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isUnlocked) GameColors.ButtonPrimary 
                else GameColors.ButtonDisabled
            )
            .clickable(enabled = isUnlocked, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (isUnlocked) {
                Text(
                    text = levelId.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = GameColors.TextPrimary
                )
                
                if (stars != null && stars > 0) {
                    Row {
                        repeat(3) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < stars) GameColors.GoldStar 
                                       else GameColors.ButtonDisabled.copy(alpha = 0.5f),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "锁定",
                    tint = GameColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
```
