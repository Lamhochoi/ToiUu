package com.example.composeperformancelab.utils

import androidx.compose.runtime.*

object PerformanceEngine {
    var currentFps by mutableIntStateOf(0)

    // Tính toán FPS thực tế
    // Nếu máy quá khỏe, ta sẽ dùng hàm này để phát hiện sụt giảm dù nhỏ nhất
    fun calculateJankScore(fps: Int): Int {
        return if (fps >= 58) 0 else (60 - fps) * 10
    }
}

// Composable đo FPS thời gian thực
@Composable
fun FpsTracker(onFpsUpdate: (Int) -> Unit) {
    var frameCount by remember { mutableIntStateOf(0) }
    var lastTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        lastTime = System.nanoTime()
        while (true) {
            withFrameNanos {
                frameCount++
                val now = System.nanoTime()
                if (now - lastTime >= 1_000_000_000) {
                    onFpsUpdate(frameCount)
                    frameCount = 0
                    lastTime = now
                }
            }
        }
    }
}