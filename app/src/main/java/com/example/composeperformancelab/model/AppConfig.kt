package com.example.composeperformancelab.model

object AppConfig {
    // SỐ LƯỢNG DỮ LIỆU GIẢ LẬP
    // Bạn có thể sửa thành 50_000 để test crash
    const val TOTAL_SERVER_ITEMS = 20_000

    // ĐỘ TRỄ MẠNG (2.5 giây)
    const val NETWORK_DELAY = 2500L
}