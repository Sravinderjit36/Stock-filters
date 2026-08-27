package com.example.domain.algo

import com.example.data.model.GapCategory
import com.example.data.model.NiftyIndex
import com.example.data.model.RiskManagementConfig
import com.example.data.model.SectorPerformance
import com.example.data.model.SignalStatus
import com.example.data.model.SignalType
import com.example.data.model.Stock
import com.example.data.model.TradeSignal
import com.example.data.model.TradingZone
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object IntradayTradingAlgorithm {

    const val MIN_LIQUIDITY_VOLUME = 500_000L
    const val BULLISH_GAP_MIN = 1.5
    const val BULLISH_GAP_MAX = 2.5
    const val BEARISH_GAP_MIN = -2.5
    const val BEARISH_GAP_MAX = -1.5
    const val MAX_DAILY_SIGNALS = 3

    /**
     * PHASE 1: PRE-MARKET STOCK SELECTION (09:00 AM - 09:08 AM)
     * Filters the 50-stock universe by strict gap percentage and liquidity,
     * returning exactly Top 2 Gap-Up and Top 2 Gap-Down stocks.
     */
    fun executePhase1PreMarketSelection(universe: List<Stock>): Pair<List<Stock>, List<Stock>> {
        // Calculate gap category and liquidity pass for all stocks
        val processedUniverse = universe.map { stock ->
            val gap = if (stock.prevClose > 0) {
                ((stock.openPrice - stock.prevClose) / stock.prevClose) * 100.0
            } else 0.0

            val liquidityPass = stock.avgDailyVolume20D >= MIN_LIQUIDITY_VOLUME

            val category = when {
                gap in BULLISH_GAP_MIN..BULLISH_GAP_MAX -> GapCategory.BULLISH_GAP_UP
                gap in BEARISH_GAP_MIN..BEARISH_GAP_MAX -> GapCategory.BEARISH_GAP_DOWN
                else -> GapCategory.NEUTRAL
            }

            stock.copy(
                gapPercent = gap,
                isLiquidityPassed = liquidityPass,
                gapCategory = category
            )
        }

        // Filter Bullish Watchlist: 1.5% <= Gap <= 2.5% AND Volume >= 500,000
        val bullishCandidates = processedUniverse
            .filter { it.isLiquidityPassed && it.gapCategory == GapCategory.BULLISH_GAP_UP }
            .sortedByDescending { it.gapPercent } // Strongest gap-ups first
            .take(2)
            .map { it.copy(isTopMonitored = true, isBullishSelection = true) }

        // Filter Bearish Watchlist: -2.5% <= Gap <= -1.5% AND Volume >= 500,000
        val bearishCandidates = processedUniverse
            .filter { it.isLiquidityPassed && it.gapCategory == GapCategory.BEARISH_GAP_DOWN }
            .sortedBy { it.gapPercent } // Weakest gap-downs first (most negative)
            .take(2)
            .map { it.copy(isTopMonitored = true, isBearishSelection = true) }

        return Pair(processedUniverse, bullishCandidates + bearishCandidates)
    }

    /**
     * PHASE 2: SECTOR TREND SYNCHRONIZATION (09:15 AM)
     * Evaluates Nifty 50 open trend and prioritizes stocks aligning with Top Gaining/Losing Sector.
     */
    fun executePhase2SectorSync(
        niftyIndex: NiftyIndex,
        sectors: List<SectorPerformance>,
        monitoredStocks: List<Stock>
    ): List<Stock> {
        val topGainingSector = sectors.maxByOrNull { it.changePercent }?.sectorName ?: ""
        val topLosingSector = sectors.minByOrNull { it.changePercent }?.sectorName ?: ""

        val isNiftyPositive = niftyIndex.changePercent > 0.0

        return monitoredStocks.map { stock ->
            val zone = when {
                isNiftyPositive && stock.isBullishSelection -> {
                    if (stock.sector.equals(topGainingSector, ignoreCase = true)) {
                        TradingZone.BUY_TRADING_ZONE
                    } else {
                        TradingZone.SECONDARY_WATCHLIST
                    }
                }
                !isNiftyPositive && stock.isBearishSelection -> {
                    if (stock.sector.equals(topLosingSector, ignoreCase = true)) {
                        TradingZone.SHORT_TRADING_ZONE
                    } else {
                        TradingZone.SECONDARY_WATCHLIST
                    }
                }
                stock.isBullishSelection -> TradingZone.SECONDARY_WATCHLIST
                stock.isBearishSelection -> TradingZone.SECONDARY_WATCHLIST
                else -> TradingZone.NONE
            }
            stock.copy(tradingZone = zone)
        }
    }

    /**
     * PHASE 3: CANDLE MATRIX & VARIABLES (09:15 AM - 09:30 AM)
     * Verifies trigger conditions based on locked 15m High/Low and live 5m Close & VWAP.
     */
    fun evaluateCandleMatrix(stock: Stock): Stock {
        val isBuyTrigger = (stock.close5Min > stock.high15Min) && (stock.close5Min > stock.currentVWAP)
        val isShortTrigger = (stock.close5Min < stock.low15Min) && (stock.close5Min < stock.currentVWAP)

        return stock.copy(
            isBuyTriggerMet = isBuyTrigger,
            isShortTriggerMet = isShortTrigger
        )
    }

    /**
     * PHASE 4 & PHASE 5: SIGNAL TRIGGER & RISK-MANAGED POSITION SIZING
     */
    fun checkAndGenerateSignal(
        stock: Stock,
        currentTime: String,
        riskConfig: RiskManagementConfig,
        existingSignalsCount: Int
    ): TradeSignal? {
        // Hard Stop Lock: Max 3 daily signals allowed
        if (existingSignalsCount >= MAX_DAILY_SIGNALS || riskConfig.isHardStopLocked) {
            return null
        }

        // Setup A: BUY
        if (stock.isBuyTriggerMet) {
            val entryPrice = stock.ltp
            // SL: Current VWAP or nearest Support Level (whichever is closer below entry)
            val vwap = stock.currentVWAP
            val support = stock.supportLevel

            val validSlOptions = listOf(vwap, support).filter { it < entryPrice }
            val stopLoss = if (validSlOptions.isNotEmpty()) {
                validSlOptions.maxOrNull() ?: (entryPrice * 0.99) // Closer below entry is the max of sl values
            } else {
                min(vwap, entryPrice * 0.99)
            }

            val riskPerShare = abs(entryPrice - stopLoss)
            if (riskPerShare <= 0.05) return null

            // 1:2 Risk-Reward Target: Entry + 2 * (Entry - StopLoss)
            val targetPrice = entryPrice + (2.0 * (entryPrice - stopLoss))

            // Phase 5 Position Size Calculation
            val riskPerTradeAmount = riskConfig.riskPerTrade
            val allowedQty = max(1, (riskPerTradeAmount / riskPerShare).toInt())

            return TradeSignal(
                id = "SIG-BUY-${stock.symbol}-${System.currentTimeMillis() % 10000}",
                symbol = stock.symbol,
                stockName = stock.name,
                setupType = SignalType.BUY_LONG,
                signalTitle = "🚀 BUY ALERT",
                triggerTime = currentTime,
                entryPrice = entryPrice,
                stopLoss = stopLoss,
                targetPrice = targetPrice,
                riskPerShare = riskPerShare,
                allowedQuantity = allowedQty,
                riskPerTradeAmount = riskPerTradeAmount,
                status = SignalStatus.TRIGGERED,
                currentPrice = entryPrice,
                currentPnl = 0.0,
                rationale = "5-Min Close (${formatPrice(stock.close5Min)}) broke 15-Min High (${formatPrice(stock.high15Min)}) & > VWAP (${formatPrice(stock.currentVWAP)})"
            )
        }

        // Setup B: SHORT
        if (stock.isShortTriggerMet) {
            val entryPrice = stock.ltp
            // SL: Current VWAP or nearest Resistance Level (whichever is closer above entry)
            val vwap = stock.currentVWAP
            val resistance = stock.resistanceLevel

            val validSlOptions = listOf(vwap, resistance).filter { it > entryPrice }
            val stopLoss = if (validSlOptions.isNotEmpty()) {
                validSlOptions.minOrNull() ?: (entryPrice * 1.01) // Closer above entry is the min of sl values
            } else {
                max(vwap, entryPrice * 1.01)
            }

            val riskPerShare = abs(stopLoss - entryPrice)
            if (riskPerShare <= 0.05) return null

            // 1:2 Risk-Reward Target: Entry - 2 * (StopLoss - Entry)
            val targetPrice = entryPrice - (2.0 * (stopLoss - entryPrice))

            // Phase 5 Position Size Calculation
            val riskPerTradeAmount = riskConfig.riskPerTrade
            val allowedQty = max(1, (riskPerTradeAmount / riskPerShare).toInt())

            return TradeSignal(
                id = "SIG-SHORT-${stock.symbol}-${System.currentTimeMillis() % 10000}",
                symbol = stock.symbol,
                stockName = stock.name,
                setupType = SignalType.SHORT_SELL,
                signalTitle = "⚠️ SHORT SELL ALERT",
                triggerTime = currentTime,
                entryPrice = entryPrice,
                stopLoss = stopLoss,
                targetPrice = targetPrice,
                riskPerShare = riskPerShare,
                allowedQuantity = allowedQty,
                riskPerTradeAmount = riskPerTradeAmount,
                status = SignalStatus.TRIGGERED,
                currentPrice = entryPrice,
                currentPnl = 0.0,
                rationale = "5-Min Close (${formatPrice(stock.close5Min)}) broke 15-Min Low (${formatPrice(stock.low15Min)}) & < VWAP (${formatPrice(stock.currentVWAP)})"
            )
        }

        return null
    }

    private fun formatPrice(v: Double): String = String.format("%.2f", v)
}
