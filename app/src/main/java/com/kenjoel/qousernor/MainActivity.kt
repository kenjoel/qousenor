package com.kenjoel.qousernor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kenjoel.qousernor.ui.QousernorAppRoot
import com.kenjoel.qousernor.ui.theme.QousernorTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QousernorTheme {
                QousernorAppRoot()
            }
        }
    }
}

