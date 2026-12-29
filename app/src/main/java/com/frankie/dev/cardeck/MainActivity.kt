package com.frankie.dev.cardeck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.frankie.dev.cardeck.ui.CardeckApp
import com.frankie.dev.cardeck.ui.viewmodel.CardeckViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CardeckViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CardeckApp(viewModel = viewModel)
        }
    }
}
