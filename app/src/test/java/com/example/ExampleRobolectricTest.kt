package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.MarketPhase
import com.example.data.model.NiftyIndex
import com.example.data.model.RiskManagementConfig
import com.example.data.model.SectorPerformance
import com.example.data.model.SignalType
import com.example.data.model.Stock
import com.example.data.repository.MarketDataRepository
import com.example.domain.algo.IntradayTradingAlgorithm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app_name string resource`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("15M VWAP Algo", appName)
    }

    @Test
    fun `test phase 1 pre market stock selection filter`() {
        val repo = MarketDataRepository()
        val universe = repo.getInitialNiftyUniverse()
        val (processed, top4) = IntradayTradingAlgorithm.executePhase1PreMarketSelection(universe)

        // Must output exactly Top 2 Gap-Up and Top 2 Gap-Down = 4 monitored stocks
        assertEquals(4, top4.size)
        val bullishCount = top4.count { it.isBullishSelection }
        val bearishCount = top4.count { it.isBearishSelection }
        assertEquals(2, bullishCount)
        assertEquals(2, bearishCount)

        // Liquidity requirement: >= 500,000 shares
        assertTrue(top4.all { it.avgDailyVolume20D >= 500_000L })
    }

    @Test
    fun `test phase 4 signal generation and phase 5 position sizing`() {
        val stock = Stock(
            symbol = "INFY",
            name = "Infosys Ltd.",
            sector = "Information Tech",
            prevClose = 1820.00,
            openPrice = 1860.00,
            avgDailyVolume20D = 6_000_000L,
            gapPercent = 2.2,
            isLiquidityPassed = true,
            gapCategory = com.example.data.model.GapCategory.BULLISH_GAP_UP,
            high15Min = 1868.00,
            low15Min = 1856.00,
            ltp = 1872.00,
            close5Min = 1870.00, // > 15M High & > VWAP
            currentVWAP = 1862.00,
            supportLevel = 1858.00,
            resistanceLevel = 1885.00,
            isBuyTriggerMet = true
        )

        val riskConfig = RiskManagementConfig(totalCapital = 500000.0) // 1% = ₹5,000
        val signal = IntradayTradingAlgorithm.checkAndGenerateSignal(
            stock = stock,
            currentTime = "09:35 AM",
            riskConfig = riskConfig,
            existingSignalsCount = 0
        )

        assertNotNull(signal)
        assertEquals(SignalType.BUY_LONG, signal!!.setupType)
        assertEquals(1872.00, signal.entryPrice, 0.01)
        assertEquals(1862.00, signal.stopLoss, 0.01) // Stop loss at VWAP

        // Target (1:2 RR): Entry + 2 * (Entry - StopLoss) = 1872 + 2 * 10 = 1892.00
        assertEquals(1892.00, signal.targetPrice, 0.01)

        // Allowed Qty = 5000 / (1872 - 1862) = 5000 / 10 = 500 shares
        assertEquals(500, signal.allowedQuantity)
    }
}
