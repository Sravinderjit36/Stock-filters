package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlgorithmEngineState
import com.example.data.model.Stock
import com.example.data.model.TradingZone
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BearishRedContainer
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.BullishGreenContainer
import com.example.ui.theme.High15mGold
import com.example.ui.theme.High15mGoldContainer
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityDark
import com.example.ui.theme.HighDensityOutline
import com.example.ui.theme.HighDensityOutlineVariant
import com.example.ui.theme.HighDensityPrimary
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.HighDensityTextMuted
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.Low15mOrange
import com.example.ui.theme.VwapCyan
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun FocusMatrixTab(
    state: AlgorithmEngineState,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Phase 3 & Matrix Overview
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("matrix_overview_banner"),
                colors = CardDefaults.cardColors(
                    containerColor = HighDensitySurface
                ),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(High15mGoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked Metrics",
                                    tint = High15mGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PHASE 3: CANDLE MATRIX & VARIABLES",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityDark,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = High15mGoldContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, High15mGold)
                        ) {
                            Text(
                                text = "LOCKED AT 09:30 AM",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = High15mGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "15-Min High & Low locked at 09:30 AM. Real-time feed tracks LTP, running 5-Min Close, and continuous Volume Weighted Average Price (VWAP).",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Legend Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LegendItem(color = High15mGold, label = "15M High")
                        LegendItem(color = Low15mOrange, label = "15M Low")
                        LegendItem(color = HighDensityPrimary, label = "VWAP")
                        LegendItem(color = BullishGreen, label = "5M Bullish")
                        LegendItem(color = BearishRed, label = "5M Bearish")
                    }
                }
            }
        }

        // Monitored Stocks List
        items(state.top4MonitoredStocks, key = { it.symbol }) { stock ->
            MonitoredStockCard(stock = stock)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = HighDensityTextSecondary
        )
    }
}

@Composable
fun MonitoredStockCard(stock: Stock) {
    val isBullish = stock.isBullishSelection
    val themeColor = if (isBullish) BullishGreen else BearishRed
    val themeContainer = if (isBullish) BullishGreenContainer else BearishRedContainer

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monitored_stock_${stock.symbol}"),
        colors = CardDefaults.cardColors(
            containerColor = HighDensitySurface
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Symbol, Name, Sector + Zone Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stock.symbol,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityDark
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = themeContainer
                        ) {
                            Text(
                                text = if (isBullish) "GAP-UP +${String.format("%.2f", stock.gapPercent)}%" else "GAP-DOWN ${String.format("%.2f", stock.gapPercent)}%",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                        }
                    }
                    Text(
                        text = "${stock.name} • ${stock.sector}",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )
                }

                // Trading Zone Badge from Phase 2
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (stock.tradingZone) {
                        TradingZone.BUY_TRADING_ZONE -> BullishGreenContainer
                        TradingZone.SHORT_TRADING_ZONE -> BearishRedContainer
                        else -> High15mGoldContainer
                    },
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        when (stock.tradingZone) {
                            TradingZone.BUY_TRADING_ZONE -> BullishGreen
                            TradingZone.SHORT_TRADING_ZONE -> BearishRed
                            else -> High15mGold
                        }
                    )
                ) {
                    Text(
                        text = stock.tradingZone.title,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (stock.tradingZone) {
                            TradingZone.BUY_TRADING_ZONE -> BullishGreen
                            TradingZone.SHORT_TRADING_ZONE -> BearishRed
                            else -> High15mGold
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4 Matrix Metric Boxes: 15M High, 15M Low, 5M Close, VWAP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricBox(
                    title = "15M HIGH",
                    value = "₹${String.format("%.2f", stock.high15Min)}",
                    color = High15mGold,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = "15M LOW",
                    value = "₹${String.format("%.2f", stock.low15Min)}",
                    color = Low15mOrange,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = "5M CLOSE",
                    value = "₹${String.format("%.2f", stock.close5Min)}",
                    color = HighDensityDark,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = "VWAP",
                    value = "₹${String.format("%.2f", stock.currentVWAP)}",
                    color = HighDensityPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mini Candlestick & VWAP Chart Canvas
            CandlestickMiniCanvas(stock = stock, modifier = Modifier.height(80.dp))

            Spacer(modifier = Modifier.height(10.dp))

            // Trigger Conditions Checklist (Phase 4 Logic)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = HighDensitySurfaceVariant
                ),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutlineVariant)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = if (isBullish) "🟢 SETUP A (LONG) TRIGGER CRITERIA" else "🔴 SETUP B (SHORT) TRIGGER CRITERIA",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBullish) BullishGreen else BearishRed
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (isBullish) {
                        val c1 = stock.close5Min > stock.high15Min
                        val c2 = stock.close5Min > stock.currentVWAP
                        ConditionItem(
                            isMet = c1,
                            text = "5-Min Close (₹${String.format("%.2f", stock.close5Min)}) > 15-Min High (₹${String.format("%.2f", stock.high15Min)})"
                        )
                        ConditionItem(
                            isMet = c2,
                            text = "5-Min Close (₹${String.format("%.2f", stock.close5Min)}) > Current VWAP (₹${String.format("%.2f", stock.currentVWAP)})"
                        )
                    } else {
                        val c1 = stock.close5Min < stock.low15Min
                        val c2 = stock.close5Min < stock.currentVWAP
                        ConditionItem(
                            isMet = c1,
                            text = "5-Min Close (₹${String.format("%.2f", stock.close5Min)}) < 15-Min Low (₹${String.format("%.2f", stock.low15Min)})"
                        )
                        ConditionItem(
                            isMet = c2,
                            text = "5-Min Close (₹${String.format("%.2f", stock.close5Min)}) < Current VWAP (₹${String.format("%.2f", stock.currentVWAP)})"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = HighDensitySurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = HighDensityTextSecondary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = color
            )
        }
    }
}

