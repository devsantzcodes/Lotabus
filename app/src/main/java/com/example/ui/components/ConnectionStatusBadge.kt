package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectionState
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed

@Composable
fun ConnectionStatusBadge(
    connectionState: ConnectionState,
    isDataStale: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_transition")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val (bgColor, borderColor, dotColor, textColor, textLabel) = when {
        isDataStale -> Tuple5(
            Color(0xFFFFFBEB),
            Color(0xFFFDE68A),
            StatusAmber,
            Color(0xFFB45309),
            "⚠ Dados desatualizados"
        )
        connectionState == ConnectionState.CONNECTED -> Tuple5(
            Color(0xFFECFDF5),
            Color(0xFFA7F3D0),
            StatusGreen,
            Color(0xFF047857),
            "● Conectado"
        )
        connectionState == ConnectionState.CONNECTING -> Tuple5(
            Color(0xFFEFF6FF),
            Color(0xFFBFDBFE),
            Color(0xFF3B82F6),
            Color(0xFF1D4ED8),
            "● Conectando..."
        )
        else -> Tuple5(
            Color(0xFFFEF2F2),
            Color(0xFFFECACA),
            StatusRed,
            Color(0xFFB91C1C),
            "● Conexão perdida"
        )
    }

    val animatedBg by animateColorAsState(targetValue = bgColor, label = "bg_color")
    val animatedBorder by animateColorAsState(targetValue = borderColor, label = "border_color")

    Box(
        modifier = modifier
            .testTag("connection_status_badge")
            .clip(RoundedCornerShape(20.dp))
            .background(animatedBg)
            .border(1.dp, animatedBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isDataStale) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Alerta",
                    tint = StatusAmber,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(if (connectionState == ConnectionState.CONNECTED) pulseAlpha else 1f)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }

            Text(
                text = textLabel.replace("● ", "").replace("⚠ ", ""),
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp
            )
        }
    }
}

private data class Tuple5<A, B, C, D, E>(
    val a: A,
    val b: B,
    val c: C,
    val d: D,
    val e: E
)
