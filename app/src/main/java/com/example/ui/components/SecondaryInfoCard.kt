package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AirlineSeatReclineNormal
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OccupancyStatus

@Composable
fun SecondaryInfoGrid(
    pessoas: Int,
    capacidade: Int,
    status: OccupancyStatus,
    secondsSinceLastUpdate: Long,
    atualizadoEm: String? = null,
    formattedAtualizadoEmTime: String? = null,
    modifier: Modifier = Modifier
) {
    val relativeTimeText = when {
        secondsSinceLastUpdate <= 1 -> "há instantes"
        secondsSinceLastUpdate < 60 -> "há ${secondsSinceLastUpdate}s"
        else -> "há ${secondsSinceLastUpdate / 60} min"
    }

    val updateDisplayValue = when {
        formattedAtualizadoEmTime != null -> "Última atualização\n$formattedAtualizadoEmTime ($relativeTimeText)"
        !atualizadoEm.isNullOrBlank() -> "Última atualização\n$atualizadoEm"
        else -> "Última atualização\n$relativeTimeText"
    }

    Column(
        modifier = modifier
            .testTag("secondary_info_grid")
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCardItem(
                title = "Passageiros",
                value = "$pessoas passageiros",
                icon = Icons.Default.Groups,
                iconTint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_passengers")
            )

            InfoCardItem(
                title = "Capacidade",
                value = "Capacidade máxima\n$capacidade passageiros",
                icon = Icons.Default.AirlineSeatReclineNormal,
                iconTint = Color(0xFF6366F1),
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_capacity")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoCardItem(
                title = "Status",
                value = "Status atual\n${status.title}",
                icon = Icons.Default.Info,
                iconTint = status.color,
                statusColor = status.color,
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_status")
            )

            InfoCardItem(
                title = "Atualização",
                value = updateDisplayValue,
                icon = Icons.Default.AccessTime,
                iconTint = Color(0xFF0D9488),
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_update_time")
            )
        }
    }
}

@Composable
fun InfoCardItem(
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    statusColor: Color? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconTint.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = statusColor ?: MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )
        }
    }
}
