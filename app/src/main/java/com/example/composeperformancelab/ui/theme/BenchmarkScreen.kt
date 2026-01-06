package com.example.composeperformancelab.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composeperformancelab.model.AppState
import com.example.composeperformancelab.repository.ComplexItem
import com.example.composeperformancelab.utils.FpsOverlay
import com.example.composeperformancelab.utils.FpsTracker
import com.example.composeperformancelab.viewmodel.BenchmarkViewModel

@Composable
fun BenchmarkScreen(viewModel: BenchmarkViewModel) {
    // Theo dõi FPS và record vào history
    FpsTracker { fps -> 
        viewModel.currentFps = fps
        viewModel.recordFps(fps) // Record để tính metrics
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {

        // 1. KHUNG CẤU HÌNH (CONTROL PANEL)
        Card(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("CẤU HÌNH TEST DATA", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = viewModel.inputSize,
                    onValueChange = { viewModel.inputSize = it },
                    label = { Text("Số lượng items (VD: 50000)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Button(
                        onClick = { viewModel.runBadTest() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.weight(1f).padding(end = 4.dp),
                        enabled = !viewModel.isLoading
                    ) {
                        Text("⚠️ BAD")
                    }

                    Button(
                        onClick = { viewModel.runGoodTest() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006400)),
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                        enabled = !viewModel.isLoading
                    ) {
                        Text("✅ GOOD")
                    }

                    IconButton(
                        onClick = { viewModel.reset() },
                        modifier = Modifier
                            .weight(0.5f)
                            .padding(start = 4.dp)
                            .background(Color.Gray, RoundedCornerShape(4.dp))
                    ) {
                        Icon(Icons.Default.Refresh, "Reset", tint = Color.White)
                    }
                }
            }
        }

        // 2. BẢNG KẾT QUẢ SO SÁNH (REPORT TABLE)
        if (AppState.badResult != null || AppState.goodResult != null) {
            ComparisonTable()
        }

        // 3. KHUNG HIỂN THỊ LIST (KẾT QUẢ CHẠY)
            Box(Modifier.fillMaxSize()) {
                if (viewModel.isLoading) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text(
                            if (AppState.badResult == null && AppState.goodResult == null) "Đang tải..." else "Đang load dữ liệu...",
                            color = Color.Gray
                        )
                    }
                } else {
                    DataList(viewModel)
                }
            }
        }

        // FPS Overlay ở góc trên phải
        FpsOverlay(
            fps = viewModel.currentFps,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
    }
}

@Composable
fun ComparisonTable() {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .background(Color.White)
            .border(1.dp, Color.Gray)
    ) {
        Row(Modifier.background(Color(0xFFE0E0E0)).padding(8.dp)) {
            Text("TIÊU CHÍ", Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("⚠️ BAD", Modifier.weight(1f), color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("✅ GOOD", Modifier.weight(1f), color = Color(0xFF006400), fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }

        // Các dòng dữ liệu
        val bad = AppState.badResult
        val good = AppState.goodResult

        CompareRow("Data Size", "${bad?.dataSize ?: "-"}", "${good?.dataSize ?: "-"}")
        CompareRow("Items Rendered", "${bad?.itemsRendered ?: "-"}", "${good?.itemsRendered ?: "-"}")
        CompareRow("Network Time", "${bad?.networkTime ?: "-"} ms", "${good?.networkTime ?: "-"} ms")
        CompareRow("Render Time", "${bad?.renderTime ?: "-"} ms", "${good?.renderTime ?: "-"} ms")
        CompareRow("Total Time", "${bad?.totalTime ?: "-"} ms", "${good?.totalTime ?: "-"} ms")
        CompareRow("FPS (Avg)", "${bad?.avgFps ?: "-"}", "${good?.avgFps ?: "-"}")
        CompareRow("FPS (Min)", "${bad?.minFps ?: "-"}", "${good?.minFps ?: "-"}")
        CompareRow("Jank Score", "${bad?.jankScore ?: "-"}%", "${good?.jankScore ?: "-"}%")
        CompareRow("RAM Usage", "${bad?.ramUsageEstimate ?: "-"}", "${good?.ramUsageEstimate ?: "-"}")
        CompareRow("Status", "${bad?.status ?: "-"}", "${good?.status ?: "-"}",  maxLines = 2)
    }
}

@Composable
fun CompareRow(label: String, val1: String, val2: String, maxLines: Int = 1) {
    Row(Modifier.padding(vertical = 8.dp, horizontal = 8.dp)) {
        Text(label, Modifier.weight(1.2f), fontSize = 11.sp)
        Text(val1, Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = maxLines)
        Text(val2, Modifier.weight(1f), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = maxLines)
    }
    HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
}

@Composable
fun DataList(viewModel: BenchmarkViewModel) {
    val listState = rememberLazyListState()

    // Logic Infinite Scroll cho Good Test
    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo
            if (layoutInfo.totalItemsCount == 0) false
            else {
                val lastVisibleItem = visibleItemsInfo.last()
                val viewportHeight = layoutInfo.viewportEndOffset + layoutInfo.viewportStartOffset
                (lastVisibleItem.index + 1 == layoutInfo.totalItemsCount) &&
                        (lastVisibleItem.offset + lastVisibleItem.size <= viewportHeight)
            }
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom && AppState.goodResult != null) {
            viewModel.loadNextPage()
        }
    }


    LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 16.dp)) {
        // CONDITIONAL KEYS: BAD không dùng key → recompose nhiều, GOOD dùng key → tối ưu
        if (AppState.badResult != null) {
            // ❌ BAD: KHÔNG DÙNG KEY → LazyColumn phải recompose toàn bộ
            items(viewModel.items) { item ->
                if (item is ComplexItem) {
                    BadItemCard(item)
                }
            }
        } else {
            // ✅ GOOD: DÙNG KEY → LazyColumn skip unchanged items
            items(viewModel.items, key = { (it as? ComplexItem)?.id ?: it.hashCode() }) { item ->
                if (item is ComplexItem) {
                    GoodItemCard(item)
                }
            }
        }
        
        // Loading indicator và counter ở cuối (chỉ hiện khi GOOD test)
        if (AppState.goodResult != null && viewModel.items.isNotEmpty()) {
            item {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Đang hiển thị ${viewModel.items.size}/${AppState.targetDataSize} items",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Scroll xuống để render thêm...",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF006400)
                    )
                }
            }
        }
    }
}

