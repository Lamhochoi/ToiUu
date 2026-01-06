package com.example.composeperformancelab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels // Import này
import com.example.composeperformancelab.ui.BenchmarkScreen
import com.example.composeperformancelab.viewmodel.BenchmarkViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BenchmarkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BenchmarkScreen(viewModel)
        }
    }
}