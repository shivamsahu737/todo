package com.shivamsahu.plan.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.domain.CheckboxStyle
import com.shivamsahu.plan.domain.ListDensity
import com.shivamsahu.plan.domain.Subtask
import com.shivamsahu.plan.ui.theme.LocalPlanStyle
import com.shivamsahu.plan.ui.theme.PlanCardRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistCard(
    text: String,
    done: Boolean,
    subtasks: List<Subtask> = emptyList(),
    expanded: Boolean = false,
    quickMoveLabel: String,
    reorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onToggleExpand: () -> Unit = {},
    onToggleSubtask: (String) -> Unit = {},
    onAddSubtask: (String) -> Unit = {},
    onSwipeMove: () -> Unit,
    onSwipeDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragStart: () -> Unit = {},
    onDragDelta: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val style = LocalPlanStyle.current
    val colors = style.colors

    if (reorderMode) {
        CardContent(
            text = text,
            done = done,
            subtasks = subtasks,
            expanded = false,
            reorderMode = true,
            canMoveUp = canMoveUp,
            canMoveDown = canMoveDown,
            onToggle = onToggle,
            onClick = onClick,
            onToggleExpand = onToggleExpand,
            onToggleSubtask = onToggleSubtask,
            onAddSubtask = onAddSubtask,
            onMoveUp = onMoveUp,
            onMoveDown = onMoveDown,
            onDragStart = onDragStart,
            onDragDelta = onDragDelta,
            onDragEnd = onDragEnd,
            modifier = modifier
        )
        return
    }

    val latestOnSwipeMove by rememberUpdatedState(onSwipeMove)
    val latestOnSwipeDelete by rememberUpdatedState(onSwipeDelete)

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    latestOnSwipeMove()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    latestOnSwipeDelete()
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> colors.accentSoft
                SwipeToDismissBoxValue.EndToStart -> colors.line
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            val align = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                SwipeToDismissBoxValue.Settled -> Alignment.Center
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(PlanCardRadius))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = align
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Text(
                        text = "→ $quickMoveLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent
                    )
                    SwipeToDismissBoxValue.EndToStart -> Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.muted
                    )
                    SwipeToDismissBoxValue.Settled -> Unit
                }
            }
        }
    ) {
        CardContent(
            text = text,
            done = done,
            subtasks = subtasks,
            expanded = expanded,
            reorderMode = false,
            canMoveUp = false,
            canMoveDown = false,
            onToggle = onToggle,
            onClick = onClick,
            onToggleExpand = onToggleExpand,
            onToggleSubtask = onToggleSubtask,
            onAddSubtask = onAddSubtask,
            onMoveUp = {},
            onMoveDown = {},
            onDragStart = {},
            onDragDelta = {},
            onDragEnd = {}
        )
    }
}

@Composable
fun CardContent(
    text: String,
    done: Boolean,
    subtasks: List<Subtask> = emptyList(),
    expanded: Boolean = false,
    reorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onToggleExpand: () -> Unit = {},
    onToggleSubtask: (String) -> Unit = {},
    onAddSubtask: (String) -> Unit = {},
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPlanStyle.current
    val colors = style.colors
    val shape = RoundedCornerShape(PlanCardRadius)

    val verticalPadding = if (style.density == ListDensity.COMPACT) 4.dp else 9.dp
    val contentAlpha by animateFloatAsState(
        targetValue = if (done) 0.56f else 1f,
        label = "cardAlpha"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (done) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )
    val checkBg by animateColorAsState(
        targetValue = if (done) colors.accent else Color.Transparent,
        label = "checkBg"
    )
    val checkBorder by animateColorAsState(
        targetValue = if (done) colors.accent else colors.muted,
        label = "checkBorder"
    )

    val boxShape = if (style.checkboxStyle == CheckboxStyle.CIRCLE) {
        CircleShape
    } else {
        RoundedCornerShape(7.dp)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = colors.card,
        border = BorderStroke(0.75.dp, colors.line),
        shadowElevation = if (style.isDark) 0.dp else 0.5.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = verticalPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(PlanTapSize)
                        .clip(CircleShape)
                        .clickable(onClick = onToggle)
                        .semantics {
                            contentDescription = if (done) "Uncheck $text" else "Check $text"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .scale(checkScale)
                            .clip(boxShape)
                            .background(checkBg)
                            .border(1.75.dp, checkBorder, boxShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (done && style.strikethroughDone) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    ),
                    color = colors.fg,
                    modifier = Modifier
                        .weight(1f)
                        .alpha(contentAlpha)
                        .defaultMinSize(minHeight = PlanTapSize)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !reorderMode, onClick = onClick)
                        .padding(horizontal = 4.dp, vertical = 12.dp)
                )

                if (reorderMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        IconButton(
                            onClick = onMoveUp,
                            enabled = canMoveUp,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Move up",
                                tint = if (canMoveUp) colors.fg else colors.line
                            )
                        }
                        IconButton(
                            onClick = onMoveDown,
                            enabled = canMoveDown,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Move down",
                                tint = if (canMoveDown) colors.fg else colors.line
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { onDragStart() },
                                        onDragEnd = { onDragEnd() },
                                        onDragCancel = { onDragEnd() },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            onDragDelta(dragAmount.y)
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Drag to reorder",
                                tint = colors.muted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else if (subtasks.isNotEmpty()) {
                    val doneSub = subtasks.count { it.done }
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = PlanTapSize)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleExpand)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$doneSub/${subtasks.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (doneSub == subtasks.size) colors.accent else colors.muted
                        )
                        Icon(
                            imageVector = if (expanded) {
                                Icons.Rounded.KeyboardArrowUp
                            } else {
                                Icons.Rounded.KeyboardArrowDown
                            },
                            contentDescription = if (expanded) "Collapse subtasks" else "Expand subtasks",
                            tint = colors.muted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }

            AnimatedVisibility(visible = expanded && subtasks.isNotEmpty() && !reorderMode) {
                var inlineSubtaskText by remember { mutableStateOf("") }
                val subShape = if (style.checkboxStyle == CheckboxStyle.CIRCLE) {
                    CircleShape
                } else {
                    RoundedCornerShape(5.dp)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 12.dp, bottom = 10.dp)
                ) {
                    HorizontalDivider(
                        color = colors.line,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    subtasks.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleSubtask(sub.id) }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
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
                            Spacer(modifier = Modifier.width(12.dp))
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
                        }
                    }

                    // Quick inline add step
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.muted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        BasicTextField(
                            value = inlineSubtaskText,
                            onValueChange = { inlineSubtaskText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.fg),
                            cursorBrush = SolidColor(colors.accent),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (inlineSubtaskText.isNotBlank()) {
                                        onAddSubtask(inlineSubtaskText)
                                        inlineSubtaskText = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp),
                            decorationBox = { inner ->
                                Box {
                                    if (inlineSubtaskText.isEmpty()) {
                                        Text(
                                            text = "Add step...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.muted
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
