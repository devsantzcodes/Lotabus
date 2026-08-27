package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ApiConfigDialog
import com.example.ui.components.CircularOccupancyGauge
import com.example.ui.components.ConnectionStatusBadge
import com.example.ui.components.OccupancyProgressBar
import com.example.ui.components.OccupancyStatusChip
import com.example.ui.components.SecondaryInfoGrid
import com.example.ui.theme.PrimaryBlue
import com.example.ui.viewmodel.BusOccupancyUiState
import com.example.ui.viewmodel.BusOccupancyViewModel

@Composable
fun HomeScreen(
    uiState: BusOccupancyUiState,
    viewModel: BusOccupancyViewModel,
    modifier: Modifier = Modifier
) {
    var showConfigDialog by remember { mutableStateOf(false) }

    if (showConfigDialog) {
        ApiConfigDialog(
            currentBaseUrl = uiState.currentBaseUrl,
            isSimulationMode = uiState.isSimulationMode,
            isSendingTest = uiState.isSendingTest,
            testMessage = uiState.testMessage,
            onDismiss = { showConfigDialog = false },
            onSaveUrl = { viewModel.updateBaseUrl(it) },
            onToggleSimulation = { viewModel.toggleSimulationMode() },
            onSendTestDetection = { p, c -> viewModel.sendTestDetection(p, c) },
            onClearTestMessage = { viewModel.clearTestMessage() }
        )
    }

    Column(
        modifier = modifier
            .testTag("home_screen")
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER: "Monitoramento / Ônibus em tempo real" + transport icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_header"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PrimaryBlue, Color(0xFF1D4ED8))
                            )
                        )
                        .shadow(4.dp, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBus,
                        contentDescription = "Ícone de Transporte",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column {
                    Text(
                        text = "Monitoramento",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Ônibus em tempo real",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = { showConfigDialog = true },
                modifier = Modifier
                    .testTag("btn_open_settings")
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Configurações da API",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Connection status indicator row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ConnectionStatusBadge(
                connectionState = uiState.connectionState,
                isDataStale = uiState.isDataStale
            )

            if (uiState.isSimulationMode) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEDE9FE))
                        .border(1.dp, Color(0xFFDDD6FE), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "⚡ Modo Simulação",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF6D28D9)
                    )
                }
            }
        }

        // MAIN CENTRAL HERO CARD: Occupancy Highlight
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("main_occupancy_card"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Circular gauge with huge "35 / 40 pessoas", Brazilian comma percentage
                CircularOccupancyGauge(
                    percentage = uiState.lotacao,
                    status = uiState.status,
                    formattedRatio = uiState.formattedRatio,
                    formattedPercentage = uiState.formattedPercentage
                )

                // Large Status Chip (● LOTADO / ● MODERADO / ● LIVRE)
                OccupancyStatusChip(
                    status = uiState.status,
                    isLarge = true
                )

                // Smooth animated progress bar with threshold markers
                OccupancyProgressBar(
                    percentage = uiState.lotacao,
                    status = uiState.status,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // SECONDARY INFORMATION SECTION (Section 7)
        Text(
            text = "Detalhes da Viagem",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )

        SecondaryInfoGrid(
            pessoas = uiState.pessoas,
            capacidade = uiState.capacidade,
            status = uiState.status,
            secondsSinceLastUpdate = uiState.secondsSinceLastUpdate,
            atualizadoEm = uiState.atualizadoEm,
            formattedAtualizadoEmTime = uiState.formattedAtualizadoEmTime
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}
