package com.abhinav.kvickly.core.designsystem.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors

private const val FRAME_WIDTH = 393f
private const val GLOW_CENTER_X = 353.5f
private const val GLOW_CENTER_Y = 40f
private const val CIRCLE_RADIUS = 78.5f

private val GLOW_BLUR = 150.dp

@Composable
fun AuthBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val glowColor = MaterialTheme.kvicklyColors.authCircleColor
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val canvasModifier = if (supportsBlur) {
        Modifier.fillMaxSize().blur(GLOW_BLUR)
    } else {
        Modifier.fillMaxSize()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Canvas(modifier = canvasModifier) {
            drawCircle(
                color = glowColor,
                radius = size.width * (CIRCLE_RADIUS / FRAME_WIDTH),
                center = Offset(
                    x = size.width * (GLOW_CENTER_X / FRAME_WIDTH),
                    y = size.width * (GLOW_CENTER_Y / FRAME_WIDTH),
                ),
            )
        }

        Image(
            painter = painterResource(id = R.drawable.city_background),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
        )

        content()
    }
}