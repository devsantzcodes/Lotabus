package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryBlue

@Composable
fun ApiConfigDialog(
    currentBaseUrl: String,
    isSimulationMode: Boolean,
    isSendingTest: Boolean,
    testMessage: String?,
    onDismiss: () -> Unit,
    onSaveUrl: (String) -> Unit,
    onToggleSimulation: () -> Unit,
    onSendTestDetection: (Int, Int) -> Unit,
    onClearTestMessage: () -> Unit
) {
    var urlText by remember { mutableStateOf(currentBaseUrl) }
    var testPassengers by remember { mutableStateOf("35") }
    var testCapacity by remember { mutableStateOf("40") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("api_config_dialog"),
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = PrimaryBlue
                )
                Text(
                    text = "Configuração da API",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Defina o endereço do servidor Python / Flask / FastAPI que recebe as detecções do YOLO.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("URL Base da API") },
                    placeholder = { Text("https://project--bd20e6c8-95d5-4277-bf1f-ebe6b57911fd-dev.lovable.app/") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_api_url"),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { urlText = "https://project--bd20e6c8-95d5-4277-bf1f-ebe6b57911fd-dev.lovable.app/" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("API Nuvem (Padrão)", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = { urlText = "http://10.0.2.2:5000/" },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Emulador Local", fontSize = 11.sp)
                    }
                }

                HorizontalDivider()

                // Simulation Mode Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo Demonstração / Simulação",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Simula fluxo de passageiros em tempo real quando o servidor Python não estiver ligado",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = isSimulationMode,
                        onCheckedChange = { onToggleSimulation() },
                        modifier = Modifier.testTag("switch_simulation_mode")
                    )
                }

                HorizontalDivider()

                // Test Detection Section (POST /api/public/lotacao)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Testar Envio (POST /api/public/lotacao)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = testPassengers,
                            onValueChange = { testPassengers = it.filter { c -> c.isDigit() } },
                            label = { Text("Pessoas") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = testCapacity,
                            onValueChange = { testCapacity = it.filter { c -> c.isDigit() } },
                            label = { Text("Capacidade") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val p = testPassengers.toIntOrNull() ?: 35
                            val c = testCapacity.toIntOrNull() ?: 40
                            onSendTestDetection(p, c)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_send_test_post"),
                        enabled = !isSendingTest,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        if (isSendingTest) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Disparar POST de Teste")
                            }
                        }
                    }

                    if (testMessage != null) {
                        Text(
                            text = testMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (testMessage.startsWith("Sucesso")) Color(0xFF059669) else Color(0xFFDC2626),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveUrl(urlText)
                    onDismiss()
                },
                modifier = Modifier.testTag("btn_save_config"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Salvar e Conectar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onClearTestMessage()
                    onDismiss()
                }
            ) {
                Text("Fechar")
            }
        }
    )
}
