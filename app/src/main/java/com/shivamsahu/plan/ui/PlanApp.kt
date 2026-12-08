package com.shivamsahu.plan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.PlannerTab
import com.shivamsahu.plan.ui.components.AddTaskSheet
import com.shivamsahu.plan.ui.screens.ChecklistPage
import com.shivamsahu.plan.ui.screens.SettingsScreen
import com.shivamsahu.plan.ui.theme.LocalPlanStyle
import com.shivamsahu.plan.ui.theme.PlanTapSize
import com.shivamsahu.plan.ui.theme.PlanTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlanApp(
    store: PlanStore,
    onDarkThemeChange: (Boolean) -> Unit = {}
) {
    val doc by store.doc.collectAsState()
    val tabs = PlannerTab.entries
    val initialPage = remember {
        tabs.indexOf(doc.settings.defaultTab).coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSettings by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var nowDateTime by remember { mutableStateOf(ZonedDateTime.now()) }
    val todayDate = nowDateTime.toLocalDate()

    LaunchedEffect(Unit) {
        while (true) {
            nowDateTime = ZonedDateTime.now()
            delay(30_000L)
        }
    }

    if (showSettings) {
        BackHandler { showSettings = false }
    }

    PlanTheme(settings = doc.settings) {
        val style = LocalPlanStyle.current
        val colors = style.colors

        LaunchedEffect(style.isDark) {
            onDarkThemeChange(style.isDark)
        }

        val currentTab = tabs[pagerState.currentPage]

        Scaffold(
            containerColor = colors.bg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (!showSettings) {
                    FloatingActionButton(
                        onClick = { showAddSheet = true },
                        shape = CircleShape,
                        containerColor = colors.accent,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 3.dp,
                            pressedElevation = 6.dp
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add checkbox",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (!showSettings) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.card)
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HorizontalDivider(color = colors.line)
                        Row(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                val selected = pagerState.currentPage == index
                                val icon = when (tab) {
                                    PlannerTab.TODAY -> Icons.Rounded.CheckCircle
                                    PlannerTab.TOMORROW -> Icons.Rounded.DateRange
                                    PlannerTab.WEEK -> Icons.Rounded.List
                                    PlannerTab.MONTH -> Icons.Rounded.Star
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = PlanTapSize)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            scope.launch { pagerState.animateScrollToPage(index) }
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) colors.accentSoft else Color.Transparent)
                                            .padding(horizontal = 14.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = tab.shortLabel,
                                            tint = if (selected) colors.accent else colors.muted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = tab.shortLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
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
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                ) {
                    if (showSettings) {
                        SettingsScreen(
                            doc = doc,
                            store = store,
                            onClose = { showSettings = false }
                        )
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            ChecklistPage(
                                tab = tabs[page],
                                now = nowDateTime,
                                doc = doc,
                                store = store,
                                onOpenSettings = { showSettings = true },
                                onSwipeActionFeedback = { msg, undo ->
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val result = snackbarHostState.showSnackbar(
                                            message = msg,
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            undo()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showAddSheet) {
            AddTaskSheet(
                initialTab = currentTab,
                onDismiss = { showAddSheet = false },
                onAdd = { targetTab, text, subtasks ->
                    store.addItem(targetTab, text, subtasks, todayDate)
                    val targetIdx = tabs.indexOf(targetTab)
                    if (targetIdx != pagerState.currentPage && targetIdx >= 0) {
                        scope.launch { pagerState.animateScrollToPage(targetIdx) }
                    }
                }
            )
        }
    }
}
