package com.shivamsahu.plan.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.DayKind
import com.shivamsahu.plan.domain.Limits
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanId
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.Slot
import com.shivamsahu.plan.ui.components.AddInput
import com.shivamsahu.plan.ui.components.PlanChip
import com.shivamsahu.plan.ui.components.TimeChips
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanTomorrowScreen(
    doc: PlanDoc,
    store: PlanStore,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanColors.current
    val tomorrowDate = remember { LocalDate.now().plusDays(1) }
    val tomorrowKey = Dates.dayKey(tomorrowDate)
    val weekKey = Dates.weekKey(tomorrowDate)

    val existingMust = Planner.mustDoForDay(doc, tomorrowKey)
    val existingNices = Planner.niceDosForDay(doc, tomorrowKey)
    val openWeekTasks = remember(doc.weekTasks, weekKey) {
        Planner.weekTasksForWeek(doc, weekKey).filter { !it.done }
    }

    var mustText by remember(existingMust) { mutableStateOf(existingMust?.text ?: "") }
    var selectedWeekTaskId by remember(existingMust) { mutableStateOf<PlanId?>(existingMust?.weekTaskId) }
    var time by remember(existingMust) { mutableStateOf(existingMust?.slot?.start ?: "10:00") }
    var minutes by remember(existingMust) {
        mutableIntStateOf(existingMust?.slot?.minutes ?: Planner.DEFAULT_SLOT_MINUTES)
    }

    var niceDraft by remember { mutableStateOf("") }
    val queuedNices = remember { mutableStateListOf<String>() }
    val totalNiceCount = existingNices.size + queuedNices.size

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
                text = "Plan tomorrow",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.fg
            )
            TextButton(
                onClick = onDone,
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Cancel", color = colors.muted)
            }
        }

        // 1. Must-do
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Your one must-do tomorrow?",
                style = MaterialTheme.typography.titleMedium,
                color = colors.fg
            )

            if (openWeekTasks.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    openWeekTasks.forEach { task ->
                        val selected = selectedWeekTaskId == task.id || mustText == task.text
                        PlanChip(
                            label = task.text,
                            selected = selected,
                            onClick = {
                                mustText = task.text
                                selectedWeekTaskId = task.id
                            }
                        )
                    }
                }
            }

            AddInput(
                value = mustText,
                onValueChange = {
                    mustText = it
                    if (selectedWeekTaskId != null) {
                        val linked = openWeekTasks.firstOrNull { t -> t.id == selectedWeekTaskId }
                        if (linked?.text != it) selectedWeekTaskId = null
                    }
                },
                placeholder = "Or write your own",
                showActionButton = false,
                onSubmit = {}
            )
        }

        // 2. When?
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "When?",
                style = MaterialTheme.typography.titleMedium,
                color = colors.fg
            )
            TimeChips(
                selectedTime = time,
                onTimeChange = { time = it },
                selectedMinutes = minutes,
                onMinutesChange = { minutes = it }
            )
        }

        // 3. Nice-to-dos (optional)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Anything else? (optional)",
                style = MaterialTheme.typography.titleMedium,
                color = colors.fg
            )

            existingNices.forEach { existing ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "○ ${existing.text}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.fg,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { store.deleteDayItem(existing.id) },
                        modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("Remove", color = colors.muted)
                    }
                }
            }

            queuedNices.forEachIndexed { idx, text ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "○ $text",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.fg,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { queuedNices.removeAt(idx) },
                        modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("Remove", color = colors.muted)
                    }
                }
            }

            if (totalNiceCount < Limits.NICE) {
                AddInput(
                    value = niceDraft,
                    onValueChange = { niceDraft = it },
                    placeholder = "Add a nice-to-do",
                    onSubmit = {
                        val clean = niceDraft.trim()
                        if (clean.isNotEmpty() && totalNiceCount < Limits.NICE) {
                            queuedNices.add(clean)
                            niceDraft = ""
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 4. Done
        Button(
            onClick = {
                val pendingNice = niceDraft.trim()
                val allNewNices = if (pendingNice.isNotEmpty() && totalNiceCount < Limits.NICE) {
                    queuedNices + pendingNice
                } else {
                    queuedNices.toList()
                }
                if (mustText.isNotBlank()) {
                    store.setDayPlan(
                        day = tomorrowKey,
                        mustText = mustText,
                        mustSlot = Slot(time, minutes),
                        mustWeekTaskId = selectedWeekTaskId,
                        niceTexts = allNewNices
                    )
                } else {
                    allNewNices.forEach { nice ->
                        store.addDayItem(tomorrowKey, nice, DayKind.NICE)
                    }
                }
                onDone()
            },
            enabled = mustText.isNotBlank() || queuedNices.isNotEmpty() || niceDraft.isNotBlank(),
            shape = RoundedCornerShape(PlanRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = PlanTapSize)
        ) {
            Text("Done", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
