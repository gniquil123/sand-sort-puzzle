package com.sandsort.puzzle

import android.app.Application
import com.sandsort.puzzle.audio.AudioManager
import com.sandsort.puzzle.data.GameRepository
import com.sandsort.puzzle.data.GameRepositoryImpl
import com.sandsort.puzzle.data.LevelRepository
import com.sandsort.puzzle.data.LevelRepositoryImpl

/**
 * 应用程序类
 * Requirements: 10.1, 10.4
 */
class SandSortApplication : Application() {
    
    lateinit var gameRepository: GameRepository
        private set
    
    lateinit var levelRepository: LevelRepository
        private set
    
    lateinit var audioManager: AudioManager
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // 初始化Repository
        gameRepository = GameRepositoryImpl(this)
        levelRepository = LevelRepositoryImpl()
        
        // 初始化音效管理器
        audioManager = AudioManager(this).apply { 
            init() 
        }
    }
    
    override fun onTerminate() {
        super.onTerminate()
        audioManager.release()
    }
}
