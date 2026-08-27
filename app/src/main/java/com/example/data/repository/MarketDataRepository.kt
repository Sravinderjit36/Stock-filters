package com.example.data.repository

import com.example.data.model.CandleData
import com.example.data.model.GapCategory
import com.example.data.model.MarketPhase
import com.example.data.model.NiftyIndex
import com.example.data.model.SectorPerformance
import com.example.data.model.Stock
import com.example.domain.algo.IntradayTradingAlgorithm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class MarketDataRepository {

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .build()

    // Nifty 50 Universe Initial Dataset
    fun getInitialNiftyUniverse(): List<Stock> {
        val rawStocks = listOf(
            // Top Bullish Candidates (Gap Up 1.5% - 2.5%, Volume > 500,000)
            Stock(
                symbol = "INFY",
                name = "Infosys Ltd.",
                sector = "Information Tech",
                prevClose = 1820.00,
                openPrice = 1860.00, // +2.20% Gap Up
                avgDailyVolume20D = 6_450_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 1868.50,
                low15Min = 1856.00,
                ltp = 1872.00,
                close5Min = 1871.50,
                currentVWAP = 1863.20,
                supportLevel = 1858.00,
                resistanceLevel = 1885.00
            ),
            Stock(
                symbol = "TCS",
                name = "Tata Consultancy Services",
                sector = "Information Tech",
                prevClose = 4120.00,
                openPrice = 4200.00, // +1.94% Gap Up
                avgDailyVolume20D = 2_150_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 4215.00,
                low15Min = 4192.00,
                ltp = 4224.50,
                close5Min = 4222.00,
                currentVWAP = 4206.00,
                supportLevel = 4195.00,
                resistanceLevel = 4250.00
            ),
            Stock(
                symbol = "HDFCBANK",
                name = "HDFC Bank Ltd.",
                sector = "Banking",
                prevClose = 1640.00,
                openPrice = 1668.00, // +1.71% Gap Up
                avgDailyVolume20D = 14_200_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 1674.00,
                low15Min = 1662.00,
                ltp = 1671.00,
                close5Min = 1670.00,
                currentVWAP = 1667.50,
                supportLevel = 1660.00,
                resistanceLevel = 1685.00
            ),
            // Top Bearish Candidates (Gap Down -2.5% to -1.5%, Volume > 500,000)
            Stock(
                symbol = "TATASTEEL",
                name = "Tata Steel Ltd.",
                sector = "Metals",
                prevClose = 156.00,
                openPrice = 152.50, // -2.24% Gap Down
                avgDailyVolume20D = 38_500_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 153.40,
                low15Min = 151.80,
                ltp = 151.10,
                close5Min = 151.30,
                currentVWAP = 152.20,
                supportLevel = 148.00,
                resistanceLevel = 153.00
            ),
            Stock(
                symbol = "JSWSTEEL",
                name = "JSW Steel Ltd.",
                sector = "Metals",
                prevClose = 940.00,
                openPrice = 922.00, // -1.91% Gap Down
                avgDailyVolume20D = 4_800_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 926.00,
                low15Min = 918.00,
                ltp = 914.50,
                close5Min = 915.00,
                currentVWAP = 921.00,
                supportLevel = 900.00,
                resistanceLevel = 924.00
            ),
            Stock(
                symbol = "HINDALCO",
                name = "Hindalco Industries",
                sector = "Metals",
                prevClose = 680.00,
                openPrice = 669.00, // -1.62% Gap Down
                avgDailyVolume20D = 7_200_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 672.00,
                low15Min = 664.00,
                ltp = 665.00,
                close5Min = 666.00,
                currentVWAP = 668.50,
                supportLevel = 655.00,
                resistanceLevel = 673.00
            ),
            // Low Liquidity Candidate (Gap in range but Volume < 500k -> should be filtered out)
            Stock(
                symbol = "SHREECEM",
                name = "Shree Cement Ltd.",
                sector = "Cement",
                prevClose = 26500.00,
                openPrice = 27050.00, // +2.07% Gap Up
                avgDailyVolume20D = 85_000L, // Low volume < 500k
                gapPercent = 0.0,
                isLiquidityPassed = false,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 27100.00,
                low15Min = 26900.00,
                ltp = 27000.00,
                close5Min = 26980.00,
                currentVWAP = 27010.00,
                supportLevel = 26800.00,
                resistanceLevel = 27300.00
            ),
            // Other Nifty 50 Universe Stocks
            Stock(
                symbol = "RELIANCE",
                name = "Reliance Industries",
                sector = "Energy",
                prevClose = 2980.00,
                openPrice = 3000.00, // +0.67%
                avgDailyVolume20D = 9_500_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 3012.00,
                low15Min = 2995.00,
                ltp = 3008.00,
                close5Min = 3006.00,
                currentVWAP = 3004.00,
                supportLevel = 2980.00,
                resistanceLevel = 3030.00
            ),
            Stock(
                symbol = "ICICIBANK",
                name = "ICICI Bank Ltd.",
                sector = "Banking",
                prevClose = 1240.00,
                openPrice = 1251.00, // +0.88%
                avgDailyVolume20D = 16_100_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 1256.00,
                low15Min = 1247.00,
                ltp = 1253.00,
                close5Min = 1252.50,
                currentVWAP = 1251.00,
                supportLevel = 1242.00,
                resistanceLevel = 1262.00
            ),
            Stock(
                symbol = "SBIN",
                name = "State Bank of India",
                sector = "Banking",
                prevClose = 810.00,
                openPrice = 815.00,
                avgDailyVolume20D = 22_000_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 819.00,
                low15Min = 812.00,
                ltp = 817.00,
                close5Min = 816.50,
                currentVWAP = 815.20,
                supportLevel = 808.00,
                resistanceLevel = 824.00
            ),
            Stock(
                symbol = "BHARTIARTL",
                name = "Bharti Airtel Ltd.",
                sector = "Telecom",
                prevClose = 1520.00,
                openPrice = 1528.00,
                avgDailyVolume20D = 8_900_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 1535.00,
                low15Min = 1522.00,
                ltp = 1531.00,
                close5Min = 1530.00,
                currentVWAP = 1527.50,
                supportLevel = 1515.00,
                resistanceLevel = 1545.00
            ),
            Stock(
                symbol = "LT",
                name = "Larsen & Toubro Ltd.",
                sector = "Infrastructure",
                prevClose = 3680.00,
                openPrice = 3705.00,
                avgDailyVolume20D = 3_100_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 3720.00,
                low15Min = 3690.00,
                ltp = 3712.00,
                close5Min = 3710.00,
                currentVWAP = 3704.00,
                supportLevel = 3670.00,
                resistanceLevel = 3740.00
            ),
            Stock(
                symbol = "ITC",
                name = "ITC Limited",
                sector = "FMCG",
                prevClose = 485.00,
                openPrice = 486.50,
                avgDailyVolume20D = 18_400_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 489.00,
                low15Min = 484.50,
                ltp = 487.20,
                close5Min = 486.80,
                currentVWAP = 486.10,
                supportLevel = 482.00,
                resistanceLevel = 492.00
            ),
            Stock(
                symbol = "TATAMOTORS",
                name = "Tata Motors Ltd.",
                sector = "Automobile",
                prevClose = 1040.00,
                openPrice = 1048.00,
                avgDailyVolume20D = 11_300_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 1056.00,
                low15Min = 1042.00,
                ltp = 1052.00,
                close5Min = 1051.00,
                currentVWAP = 1047.80,
                supportLevel = 1035.00,
                resistanceLevel = 1065.00
            ),
            Stock(
                symbol = "MARUTI",
                name = "Maruti Suzuki India",
                sector = "Automobile",
                prevClose = 12450.00,
                openPrice = 12520.00,
                avgDailyVolume20D = 950_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 12580.00,
                low15Min = 12480.00,
                ltp = 12540.00,
                close5Min = 12530.00,
                currentVWAP = 12515.00,
                supportLevel = 12400.00,
                resistanceLevel = 12680.00
            ),
            Stock(
                symbol = "SUNPHARMA",
                name = "Sun Pharma Industries",
                sector = "Pharma",
                prevClose = 1710.00,
                openPrice = 1700.00,
                avgDailyVolume20D = 3_400_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 1715.00,
                low15Min = 1692.00,
                ltp = 1698.00,
                close5Min = 1697.00,
                currentVWAP = 1702.00,
                supportLevel = 1685.00,
                resistanceLevel = 1720.00
            ),
            Stock(
                symbol = "BAJFINANCE",
                name = "Bajaj Finance Ltd.",
                sector = "Financial Services",
                prevClose = 7280.00,
                openPrice = 7340.00,
                avgDailyVolume20D = 1_850_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 7390.00,
                low15Min = 7310.00,
                ltp = 7365.00,
                close5Min = 7360.00,
                currentVWAP = 7345.00,
                supportLevel = 7250.00,
                resistanceLevel = 7450.00
            ),
            Stock(
                symbol = "ADANIENT",
                name = "Adani Enterprises",
                sector = "Metals & Mining",
                prevClose = 3120.00,
                openPrice = 3100.00,
                avgDailyVolume20D = 2_700_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 3135.00,
                low15Min = 3080.00,
                ltp = 3095.00,
                close5Min = 3090.00,
                currentVWAP = 3105.00,
                supportLevel = 3050.00,
                resistanceLevel = 3160.00
            ),
            Stock(
                symbol = "NTPC",
                name = "NTPC Limited",
                sector = "Energy",
                prevClose = 395.00,
                openPrice = 397.00,
                avgDailyVolume20D = 16_000_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 400.50,
                low15Min = 394.00,
                ltp = 398.50,
                close5Min = 398.00,
                currentVWAP = 396.80,
                supportLevel = 392.00,
                resistanceLevel = 404.00
            ),
            Stock(
                symbol = "KOTAKBANK",
                name = "Kotak Mahindra Bank",
                sector = "Banking",
                prevClose = 1780.00,
                openPrice = 1792.00,
                avgDailyVolume20D = 5_100_000L,
                gapPercent = 0.0,
                isLiquidityPassed = true,
                gapCategory = GapCategory.NEUTRAL,
                high15Min = 1802.00,
                low15Min = 1785.00,
                ltp = 1796.00,
                close5Min = 1795.00,
                currentVWAP = 1791.50,
                supportLevel = 1775.00,
                resistanceLevel = 1815.00
            )
        )

        // Generate realistic 5-min candles for each stock
        return rawStocks.map { stock ->
            stock.copy(candles5Min = generate5MinCandles(stock))
        }
    }

    fun getSectorsPerformance(): List<SectorPerformance> {
        return listOf(
            SectorPerformance("Information Tech", +2.15, isTopGaining = true, stockCount = 5),
            SectorPerformance("Banking", +0.95, isTopGaining = false, stockCount = 6),
            SectorPerformance("Automobile", +0.72, isTopGaining = false, stockCount = 6),
            SectorPerformance("Energy", +0.48, isTopGaining = false, stockCount = 4),
            SectorPerformance("Financial Services", +0.35, isTopGaining = false, stockCount = 4),
            SectorPerformance("FMCG", +0.18, isTopGaining = false, stockCount = 4),
            SectorPerformance("Pharma", -0.42, isTopGaining = false, stockCount = 4),
            SectorPerformance("Infrastructure", -0.65, isTopGaining = false, stockCount = 3),
            SectorPerformance("Metals", -2.18, isTopLosing = true, stockCount = 4)
        )
    }

    fun getNifty50Index(): NiftyIndex {
        return NiftyIndex(
            value = 24825.40,
            prevClose = 24680.00,
            change = +145.40,
            changePercent = +0.59,
            trend = "POSITIVE"
        )
    }

    private fun generate5MinCandles(stock: Stock): List<CandleData> {
        val base = stock.openPrice
        val candles = mutableListOf<CandleData>()
        val times = listOf(
            "09:15-09:20", "09:20-09:25", "09:25-09:30",
            "09:30-09:35", "09:35-09:40", "09:40-09:45"
        )

        var currentPrice = base
        var runningVolume = 0L
        var runningPriceVolume = 0.0

        for (t in times) {
            val stepVol = (stock.avgDailyVolume20D / 75) + Random.nextLong(10_000, 50_000)
            val isBullish = stock.openPrice >= stock.prevClose
            val delta = if (isBullish) Random.nextDouble(1.0, 5.0) else Random.nextDouble(-5.0, -1.0)
            val open = currentPrice
            val close = open + delta
            val high = maxOf(open, close) + Random.nextDouble(0.5, 3.0)
            val low = minOf(open, close) - Random.nextDouble(0.5, 3.0)

            runningVolume += stepVol
            val typicalPrice = (high + low + close) / 3.0
            runningPriceVolume += (typicalPrice * stepVol)
            val vwap = runningPriceVolume / runningVolume

            candles.add(
                CandleData(
                    time = t,
                    open = open,
                    high = high,
                    low = low,
                    close = close,
                    volume = stepVol,
                    vwap = vwap
                )
            )
            currentPrice = close
        }
        return candles
    }

    /**
     * Attempts to fetch live market quote from public market API endpoints (e.g. Yahoo Finance public chart API)
     * For NSE tickers, symbol format is e.g. "INFY.NS", "TCS.NS", "^NSEI".
     * If network is unreachable or market is closed, gracefully returns calculated live state.
     */
    suspend fun fetchLiveQuoteForSymbol(symbol: String, currentLtp: Double): Double = withContext(Dispatchers.IO) {
        val nseSymbol = if (symbol.startsWith("^")) symbol else "$symbol.NS"
        val url = "https://query1.finance.yahoo.com/v8/finance/chart/$nseSymbol?interval=5m&range=1d"
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: return@withContext currentLtp
                    val json = JSONObject(bodyString)
                    val chart = json.optJSONObject("chart")
                    val result = chart?.optJSONArray("result")?.optJSONObject(0)
                    val meta = result?.optJSONObject("meta")
                    val regularMarketPrice = meta?.optDouble("regularMarketPrice", Double.NaN)
                    if (regularMarketPrice != null && !regularMarketPrice.isNaN() && regularMarketPrice > 0) {
                        return@withContext regularMarketPrice
                    }
                }
            }
        } catch (_: Exception) {
            // Fallback gracefully without crashing
        }
        return@withContext currentLtp
    }

    /**
     * Fetches live Nifty 50 Index value
     */
    suspend fun fetchLiveNifty50(currentIndex: NiftyIndex): NiftyIndex = withContext(Dispatchers.IO) {
        try {
            val url = "https://query1.finance.yahoo.com/v8/finance/chart/%5ENSEI?interval=5m&range=1d"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: return@withContext currentIndex
                    val json = JSONObject(bodyString)
                    val chart = json.optJSONObject("chart")
                    val result = chart?.optJSONArray("result")?.optJSONObject(0)
                    val meta = result?.optJSONObject("meta")
                    val price = meta?.optDouble("regularMarketPrice", Double.NaN)
                    val prevClose = meta?.optDouble("chartPreviousClose", currentIndex.prevClose) ?: currentIndex.prevClose
                    if (price != null && !price.isNaN() && price > 0) {
                        val change = price - prevClose
                        val changePercent = (change / prevClose) * 100.0
                        return@withContext NiftyIndex(
                            value = price,
                            prevClose = prevClose,
                            change = change,
                            changePercent = changePercent,
                            trend = if (changePercent >= 0) "POSITIVE" else "NEGATIVE"
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Keep current on network error
        }
        return@withContext currentIndex
    }
}
