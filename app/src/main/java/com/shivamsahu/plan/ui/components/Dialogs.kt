package com.shivamsahu.plan.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.domain.Outcome
import com.shivamsahu.plan.domain.PlanId
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.Slot
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

@Composable
fun EditTextDialog(
    title: String,
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val colors = LocalPlanColors.current
    var text by remember { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(PlanRadius),
        title = { Text(title, style = MaterialTheme.typography.titleMedium, color = colors.fg) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("Delete", color = colors.muted)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Cancel", color = colors.muted)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (text.isNotBlank()) onSave(text) },
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Save", color = colors.accent)
            }
        }
    )
}

@Composable
fun EditMustDoDialog(
    initialText: String,
    initialSlot: Slot?,
    onDismiss: () -> Unit,
    onSave: (String, Slot) -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalPlanColors.current
    var text by remember { mutableStateOf(initialText) }
    var time by remember { mutableStateOf(initialSlot?.start ?: "10:00") }
    var minutes by remember { mutableIntStateOf(initialSlot?.minutes ?: Planner.DEFAULT_SLOT_MINUTES) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(PlanRadius),
        title = { Text("Edit must-do", style = MaterialTheme.typography.titleMedium, color = colors.fg) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                TimeChips(
                    selectedTime = time,
                    onTimeChange = { time = it },
                    selectedMinutes = minutes,
                    onMinutesChange = { minutes = it }
                )
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Delete", color = colors.muted)
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Cancel", color = colors.muted)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (text.isNotBlank()) onSave(text, Slot(time, minutes)) },
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Save", color = colors.accent)
            }
        }
    )
}

@Composable
fun EditWeekTaskDialog(
    initialText: String,
    initialOutcomeId: PlanId?,
    outcomes: List<Outcome>,
    onDismiss: () -> Unit,
    onSave: (String, PlanId?) -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalPlanColors.current
    var text by remember { mutableStateOf(initialText) }
    var selectedOutcomeId by remember { mutableStateOf(initialOutcomeId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(PlanRadius),
        title = { Text("Edit task", style = MaterialTheme.typography.titleMedium, color = colors.fg) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (outcomes.isNotEmpty()) {
                    Text(
                        text = "Monthly outcome",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.muted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        outcomes.forEach { outcome ->
                            val isSelected = selectedOutcomeId == outcome.id
                            PlanChip(
                                label = outcome.text,
                                selected = isSelected,
                                onClick = {
                                    selectedOutcomeId = if (isSelected) null else outcome.id
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Delete", color = colors.muted)
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Cancel", color = colors.muted)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (text.isNotBlank()) onSave(text, selectedOutcomeId) },
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Save", color = colors.accent)
            }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    itemText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = LocalPlanColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(PlanRadius),
        title = { Text("Delete item?", style = MaterialTheme.typography.titleMedium, color = colors.fg) },
        text = { Text(itemText, style = MaterialTheme.typography.bodyMedium, color = colors.muted) },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Cancel", color = colors.muted)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Delete", color = colors.fg)
            }
        }
    )
}
