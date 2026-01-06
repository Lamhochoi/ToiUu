package com.example.composeperformancelab.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class Ref(var value: Int)

// ====> MÔ PHỎNG TÍNH TOÁN NẶNG (Heavy Crypto/Fibonacci) <====
// Hàm này ép CPU chạy 100% công suất để demo lag
// Dùng Fibonacci đệ quy không tối ưu để giả lập parsing/encryption nặng
fun heavyCryptoCalculation(n: Int = 30): Long {
    if (n <= 1) return n.toLong()
    return heavyCryptoCalculation(n - 1) + heavyCryptoCalculation(n - 2)
}

@Composable
fun RecompositionCounter(modifier: Modifier = Modifier) {
    val count = remember { Ref(0) }
    SideEffect { count.value++ } // Đếm mỗi khi bị vẽ lại

    val color = remember(count.value) {
        Color(Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))
    }

    Box(
        modifier = modifier.size(30.dp).background(color),
        contentAlignment = Alignment.Center
    ) {
        Text("${count.value}", color = Color.White, fontSize = 10.sp)
    }
}

// ====> FPS OVERLAY - Hiển thị FPS realtime ở góc màn hình <====
@Composable
fun FpsOverlay(fps: Int, modifier: Modifier = Modifier) {
    val bgColor = when {
        fps >= 55 -> Color(0xFF006400) // Xanh đậm - Mượt
        fps >= 30 -> Color(0xFFFFA500) // Cam - Trung bình
        else -> Color(0xFFFF0000) // Đỏ - Lag
    }

    Box(
        modifier = modifier
            .background(bgColor.copy(alpha = 0.8f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = "$fps FPS",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}