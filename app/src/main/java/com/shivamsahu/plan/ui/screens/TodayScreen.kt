package com.shivamsahu.plan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.DayItem
import com.shivamsahu.plan.domain.DayKind
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanLevel
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.Slot
import com.shivamsahu.plan.ui.components.AddInput
import com.shivamsahu.plan.ui.components.ConfirmDeleteDialog
import com.shivamsahu.plan.ui.components.EditMustDoDialog
import com.shivamsahu.plan.ui.components.EditTextDialog
import com.shivamsahu.plan.ui.components.ItemRow
import com.shivamsahu.plan.ui.components.TimeChips
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun TodayScreen(
    doc: PlanDoc,
    store: PlanStore,
    onOpenSettings: () -> Unit,
    onOpenPlanTomorrow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanColors.current
    var nowTime by remember { mutableStateOf(LocalTime.now()) }
    var todayDate by remember { mutableStateOf(LocalDate.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowTime = LocalTime.now()
            todayDate = LocalDate.now()
            delay(30_000L)
        }
    }

    val todayKey = Dates.dayKey(todayDate)
    val tomorrowKey = Dates.addDays(todayKey, 1)
    val weekKey = Dates.weekKey(todayDate)

    val mustDo = Planner.mustDoForDay(doc, todayKey)
    val niceDos = Planner.niceDosForDay(doc, todayKey)
    val canAddNice = Planner.canAdd(doc, PlanLevel.DAY_ITEM, todayKey, DayKind.NICE)
    val carryOvers = Planner.pendingCarryOver(doc, todayKey)
    val showFreshStart = Planner.needsFreshStart(doc, todayKey)
    val wins = Planner.winsInWeek(doc, weekKey)
    val showPlanTomorrow = Planner.showPlanTomorrow(nowTime, doc.settings)

    var newMustText by remember { mutableStateOf("") }
    var newMustTime by remember { mutableStateOf("10:00") }
    var newMustMinutes by remember { mutableIntStateOf(Planner.DEFAULT_SLOT_MINUTES) }
    var newNiceText by remember { mutableStateOf("") }

    var editingItem by remember { mutableStateOf<DayItem?>(null) }
    var deletingItem by remember { mutableStateOf<DayItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = Dates.formatTodayHeader(todayDate),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.fg
            )
            TextButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .defaultMinSize(minWidth = PlanTapSize, minHeight = PlanTapSize)
                    .semantics { contentDescription = "Settings" }
            ) {
                Text("⋯", style = MaterialTheme.typography.titleMedium, color = colors.muted)
            }
        }

        // Never miss twice: gentle fresh-start message
        if (showFreshStart) {
            Text(
                text = "Fresh start, one small thing today.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }

        // Carry-over card
        if (carryOvers.isNotEmpty()) {
            CarryOverCard(
                items = carryOvers,
                doc = doc,
                todayKey = todayKey,
                tomorrowKey = tomorrowKey,
                onMove = { item, target -> store.moveToDay(item.id, target) },
                onLetGo = { item -> store.letGo(item.id) }
            )
        }

        // Must-do section
        if (mustDo != null) {
            val subtitle = mustDo.slot?.let { "${it.start} · ${it.minutes} min" }
            ItemRow(
                text = mustDo.text,
                done = mustDo.done,
                isMust = true,
                subtitle = subtitle,
                onToggle = { store.toggleDayItem(mustDo.id) },
                onEdit = { editingItem = mustDo },
                onLongPressDelete = { deletingItem = mustDo }
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AddInput(
                    value = newMustText,
                    onValueChange = { newMustText = it },
                    placeholder = "What's the one thing today?",
                    actionLabel = "Set",
                    onSubmit = {
                        store.addDayItem(
                            day = todayKey,
                            text = newMustText,
                            kind = DayKind.MUST,
                            slot = Slot(newMustTime, newMustMinutes)
                        )
                        newMustText = ""
                    }
                )
                TimeChips(
                    selectedTime = newMustTime,
                    onTimeChange = { newMustTime = it },
                    selectedMinutes = newMustMinutes,
                    onMinutesChange = { newMustMinutes = it }
                )
            }
        }

        // Nice-to-dos section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            niceDos.forEach { item ->
                ItemRow(
                    text = item.text,
                    done = item.done,
                    isMust = false,
                    onToggle = { store.toggleDayItem(item.id) },
                    onEdit = { editingItem = item },
                    onLongPressDelete = { deletingItem = item }
                )
            }

            if (canAddNice) {
                AddInput(
                    value = newNiceText,
                    onValueChange = { newNiceText = it },
                    placeholder = "Add a nice-to-do",
                    onSubmit = {
                        store.addDayItem(day = todayKey, text = newNiceText, kind = DayKind.NICE)
                        newNiceText = ""
                    }
                )
            }
        }

        // Plan tomorrow button (after 18:00 by default)
        if (showPlanTomorrow) {
            Button(
                onClick = onOpenPlanTomorrow,
                shape = RoundedCornerShape(PlanRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Plan tomorrow →", style = MaterialTheme.typography.bodyLarge)
            }
        }

        // Wins this week (informative, not a streak counter)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Text(
                text = "Wins this week:",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
            wins.forEachIndexed { idx, won ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (won) colors.accent else Color.Transparent)
                        .border(
                            width = 1.5.dp,
                            color = if (won) colors.accent else colors.muted,
                            shape = CircleShape
                        )
                        .semantics {
                            contentDescription = "Day ${idx + 1}: ${if (won) "win" else "not yet"}"
                        }
                )
            }
        }
    }

    editingItem?.let { item ->
        if (item.kind == DayKind.MUST) {
            EditMustDoDialog(
                initialText = item.text,
                initialSlot = item.slot,
                onDismiss = { editingItem = null },
                onSave = { updatedText, updatedSlot ->
                    store.updateDayItem(item.id, updatedText, updatedSlot)
                    editingItem = null
                },
                onDelete = {
                    store.deleteDayItem(item.id)
                    editingItem = null
                }
            )
        } else {
            EditTextDialog(
                title = "Edit nice-to-do",
                initialText = item.text,
                onDismiss = { editingItem = null },
                onSave = { updatedText ->
                    store.updateDayItem(item.id, updatedText)
                    editingItem = null
                },
                onDelete = {
                    store.deleteDayItem(item.id)
                    editingItem = null
                }
            )
        }
    }

    deletingItem?.let { item ->
        ConfirmDeleteDialog(
            itemText = item.text,
            onDismiss = { deletingItem = null },
            onConfirm = {
                store.deleteDayItem(item.id)
                deletingItem = null
            }
        )
    }
}

