package com.example.composeperformancelab.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.random.Random

data class ComplexItem(
    val id: String,
    val title: String,
    val amount: Double,
    val heavyPayload: String // Chuỗi dài gây tốn RAM
)

object DataRepository {

    // Hàm tạo dữ liệu nặng (CPU Bound)
    fun generateData(size: Int): List<ComplexItem> {
        val list = ArrayList<ComplexItem>(size)
        for (i in 0 until size) {
            list.add(
                ComplexItem(
                    id = UUID.randomUUID().toString(),
                    title = "Giao dịch #${i} - " + listOf("Payment", "Transfer", "Refund").random(),
                    amount = Random.nextDouble(100.0, 100000.0),
                    heavyPayload = "DATA-".repeat(20) // Tốn bộ nhớ
                )
            )
        }
        return list
    }

    // === CÁCH 1: BAD (BLOCKING NẶNG & TỐN TÀI NGUYÊN) ===
    fun fetchAllBlocking(size: Int): List<ComplexItem> {
        // THẢM HỌA 1: Chặn UI thread LÂU (3 giây - đủ lag nhưng tránh ANR)
        Thread.sleep(3000)
        
        // THẢM HỌA 2: Tạo data với nhiều garbage
        // Tạo dư thừa objects để GC phải làm việc nhiều
        val wasted = mutableListOf<String>()
        for (i in 0 until 50000) {
            wasted.add("GARBAGE-${UUID.randomUUID()}")
        }
        
        // THẢM HỌA 3: Xử lý data trên Main Thread
        return generateData(size)
    }

    // === CÁCH 2: GOOD (Async & Efficient) ===
    suspend fun fetchPageAsync(page: Int, pageSize: Int): List<ComplexItem> {
        return withContext(Dispatchers.IO) { // Đẩy sang Background
            delay(300) // Network delay ngắn, realistic
            generateData(pageSize) // Chỉ tạo số lượng cần
        }
    }
}