package com.pegah.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pegah.tv.ui.PegahApp
import com.pegah.tv.ui.theme.Brand
import com.pegah.tv.ui.theme.PegahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PegahTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Brand.Ink) {
                    PegahApp()
                }
            }
        }
    }
}
