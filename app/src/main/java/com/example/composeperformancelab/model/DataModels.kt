package com.example.composeperformancelab.model

import java.util.UUID
import kotlin.random.Random

// Mô hình dữ liệu giao dịch Crypto
// Chứa chuỗi metadata dài để giả lập việc tốn bộ nhớ RAM
data class CryptoTransaction(
    val id: String,
    val symbol: String,
    val amount: Double,
    val timestamp: Long,
    val status: String,
    val heavyMetaData: String
)

object DataFactory {
    // HÀM TẠO DỮ LIỆU NẶNG (Heavy Data Generator)
    // Giả lập việc CPU phải làm việc vất vả để parse JSON
    fun createHeavyPayload(count: Int): List<CryptoTransaction> {
        val list = ArrayList<CryptoTransaction>(count)
        for (i in 0 until count) {
            list.add(
                CryptoTransaction(
                    id = UUID.randomUUID().toString(),
                    symbol = listOf("BTC", "ETH", "SOL", "ADA", "XRP").random(),
                    amount = Random.nextDouble(0.1, 50000.0),
                    timestamp = System.currentTimeMillis(),
                    status = if (Random.nextBoolean()) "COMPLETED" else "PENDING",
                    // Tạo một chuỗi rác rất dài lặp đi lặp lại để chiếm dụng RAM
                    heavyMetaData = "HeavyMetadata-Payload-JSON-Blob-".repeat(50) + Random.nextInt()
                )
            )
        }
        return list
    }
}