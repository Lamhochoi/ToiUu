# Compose Performance Lab 🚀

**Demo App về Tối ưu Hiệu suất Giao diện trong Jetpack Compose**

## 📋 Tổng quan

Ứng dụng này mô phỏng và so sánh các vấn đề hiệu suất phổ biến khi xử lý **dữ liệu lớn từ server** trong Jetpack Compose, kèm theo các giải pháp tối ưu.

### Vấn đề được Demo

1. **UI Blocking (ANR Risk)** - Treo máy khi load dữ liệu
2. **FPS Drop** - Giật lag khi scroll danh sách
3. **Jank/Stuttering** - Tụt frame rate do tính toán nặng
4. **Memory Bloat** - Tràn RAM khi render quá nhiều items

### Giải pháp Tối ưu

✅ **Async Loading** - Xử lý dữ liệu trên background thread  
✅ **Pagination/Infinite Scroll** - Chỉ load data cần thiết  
✅ **LazyColumn Keys** - Tối ưu recomposition  
✅ **Coroutines + Dispatchers.IO** - Non-blocking network calls  
✅ **FPS Tracking** - Monitor realtime performance  

---

## 🎯 Cách sử dụng

### Cài đặt và Chạy

1. **Clone project** (hoặc mở trong Android Studio)
   ```bash
   cd c:/Final
   ```

2. **Build và chạy:**
   ```bash
   gradlew installDebug
   # Hoặc: Run 'app' từ Android Studio
   ```

3. **Yêu cầu:**
   - Android SDK 29+
   - Kotlin 1.9+
   - Jetpack Compose BOM 2024.02.01

### Cách Test

#### 1️⃣ **BAD Test (Unoptimized)**

- Nhập số lượng items (ví dụ: `20000`)
- Bấm nút **"⚠️ BAD"**
- **Kết quả:** App sẽ **đông cứng ~2 giây** (blocking main thread)
- Sau đó hiển thị toàn bộ 20,000 items cùng lúc
- **Scroll list:** Giật lag, FPS < 30, màu đỏ trên FPS Overlay

#### 2️⃣ **GOOD Test (Optimized)**

- Nhập số lượng items (ví dụ: `20000`)
- Bấm nút **"✅ GOOD"**
- **Kết quả:** App hiển thị loading spinner mượt mà (async)
- Chỉ load 20 items đầu tiên
- **Scroll xuống:** Tự động load thêm (infinite scroll)
- **FPS:** Ổn định ~60, màu xanh trên FPS Overlay

#### 3️⃣ **So sánh Kết quả**

Sau khi chạy cả 2 tests, app hiển thị bảng so sánh:

| Tiêu chí | ⚠️ BAD | ✅ GOOD |
|----------|--------|---------|
| Data Size | 20000 | 20000 |
| Load Time | ~2500ms | ~500ms |
| FPS (Avg) | 15-20 | 60 |
| Jank Score | 100 | 0 |
| RAM Est. | ~10 MB | ~0.5 MB |
| Status | ANR Risk | Smooth |

---

## 🏗️ Kiến trúc Code

```
app/
├── model/
│   ├── AppConfig.kt          # Cấu hình (data size, network delay)
│   ├── AppState.kt           # State quản lý kết quả test
│   └── DataModels.kt         # Model CryptoTransaction
├── repository/
│   ├── DataRepository.kt     # Logic load data (blocking vs async)
│   └── SimulatedServer.kt    # Giả lập API server
├── ui/theme/
│   └── BenchmarkScreen.kt    # Màn hình chính với UI test
├── utils/
│   ├── DebugUtils.kt         # FPS Overlay, RecompositionCounter
│   └── PerformanceEngine.kt  # FPS Tracker, Jank Score calculation
├── viewmodel/
│   └── BenchmarkViewModel.kt # Logic điều khiển tests
└── MainActivity.kt           # Entry point
```

### Kỹ thuật Tối ưu Đã Implement

#### 1. **Async Data Loading**

**❌ SAI (Blocking):**
```kotlin
fun fetchAllDataBlocking(): List<CryptoTransaction> {
    Thread.sleep(2000) // GÂY ĐƠ UI!
    return DataFactory.createHeavyPayload(20000)
}
```

**✅ ĐÚNG (Async):**
```kotlin
suspend fun fetchPagedData(page: Int, pageSize: Int): List<CryptoTransaction> {
    return withContext(Dispatchers.IO) { // Background thread
        delay(500) // Non-blocking
        DataFactory.createHeavyPayload(pageSize)
    }
}
```

#### 2. **LazyColumn với Keys**

**❌ SAI:**
```kotlin
LazyColumn {
    items(data) { item ->
        ItemCard(item) // Không có key -> recompose lãng phí
    }
}
```

**✅ ĐÚNG:**
```kotlin
LazyColumn {
    items(data, key = { it.id }) { item -> // Key ổn định
        ItemCard(item)
    }
}
```

#### 3. **Infinite Scroll**

```kotlin
val isAtBottom by remember {
    derivedStateOf {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.last()
        lastVisible.index + 1 == listState.layoutInfo.totalItemsCount
    }
}

LaunchedEffect(isAtBottom) {
    if (isAtBottom) viewModel.loadNextPage()
}
```

---

## 📊 FPS Monitoring

App hiển thị **FPS Overlay** realtime ở góc trên phải:

- 🟢 **Xanh (55-60 FPS):** Mượt mà, không lag
- 🟠 **Cam (30-54 FPS):** Trung bình, có chút giật
- 🔴 **Đỏ (< 30 FPS):** Lag nặng, trải nghiệm tệ

---

## 🎓 Bài học Performance

### Nguyên tắc Vàng

1. **Never block the Main Thread** - Luôn dùng coroutines cho I/O
2. **Lazy Loading** - Chỉ load data cần thiết
3. **Stable Keys** - Giúp Compose skip unnecessary recomposition
4. **Remember expensive calculations** - Cache kết quả tính toán nặng
5. **Monitor FPS** - Đo lường để biết khi nào cần tối ưu

### Khi nào cần Pagination?

- ✅ List > 1000 items
- ✅ Mỗi item chứa nhiều data (images, long text)
- ✅ API trả về data lớn (> 1MB)
- ✅ User có thể scroll vô hạn

---

## 🔧 Cấu hình Test

Chỉnh sửa trong `AppConfig.kt`:

```kotlin
object AppConfig {
    const val TOTAL_SERVER_ITEMS = 20_000  // Số items test
    const val NETWORK_DELAY = 2500L        // Độ trễ mạng (ms)
}
```

**Thử nghiệm:**
- `1,000` items: Thấy rõ sự khác biệt
- `10,000` items: BAD test có thể ANR
- `50,000` items: BAD test gần như chắc chắn crash

---

## 📱 Screenshots

### BAD Test - UI Blocking
```
[App đông cứng 2-3 giây]
→ FPS: 🔴 15-20 FPS
→ Jank Score: 100
→ Scroll: Giật lag
```

### GOOD Test - Smooth Performance
```
[Loading mượt mà]
→ FPS: 🟢 60 FPS
→ Jank Score: 0
→ Scroll: Infinite scroll mượt
```

---

## 🤝 Contributing

Ý tưởng để mở rộng:

- [ ] Thêm demo về Image loading (Coil optimization)
- [ ] Demo về `derivedStateOf` vs `remember`
- [ ] Thêm Memory Profiler integration
- [ ] Export test results to CSV/JSON
- [ ] Side-by-side comparison view

---

## 📝 License

MIT License - Dự án demo học tập

---

**Made with ❤️ for learning Jetpack Compose Performance Optimization**
