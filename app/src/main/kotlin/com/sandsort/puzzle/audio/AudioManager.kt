package com.sandsort.puzzle.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.sandsort.puzzle.R

/**
 * 音效管理器
 * Requirements: 8.1-8.7
 */
class AudioManager(private val context: Context) {
    
    companion object {
        const val SOUND_POUR = "pour"
        const val SOUND_WIN = "win"
        const val SOUND_ERROR = "error"
        const val SOUND_CLICK = "click"
    }
    
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<String, Int>()
    private var enabled = true
    private var isInitialized = false
    
    /**
     * 初始化音效系统
     * Requirements: 8.6
     */
    fun init() {
        if (isInitialized) return
        
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()
        
        // 预加载音效 - 安全加载，资源不存在时忽略
        soundPool?.let { pool ->
            loadSoundSafely(pool, SOUND_POUR, R.raw.pour)
            loadSoundSafely(pool, SOUND_WIN, R.raw.win)
            loadSoundSafely(pool, SOUND_ERROR, R.raw.error)
            loadSoundSafely(pool, SOUND_CLICK, R.raw.click)
        }
        
        isInitialized = true
    }
    
    private fun loadSoundSafely(pool: SoundPool, key: String, resId: Int) {
        try {
            val id = pool.load(context, resId, 1)
            if (id > 0) {
                soundIds[key] = id
            }
        } catch (e: Exception) {
            // 资源不存在时忽略
        }
    }
    
    /**
     * 播放音效
     * Requirements: 8.1, 8.2, 8.3, 8.4
     */
    fun play(soundKey: String) {
        if (!enabled || !isInitialized) return
        soundIds[soundKey]?.let { id ->
            if (id > 0) {
                soundPool?.play(id, 1f, 1f, 1, 0, 1f)
            }
        }
    }
    
    /**
     * 播放倒沙音效
     * Requirements: 8.1
     */
    fun playPour() = play(SOUND_POUR)
    
    /**
     * 播放胜利音效
     * Requirements: 8.2
     */
    fun playWin() = play(SOUND_WIN)
    
    /**
     * 播放错误音效
     * Requirements: 8.3
     */
    fun playError() = play(SOUND_ERROR)
    
    /**
     * 播放点击音效
     * Requirements: 8.4
     */
    fun playClick() = play(SOUND_CLICK)
    
    /**
     * 设置音效开关
     * Requirements: 8.5
     */
    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
    }
    
    /**
     * 获取音效开关状态
     */
    fun isEnabled(): Boolean = enabled
    
    /**
     * 释放资源
     */
    fun release() {
        soundPool?.release()
        soundPool = null
        soundIds.clear()
        isInitialized = false
    }
}
