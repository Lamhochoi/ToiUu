package com.example.composeperformancelab.model

// Lưu trữ kết quả đo đạc của 2 phiên bản
data class BenchmarkResult(
    val type: String,              // "BAD" hoặc "GOOD"
    val dataSize: Int,             // Số lượng data từ server
    val itemsRendered: Int,        // Số items thực tế render
    val networkTime: Long,         // Thời gian tải network (ms)
    val renderTime: Long,          // Thời gian render (ms)
    val totalTime: Long,           // Tổng thời gian (ms)
    val avgFps: Int,               // FPS trung bình
    val minFps: Int,               // FPS thấp nhất
    val jankScore: Int,            // Điểm giật lag (%)
    val ramUsageEstimate: String,  // Ước lượng RAM
    val status: String             // Trạng thái
)

object AppState {
    // 1. Cấu hình nhập từ giao diện
    var targetDataSize: Int = 20_000 // Mặc định 20k

    // 2. Lưu kết quả để so sánh
    var badResult: BenchmarkResult? = null
    var goodResult: BenchmarkResult? = null

    // 3. Reset dữ liệu
    fun clearResults() {
        badResult = null
        goodResult = null
    }
}