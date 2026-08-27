package com.example.data.repository

import com.example.data.api.BusApiService
import com.example.data.api.NetworkModule
import com.example.data.model.BusOccupancyResponse
import com.example.data.model.ConnectionState
import com.example.data.model.OccupancyHistoryPoint
import com.example.data.model.OccupancyStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.random.Random

class BusRepository(
    private var apiService: BusApiService = NetworkModule.getApiService()
) {
    private val _currentData = MutableStateFlow(
        BusOccupancyResponse(
            pessoas = 0,
            capacidade = 40,
            lotacao = 0.0,
            status = "LIVRE",
            atualizadoEm = null
        )
    )
    val currentData: StateFlow<BusOccupancyResponse> = _currentData.asStateFlow()

    private val _connectionState = MutableStateFlow(ConnectionState.CONNECTING)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _lastSuccessfulUpdateTime = MutableStateFlow(System.currentTimeMillis())
    val lastSuccessfulUpdateTime: StateFlow<Long> = _lastSuccessfulUpdateTime.asStateFlow()

    private val _historyPoints = MutableStateFlow<List<OccupancyHistoryPoint>>(emptyList())
    val historyPoints: StateFlow<List<OccupancyHistoryPoint>> = _historyPoints.asStateFlow()

    private val _isSimulationMode = MutableStateFlow(false)
    val isSimulationMode: StateFlow<Boolean> = _isSimulationMode.asStateFlow()

    private val _currentBaseUrl = MutableStateFlow(NetworkModule.getCurrentBaseUrl())
    val currentBaseUrl: StateFlow<String> = _currentBaseUrl.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var pollingJob: Job? = null
    private var staleCheckJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        startPolling(intervalMs = 2000L)
        startStaleDataWatcher()
    }

    fun updateBaseUrl(newUrl: String) {
        val sanitized = NetworkModule.formatBaseUrl(newUrl)
        apiService = NetworkModule.getApiService(sanitized)
        _currentBaseUrl.value = sanitized
        // Trigger immediate fetch
        scope.launch {
            fetchLatestData()
        }
    }

    fun setSimulationMode(enabled: Boolean) {
        _isSimulationMode.value = enabled
        if (enabled) {
            _connectionState.value = ConnectionState.CONNECTED
            _lastSuccessfulUpdateTime.value = System.currentTimeMillis()
        }
    }

    fun startPolling(intervalMs: Long = 2000L) {
        pollingJob?.cancel()
        pollingJob = scope.launch {
            while (isActive) {
                if (_isSimulationMode.value) {
                    simulateDataStep()
                } else {
                    fetchLatestData()
                }
                delay(intervalMs)
            }
        }
    }

    private suspend fun fetchLatestData() {
        try {
            val response = apiService.getLotacao()
            val sanitizedPercentage = if (response.capacidade > 0) {
                (response.pessoas.toDouble() / response.capacidade.toDouble()) * 100.0
            } else {
                response.lotacao
            }

            val verifiedStatus = if (response.status.isNotBlank()) {
                response.status
            } else {
                OccupancyStatus.fromPercentage(sanitizedPercentage).title
            }

            val finalData = response.copy(
                lotacao = Math.round(sanitizedPercentage * 10.0) / 10.0,
                status = verifiedStatus
            )

            _currentData.value = finalData
            _connectionState.value = ConnectionState.CONNECTED
            _lastSuccessfulUpdateTime.value = System.currentTimeMillis()
            _errorMessage.value = null

            recordHistoryPoint(finalData)
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage ?: "Erro ao conectar à API"
            _connectionState.value = ConnectionState.DISCONNECTED
        }
    }

    private fun simulateDataStep() {
        val currentPessoas = _currentData.value.pessoas
        val capacidade = _currentData.value.capacidade

        // Realistic random fluctuation simulating bus passenger boarding/departing
        val delta = when {
            currentPessoas <= 5 -> Random.nextInt(1, 4)
            currentPessoas >= capacidade + 3 -> -Random.nextInt(1, 4)
            else -> Random.nextInt(-3, 4)
        }

        val newPessoas = (currentPessoas + delta).coerceIn(0, 48)
        val newLotacao = Math.round((newPessoas.toDouble() / capacidade.toDouble() * 100.0) * 10.0) / 10.0
        val status = OccupancyStatus.fromPercentage(newLotacao).title

        val simulated = BusOccupancyResponse(
            pessoas = newPessoas,
            capacidade = capacidade,
            lotacao = newLotacao,
            status = status
        )

        _currentData.value = simulated
        _connectionState.value = ConnectionState.CONNECTED
        _lastSuccessfulUpdateTime.value = System.currentTimeMillis()
        _errorMessage.value = null

        recordHistoryPoint(simulated)
    }

    private fun recordHistoryPoint(data: BusOccupancyResponse) {
        val now = System.currentTimeMillis()
        val currentList = _historyPoints.value

        // Only add a new point when timestamp differs by at least 4s or value changes
        val lastPoint = currentList.lastOrNull()
        if (lastPoint == null || (now - lastPoint.timestamp >= 4000L) || lastPoint.pessoas != data.pessoas) {
            val status = OccupancyStatus.fromString(data.status, data.lotacao)
            val newPoint = OccupancyHistoryPoint(
                timestamp = now,
                pessoas = data.pessoas,
                capacidade = data.capacidade,
                lotacao = data.lotacao,
                status = status
            )
            // Keep last 30 entries for timeline
            _historyPoints.value = (currentList + newPoint).takeLast(30)
        }
    }

    private fun startStaleDataWatcher() {
        staleCheckJob?.cancel()
        staleCheckJob = scope.launch {
            while (isActive) {
                delay(2000L)
                if (!_isSimulationMode.value && _connectionState.value == ConnectionState.CONNECTED) {
                    val timeSinceUpdate = System.currentTimeMillis() - _lastSuccessfulUpdateTime.value
                    if (timeSinceUpdate > 10_000L) {
                        _connectionState.value = ConnectionState.STALE_DATA
                    }
                }
            }
        }
    }

    suspend fun sendTestDetection(pessoas: Int, capacidade: Int = 40): Result<Unit> {
        return try {
            val lotacao = Math.round((pessoas.toDouble() / capacidade.toDouble() * 100.0) * 10.0) / 10.0
            val status = OccupancyStatus.fromPercentage(lotacao).title
            val payload = BusOccupancyResponse(
                pessoas = pessoas,
                capacidade = capacidade,
                lotacao = lotacao,
                status = status
            )
            val res = apiService.postLotacao(payload)
            if (res.isSuccessful) {
                _currentData.value = payload
                _lastSuccessfulUpdateTime.value = System.currentTimeMillis()
                _connectionState.value = ConnectionState.CONNECTED
                recordHistoryPoint(payload)
                Result.success(Unit)
            } else {
                Result.failure(Exception("HTTP ${res.code()}: ${res.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        fun generateInitialHistory(): List<OccupancyHistoryPoint> {
            val cal = Calendar.getInstance()
            val points = mutableListOf<OccupancyHistoryPoint>()

            val initialSamples = listOf(
                Pair(4, 42.0 to 17),  // 08:00
                Pair(3, 67.0 to 27),  // 09:00
                Pair(2, 82.5 to 33),  // 10:00
                Pair(1, 91.0 to 36),  // 11:00
                Pair(0, 75.0 to 30)   // 12:00
            )

            for ((hoursAgo, sample) in initialSamples) {
                val pointCal = Calendar.getInstance().apply {
                    add(Calendar.HOUR_OF_DAY, -hoursAgo)
                }
                val (lotacao, pessoas) = sample
                val status = OccupancyStatus.fromPercentage(lotacao)
                points.add(
                    OccupancyHistoryPoint(
                        timestamp = pointCal.timeInMillis,
                        pessoas = pessoas,
                        capacidade = 40,
                        lotacao = lotacao,
                        status = status
                    )
                )
            }
            return points
        }
    }
}
