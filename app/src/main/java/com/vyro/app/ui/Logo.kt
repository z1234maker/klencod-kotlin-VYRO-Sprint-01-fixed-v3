package com.vyro.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The VYRO mark: a bold "V" crossed by an orbit with a small satellite. */
@Composable
fun VyroMark(size: Dp, modifier: Modifier = Modifier, color: Color = VyroColors.White) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        rotate(degrees = -28f, pivot = Offset(w / 2, h / 2)) {
            drawOval(
                color = VyroColors.Silver,
                topLeft = Offset(0.02f * w, 0.35f * h),
                size = Size(0.96f * w, 0.30f * h),
                style = Stroke(width = 0.035f * w)
            )
        }

        val v = Path().apply {
            moveTo(0.10f * w, 0.20f * h)
            lineTo(0.32f * w, 0.20f * h)
            lineTo(0.50f * w, 0.62f * h)
            lineTo(0.68f * w, 0.20f * h)
            lineTo(0.90f * w, 0.20f * h)
            lineTo(0.56f * w, 0.82f * h)
            lineTo(0.44f * w, 0.82f * h)
            close()
        }
        drawPath(
            v,
            brush = Brush.linearGradient(
                colors = listOf(color, color.copy(alpha = 0.78f)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        drawCircle(VyroColors.Silver, radius = 0.05f * w, center = Offset(0.924f * w, 0.275f * h))
    }
}

@Composable
fun VyroWordmark(
    markSize: Dp = 28.dp,
    textSize: TextUnit = 22.sp,
    modifier: Modifier = Modifier
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        VyroMark(markSize)
        Spacer(Modifier.width(8.dp))
        Text(
            "VYRO",
            color = VyroColors.White,
            fontFamily = VyroFont,
            fontWeight = FontWeight.Black,
            fontSize = textSize,
            letterSpacing = 2.sp
        )
    }
}
