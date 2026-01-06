package com.example.composeperformancelab.repository


import com.example.composeperformancelab.model.AppConfig
import com.example.composeperformancelab.model.CryptoTransaction
import com.example.composeperformancelab.model.DataFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object SimulatedServer {
    // KỊCH BẢN 1: API TỆ (Legacy API)
    // Trả về toàn bộ 20.000 dòng 1 lúc.
    // Chạy Blocking (Thread.sleep) mô phỏng code đồng bộ cũ.
    fun fetchAllDataBlocking(): List<CryptoTransaction> {
        Thread.sleep(AppConfig.NETWORK_DELAY) // Gây đơ UI
        return DataFactory.createHeavyPayload(AppConfig.TOTAL_SERVER_ITEMS)
    }

    // KỊCH BẢN 2: API CHUẨN (Modern API)
    // Hỗ trợ Phân trang (Pagination).
    // Chỉ trả về 1 phần nhỏ (limit) để tiết kiệm băng thông.
    suspend fun fetchPagedData(page: Int, pageSize: Int): List<CryptoTransaction> {
        return withContext(Dispatchers.IO) { // Chuyển sang luồng IO
            delay(1000) // Giả lập mạng (nhanh hơn vì gói tin nhỏ)
            // Chỉ tạo đúng số lượng cần thiết
            DataFactory.createHeavyPayload(pageSize)
        }
    }
}