package com.shivamsahu.plan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.Outcome
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanId
import com.shivamsahu.plan.domain.PlanLevel
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.ui.components.AddInput
import com.shivamsahu.plan.ui.components.ConfirmDeleteDialog
import com.shivamsahu.plan.ui.components.EditTextDialog
import com.shivamsahu.plan.ui.components.ItemRow
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize
import java.time.LocalDate

@Composable
fun MonthScreen(
    doc: PlanDoc,
    store: PlanStore,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanColors.current
    val today = remember { LocalDate.now() }
    val todayKey = Dates.dayKey(today)
    val monthKey = Dates.monthKey(today)

    val outcomes = Planner.outcomesForMonth(doc, monthKey)
    val remaining = Planner.remaining(doc, PlanLevel.OUTCOME, monthKey)
    val needsMonthStart = Planner.needsMonthStart(doc, todayKey)
    val dismissedCarryIds = remember { mutableStateListOf<PlanId>() }
    val lastMonthUnfinished = Planner.lastMonthUnfinishedOutcomes(doc, todayKey)
        .filter { it.id !in dismissedCarryIds }

    var newOutcomeText by remember { mutableStateOf("") }
    var editingOutcome by remember { mutableStateOf<Outcome?>(null) }
    var deletingOutcome by remember { mutableStateOf<Outcome?>(null) }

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
                text = Dates.formatMonthTitle(monthKey, today),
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

        // Gentle new-month prompt + carry-over offer
        if (needsMonthStart) {
            val shape = RoundedCornerShape(PlanRadius)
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
                    text = "New month. What 1–3 things matter?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.fg
                )

                lastMonthUnfinished.forEach { prev ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = prev.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (remaining > 0) {
                                TextButton(
                                    onClick = { store.carryForwardOutcome(prev.id, monthKey) },
                                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                                ) {
                                    Text("Carry forward", color = colors.accent)
                                }
                            }
                            TextButton(
                                onClick = { dismissedCarryIds.add(prev.id) },
                                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                            ) {
                                Text("Let it go", color = colors.muted)
                            }
                        }
                    }
                }
            }
        }

        // Outcomes (max 3)
        if (outcomes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                outcomes.forEach { outcome ->
                    ItemRow(
                        text = outcome.text,
                        done = outcome.done,
                        onToggle = { store.toggleOutcome(outcome.id) },
                        onEdit = { editingOutcome = outcome },
                        onLongPressDelete = { deletingOutcome = outcome }
                    )
                }
            }
        }

        // Input hidden when 3 outcomes reached
        if (remaining > 0) {
            AddInput(
                value = newOutcomeText,
                onValueChange = { newOutcomeText = it },
                placeholder = "Add outcome ($remaining left)",
                onSubmit = {
                    store.addOutcome(monthKey, newOutcomeText)
                    newOutcomeText = ""
                }
            )
        }
    }

    editingOutcome?.let { outcome ->
        EditTextDialog(
            title = "Edit outcome",
            initialText = outcome.text,
            onDismiss = { editingOutcome = null },
            onSave = { updated ->
                store.updateOutcome(outcome.id, updated)
                editingOutcome = null
            },
            onDelete = {
                store.deleteOutcome(outcome.id)
                editingOutcome = null
            }
        )
    }

    deletingOutcome?.let { outcome ->
        ConfirmDeleteDialog(
            itemText = outcome.text,
            onDismiss = { deletingOutcome = null },
            onConfirm = {
                store.deleteOutcome(outcome.id)
                deletingOutcome = null
            }
        )
    }
}
