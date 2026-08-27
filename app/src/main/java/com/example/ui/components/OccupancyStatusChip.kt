package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OccupancyStatus

@Composable
fun OccupancyStatusChip(
    status: OccupancyStatus,
    modifier: Modifier = Modifier,
    isLarge: Boolean = true
) {
    val animatedBg by animateColorAsState(
        targetValue = status.lightContainer,
        animationSpec = tween(400),
        label = "status_bg_color"
    )
    val animatedAccent by animateColorAsState(
        targetValue = status.color,
        animationSpec = tween(400),
        label = "status_accent_color"
    )

    val horizontalPadding = if (isLarge) 20.dp else 12.dp
    val verticalPadding = if (isLarge) 10.dp else 6.dp
    val fontSize = if (isLarge) 16.sp else 12.sp
    val dotSize = if (isLarge) 10.dp else 7.dp

    Box(
        modifier = modifier
            .testTag("occupancy_status_chip")
            .shadow(if (isLarge) 4.dp else 0.dp, shape = RoundedCornerShape(30.dp), spotColor = status.color.copy(alpha = 0.2f))
            .clip(RoundedCornerShape(30.dp))
            .background(animatedBg)
            .border(1.5.dp, animatedAccent.copy(alpha = 0.6f), RoundedCornerShape(30.dp))
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isLarge) 8.dp else 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(animatedAccent)
            )

            Text(
                text = status.title,
                color = animatedAccent,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }
    }
}
