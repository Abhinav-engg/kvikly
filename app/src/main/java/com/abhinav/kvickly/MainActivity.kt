package com.abhinav.kvickly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abhinav.kvickly.core.designsystem.theme.KvicklyTheme
import com.abhinav.kvickly.navigation.KvicklyNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KvicklyTheme {
                KvicklyNavHost()
            }
        }
    }
}
