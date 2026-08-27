package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SignalType
import com.example.ui.components.SquareOffAlertPopup
import com.example.ui.components.TradingHeader
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.BullishGreenContainer
import com.example.ui.theme.High15mGold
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
import com.example.ui.theme.VwapCyan
import com.example.ui.viewmodel.TradingAlgoViewModel

enum class DashboardTab(
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    SIGNALS("Signals", Icons.Default.NotificationsActive, "tab_signals"),
    FOCUS_4("4-Stock Matrix", Icons.Default.ViewAgenda, "tab_matrix"),
    SCREENER("Screener", Icons.Default.FilterList, "tab_screener"),
    RISK_ENGINE("Risk & Rules", Icons.Default.Security, "tab_risk"),
    JSON_FEED("JSON API", Icons.Default.DataObject, "tab_json")
}

@Composable
fun TradingDashboardScreen(
    viewModel: TradingAlgoViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val isSimulating by viewModel.isLiveSimulating.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HighDensityBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(androidx.compose.foundation.BorderStroke(1.dp, HighDensityOutline))
                    .testTag("bottom_navigation_bar"),
                containerColor = HighDensitySurface,
                tonalElevation = 0.dp
            ) {
                DashboardTab.values().forEachIndexed { index, tab ->
                    val isSelected = selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = index },
                        icon = {
                            if (tab == DashboardTab.SIGNALS && state.activeSignals.isNotEmpty()) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = HighDensityPrimary,
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = "${state.activeSignals.size}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title,
                                        modifier = Modifier.size(20.dp),
                                        tint = if (isSelected) HighDensityPrimary else HighDensityTextSecondary
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (isSelected) HighDensityPrimary else HighDensityTextSecondary
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) HighDensityPrimary else HighDensityTextSecondary
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = HighDensityPrimaryContainer
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header with live market clock and phase stepper
                TradingHeader(
                    state = state,
                    isSimulating = isSimulating,
                    onToggleSim = { viewModel.toggleLiveSimulation() },
                    onSelectPhase = { viewModel.setPhase(it) },
                    onResetSession = { viewModel.resetDailySession() },
                    onExportJson = { selectedTab = 4 }
                )

                // Active Tab Content
                when (selectedTab) {
                    0 -> SignalsAlertsTab(
                        state = state,
                        onTriggerBuy = { symbol -> viewModel.triggerSimulatedSignal(symbol, SignalType.BUY_LONG) },
                        onTriggerShort = { symbol -> viewModel.triggerSimulatedSignal(symbol, SignalType.SHORT_SELL) }
                    )
                    1 -> FocusMatrixTab(state = state)
                    2 -> ScreenerUniverseTab(state = state)
                    3 -> RiskAndExecutionTab(
                        state = state,
                        onUpdateCapital = { viewModel.updateTotalCapital(it) },
                        onTriggerSquareOffPopup = { viewModel.setPhase(com.example.data.model.MarketPhase.MARKET_CLOSING_1500) }
                    )
                    4 -> JsonAutomationTab(jsonOutput = viewModel.exportStructuredJson())
                }
            }

            // Notification Toast for New Signals
            AnimatedVisibility(
                visible = state.latestNotificationToast != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp, start = 14.dp, end = 14.dp)
            ) {
                state.latestNotificationToast?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = HighDensitySurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighDensityPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signal_notification_toast")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(HighDensityPrimaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = HighDensityPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HighDensityDark
                                )
                            }
                            IconButton(
                                onClick = { viewModel.clearNotificationToast() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = HighDensityTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // High-Priority 03:00 PM Square-Off System Dialog
            if (state.isSquareOffAlertActive) {
                SquareOffAlertPopup(
                    onDismiss = { viewModel.dismissSquareOffAlert() },
                    onConfirmSquareOff = {
                        viewModel.dismissSquareOffAlert()
                    }
                )
            }
        }
    }
}

