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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlgorithmEngineState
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
import kotlin.math.abs
import kotlin.math.max

@Composable
fun RiskAndExecutionTab(
    state: AlgorithmEngineState,
    onUpdateCapital: (Double) -> Unit,
    onTriggerSquareOffPopup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var capitalInputText by remember(state.riskConfig.totalCapital) {
        mutableStateOf(state.riskConfig.totalCapital.toLong().toString())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Phase 5 Header Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("risk_suite_banner"),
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
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Risk Management",
                                    tint = High15mGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PHASE 5: RISK & CONSTRAINTS",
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
                                text = "1% CAPITAL RULE",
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
                        text = "Automated guardrails enforce dynamic position sizing, a strict 3-signal daily hard lock, and mandatory 03:00 PM square-off alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )
                }
            }
        }

        // Section 1: Capital & 1% Rule Controller
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("capital_controller_card"),
                colors = CardDefaults.cardColors(
                    containerColor = HighDensitySurface
                ),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "1. TOTAL CAPITAL & POSITION SIZING",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = HighDensityDark,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = capitalInputText,
                        onValueChange = { newVal ->
                            val clean = newVal.filter { it.isDigit() }
                            capitalInputText = clean
                            val num = clean.toDoubleOrNull()
                            if (num != null && num > 0) {
                                onUpdateCapital(num)
                            }
                        },
                        label = { Text("Total Capital (₹)", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = HighDensityPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("capital_input_field"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HighDensityPrimary,
                            unfocusedBorderColor = HighDensityOutline,
                            focusedTextColor = HighDensityDark,
                            unfocusedTextColor = HighDensityDark
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Preset Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(100000.0 to "₹1L", 250000.0 to "₹2.5L", 500000.0 to "₹5L", 1000000.0 to "₹10L").forEach { (amount, label) ->
                            Surface(
                                onClick = {
                                    capitalInputText = amount.toLong().toString()
                                    onUpdateCapital(amount)
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = if (state.riskConfig.totalCapital == amount) HighDensityPrimaryContainer else HighDensitySurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (state.riskConfig.totalCapital == amount) HighDensityPrimary else HighDensityOutlineVariant
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    color = if (state.riskConfig.totalCapital == amount) HighDensityPrimary else HighDensityDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Calculated Risk Matrix
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(HighDensitySurfaceVariant)
                            .border(1.dp, HighDensityOutlineVariant, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "RISK PER TRADE (1% RULE)",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = HighDensityTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹${String.format("%.2f", state.riskConfig.riskPerTrade)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = High15mGold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CALCULATION FORMULA",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = HighDensityTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Qty = Risk ÷ |Entry - SL|",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = HighDensityPrimary
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Hard Stop Lock Monitor (Max 3 Signals/Day)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hard_stop_card"),
                colors = CardDefaults.cardColors(
                    containerColor = HighDensitySurface
                ),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (state.isScannerLocked) BearishRed else HighDensityOutline
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2. HARD STOP LOCK (MAX 3 SIGNALS)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = HighDensityDark,
                            letterSpacing = 0.5.sp
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (state.isScannerLocked) BearishRedContainer else BullishGreenContainer,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (state.isScannerLocked) BearishRed else BullishGreen
                            )
                        ) {
                            Text(
                                text = if (state.isScannerLocked) "LOCKED" else "READY",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.isScannerLocked) BearishRed else BullishGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "To strictly prevent over-trading, the scanner automatically locks after 3 trade signals are triggered in a single trading session.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Bar
                    val progress = (state.dailySignalCount / 3.0f).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (state.isScannerLocked) BearishRed else HighDensityPrimary,
                        trackColor = HighDensitySurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${state.dailySignalCount} OF 3 SIGNALS EXECUTED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (state.isScannerLocked) BearishRed else HighDensityPrimary
                        )
                        Text(
                            text = if (state.isScannerLocked) "0 SLOTS LEFT" else "${3 - state.dailySignalCount} SLOTS LEFT",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = HighDensityTextSecondary
                        )
                    }
                }
            }
        }

        // Section 3: 03:00 PM Square-off Reminder System
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("square_off_system_card"),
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
                                    .background(BearishRedContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = BearishRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "3. INTRADAY SQUARE-OFF",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HighDensityDark,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BearishRedContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BearishRed)
                        ) {
                            Text(
                                text = "03:00 PM EXIT",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = BearishRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "System triggers a high-priority prompt at exactly 03:00 PM to square off all running intraday positions prior to broker auto-square-off at 03:15 PM.",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = HighDensityTextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onTriggerSquareOffPopup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("test_square_off_alert_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BearishRedContainer,
                            contentColor = BearishRed
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BearishRed)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "TEST 03:00 PM SQUARE-OFF SYSTEM ALERT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

