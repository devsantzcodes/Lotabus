package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@JsonClass(generateAdapter = true)
data class BusOccupancyResponse(
    @Json(name = "pessoas") val pessoas: Int = 0,
    @Json(name = "capacidade") val capacidade: Int = 40,
    @Json(name = "lotacao") val lotacao: Double = 0.0,
    @Json(name = "status") val status: String = "LIVRE",
    @Json(name = "atualizadoEm") val atualizadoEm: String? = null
) {
    fun parseAtualizadoEmTimestamp(): Long? {
        if (atualizadoEm.isNullOrBlank()) return null
        return try {
            java.time.Instant.parse(atualizadoEm).toEpochMilli()
        } catch (e: Exception) {
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }
                sdf.parse(atualizadoEm)?.time
            } catch (e2: Exception) {
                try {
                    val sdf2 = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                        timeZone = java.util.TimeZone.getTimeZone("UTC")
                    }
                    sdf2.parse(atualizadoEm)?.time
                } catch (e3: Exception) {
                    null
                }
            }
        }
    }

    fun getFormattedAtualizadoEmTime(): String? {
        val ts = parseAtualizadoEmTimestamp() ?: return null
        val localFormat = SimpleDateFormat("HH:mm:ss", Locale("pt", "BR"))
        return localFormat.format(Date(ts))
    }
}

enum class OccupancyStatus(
    val title: String,
    val colorHex: Long,
    val lightContainerHex: Long,
    val darkContainerHex: Long,
    val description: String
) {
    LIVRE(
        title = "LIVRE",
        colorHex = 0xFF10B981, // Emerald green
        lightContainerHex = 0xFFECFDF5,
        darkContainerHex = 0xFF064E3B,
        description = "0% a 50% de ocupação"
    ),
    MODERADO(
        title = "MODERADO",
        colorHex = 0xFFF59E0B, // Amber
        lightContainerHex = 0xFFFFFBEB,
        darkContainerHex = 0xFF78350F,
        description = "51% a 80% de ocupação"
    ),
    LOTADO(
        title = "LOTADO",
        colorHex = 0xFFEF4444, // Red
        lightContainerHex = 0xFFFEF2F2,
        darkContainerHex = 0xFF7F1D1D,
        description = "81% a 100% de ocupação"
    ),
    CAPACIDADE_EXCEDIDA(
        title = "CAPACIDADE EXCEDIDA",
        colorHex = 0xFFDC2626, // Crimson Alert
        lightContainerHex = 0xFF450A0A,
        darkContainerHex = 0xFF991B1B,
        description = "Acima de 100% da capacidade"
    );

    val color: Color get() = Color(colorHex)
    val lightContainer: Color get() = Color(lightContainerHex)
    val darkContainer: Color get() = Color(darkContainerHex)

    companion object {
        fun fromPercentage(percentage: Double): OccupancyStatus {
            return when {
                percentage <= 50.0 -> LIVRE
                percentage <= 80.0 -> MODERADO
                percentage <= 100.0 -> LOTADO
                else -> CAPACIDADE_EXCEDIDA
            }
        }

        fun fromString(statusStr: String, percentage: Double): OccupancyStatus {
            val normalized = statusStr.trim().uppercase(Locale.ROOT)
            return when {
                normalized.contains("EXCEDIDA") -> CAPACIDADE_EXCEDIDA
                normalized.contains("LOTADO") -> LOTADO
                normalized.contains("MODERADO") -> MODERADO
                normalized.contains("LIVRE") -> LIVRE
                else -> fromPercentage(percentage)
            }
        }
    }
}

data class OccupancyHistoryPoint(
    val timestamp: Long = System.currentTimeMillis(),
    val timeLabel: String = SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(Date(timestamp)),
    val timeWithSecondsLabel: String = SimpleDateFormat("HH:mm:ss", Locale("pt", "BR")).format(Date(timestamp)),
    val pessoas: Int,
    val capacidade: Int,
    val lotacao: Double,
    val status: OccupancyStatus
)

enum class ConnectionState {
    CONNECTED,
    CONNECTING,
    DISCONNECTED,
    STALE_DATA
}
