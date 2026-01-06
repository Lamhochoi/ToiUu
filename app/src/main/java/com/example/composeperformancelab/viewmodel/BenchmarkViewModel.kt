package com.example.composeperformancelab.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composeperformancelab.model.AppState
import com.example.composeperformancelab.model.BenchmarkResult
import com.example.composeperformancelab.repository.ComplexItem
import com.example.composeperformancelab.repository.DataRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BenchmarkViewModel : ViewModel() {

    // Config
    var inputSize by mutableStateOf("20000")

    // State
    var items = mutableStateListOf<Any>() // Dùng Any để chứa Data BAD hoặc GOOD
    var isLoading by mutableStateOf(false)
    var currentFps by mutableIntStateOf(0)
    
    // Server data - giả lập server đã gửi về TOÀN BỘ data
    private var serverData: List<ComplexItem> = emptyList()
    
    // Cho GOOD test - hiển thị từng phần
    private var displayedItemCount = 0
    private val batchSize = 50 // Hiển thị 50 items mỗi batch
    
    // FPS Tracking
    private val fpsHistory = mutableListOf<Int>()
    private var trackingFps = false
    
    // Bắt đầu track FPS
    fun startFpsTracking() {
        fpsHistory.clear()
        trackingFps = true
    }
    
    // Record FPS sample
    fun recordFps(fps: Int) {
        if (trackingFps) {
            fpsHistory.add(fps)
        }
    }
    
    // Tính FPS trung bình và jank score
    private fun calculateMetrics(): Triple<Int, Int, Int> {
        trackingFps = false
        if (fpsHistory.isEmpty()) return Triple(0, 0, 0)
        
        val avgFps = fpsHistory.average().toInt()
        val minFps = fpsHistory.minOrNull() ?: 0
        // Jank score = số lần FPS < 55 * severity
        val jankCount = fpsHistory.count { it < 55 }
        val jankScore = (jankCount.toFloat() / fpsHistory.size * 100).toInt()
        
        return Triple(avgFps, minFps, jankScore)
    }

    // --- CHẠY TEST LỖI (BAD) ---
    fun runBadTest() {
        val size = inputSize.toIntOrNull() ?: 20000
        AppState.targetDataSize = size

        viewModelScope.launch {
            isLoading = true
            items.clear()
            startFpsTracking() // Bắt đầu đo FPS

            val overallStart = System.currentTimeMillis()

            // 1. BLOCKING CALL - Giả lập tải data từ server (ĐÚNG)
            val networkStart = System.currentTimeMillis()
            serverData = DataRepository.fetchAllBlocking(size)
            val networkTime = System.currentTimeMillis() - networkStart

            // 2. THẢM HỌA: RENDER TẤT CẢ CÙNG LÚC TRÊN MAIN THREAD
            // Đây là nơi gây ANR, RAM spike, CPU/GPU overload
            val renderStart = System.currentTimeMillis()
            items.addAll(serverData) // Render hết 100% items → LAG NẶNG
            
            // Delay để Compose render xong (BAD sẽ lâu hơn vì nhiều items)
            delay(100)
            val renderTime = System.currentTimeMillis() - renderStart

            // Delay để capture FPS trong lúc rendering và scrolling
            delay(3000) // Tăng lên 3s để capture được nhiều FPS samples
            
            val (avgFps, minFps, jankScore) = calculateMetrics() // Đo THỰC TẾ

            val totalTime = System.currentTimeMillis() - overallStart
            isLoading = false

            // Đo RAM usage THỰC TẾ
            val runtime = Runtime.getRuntime()
            val usedMemoryMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
            val ramDisplay = String.format("%.2f MB", usedMemoryMB.toDouble())

            // GHI LẠI KẾT QUẢ THỰC TẾ
            AppState.badResult = BenchmarkResult(
                type = "CHƯA TỐI ƯU",
                dataSize = size,
                itemsRendered = items.size,
                networkTime = networkTime,
                renderTime = renderTime,
                totalTime = totalTime - 3000, // Trừ delay tracking
                avgFps = avgFps, // ĐO THỰC TẾ
                minFps = minFps, // ĐO THỰC TẾ
                jankScore = jankScore, // ĐO THỰC TẾ
                ramUsageEstimate = "Cao ($ramDisplay)",
                status = "ANR Risk - UI Blocked ${networkTime}ms"
            )
        }
    }

    // --- CHẠY TEST TỐI ƯU (GOOD) ---
    fun runGoodTest() {
        val size = inputSize.toIntOrNull() ?: 20000
        AppState.targetDataSize = size
        
        viewModelScope.launch {
            isLoading = true
            items.clear()
            displayedItemCount = 0
            startFpsTracking() // Bắt đầu đo FPS

            val overallStart = System.currentTimeMillis()

            // 1. ASYNC CALL - Tải CÙNG DATA như BAD (KHÔNG BLOCK UI)
            val networkStart = System.currentTimeMillis()
            serverData = if (serverData.isEmpty() || serverData.size != size) {
                // Nếu chưa có data hoặc khác size, tạo mới
                withContext(Dispatchers.IO) {
                    delay(500) // Giả lập network
                    DataRepository.generateData(size)
                }
            } else {
                // Dùng lại data từ BAD nếu đã có
                withContext(Dispatchers.IO) {
                    delay(500)
                }
                serverData // Giữ nguyên data cũ
            }
            val networkTime = System.currentTimeMillis() - networkStart

            // 2. GIẢI PHÁP: HIỂN THỊ TỪNG PHẦN (CHUNKING/BATCHING)
            // Chỉ render batch đầu tiên từ CÙNG DATA
            val renderStart = System.currentTimeMillis()
            displayedItemCount = minOf(batchSize, serverData.size)
            items.addAll(serverData.take(displayedItemCount))
            
            // Delay nhỏ để Compose render xong
            delay(50)  // Compose cần thời gian để render UI
            val renderTime = System.currentTimeMillis() - renderStart

            // Delay để capture FPS trong lúc rendering
            delay(3000)
            
            val (avgFps, minFps, jankScore) = calculateMetrics() // Đo THỰC TẾ

            val totalTime = System.currentTimeMillis() - overallStart
            isLoading = false

            // Đo RAM usage THỰC TẾ
            val runtime = Runtime.getRuntime()
            val usedMemoryMB = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
            val ramDisplay = String.format("%.2f MB", usedMemoryMB.toDouble())

            // GHI LẠI KẾT QUẢ THỰC TẾ
            AppState.goodResult = BenchmarkResult(
                type = "ĐÃ TỐI ƯU",
                dataSize = size,
                itemsRendered = displayedItemCount,
                networkTime = networkTime,
                renderTime = renderTime,
                totalTime = totalTime - 3000, // Trừ delay tracking
                avgFps = avgFps, // ĐO THỰC TẾ
                minFps = minFps, // ĐO THỰC TẾ
                jankScore = jankScore, // ĐO THỰC TẾ
                ramUsageEstimate = "Thấp ($ramDisplay)",
                status = "Smooth - Batched Rendering"
            )
        }
    }

    // Load thêm batch tiếp theo cho Good Test
    private var isLoadingMore = false
    
    fun loadNextPage() {
        if (isLoadingMore || displayedItemCount >= serverData.size) return
        
        viewModelScope.launch {
            isLoadingMore = true
            
            // Delay nhỏ để giả lập processing
            delay(100)
            
            // Lấy batch tiếp theo từ serverData
            val nextBatchEnd = minOf(displayedItemCount + batchSize, serverData.size)
            val nextBatch = serverData.subList(displayedItemCount, nextBatchEnd)
            
            items.addAll(nextBatch)
            displayedItemCount = nextBatchEnd
            
            isLoadingMore = false
        }
    }

    // === RESET - Xóa tất cả dữ liệu và bắt đầu lại ===
    fun reset() {
        items.clear()
        serverData = emptyList()
        displayedItemCount = 0
        fpsHistory.clear()
        trackingFps = false
        AppState.clearResults()
        isLoading = false
        currentFps = 0
    }
}