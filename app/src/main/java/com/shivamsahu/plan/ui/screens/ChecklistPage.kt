package com.shivamsahu.plan.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.ListDensity
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.PlannerTab
import com.shivamsahu.plan.ui.components.ChecklistCard
import com.shivamsahu.plan.ui.components.ItemActionSheet
import com.shivamsahu.plan.ui.theme.LocalPlanStyle
import com.shivamsahu.plan.ui.theme.PlanCardRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize
import java.time.ZonedDateTime

@Composable
fun ChecklistPage(
    tab: PlannerTab,
    now: ZonedDateTime,
    doc: PlanDoc,
    store: PlanStore,
    onOpenSettings: () -> Unit,
    onSwipeActionFeedback: (message: String, undoAction: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPlanStyle.current
    val colors = style.colors
    val density = LocalDensity.current
    val today = now.toLocalDate()

    val allItems = Planner.allItemsForTab(doc, tab, today)
    val visibleItems = Planner.visibleItemsForTab(doc, tab, today)
    val doneCount = allItems.count { it.done }
    val timeProgress = Dates.timeProgressForTab(tab, now, doc.settings.weekStartsSunday)
    val yesterdayItems = if (tab == PlannerTab.TODAY) Planner.yesterdayUnchecked(doc, today) else emptyList()

    var reorderMode by remember(tab) { mutableStateOf(false) }
    if (visibleItems.size < 2 && reorderMode) {
        reorderMode = false
    }

    var editingItemId by remember { mutableStateOf<String?>(null) }
    var expandedIds by remember(tab) { mutableStateOf(emptySet<String>()) }

    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val swapThresholdPx = with(density) {
        (if (style.density == ListDensity.COMPACT) 56.dp else 68.dp).toPx()
    }

    val subtitle = when (tab) {
        PlannerTab.TODAY -> Dates.formatDaySubtitle(today)
        PlannerTab.TOMORROW -> Dates.formatDaySubtitle(today.plusDays(1))
        PlannerTab.WEEK -> Dates.formatWeekRange(Dates.weekKey(today, doc.settings.weekStartsSunday))
        PlannerTab.MONTH -> Dates.formatMonthTitle(Dates.monthKey(today), today)
    }

    val quickMoveTarget = Planner.quickMoveTargetTab(tab)
    val cardSpacing = if (style.density == ListDensity.COMPACT) 8.dp else 11.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.fg
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(PlanTapSize)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = colors.muted
                )
            }
        }

        // Time progress + quick controls
        if (doc.settings.showProgress || visibleItems.size >= 2 || doneCount > 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (doc.settings.showProgress) {
                    val animatedProgress by animateFloatAsState(
                        targetValue = timeProgress.fraction,
                        label = "timeProgress"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(colors.accentSoft)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(99.dp))
                                .background(colors.accent)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (doc.settings.showProgress) timeProgress.label else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.muted,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (doneCount > 0) {
                            Text(
                                text = "Clear done",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.muted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { store.clearDone(tab, today) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        if (visibleItems.size >= 2) {
                            Text(
                                text = if (reorderMode) "Done reordering" else "Reorder",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (reorderMode) colors.accent else colors.muted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { reorderMode = !reorderMode }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Unfinished from yesterday banner (Today only)
        if (yesterdayItems.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(PlanCardRadius),
                color = colors.card,
                border = BorderStroke(0.75.dp, colors.line)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${yesterdayItems.size} left from yesterday",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.fg,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { store.bringYesterdayToToday(today) },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text("Move here", color = colors.accent)
                        }
                        TextButton(
                            onClick = { store.dismissYesterday(today) },
                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                        ) {
                            Text("Clear", color = colors.muted)
                        }
                    }
                }
            }
        }

        if (visibleItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val emptyText = when (tab) {
                    PlannerTab.TODAY -> "Nothing for today yet.\nTap + to add your first checkbox."
                    PlannerTab.TOMORROW -> "Plan tomorrow ahead.\nTap + whenever you're ready."
                    PlannerTab.WEEK -> "No goals for this week yet.\nTap + to add one."
                    PlannerTab.MONTH -> "No goals for this month yet.\nTap + to add one."
                }
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = 2.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(cardSpacing)
            ) {
                itemsIndexed(visibleItems, key = { _, item -> item.id }) { index, item ->
                    val isDragging = draggingId == item.id
                    val isExpanded = item.id in expandedIds
                    ChecklistCard(
                        text = item.text,
                        done = item.done,
                        subtasks = item.subtasks,
                        expanded = isExpanded,
                        quickMoveLabel = quickMoveTarget.label,
                        reorderMode = reorderMode,
                        canMoveUp = index > 0,
                        canMoveDown = index < visibleItems.lastIndex,
                        onToggle = { store.toggleItem(item.id) },
                        onClick = { editingItemId = item.id },
                        onToggleExpand = {
                            expandedIds = if (isExpanded) {
                                expandedIds - item.id
                            } else {
                                expandedIds + item.id
                            }
                        },
                        onToggleSubtask = { subtaskId -> store.toggleSubtask(item.id, subtaskId) },
                        onAddSubtask = { subText -> store.addSubtask(item.id, subText) },
                        onSwipeMove = {
                            val snapshot = item
                            store.moveItemToTab(item.id, quickMoveTarget, today)
                            onSwipeActionFeedback("Moved to ${quickMoveTarget.label}") {
                                store.update { current ->
                                    current.copy(items = current.items.map {
                                        if (it.id == snapshot.id) snapshot else it
                                    })
                                }
                            }
                        },
                        onSwipeDelete = {
                            val snapshot = item
                            store.deleteItem(item.id)
                            onSwipeActionFeedback("Deleted") {
                                store.restoreItem(snapshot)
                            }
                        },
                        onMoveUp = { store.shiftItemOrder(tab, item.id, -1, today) },
                        onMoveDown = { store.shiftItemOrder(tab, item.id, +1, today) },
                        onDragStart = {
                            draggingId = item.id
                            dragOffsetY = 0f
                        },
                        onDragDelta = { deltaY ->
                            if (draggingId != item.id) return@ChecklistCard
                            dragOffsetY += deltaY
                            if (dragOffsetY > swapThresholdPx && index < visibleItems.lastIndex) {
                                store.shiftItemOrder(tab, item.id, +1, today)
                                dragOffsetY -= swapThresholdPx
                            } else if (dragOffsetY < -swapThresholdPx && index > 0) {
                                store.shiftItemOrder(tab, item.id, -1, today)
                                dragOffsetY += swapThresholdPx
                            }
                        },
                        onDragEnd = {
                            draggingId = null
                            dragOffsetY = 0f
                        },
                        modifier = Modifier
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffsetY else 0f
                                scaleX = if (isDragging) 1.02f else 1f
                                scaleY = if (isDragging) 1.02f else 1f
                            }
                    )
                }
            }
        }
    }

    val editingItem = editingItemId?.let { id -> doc.items.firstOrNull { it.id == id } }
    if (editingItem != null) {
        val idx = visibleItems.indexOfFirst { it.id == editingItem.id }
        ItemActionSheet(
            item = editingItem,
            currentTab = tab,
            canMoveUp = idx > 0,
            canMoveDown = idx in 0 until visibleItems.lastIndex,
            onDismiss = { editingItemId = null },
            onSaveText = { updated -> store.updateItemText(editingItem.id, updated) },
            onAddSubtask = { subText ->
                store.addSubtask(editingItem.id, subText)
                expandedIds = expandedIds + editingItem.id
            },
            onToggleSubtask = { subId -> store.toggleSubtask(editingItem.id, subId) },
            onDeleteSubtask = { subId -> store.deleteSubtask(editingItem.id, subId) },
            onMoveToTab = { target -> store.moveItemToTab(editingItem.id, target, today) },
            onMoveUp = { store.shiftItemOrder(tab, editingItem.id, -1, today) },
            onMoveDown = { store.shiftItemOrder(tab, editingItem.id, +1, today) },
            onDelete = {
                val snapshot = editingItem
                store.deleteItem(editingItem.id)
                onSwipeActionFeedback("Deleted") {
                    store.restoreItem(snapshot)
                }
            }
        )
    }
}
