package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.NetworkModule
import com.example.data.model.BusOccupancyResponse
import com.example.data.model.ConnectionState
import com.example.data.model.OccupancyHistoryPoint
import com.example.data.model.OccupancyStatus
import com.example.data.repository.BusRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BusOccupancyUiState(
    val pessoas: Int = 0,
    val capacidade: Int = 40,
    val lotacao: Double = 0.0,
    val status: OccupancyStatus = OccupancyStatus.LIVRE,
    val statusRaw: String = "LIVRE",
    val atualizadoEm: String? = null,
    val connectionState: ConnectionState = ConnectionState.CONNECTING,
    val lastUpdateTime: Long = System.currentTimeMillis(),
    val secondsSinceLastUpdate: Long = 0L,
    val isSimulationMode: Boolean = false,
    val currentBaseUrl: String = NetworkModule.DEFAULT_BASE_URL,
    val historyPoints: List<OccupancyHistoryPoint> = emptyList(),
    val errorMessage: String? = null,
    val isSendingTest: Boolean = false,
    val testMessage: String? = null
) {
    val formattedPercentage: String
        get() = String.format(Locale("pt", "BR"), "%.1f%%", lotacao)

    val formattedRatio: String
        get() = "$pessoas / $capacidade"

    val isDataStale: Boolean
        get() = connectionState == ConnectionState.STALE_DATA || (!isSimulationMode && secondsSinceLastUpdate > 10)

    val formattedAtualizadoEmTime: String?
        get() {
            if (atualizadoEm.isNullOrBlank()) return null
            return try {
                val instant = java.time.Instant.parse(atualizadoEm)
                val formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                    .withZone(java.time.ZoneId.systemDefault())
                formatter.format(instant)
            } catch (e: Exception) {
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                        timeZone = java.util.TimeZone.getTimeZone("UTC")
                    }
                    val date = sdf.parse(atualizadoEm)
                    val localFormat = SimpleDateFormat("HH:mm:ss", Locale("pt", "BR"))
                    date?.let { localFormat.format(it) }
                } catch (e2: Exception) {
                    null
                }
            }
        }

    val averageOccupancy: Double
        get() = if (historyPoints.isEmpty()) lotacao else {
            Math.round(historyPoints.map { it.lotacao }.average() * 10.0) / 10.0
        }

    val peakOccupancy: Double
        get() = if (historyPoints.isEmpty()) lotacao else {
            historyPoints.maxOfOrNull { it.lotacao } ?: lotacao
        }
}

class BusOccupancyViewModel(
    private val repository: BusRepository = BusRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BusOccupancyUiState())
    val uiState: StateFlow<BusOccupancyUiState> = _uiState.asStateFlow()

    init {
        // Collect repository updates
        viewModelScope.launch {
            repository.currentData.collect { data ->
                val statusEnum = OccupancyStatus.fromString(data.status, data.lotacao)
                _uiState.update { current ->
                    current.copy(
                        pessoas = data.pessoas,
                        capacidade = data.capacidade,
                        lotacao = data.lotacao,
                        status = statusEnum,
                        statusRaw = data.status,
                        atualizadoEm = data.atualizadoEm
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.connectionState.collect { conn ->
                _uiState.update { it.copy(connectionState = conn) }
            }
        }

        viewModelScope.launch {
            repository.lastSuccessfulUpdateTime.collect { time ->
                _uiState.update { it.copy(lastUpdateTime = time) }
            }
        }

        viewModelScope.launch {
            repository.historyPoints.collect { history ->
                _uiState.update { it.copy(historyPoints = history) }
            }
        }

        viewModelScope.launch {
            repository.isSimulationMode.collect { isSim ->
                _uiState.update { it.copy(isSimulationMode = isSim) }
            }
        }

        viewModelScope.launch {
            repository.currentBaseUrl.collect { url ->
                _uiState.update { it.copy(currentBaseUrl = url) }
            }
        }

        viewModelScope.launch {
            repository.errorMessage.collect { err ->
                _uiState.update { it.copy(errorMessage = err) }
            }
        }

        // Timer for seconds ticker
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val diffSeconds = (System.currentTimeMillis() - repository.lastSuccessfulUpdateTime.value) / 1000L
                _uiState.update { it.copy(secondsSinceLastUpdate = diffSeconds.coerceAtLeast(0L)) }
            }
        }
    }

    fun updateBaseUrl(newUrl: String) {
        repository.updateBaseUrl(newUrl)
    }

    fun toggleSimulationMode() {
        val newState = !_uiState.value.isSimulationMode
        repository.setSimulationMode(newState)
    }

    fun refreshNow() {
        repository.startPolling(intervalMs = 2000L)
    }

    fun sendTestDetection(pessoas: Int, capacidade: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingTest = true, testMessage = "Enviando dados...") }
            val result = repository.sendTestDetection(pessoas, capacidade)
            val msg = if (result.isSuccess) {
                "Sucesso: $pessoas passageiros registrados!"
            } else {
                "Falha: ${result.exceptionOrNull()?.localizedMessage}"
            }
            _uiState.update { it.copy(isSendingTest = false, testMessage = msg) }
        }
    }

    fun clearTestMessage() {
        _uiState.update { it.copy(testMessage = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BusOccupancyViewModel() as T
            }
        }
    }
}