@Composable
private fun CarryOverCard(
    items: List<DayItem>,
    doc: PlanDoc,
    todayKey: String,
    tomorrowKey: String,
    onMove: (DayItem, String) -> Unit,
    onLetGo: (DayItem) -> Unit
) {
    val colors = LocalPlanColors.current
    val shape = RoundedCornerShape(PlanRadius)
    val distinctDays = items.map { it.day }.distinct()
    val headerLabel = if (distinctDays.size == 1) {
        val dayLabel = Dates.formatRelativeDayLabel(distinctDays.first(), todayKey)
        "${items.size} ${if (items.size == 1) "thing" else "things"} from $dayLabel"
    } else {
        "${items.size} unfinished ${if (items.size == 1) "thing" else "things"}"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = headerLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )
        items.forEach { item ->
            val canToday = Planner.canAdd(doc, PlanLevel.DAY_ITEM, todayKey, item.kind)
            val canTomorrow = Planner.canAdd(doc, PlanLevel.DAY_ITEM, tomorrowKey, item.kind)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.fg
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (canToday) {
                        TextButton(
                            onClick = { onMove(item, todayKey) },
                            modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                        ) {
                            Text("Move to today", color = colors.accent)
                        }
                    } else if (canTomorrow) {
                        TextButton(
                            onClick = { onMove(item, tomorrowKey) },
                            modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                        ) {
                            Text("Move to tomorrow", color = colors.accent)
                        }
                    }
                    TextButton(
                        onClick = { onLetGo(item) },
                        modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("Let it go", color = colors.muted)
                    }
                }
            }
        }
    }
}
