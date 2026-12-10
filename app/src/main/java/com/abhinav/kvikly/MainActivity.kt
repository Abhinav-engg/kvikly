package com.abhinav.kvikly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abhinav.kvikly.core.designsystem.components.AuthBackground
import com.abhinav.kvikly.core.designsystem.theme.KviklyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KviklyTheme {
                // Your content here
                AuthBackground{

                }
            }
        }
    }
}
