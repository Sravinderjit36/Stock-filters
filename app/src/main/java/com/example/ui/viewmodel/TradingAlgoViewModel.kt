package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AlgorithmEngineState
import com.example.data.model.MarketPhase
import com.example.data.model.NiftyIndex
import com.example.data.model.RiskManagementConfig
import com.example.data.model.SectorPerformance
import com.example.data.model.SignalStatus
import com.example.data.model.SignalType
import com.example.data.model.Stock
import com.example.data.model.TradeSignal
import com.example.data.repository.MarketDataRepository
import com.example.domain.algo.IntradayTradingAlgorithm
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

class TradingAlgoViewModel(
    private val repository: MarketDataRepository = MarketDataRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<AlgorithmEngineState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null
    val isLiveSimulating = MutableStateFlow(true)

    init {
        runFullPipeline(MarketPhase.SCANNING_0930_1130)
        startLiveMarketSimulation()
    }

    private fun createInitialState(): AlgorithmEngineState {
        val universe = repository.getInitialNiftyUniverse()
        val nifty = repository.getNifty50Index()
        val sectors = repository.getSectorsPerformance()

        val (processedUniverse, top4) = IntradayTradingAlgorithm.executePhase1PreMarketSelection(universe)
        val syncedTop4 = IntradayTradingAlgorithm.executePhase2SectorSync(nifty, sectors, top4)
        val evaluatedTop4 = syncedTop4.map { IntradayTradingAlgorithm.evaluateCandleMatrix(it) }

        return AlgorithmEngineState(
            currentSimulatedTime = "09:35 AM",
            phase = MarketPhase.SCANNING_0930_1130,
            niftyIndex = nifty,
            sectors = sectors,
            allStocks = processedUniverse,
            top4MonitoredStocks = evaluatedTop4,
            activeSignals = emptyList(),
            signalHistory = emptyList(),
            riskConfig = RiskManagementConfig(totalCapital = 500000.0),
            isScannerLocked = false,
            dailySignalCount = 0,
            isSquareOffAlertActive = false
        )
    }

    fun setPhase(newPhase: MarketPhase) {
        val simulatedTime = when (newPhase) {
            MarketPhase.PRE_MARKET_0900 -> "09:05 AM"
            MarketPhase.OPEN_0915 -> "09:15 AM"
            MarketPhase.CANDLE_LOCK_0930 -> "09:30 AM"
            MarketPhase.SCANNING_0930_1130 -> "09:38 AM"
            MarketPhase.MARKET_CLOSING_1500 -> "03:00 PM"
            MarketPhase.MARKET_CLOSED_1530 -> "03:30 PM"
        }

        _uiState.update { current ->
            current.copy(
                phase = newPhase,
                currentSimulatedTime = simulatedTime,
                isSquareOffAlertActive = newPhase == MarketPhase.MARKET_CLOSING_1500
            )
        }

        runFullPipeline(newPhase)
    }

    fun updateTotalCapital(capital: Double) {
        _uiState.update { current ->
            val updatedConfig = current.riskConfig.copy(totalCapital = capital)
            // Recalculate allowed qty for active signals
            val updatedSignals = current.activeSignals.map { signal ->
                val newAllowedQty = kotlin.math.max(1, (updatedConfig.riskPerTrade / signal.riskPerShare).toInt())
                signal.copy(
                    allowedQuantity = newAllowedQty,
                    riskPerTradeAmount = updatedConfig.riskPerTrade
                )
            }
            current.copy(
                riskConfig = updatedConfig,
                activeSignals = updatedSignals
            )
        }
    }

    fun toggleLiveSimulation() {
        val willRun = !isLiveSimulating.value
        isLiveSimulating.value = willRun

        if (willRun) {
            startLiveMarketSimulation()
        } else {
            simulationJob?.cancel()
            simulationJob = null
        }
    }

    private fun startLiveMarketSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (isLiveSimulating.value) {
                delay(2000)
                simulateMarketTick()
            }
        }
    }

    private fun simulateMarketTick() {
        _uiState.update { current ->
            // Fluctuate LTP and 5-min close slightly for monitored stocks
            val updatedStocks = current.top4MonitoredStocks.map { stock ->
                val delta = (Random.nextDouble(-0.4, 0.6))
                val newLtp = String.format("%.2f", stock.ltp + delta).toDouble()
                val new5MinClose = String.format("%.2f", stock.close5Min + (delta * 0.8)).toDouble()
                val newVWAP = String.format("%.2f", stock.currentVWAP + (delta * 0.2)).toDouble()

                val evaluated = stock.copy(
                    ltp = newLtp,
                    close5Min = new5MinClose,
                    currentVWAP = newVWAP
                )
                IntradayTradingAlgorithm.evaluateCandleMatrix(evaluated)
            }

            // Check triggers if in scanning window (09:30 - 11:30 AM) and under 3 signals
            var newSignals = current.activeSignals.toMutableList()
            var signalCount = current.dailySignalCount
            var toastMsg: String? = null

            if (current.phase == MarketPhase.SCANNING_0930_1130 && signalCount < IntradayTradingAlgorithm.MAX_DAILY_SIGNALS && !current.riskConfig.isHardStopLocked) {
                for (st in updatedStocks) {
                    val alreadyTriggered = newSignals.any { it.symbol == st.symbol }
                    if (!alreadyTriggered && (st.isBuyTriggerMet || st.isShortTriggerMet)) {
                        val generatedSignal = IntradayTradingAlgorithm.checkAndGenerateSignal(
                            stock = st,
                            currentTime = current.currentSimulatedTime,
                            riskConfig = current.riskConfig,
                            existingSignalsCount = signalCount
                        )

                        if (generatedSignal != null) {
                            newSignals.add(0, generatedSignal)
                            signalCount++
                            toastMsg = "ALERT: ${generatedSignal.signalTitle} for ${generatedSignal.symbol} @ ₹${generatedSignal.entryPrice}"
                            break // One signal per tick
                        }
                    }
                }
            }

            // Update P&L and target/SL checks on running signals
            val refreshedSignals = newSignals.map { sig ->
                val matchingStock = updatedStocks.find { it.symbol == sig.symbol }
                if (matchingStock != null) {
                    val currentPrice = matchingStock.ltp
                    val pnlPerShare = if (sig.setupType == SignalType.BUY_LONG) {
                        currentPrice - sig.entryPrice
                    } else {
                        sig.entryPrice - currentPrice
                    }
                    val totalPnl = pnlPerShare * sig.allowedQuantity

                    val status = when {
                        sig.setupType == SignalType.BUY_LONG && currentPrice >= sig.targetPrice -> SignalStatus.TARGET_HIT
                        sig.setupType == SignalType.BUY_LONG && currentPrice <= sig.stopLoss -> SignalStatus.SL_HIT
                        sig.setupType == SignalType.SHORT_SELL && currentPrice <= sig.targetPrice -> SignalStatus.TARGET_HIT
                        sig.setupType == SignalType.SHORT_SELL && currentPrice >= sig.stopLoss -> SignalStatus.SL_HIT
                        else -> SignalStatus.ACTIVE
                    }

                    sig.copy(
                        currentPrice = currentPrice,
                        currentPnl = totalPnl,
                        status = status
                    )
                } else sig
            }

            val isLocked = signalCount >= IntradayTradingAlgorithm.MAX_DAILY_SIGNALS

            current.copy(
                top4MonitoredStocks = updatedStocks,
                activeSignals = refreshedSignals,
                dailySignalCount = signalCount,
                isScannerLocked = isLocked,
                latestNotificationToast = toastMsg
            )
        }
    }

    fun triggerSimulatedSignal(stockSymbol: String, type: SignalType) {
        _uiState.update { current ->
            if (current.dailySignalCount >= IntradayTradingAlgorithm.MAX_DAILY_SIGNALS) {
                return@update current.copy(
                    latestNotificationToast = "SCANNER LOCKED: Maximum 3 trading signals reached for today."
                )
            }

            val targetStock = current.top4MonitoredStocks.find { it.symbol == stockSymbol } ?: return@update current

            // Force trigger condition
            val triggeredStock = if (type == SignalType.BUY_LONG) {
                targetStock.copy(
                    close5Min = targetStock.high15Min + 2.50,
                    ltp = targetStock.high15Min + 3.00,
                    currentVWAP = targetStock.high15Min - 4.00,
                    isBuyTriggerMet = true,
                    isShortTriggerMet = false
                )
            } else {
                targetStock.copy(
                    close5Min = targetStock.low15Min - 2.50,
                    ltp = targetStock.low15Min - 3.00,
                    currentVWAP = targetStock.low15Min + 4.00,
                    isBuyTriggerMet = false,
                    isShortTriggerMet = true
                )
            }

            val signal = IntradayTradingAlgorithm.checkAndGenerateSignal(
                stock = triggeredStock,
                currentTime = current.currentSimulatedTime,
                riskConfig = current.riskConfig,
                existingSignalsCount = current.dailySignalCount
            )

            if (signal != null) {
                val updatedSignals = listOf(signal) + current.activeSignals.filter { it.symbol != stockSymbol }
                val updatedStocks = current.top4MonitoredStocks.map {
                    if (it.symbol == stockSymbol) triggeredStock else it
                }
                val newCount = current.dailySignalCount + 1
                val isLocked = newCount >= IntradayTradingAlgorithm.MAX_DAILY_SIGNALS

                current.copy(
                    top4MonitoredStocks = updatedStocks,
                    activeSignals = updatedSignals,
                    dailySignalCount = newCount,
                    isScannerLocked = isLocked,
                    latestNotificationToast = "${signal.signalTitle}: ${signal.symbol} Entry ₹${signal.entryPrice} | SL ₹${signal.stopLoss} | Target ₹${signal.targetPrice} | Qty: ${signal.allowedQuantity}"
                )
            } else current
        }
    }

    fun dismissSquareOffAlert() {
        _uiState.update { it.copy(isSquareOffAlertActive = false) }
    }

    fun clearNotificationToast() {
        _uiState.update { it.copy(latestNotificationToast = null) }
    }

    fun resetDailySession() {
        _uiState.value = createInitialState()
        runFullPipeline(MarketPhase.SCANNING_0930_1130)
    }

    private fun runFullPipeline(phase: MarketPhase) {
        _uiState.update { current ->
            val universe = repository.getInitialNiftyUniverse()
            val (processedUniverse, top4) = IntradayTradingAlgorithm.executePhase1PreMarketSelection(universe)
            val syncedTop4 = IntradayTradingAlgorithm.executePhase2SectorSync(current.niftyIndex, current.sectors, top4)
            val evaluatedTop4 = syncedTop4.map { IntradayTradingAlgorithm.evaluateCandleMatrix(it) }

            // Auto-populate active setup signals when in Phase 4
            val initialSignals = if (phase == MarketPhase.SCANNING_0930_1130 && current.activeSignals.isEmpty()) {
                val list = mutableListOf<TradeSignal>()
                for (st in evaluatedTop4) {
                    if (st.isBuyTriggerMet || st.isShortTriggerMet) {
                        val sig = IntradayTradingAlgorithm.checkAndGenerateSignal(
                            stock = st,
                            currentTime = "09:35 AM",
                            riskConfig = current.riskConfig,
                            existingSignalsCount = list.size
                        )
                        if (sig != null && list.size < IntradayTradingAlgorithm.MAX_DAILY_SIGNALS) {
                            list.add(sig)
                        }
                    }
                }
                list
            } else {
                current.activeSignals
            }

            current.copy(
                allStocks = processedUniverse,
                top4MonitoredStocks = evaluatedTop4,
                activeSignals = initialSignals,
                dailySignalCount = initialSignals.size,
                isScannerLocked = initialSignals.size >= IntradayTradingAlgorithm.MAX_DAILY_SIGNALS
            )
        }
    }

    /**
     * Generates Structured JSON output for API integrations and trading bot automation.
     */
    fun exportStructuredJson(): String {
        val state = _uiState.value
        val sb = java.lang.StringBuilder()
        sb.append("{\n")
        sb.append("  \"strategy\": \"15-Minute High/Low + VWAP\",\n")
        sb.append("  \"timestamp\": \"${state.currentSimulatedTime}\",\n")
        sb.append("  \"phase\": \"${state.phase.name}\",\n")
        sb.append("  \"nifty_50_index\": {\n")
        sb.append("    \"value\": ${state.niftyIndex.value},\n")
        sb.append("    \"change_percent\": ${state.niftyIndex.changePercent},\n")
        sb.append("    \"trend\": \"${state.niftyIndex.trend}\"\n")
        sb.append("  },\n")
        sb.append("  \"sector_synchronization\": [\n")
        state.sectors.take(3).forEachIndexed { index, s ->
            sb.append("    {\"sector\": \"${s.sectorName}\", \"change_percent\": ${s.changePercent}, \"top_gainer\": ${s.isTopGaining}, \"top_loser\": ${s.isTopLosing}}${if (index < 2) "," else ""}\n")
        }
        sb.append("  ],\n")
        sb.append("  \"phase_1_monitored_stocks\": [\n")
        state.top4MonitoredStocks.forEachIndexed { index, st ->
            sb.append("    {\n")
            sb.append("      \"symbol\": \"${st.symbol}\",\n")
            sb.append("      \"name\": \"${st.name}\",\n")
            sb.append("      \"sector\": \"${st.sector}\",\n")
            sb.append("      \"gap_percent\": ${String.format("%.2f", st.gapPercent)},\n")
            sb.append("      \"trading_zone\": \"${st.tradingZone.name}\",\n")
            sb.append("      \"15_min_high\": ${st.high15Min},\n")
            sb.append("      \"15_min_low\": ${st.low15Min},\n")
            sb.append("      \"ltp\": ${st.ltp},\n")
            sb.append("      \"5_min_close\": ${st.close5Min},\n")
            sb.append("      \"current_vwap\": ${st.currentVWAP}\n")
            sb.append("    }${if (index < state.top4MonitoredStocks.size - 1) "," else ""}\n")
        }
        sb.append("  ],\n")
        sb.append("  \"active_signals\": [\n")
        state.activeSignals.forEachIndexed { index, sig ->
            sb.append("    {\n")
            sb.append("      \"signal_id\": \"${sig.id}\",\n")
            sb.append("      \"symbol\": \"${sig.symbol}\",\n")
            sb.append("      \"alert_title\": \"${sig.signalTitle}\",\n")
            sb.append("      \"setup\": \"${sig.setupType.name}\",\n")
            sb.append("      \"entry_price\": ${sig.entryPrice},\n")
            sb.append("      \"stop_loss\": ${sig.stopLoss},\n")
            sb.append("      \"target_1_2_rr\": ${sig.targetPrice},\n")
            sb.append("      \"allowed_quantity\": ${sig.allowedQuantity},\n")
            sb.append("      \"risk_per_trade\": ${sig.riskPerTradeAmount},\n")
            sb.append("      \"status\": \"${sig.status.name}\"\n")
            sb.append("    }${if (index < state.activeSignals.size - 1) "," else ""}\n")
        }
        sb.append("  ],\n")
        sb.append("  \"risk_constraints\": {\n")
        sb.append("    \"total_capital\": ${state.riskConfig.totalCapital},\n")
        sb.append("    \"risk_per_trade_1_percent\": ${state.riskConfig.riskPerTrade},\n")
        sb.append("    \"max_daily_signals\": ${state.riskConfig.maxDailySignals},\n")
        sb.append("    \"signals_executed_today\": ${state.dailySignalCount},\n")
        sb.append("    \"scanner_locked\": ${state.isScannerLocked}\n")
        sb.append("  }\n")
        sb.append("}")
        return sb.toString()
    }
}
