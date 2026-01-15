package com.sandsort.puzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sandsort.puzzle.navigation.AppNavigation
import com.sandsort.puzzle.ui.theme.GameColors
import com.sandsort.puzzle.ui.theme.SandSortTheme

/**
 * 主Activity
 * Requirements: 10.1, 10.4
 */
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
    
    override fun onPause() {
        super.onPause()
        // 可以在这里保存进度
    }
}
