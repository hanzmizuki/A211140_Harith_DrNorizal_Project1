package com.example.a211140_harith_drnorizal_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.a211140_harith_drnorizal_project1.ui.theme.A211140_Harith_DrNorizal_Project1Theme

// LAB 4: MainActivity cuma pasang tema + AquaFlowApp.
// Navigation ada dalam AquaFlowScreen.kt, data dalam ui/AquaFlowViewModel.kt,
// setiap skrin dalam fail sendiri bawah ui/
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A211140_Harith_DrNorizal_Project1Theme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AquaFlowApp()
                }
            }
        }
    }
}
