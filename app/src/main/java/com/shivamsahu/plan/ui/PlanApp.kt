package com.shivamsahu.plan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.notifications.ReminderReceiver
import com.shivamsahu.plan.ui.screens.MonthScreen
import com.shivamsahu.plan.ui.screens.PlanTomorrowScreen
import com.shivamsahu.plan.ui.screens.SettingsScreen
import com.shivamsahu.plan.ui.screens.TodayScreen
import com.shivamsahu.plan.ui.screens.WeekScreen
import com.shivamsahu.plan.ui.screens.WeeklyResetScreen
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanTapSize
import com.shivamsahu.plan.ui.theme.PlanTheme

enum class PlanTab(val label: String) {
    TODAY("Today"),
    WEEK("Week"),
    MONTH("Month")
}

private enum class OverlayFlow {
    NONE,
    PLAN_TOMORROW,
    WEEKLY_RESET,
    SETTINGS
}

@Composable
fun PlanApp(
    store: PlanStore,
    initialDestination: String? = null,
    onDestinationHandled: () -> Unit = {}
) {
    val doc by store.doc.collectAsState()
    var activeTab by remember { mutableStateOf(PlanTab.TODAY) }
    var overlay by remember { mutableStateOf(OverlayFlow.NONE) }

    LaunchedEffect(initialDestination) {
        when (initialDestination) {
            ReminderReceiver.DEST_PLAN_TOMORROW -> {
                activeTab = PlanTab.TODAY
                overlay = OverlayFlow.PLAN_TOMORROW
                onDestinationHandled()
            }
            ReminderReceiver.DEST_TODAY -> {
                activeTab = PlanTab.TODAY
                overlay = OverlayFlow.NONE
                onDestinationHandled()
            }
        }
    }

    if (overlay != OverlayFlow.NONE) {
        BackHandler {
            overlay = OverlayFlow.NONE
        }
    }

    PlanTheme(themeMode = doc.settings.theme) {
        val colors = LocalPlanColors.current

        Scaffold(
            containerColor = colors.bg,
            bottomBar = {
                if (overlay == OverlayFlow.NONE) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.bg)
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HorizontalDivider(color = colors.line)
                        Row(
                            modifier = Modifier
                                .widthIn(max = 520.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PlanTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = PlanTapSize)
                                        .clickable { activeTab = tab }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        color = if (selected) colors.accent else colors.muted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxSize()
                ) {
                    when (overlay) {
                        OverlayFlow.PLAN_TOMORROW -> {
                            PlanTomorrowScreen(
                                doc = doc,
                                store = store,
                                onDone = { overlay = OverlayFlow.NONE }
                            )
                        }

                        OverlayFlow.WEEKLY_RESET -> {
                            WeeklyResetScreen(
                                doc = doc,
                                store = store,
                                onDone = { overlay = OverlayFlow.NONE }
                            )
                        }

                        OverlayFlow.SETTINGS -> {
                            SettingsScreen(
                                doc = doc,
                                store = store,
                                onClose = { overlay = OverlayFlow.NONE }
                            )
                        }

                        OverlayFlow.NONE -> {
                            when (activeTab) {
                                PlanTab.TODAY -> TodayScreen(
                                    doc = doc,
                                    store = store,
                                    onOpenSettings = { overlay = OverlayFlow.SETTINGS },
                                    onOpenPlanTomorrow = { overlay = OverlayFlow.PLAN_TOMORROW }
                                )

                                PlanTab.WEEK -> WeekScreen(
                                    doc = doc,
                                    store = store,
                                    onOpenSettings = { overlay = OverlayFlow.SETTINGS },
                                    onOpenWeeklyReset = { overlay = OverlayFlow.WEEKLY_RESET }
                                )

                                PlanTab.MONTH -> MonthScreen(
                                    doc = doc,
                                    store = store,
                                    onOpenSettings = { overlay = OverlayFlow.SETTINGS }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
