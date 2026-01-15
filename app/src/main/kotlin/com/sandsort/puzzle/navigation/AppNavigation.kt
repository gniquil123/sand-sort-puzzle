package com.sandsort.puzzle.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sandsort.puzzle.audio.AudioManager
import com.sandsort.puzzle.data.GameRepository
import com.sandsort.puzzle.data.LevelRepository
import com.sandsort.puzzle.engine.GameEngine
import com.sandsort.puzzle.engine.Solver
import com.sandsort.puzzle.ui.screens.GameScreen
import com.sandsort.puzzle.ui.screens.LevelSelectScreen
import com.sandsort.puzzle.ui.screens.MainScreen
import com.sandsort.puzzle.viewmodel.GameViewModel
import com.sandsort.puzzle.viewmodel.GameViewModelFactory
import com.sandsort.puzzle.viewmodel.LevelSelectViewModel
import com.sandsort.puzzle.viewmodel.LevelSelectViewModelFactory

/**
 * 导航路由定义
 */
sealed class Screen(val route: String) {
    object Main : Screen("main")
    object LevelSelect : Screen("level_select")
    object Game : Screen("game/{levelId}") {
        fun createRoute(levelId: Int) = "game/$levelId"
    }
}

/**
 * 应用导航
 * Requirements: 3.2
 */
@Composable
fun AppNavigation(
    gameRepository: GameRepository,
    levelRepository: LevelRepository,
    audioManager: AudioManager
) {
    val navController = rememberNavController()
    
    // 创建共享的引擎和求解器
    val gameEngine = GameEngine()
    val solver = Solver(gameEngine)
    
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        // 主界面
        composable(Screen.Main.route) {
            val levelSelectViewModel: LevelSelectViewModel = viewModel(
                factory = LevelSelectViewModelFactory(levelRepository, gameRepository)
            )
            val uiState by levelSelectViewModel.uiState.collectAsState()
            
            // 刷新数据
            LaunchedEffect(Unit) {
                levelSelectViewModel.refresh()
            }
            
            MainScreen(
                hasSavedProgress = uiState.hasSavedProgress,
                savedLevelId = uiState.currentLevelIdToContinue,
                onContinue = { levelId ->
                    navController.navigate(Screen.Game.createRoute(levelId))
                },
                onSelectLevel = {
                    navController.navigate(Screen.LevelSelect.route)
                }
            )
        }
        
        // 关卡选择界面
        composable(Screen.LevelSelect.route) {
            val levelSelectViewModel: LevelSelectViewModel = viewModel(
                factory = LevelSelectViewModelFactory(levelRepository, gameRepository)
            )
            
            // 刷新数据
            LaunchedEffect(Unit) {
                levelSelectViewModel.refresh()
            }
            
            LevelSelectScreen(
                viewModel = levelSelectViewModel,
                onLevelClick = { levelId ->
                    navController.navigate(Screen.Game.createRoute(levelId))
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        // 游戏界面
        composable(
            route = Screen.Game.route,
            arguments = listOf(
                navArgument("levelId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 1
            
            val gameViewModel: GameViewModel = viewModel(
                factory = GameViewModelFactory(
                    gameEngine,
                    solver,
                    gameRepository,
                    levelRepository
                )
            )
            
            // 加载关卡
            LaunchedEffect(levelId) {
                gameViewModel.loadLevel(levelId)
            }
            
            GameScreen(
                viewModel = gameViewModel,
                onBack = {
                    gameViewModel.saveCurrentProgress()
                    navController.popBackStack()
                },
                onNextLevel = { nextLevelId ->
                    navController.navigate(Screen.Game.createRoute(nextLevelId)) {
                        popUpTo(Screen.LevelSelect.route)
                    }
                }
            )
        }
    }
}
