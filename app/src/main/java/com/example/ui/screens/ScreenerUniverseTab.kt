package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterAlt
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlgorithmEngineState
import com.example.data.model.GapCategory
import com.example.data.model.SectorPerformance
import com.example.data.model.Stock
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BearishRedContainer
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.BullishGreenContainer
import com.example.ui.theme.High15mGold
import com.example.ui.theme.High15mGoldContainer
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
import com.example.ui.theme.VwapCyan

@Composable
fun ScreenerUniverseTab(
    state: AlgorithmEngineState,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Phase 1 Rules Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phase_1_rules_card"),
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
                                    .background(HighDensityPrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterAlt,
                                    contentDescription = "Pre-Market",
                                    tint = HighDensityPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PHASE 1: PRE-MARKET SELECTION",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityDark,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = HighDensityPrimaryContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityPrimary)
                        ) {
                            Text(
                                text = "09:00 - 09:08 AM",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 3 Filter Rules Breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterPill(
                            title = "BULLISH GAP-UP",
                            desc = "+1.5% to +2.5%",
                            color = BullishGreen,
                            bgColor = BullishGreenContainer,
                            modifier = Modifier.weight(1f)
                        )
                        FilterPill(
                            title = "BEARISH GAP-DOWN",
                            desc = "-2.5% to -1.5%",
                            color = BearishRed,
                            bgColor = BearishRedContainer,
                            modifier = Modifier.weight(1f)
                        )
                        FilterPill(
                            title = "LIQUIDITY",
                            desc = "≥ 500k Vol",
                            color = High15mGold,
                            bgColor = High15mGoldContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Selection Output: Top 2 strongest Gap-Up stocks + Top 2 weakest Gap-Down stocks from Nifty 50 universe.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )
                }
            }
        }

        // Phase 2 Sector Sync Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phase_2_sector_sync_card"),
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
                                    imageVector = Icons.Default.Category,
                                    contentDescription = "Sector Sync",
                                    tint = High15mGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PHASE 2: SECTOR TREND SYNC",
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
                                text = "09:15 AM SYNC",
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
                        text = "Rule: If Nifty > 0%, prioritize Bullish stocks in Top Gaining Sector -> 'BUY TRADING ZONE'. If Nifty < 0%, prioritize Bearish stocks in Top Losing Sector -> 'SHORT TRADING ZONE'.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sector Grid
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        state.sectors.forEach { sector ->
                            SectorRowItem(sector = sector)
                        }
                    }
                }
            }
        }

        // Universe Screener Table Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NIFTY 50 UNIVERSE (${state.allStocks.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = HighDensityDark,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "4 FOCUS MONITORED",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = HighDensityPrimary
                )
            }
        }

        // Universe Table Items
        items(state.allStocks, key = { it.symbol }) { stock ->
            UniverseStockRow(stock = stock)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FilterPill(
    title: String,
    desc: String,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = HighDensityDark
            )
        }
    }
}

@Composable
private fun SectorRowItem(sector: SectorPerformance) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(
                when {
                    sector.isTopGaining -> BullishGreenContainer
                    sector.isTopLosing -> BearishRedContainer
                    else -> HighDensitySurfaceVariant
                }
            )
            .border(
                1.dp,
                when {
                    sector.isTopGaining -> BullishGreen.copy(alpha = 0.4f)
                    sector.isTopLosing -> BearishRed.copy(alpha = 0.4f)
                    else -> HighDensityOutlineVariant
                },
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = sector.sectorName,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                fontWeight = if (sector.isTopGaining || sector.isTopLosing) FontWeight.Bold else FontWeight.Normal,
                color = HighDensityDark
            )
            if (sector.isTopGaining) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = BullishGreen,
                    contentColor = Color.White
                ) {
                    Text(
                        text = "TOP GAINER",
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (sector.isTopLosing) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = BearishRed,
                    contentColor = Color.White
                ) {
                    Text(
                        text = "TOP LOSER",
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "${if (sector.changePercent >= 0) "+" else ""}${String.format("%.2f", sector.changePercent)}%",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = if (sector.changePercent >= 0) BullishGreen else BearishRed
        )
    }
}

@Composable
private fun UniverseStockRow(stock: Stock) {
    val isBullish = stock.gapCategory == GapCategory.BULLISH_GAP_UP
    val isBearish = stock.gapCategory == GapCategory.BEARISH_GAP_DOWN

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("universe_stock_row_${stock.symbol}"),
        colors = CardDefaults.cardColors(
            containerColor = if (stock.isTopMonitored) {
                HighDensitySurfaceVariant
            } else {
                HighDensitySurface
            }
        ),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(
            if (stock.isTopMonitored) 1.5.dp else 1.dp,
            if (stock.isTopMonitored) {
                if (isBullish) BullishGreen else BearishRed
            } else {
                HighDensityOutline
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stock.symbol,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityDark
                    )
                    if (stock.isTopMonitored) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isBullish) BullishGreenContainer else BearishRedContainer,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isBullish) BullishGreen else BearishRed
                            )
                        ) {
                            Text(
                                text = "TOP 2 SELECTION",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isBullish) BullishGreen else BearishRed
                            )
                        }
                    }
                }
                Text(
                    text = "${stock.name} • ${stock.sector}",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = HighDensityTextSecondary
                )
                Text(
                    text = "20D Vol: ${(stock.avgDailyVolume20D / 1000)}k sh ${if (stock.isLiquidityPassed) "✓" else "✗ (<500k)"}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = if (stock.isLiquidityPassed) HighDensityTextMuted else BearishRed
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Open: ₹${String.format("%.2f", stock.openPrice)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = HighDensityDark
                )
                Text(
                    text = "Gap: ${if (stock.gapPercent >= 0) "+" else ""}${String.format("%.2f", stock.gapPercent)}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = when {
                        isBullish -> BullishGreen
                        isBearish -> BearishRed
                        else -> HighDensityTextSecondary
                    }
                )
                Text(
                    text = "Prev: ₹${String.format("%.2f", stock.prevClose)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = HighDensityTextMuted
                )
            }
        }
    }
}

