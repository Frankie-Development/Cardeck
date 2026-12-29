package com.hectorzaga.tarjeterodigital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.hectorzaga.tarjeterodigital.ui.TarjeteroApp
import com.hectorzaga.tarjeterodigital.ui.viewmodel.TarjeteroViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TarjeteroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TarjeteroApp(viewModel = viewModel)
        }
    }
}
