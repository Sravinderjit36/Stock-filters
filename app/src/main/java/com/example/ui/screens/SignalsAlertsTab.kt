package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlgorithmEngineState
import com.example.data.model.SignalStatus
import com.example.data.model.SignalType
import com.example.data.model.TradeSignal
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
import com.example.ui.theme.HighDensityPrimaryBorder
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensitySurface
import com.example.ui.theme.HighDensitySurfaceVariant
import com.example.ui.theme.HighDensityTextMuted
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.VwapCyan
import kotlin.math.abs

@Composable
fun SignalsAlertsTab(
    state: AlgorithmEngineState,
    onTriggerBuy: (String) -> Unit,
    onTriggerShort: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Summary & Rule Overview Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signal_engine_banner"),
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
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Active Signals",
                                    tint = HighDensityPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PHASE 4: LIVE SIGNAL ENGINE",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityDark,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (state.isScannerLocked) BearishRedContainer else BullishGreenContainer,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (state.isScannerLocked) BearishRed else BullishGreen
                            )
                        ) {
                            Text(
                                text = if (state.isScannerLocked) "SCANNER LOCKED" else "ACTIVE (09:30-11:30)",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.isScannerLocked) BearishRed else BullishGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Automated triggers require: 5-Min Close breakout above 15-Min High + VWAP (BUY) or below 15-Min Low + VWAP (SHORT). Risk locked to 1:2 RR.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Test Triggers for monitored stocks
                    Text(
                        text = "SIMULATE BREAKOUT TRIGGERS (TEST ACTIONS):",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.top4MonitoredStocks.take(2).forEach { stock ->
                            Button(
                                onClick = { onTriggerBuy(stock.symbol) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .testTag("trigger_buy_${stock.symbol}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BullishGreenContainer,
                                    contentColor = BullishGreen
                                ),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BullishGreen),
                                enabled = !state.isScannerLocked
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingUp,
                                        contentDescription = "Buy",
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "BUY ${stock.symbol}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.top4MonitoredStocks.drop(2).take(2).forEach { stock ->
                            Button(
                                onClick = { onTriggerShort(stock.symbol) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .testTag("trigger_short_${stock.symbol}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BearishRedContainer,
                                    contentColor = BearishRed
                                ),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BearishRed),
                                enabled = !state.isScannerLocked
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingDown,
                                        contentDescription = "Short",
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "SHORT ${stock.symbol}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Trade Signals List
        if (state.activeSignals.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = HighDensitySurface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(HighDensityPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Scanning",
                                tint = HighDensityPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Scanning 4 Focus Stocks...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Awaiting 5-Min Candle Close breakout confirmation above 15M High or below 15M Low + VWAP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HighDensityTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(state.activeSignals, key = { it.id }) { signal ->
                SignalCard(signal = signal)
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SignalCard(signal: TradeSignal) {
    val isBuy = signal.setupType == SignalType.BUY_LONG
    val themeColor = if (isBuy) BullishGreen else BearishRed
    val themeContainer = if (isBuy) BullishGreenContainer else BearishRedContainer

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("signal_card_${signal.symbol}"),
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
            // Header: Signal Type + Timestamp + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = themeContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, themeColor)
                    ) {
                        Text(
                            text = signal.signalTitle,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = themeColor
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = signal.triggerTime,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = HighDensityTextMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (signal.status) {
                        SignalStatus.TARGET_HIT -> BullishGreenContainer
                        SignalStatus.SL_HIT -> BearishRedContainer
                        SignalStatus.ACTIVE -> HighDensityPrimaryContainer
                        else -> HighDensitySurfaceVariant
                    }
                ) {
                    Text(
                        text = signal.status.label,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (signal.status) {
                            SignalStatus.TARGET_HIT -> BullishGreen
                            SignalStatus.SL_HIT -> BearishRed
                            SignalStatus.ACTIVE -> HighDensityPrimary
                            else -> HighDensityTextSecondary
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stock Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = signal.symbol,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityDark
                    )
                    Text(
                        text = signal.stockName,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "LTP ₹${String.format("%.2f", signal.currentPrice)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = HighDensityDark
                    )
                    val pnlText = "${if (signal.currentPnl >= 0) "+₹" else "-₹"}${String.format("%.2f", abs(signal.currentPnl))}"
                    Text(
                        text = "P&L: $pnlText",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (signal.currentPnl >= 0) BullishGreen else BearishRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Execution Grid: Entry, Stop Loss, Target 1:2 RR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(HighDensitySurfaceVariant)
                    .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "ENTRY (BREAK)",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityTextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₹${String.format("%.2f", signal.entryPrice)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = HighDensityDark
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "STOP LOSS",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = BearishRed
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₹${String.format("%.2f", signal.stopLoss)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = BearishRed
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TARGET (1:2)",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = BullishGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₹${String.format("%.2f", signal.targetPrice)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = BullishGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Phase 5 Risk Sizing Banner - High Contrast Obsidian Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("position_size_card_${signal.symbol}"),
                colors = CardDefaults.cardColors(
                    containerColor = HighDensityDark
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Risk Sizing",
                            tint = High15mGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "CALCULATED QUANTITY (1% RISK)",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "₹${String.format("%.0f", signal.riskPerTradeAmount)} ÷ ₹${String.format("%.2f", signal.riskPerShare)}/sh",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = HighDensityTextMuted
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = HighDensityPrimary,
                        contentColor = Color.White
                    ) {
                        Text(
                            text = "${signal.allowedQuantity} SHARES",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Manual Broker Order Ticket (Zerodha, Groww, AngelOne, Upstox)
            val clipboardManager = LocalClipboardManager.current
            var isPunchedManually by remember { mutableStateOf(false) }
            var isCopied by remember { mutableStateOf(false) }

            val brokerOrderSummary = """
                === MANUAL BROKER ORDER TICKET ===
                EXCHANGE: NSE
                SCRIPT: ${signal.symbol} (${signal.stockName})
                ACTION: ${if (isBuy) "BUY" else "SELL"}
                PRODUCT: MIS (Intraday - Exit by 03:15 PM)
                QUANTITY: ${signal.allowedQuantity} Shares
                ENTRY PRICE: ₹${String.format("%.2f", signal.entryPrice)} (Limit / Market)
                STOP LOSS: ₹${String.format("%.2f", signal.stopLoss)} (SL-M)
                TARGET (1:2 RR): ₹${String.format("%.2f", signal.targetPrice)}
                RISK: ₹${String.format("%.0f", signal.riskPerTradeAmount)} (1% of Capital)
                SQUARE-OFF: Auto-exit at 03:00 PM
            """.trimIndent()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_broker_ticket_${signal.symbol}"),
                colors = CardDefaults.cardColors(
                    containerColor = HighDensitySurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutlineVariant)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = HighDensityPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "MANUAL BROKER TICKET (KITE / GROWW / ANGEL)",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityDark,
                                letterSpacing = 0.4.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isPunchedManually) BullishGreenContainer else HighDensityPrimaryContainer
                        ) {
                            Text(
                                text = if (isPunchedManually) "PUNCHED ON BROKER" else "MANUAL ADVISORY",
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPunchedManually) BullishGreen else HighDensityPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Product: MIS (Intraday)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityDark
                            )
                            Text(
                                text = "Order: LIMIT @ ₹${String.format("%.2f", signal.entryPrice)}",
                                fontSize = 10.sp,
                                color = HighDensityTextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "SL-M Trigger: ₹${String.format("%.2f", signal.stopLoss)}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BearishRed
                            )
                            Text(
                                text = "Target: ₹${String.format("%.2f", signal.targetPrice)} (1:2)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BullishGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Copy Order Details Button
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(brokerOrderSummary))
                                isCopied = true
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(32.dp)
                                .testTag("copy_order_btn_${signal.symbol}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCopied) BullishGreenContainer else HighDensityPrimary,
                                contentColor = if (isCopied) BullishGreen else Color.White
                            ),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isCopied) "ORDER COPIED!" else "COPY FOR BROKER",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Toggle Placed on Broker checkbox button
                        OutlinedButton(
                            onClick = { isPunchedManually = !isPunchedManually },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .testTag("mark_punched_btn_${signal.symbol}"),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isPunchedManually) BullishGreen else HighDensityOutline
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isPunchedManually) BullishGreen else HighDensityTextSecondary
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AssignmentTurnedIn,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPunchedManually) "PUNCHED" else "MARK PUNCHED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Condition: ${signal.rationale}",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = HighDensityTextMuted
            )
        }
    }
}

