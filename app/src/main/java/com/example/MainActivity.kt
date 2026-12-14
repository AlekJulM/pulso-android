package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.PulsoApp
import com.example.ui.state.PulsoViewModel

class MainActivity : ComponentActivity() {
    private val pulsoViewModel: PulsoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulsoApp(viewModel = pulsoViewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        pulsoViewModel.refreshToday()
    }

    override fun onPause() {
        super.onPause()
        pulsoViewModel.flushNotesSave()
    }
}