@Composable
private fun ConditionItem(isMet: Boolean, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isMet) Icons.Default.Check else Icons.Default.Close,
            contentDescription = null,
            tint = if (isMet) BullishGreen else BearishRed,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            color = if (isMet) HighDensityDark else HighDensityTextSecondary
        )
    }
}

@Composable
private fun CandlestickMiniCanvas(stock: Stock, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(HighDensityBg)
            .border(1.dp, HighDensityOutline, RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val candles = stock.candles5Min
            if (candles.isEmpty()) return@Canvas

            val minPrice = min(stock.low15Min * 0.995, candles.minOf { it.low })
            val maxPrice = max(stock.high15Min * 1.005, candles.maxOf { it.high })
            val priceRange = max(1.0, maxPrice - minPrice)

            fun getY(price: Double): Float {
                return (size.height - ((price - minPrice) / priceRange * size.height)).toFloat()
            }

            // Draw 15M High Line (Gold Dotted)
            val highY = getY(stock.high15Min)
            drawLine(
                color = High15mGold,
                start = Offset(0f, highY),
                end = Offset(size.width, highY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )

            // Draw 15M Low Line (Orange Dotted)
            val lowY = getY(stock.low15Min)
            drawLine(
                color = Low15mOrange,
                start = Offset(0f, lowY),
                end = Offset(size.width, lowY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )

            // Draw VWAP Path (Cyan Line)
            val vwapPath = Path()
            val candleWidth = size.width / candles.size

            candles.forEachIndexed { i, c ->
                val x = (i * candleWidth) + (candleWidth / 2)
                val y = getY(c.vwap)
                if (i == 0) vwapPath.moveTo(x, y) else vwapPath.lineTo(x, y)
            }
            drawPath(
                path = vwapPath,
                color = HighDensityPrimary,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Draw Candlesticks
            candles.forEachIndexed { i, c ->
                val x = (i * candleWidth) + (candleWidth / 2)
                val isGreen = c.close >= c.open
                val candleColor = if (isGreen) BullishGreen else BearishRed

                // Wick
                drawLine(
                    color = candleColor,
                    start = Offset(x, getY(c.high)),
                    end = Offset(x, getY(c.low)),
                    strokeWidth = 1.2.dp.toPx()
                )

                // Body
                val openY = getY(c.open)
                val closeY = getY(c.close)
                val bodyTop = min(openY, closeY)
                val bodyHeight = max(2f, abs(closeY - openY))
                val barW = candleWidth * 0.55f

                drawRect(
                    color = candleColor,
                    topLeft = Offset(x - (barW / 2), bodyTop),
                    size = Size(barW, bodyHeight)
                )
            }
        }
    }
}

