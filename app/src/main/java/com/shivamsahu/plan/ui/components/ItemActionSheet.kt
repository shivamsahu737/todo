package com.shivamsahu.plan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.domain.CheckboxStyle
import com.shivamsahu.plan.domain.PlannerTab
import com.shivamsahu.plan.domain.TodoItem
import com.shivamsahu.plan.ui.theme.LocalPlanStyle
import com.shivamsahu.plan.ui.theme.PlanCardRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemActionSheet(
    item: TodoItem,
    currentTab: PlannerTab,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onDismiss: () -> Unit,
    onSaveText: (String) -> Unit,
    onAddSubtask: (String) -> Unit,
    onToggleSubtask: (String) -> Unit,
    onDeleteSubtask: (String) -> Unit,
    onMoveToTab: (PlannerTab) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    val style = LocalPlanStyle.current
    val colors = style.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember(item.id) { mutableStateOf(item.text) }
    var newSubtaskText by remember { mutableStateOf("") }

    val subShape = if (style.checkboxStyle == CheckboxStyle.CIRCLE) {
        CircleShape
    } else {
        RoundedCornerShape(5.dp)
    }

    fun submitSubtask() {
        val clean = newSubtaskText.trim()
        if (clean.isNotEmpty()) {
            onAddSubtask(clean)
            newSubtaskText = ""
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
        contentColor = colors.fg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                shape = RoundedCornerShape(PlanCardRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.line,
                    focusedTextColor = colors.fg,
                    unfocusedTextColor = colors.fg,
                    cursorColor = colors.accent
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (text.isNotBlank()) {
                            onSaveText(text)
                            onDismiss()
                        }
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Subtasks section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Subtasks",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted
                )

                item.subtasks.forEach { sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.bg)
                            .clickable { onToggleSubtask(sub.id) }
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(subShape)
                                .background(if (sub.done) colors.accent else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (sub.done) colors.accent else colors.muted,
                                    shape = subShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (sub.done) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = sub.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (sub.done && style.strikethroughDone) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                }
                            ),
                            color = if (sub.done) colors.muted else colors.fg,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onDeleteSubtask(sub.id) },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Delete subtask",
                                tint = colors.muted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newSubtaskText,
                        onValueChange = { newSubtaskText = it },
                        placeholder = { Text("Add subtask", color = colors.muted) },
                        singleLine = true,
                        shape = RoundedCornerShape(PlanCardRadius),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.line,
                            focusedTextColor = colors.fg,
                            unfocusedTextColor = colors.fg,
                            cursorColor = colors.accent
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitSubtask() }),
                        modifier = Modifier.weight(1f)
                    )
                    if (newSubtaskText.isNotBlank()) {
                        IconButton(
                            onClick = { submitSubtask() },
                            modifier = Modifier
                                .size(PlanTapSize)
                                .clip(RoundedCornerShape(PlanCardRadius))
                                .background(colors.accentSoft)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add subtask",
                                tint = colors.accent
                            )
                        }
                    }
                }
            }

            // 1-tap Move to another list
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Move to",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlannerTab.entries.forEach { tab ->
                        ChoicePill(
                            label = tab.label,
                            selected = tab == currentTab,
                            onClick = {
                                if (tab != currentTab) {
                                    onMoveToTab(tab)
                                    onDismiss()
                                }
                            }
                        )
                    }
                }
            }

            // Reorder up / down
            if (canMoveUp || canMoveDown) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            onMoveUp()
                            onDismiss()
                        },
                        enabled = canMoveUp,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("Move up ↑", color = if (canMoveUp) colors.fg else colors.muted)
                    }
                    OutlinedButton(
                        onClick = {
                            onMoveDown()
                            onDismiss()
                        },
                        enabled = canMoveDown,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = PlanTapSize)
                    ) {
                        Text("Move down ↓", color = if (canMoveDown) colors.fg else colors.muted)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = {
                        onDelete()
                        onDismiss()
                    },
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Delete", color = colors.muted)
                }

                Button(
                    onClick = {
                        if (newSubtaskText.isNotBlank()) submitSubtask()
                        if (text.isNotBlank()) {
                            onSaveText(text)
                            onDismiss()
                        }
                    },
                    enabled = text.isNotBlank(),
                    shape = RoundedCornerShape(PlanCardRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Save")
                }
            }
        }
    }
}
