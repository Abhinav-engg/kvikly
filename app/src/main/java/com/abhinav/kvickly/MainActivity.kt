package com.abhinav.kvickly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abhinav.kvickly.core.designsystem.components.AuthBackground
import com.abhinav.kvickly.core.designsystem.theme.KvicklyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KvicklyTheme {
                // Your content here
                AuthBackground{

                }
            }
        }
    }
}
