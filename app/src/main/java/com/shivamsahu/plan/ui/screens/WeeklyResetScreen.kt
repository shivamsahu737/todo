package com.shivamsahu.plan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanId
import com.shivamsahu.plan.domain.PlanLevel
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.ui.components.AddInput
import com.shivamsahu.plan.ui.components.ItemRow
import com.shivamsahu.plan.ui.components.PlanChip
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize
import java.time.LocalDate

@Composable
fun WeeklyResetScreen(
    doc: PlanDoc,
    store: PlanStore,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanColors.current
    val today = remember { LocalDate.now() }
    val targetWeek = remember(doc.settings.resetDay) {
        Planner.resetTargetWeekKey(today, doc.settings.resetDay)
    }
    val targetMonth = Dates.monthKeyFromDay(targetWeek)

    var step by remember { mutableIntStateOf(1) }
    val dismissedLookBackIds = remember { mutableStateListOf<PlanId>() }

    val unfinishedLastWeek = Planner.lastWeekUnfinishedTasks(doc, targetWeek)
        .filter { it.id !in dismissedLookBackIds }
    val targetWeekTasks = Planner.weekTasksForWeek(doc, targetWeek)
    val remaining = Planner.remaining(doc, PlanLevel.WEEK_TASK, targetWeek)
    val outcomes = Planner.outcomesForMonth(doc, targetMonth)
    val outcomesById = remember(doc.outcomes) { doc.outcomes.associateBy { it.id } }

    var draftText by remember { mutableStateOf("") }
    var selectedOutcomeId by remember { mutableStateOf<PlanId?>(null) }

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
                text = "Weekly reset",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.fg
            )
            TextButton(
                onClick = onDone,
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Close", color = colors.muted)
            }
        }

        Text(
            text = "Week of ${Dates.formatWeekRange(targetWeek)} · Step $step of 3",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted
        )

        when (step) {
            1 -> {
                Text(
                    text = "Look back",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.fg
                )

                if (unfinishedLastWeek.isEmpty()) {
                    Text(
                        text = "Nothing unfinished from last week.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        unfinishedLastWeek.forEach { task ->
                            val shape = RoundedCornerShape(PlanRadius)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(colors.surface)
                                    .border(1.dp, colors.line, shape)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = task.text,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.fg
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    if (remaining > 0) {
                                        TextButton(
                                            onClick = { store.carryForwardWeekTask(task.id, targetWeek) },
                                            modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                                        ) {
                                            Text("Carry forward", color = colors.accent)
                                        }
                                    }
                                    TextButton(
                                        onClick = { dismissedLookBackIds.add(task.id) },
                                        modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                                    ) {
                                        Text("Let it go", color = colors.muted)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { step = 2 },
                    shape = RoundedCornerShape(PlanRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Next →", style = MaterialTheme.typography.bodyLarge)
                }
            }

            2 -> {
                Text(
                    text = "What moves your month forward this week?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.fg
                )

                if (outcomes.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "This month",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.muted
                        )
                        outcomes.forEach { outcome ->
                            Text(
                                text = "• ${outcome.text}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.muted
                            )
                        }
                    }
                }

                if (targetWeekTasks.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        targetWeekTasks.forEach { task ->
                            val linkedOutcome = task.outcomeId?.let { outcomesById[it]?.text }
                            ItemRow(
                                text = task.text,
                                done = task.done,
                                subtitle = linkedOutcome?.let { "→ $it" },
                                onToggle = { store.toggleWeekTask(task.id) },
                                onEdit = {},
                                onLongPressDelete = { store.deleteWeekTask(task.id) }
                            )
                        }
                    }
                }

                if (remaining > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AddInput(
                            value = draftText,
                            onValueChange = { draftText = it },
                            placeholder = "+ Add ($remaining left)",
                            onSubmit = {
                                store.addWeekTask(targetWeek, draftText, selectedOutcomeId)
                                draftText = ""
                                selectedOutcomeId = null
                            }
                        )
                        if (outcomes.isNotEmpty() && draftText.isNotBlank()) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                outcomes.forEach { outcome ->
                                    val selected = selectedOutcomeId == outcome.id
                                    PlanChip(
                                        label = "→ ${outcome.text}",
                                        selected = selected,
                                        onClick = {
                                            selectedOutcomeId = if (selected) null else outcome.id
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = { step = 1 },
                        modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("← Back", color = colors.muted)
                    }
                    Button(
                        onClick = { step = 3 },
                        shape = RoundedCornerShape(PlanRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("Next →", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            else -> {
                Text(
                    text = "You're set. Plan tomorrow tonight.",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.fg
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDone,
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
    }
}
