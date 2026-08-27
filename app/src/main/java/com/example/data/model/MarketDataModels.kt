package com.example.data.model

enum class MarketPhase(val label: String, val timeRange: String, val description: String) {
    PRE_MARKET_0900(
        label = "Phase 1: Pre-Market",
        timeRange = "09:00 AM - 09:08 AM",
        description = "Screen Nifty 50 for Gap-Up (1.5%-2.5%) & Gap-Down (-2.5%--1.5%) + 500k Volume"
    ),
    OPEN_0915(
        label = "Phase 2: Sector Sync",
        timeRange = "09:15 AM",
        description = "Align Nifty Trend with Top Gaining/Losing Sector to establish BUY/SHORT Zones"
    ),
    CANDLE_LOCK_0930(
        label = "Phase 3: 15M Lock",
        timeRange = "09:15 AM - 09:30 AM",
        description = "Lock 15-Min High/Low thresholds & begin live 5-Min Close + VWAP feed tracking"
    ),
    SCANNING_0930_1130(
        label = "Phase 4: Signal Engine",
        timeRange = "09:30 AM - 11:30 AM",
        description = "Continuously scan 4 stocks for Breakout + VWAP confirmation. Max 3 signals/day"
    ),
    MARKET_CLOSING_1500(
        label = "Phase 5: Square-Off Alert",
        timeRange = "03:00 PM - 03:15 PM",
        description = "System hard prompt to square off all intraday positions before 03:15 PM"
    ),
    MARKET_CLOSED_1530(
        label = "Market Closed",
        timeRange = "03:30 PM",
        description = "Trading session complete. End-of-day analytics & automated execution reports"
    )
}

enum class GapCategory {
    BULLISH_GAP_UP,   // +1.5% <= Gap <= +2.5%
    BEARISH_GAP_DOWN, // -2.5% <= Gap <= -1.5%
    NEUTRAL
}

enum class TradingZone(val title: String, val badgeColorHex: Long) {
    BUY_TRADING_ZONE("BUY TRADING ZONE", 0xFF00E676),
    SHORT_TRADING_ZONE("SHORT TRADING ZONE", 0xFFFF3D57),
    SECONDARY_WATCHLIST("SECONDARY WATCHLIST", 0xFFFFB300),
    NONE("NOT SELECTED", 0xFF8E9BAE)
}

enum class SignalType(val title: String, val badgeText: String) {
    BUY_LONG("🚀 BUY ALERT", "LONG ENTRY"),
    SHORT_SELL("⚠️ SHORT SELL ALERT", "SHORT ENTRY")
}

enum class SignalStatus(val label: String) {
    TRIGGERED("TRIGGERED"),
    ACTIVE("RUNNING"),
    TARGET_HIT("TARGET REACHED (1:2)"),
    SL_HIT("STOP LOSS HIT"),
    SQUARED_OFF("SQUARED OFF (03:00 PM)")
}

data class CandleData(
    val time: String,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long,
    val vwap: Double
)

data class Stock(
    val symbol: String,
    val name: String,
    val sector: String,
    val prevClose: Double,
    val openPrice: Double,
    val avgDailyVolume20D: Long,
    val gapPercent: Double,
    val isLiquidityPassed: Boolean,
    val gapCategory: GapCategory,
    val isTopMonitored: Boolean = false,
    val isBullishSelection: Boolean = false,
    val isBearishSelection: Boolean = false,
    val tradingZone: TradingZone = TradingZone.NONE,
    val high15Min: Double = 0.0,
    val low15Min: Double = 0.0,
    val ltp: Double = 0.0,
    val close5Min: Double = 0.0,
    val currentVWAP: Double = 0.0,
    val supportLevel: Double = 0.0,
    val resistanceLevel: Double = 0.0,
    val currentVolume: Long = 0L,
    val candles5Min: List<CandleData> = emptyList(),
    val isBuyTriggerMet: Boolean = false,
    val isShortTriggerMet: Boolean = false
) {
    val priceChange: Double
        get() = ltp - prevClose

    val changePercent: Double
        get() = if (prevClose > 0) ((ltp - prevClose) / prevClose) * 100 else 0.0
}

data class SectorPerformance(
    val sectorName: String,
    val changePercent: Double,
    val isTopGaining: Boolean = false,
    val isTopLosing: Boolean = false,
    val stockCount: Int = 0
)

data class NiftyIndex(
    val value: Double,
    val prevClose: Double,
    val change: Double,
    val changePercent: Double,
    val trend: String // "POSITIVE" or "NEGATIVE"
) {
    val isPositive: Boolean
        get() = changePercent > 0.0
}

data class TradeSignal(
    val id: String,
    val symbol: String,
    val stockName: String,
    val setupType: SignalType,
    val signalTitle: String,
    val triggerTime: String,
    val entryPrice: Double,
    val stopLoss: Double,
    val targetPrice: Double, // 1:2 RR
    val riskPerShare: Double,
    val allowedQuantity: Int,
    val riskPerTradeAmount: Double, // Capital * 0.01
    val status: SignalStatus = SignalStatus.TRIGGERED,
    val currentPrice: Double = entryPrice,
    val currentPnl: Double = 0.0,
    val exitPrice: Double? = null,
    val exitTime: String? = null,
    val rationale: String = ""
)

data class RiskManagementConfig(
    val totalCapital: Double = 500000.0, // ₹5,00,000 default
    val riskPercentage: Double = 0.01,   // 1% rule
    val maxDailySignals: Int = 3,        // Hard stop lock at 3 signals
    val isHardStopLocked: Boolean = false
) {
    val riskPerTrade: Double
        get() = totalCapital * riskPercentage
}

data class AlgorithmEngineState(
    val currentSimulatedTime: String = "09:35 AM",
    val phase: MarketPhase = MarketPhase.SCANNING_0930_1130,
    val niftyIndex: NiftyIndex,
    val sectors: List<SectorPerformance>,
    val allStocks: List<Stock>,
    val top4MonitoredStocks: List<Stock>,
    val activeSignals: List<TradeSignal>,
    val signalHistory: List<TradeSignal>,
    val riskConfig: RiskManagementConfig,
    val isScannerLocked: Boolean = false,
    val dailySignalCount: Int = 0,
    val isSquareOffAlertActive: Boolean = false,
    val latestNotificationToast: String? = null
)
