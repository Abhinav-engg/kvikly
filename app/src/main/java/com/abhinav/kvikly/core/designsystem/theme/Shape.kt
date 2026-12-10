package com.abhinav.kvikly.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val KviklyShapes = Shapes(
    small = RoundedCornerShape(8.dp),    // OTP boxes
    medium = RoundedCornerShape(12.dp),  // text fields (verify in Figma)
    large = RoundedCornerShape(16.dp),   // buttons
)