// ❌ BAD ITEM CARD - HIỂN THỊ GIỐNG GOOD NHƯNG RENDER CỰC TỆ
@Composable
fun BadItemCard(item: ComplexItem) {
    // ⚠️ BLOCKING OPERATION - CỰC MẠNH
    // Tăng lên 15ms để đảm bảo lag trên máy mạnh
    Thread.sleep(15) // 15ms × 20 visible items = 300ms per frame → FPS < 3
    
    // ANTI-PATTERN 1: Fibonacci SIÊU NẶNG
    @Suppress("UNUSED_VARIABLE")
    val fib1 = (0..38).map { n ->
        var a = 0L
        var b = 1L
        repeat(n) {
            val temp = a + b
            a = b
            b = temp
        }
        b
    }.sum()
    
    // ANTI-PATTERN 2: MASSIVE calculations - Tăng gấp đôi
    @Suppress("UNUSED_VARIABLE")
    val calc1 = (0..2000).map { it * item.amount }.sum()
    @Suppress("UNUSED_VARIABLE")
    val calc2 = (0..2000).map { it * it.toDouble() }.average()
    @Suppress("UNUSED_VARIABLE")
    val calc3 = (0..1000).map { it.toString().reversed() }.joinToString()
    @Suppress("UNUSED_VARIABLE")
    val calc4 = (0..1000).map { it * it * it }.sum()
    @Suppress("UNUSED_VARIABLE")
    val calc5 = (0..1000).map { it.toDouble() / (it + 1) }.average()
    
    // ANTI-PATTERN 3: Nhiều objects
    @Suppress("UNUSED_VARIABLE")
    val waste1 = java.text.NumberFormat.getCurrencyInstance()
    @Suppress("UNUSED_VARIABLE")
    val waste2 = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
    @Suppress("UNUSED_VARIABLE")
    val waste3 = java.text.DecimalFormat("#,###.00")
    @Suppress("UNUSED_VARIABLE")
    val waste4 = java.util.Random()
    @Suppress("UNUSED_VARIABLE")
    val waste5 = java.util.Date()
    
    // ANTI-PATTERN 4: String processing
    @Suppress("UNUSED_VARIABLE")
    val str1 = item.title.uppercase().lowercase().reversed().uppercase().lowercase()
    @Suppress("UNUSED_VARIABLE")
    val str2 = item.id.split("-").joinToString("").reversed().uppercase()
    @Suppress("UNUSED_VARIABLE")
    val str3 = (0..200).map { item.title.take(5) }.joinToString()
    @Suppress("UNUSED_VARIABLE")
    val str4 = item.title.repeat(10).reversed()
    
    // ANTI-PATTERN 5: Collections
    @Suppress("UNUSED_VARIABLE")
    val coll1 = (0..300).shuffled().sorted().reversed().take(50)
    @Suppress("UNUSED_VARIABLE")
    val coll2 = (0..300).map { it.toString() }.filter { it.length > 1 }.sorted()
    @Suppress("UNUSED_VARIABLE")
    val coll3 = (0..300).groupBy { it % 10 }.values.flatten()
    
    // Hiển thị STABLE - giống GOOD
    val displayFormatter = remember {
        java.text.NumberFormat.getCurrencyInstance()
    }
    
    Card(
        Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                item.title,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                displayFormatter.format(item.amount),
                color = Color.Blue,
                fontSize = 16.sp
            )
            Text(
                "ID: ${item.id.take(8)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

// ✅ GOOD ITEM CARD - OPTIMIZED RENDERING
@Composable
fun GoodItemCard(item: ComplexItem) {
    // ✅ OPTIMIZATION 1: Remember heavy calculations
    val heavyResult = remember(item.id) {
        (0..100).map { it * item.amount }.sum()
    }
    
    // ✅ OPTIMIZATION 2: Remember formatter (reuse)
    val formatter = remember {
        java.text.NumberFormat.getCurrencyInstance()
    }
    
    // ✅ OPTIMIZATION 3: Stable rendering - không recompute
    Card(
        Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                item.title,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                formatter.format(item.amount),
                color = Color.Blue,
                fontSize = 16.sp
            )
            Text(
                "ID: ${item.id.take(8)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}