package com.shivamsahu.plan.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanId
import com.shivamsahu.plan.domain.PlanLevel
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.WeekTask
import com.shivamsahu.plan.ui.components.AddInput
import com.shivamsahu.plan.ui.components.ConfirmDeleteDialog
import com.shivamsahu.plan.ui.components.EditWeekTaskDialog
import com.shivamsahu.plan.ui.components.ItemRow
import com.shivamsahu.plan.ui.components.PlanChip
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize
import java.time.LocalDate

@Composable
fun WeekScreen(
    doc: PlanDoc,
    store: PlanStore,
    onOpenSettings: () -> Unit,
    onOpenWeeklyReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanColors.current
    val today = remember { LocalDate.now() }
    val weekKey = Dates.weekKey(today)
    val monthKey = Dates.monthKey(today)

    val tasks = Planner.weekTasksForWeek(doc, weekKey)
    val remaining = Planner.remaining(doc, PlanLevel.WEEK_TASK, weekKey)
    val outcomes = Planner.outcomesForMonth(doc, monthKey)
    val outcomesById = remember(doc.outcomes) { doc.outcomes.associateBy { it.id } }

    val isResetDay = Dates.dayOfWeekIndex(today) == doc.settings.resetDay

    var newTaskText by remember { mutableStateOf("") }
    var selectedOutcomeId by remember { mutableStateOf<PlanId?>(null) }
    var editingTask by remember { mutableStateOf<WeekTask?>(null) }
    var deletingTask by remember { mutableStateOf<WeekTask?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "This week · ${Dates.formatWeekRange(weekKey)}",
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

        // Weekly tasks (max 5)
        if (tasks.isEmpty()) {
            Text(
                text = "3–5 tasks that move this month forward.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tasks.forEach { task ->
                    val linkedOutcome = task.outcomeId?.let { outcomesById[it]?.text }
                    ItemRow(
                        text = task.text,
                        done = task.done,
                        subtitle = linkedOutcome?.let { "→ $it" },
                        onToggle = { store.toggleWeekTask(task.id) },
                        onEdit = { editingTask = task },
                        onLongPressDelete = { deletingTask = task }
                    )
                }
            }
        }

        // Input hidden when limit (5) reached
        if (remaining > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AddInput(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    placeholder = "+ Add ($remaining left)",
                    onSubmit = {
                        store.addWeekTask(weekKey, newTaskText, selectedOutcomeId)
                        newTaskText = ""
                        selectedOutcomeId = null
                    }
                )
                if (outcomes.isNotEmpty() && newTaskText.isNotBlank()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        outcomes.forEach { outcome ->
                            val isSelected = selectedOutcomeId == outcome.id
                            PlanChip(
                                label = "→ ${outcome.text}",
                                selected = isSelected,
                                onClick = {
                                    selectedOutcomeId = if (isSelected) null else outcome.id
                                }
                            )
                        }
                    }
                }
            }
        }

        // Weekly reset button: prominent on reset day, quiet on other days
        if (isResetDay) {
            Button(
                onClick = onOpenWeeklyReset,
                shape = RoundedCornerShape(PlanRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Weekly reset", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            OutlinedButton(
                onClick = onOpenWeeklyReset,
                shape = RoundedCornerShape(PlanRadius),
                border = BorderStroke(1.dp, colors.line),
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Weekly reset", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
            }
        }
    }

    editingTask?.let { task ->
        EditWeekTaskDialog(
            initialText = task.text,
            initialOutcomeId = task.outcomeId,
            outcomes = outcomes,
            onDismiss = { editingTask = null },
            onSave = { updatedText, updatedOutcomeId ->
                store.updateWeekTask(task.id, updatedText, updatedOutcomeId)
                editingTask = null
            },
            onDelete = {
                store.deleteWeekTask(task.id)
                editingTask = null
            }
        )
    }

    deletingTask?.let { task ->
        ConfirmDeleteDialog(
            itemText = task.text,
            onDismiss = { deletingTask = null },
            onConfirm = {
                store.deleteWeekTask(task.id)
                deletingTask = null
            }
        )
    }
}
