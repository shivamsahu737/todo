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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.domain.PlannerTab
import com.shivamsahu.plan.ui.theme.LocalPlanStyle
import com.shivamsahu.plan.ui.theme.PlanCardRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskSheet(
    initialTab: PlannerTab,
    onDismiss: () -> Unit,
    onAdd: (PlannerTab, String) -> Unit
) {
    val style = LocalPlanStyle.current
    val colors = style.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableStateOf(initialTab) }
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "New checkbox",
                style = MaterialTheme.typography.titleMedium,
                color = colors.fg
            )

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = {
                    val hint = when (selectedTab) {
                        PlannerTab.TODAY -> "What do you want to do today?"
                        PlannerTab.TOMORROW -> "Plan for tomorrow..."
                        PlannerTab.WEEK -> "Goal for this week..."
                        PlannerTab.MONTH -> "Goal for this month..."
                    }
                    Text(hint, color = colors.muted)
                },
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
                            onAdd(selectedTab, text)
                            onDismiss()
                        }
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlannerTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    ChoicePill(
                        label = tab.label,
                        selected = selected,
                        onClick = { selectedTab = tab }
                    )
                }
            }

            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onAdd(selectedTab, text)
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
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Add to ${selectedTab.label}", style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun ChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanStyle.current.colors
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .clip(shape)
            .background(if (selected) colors.accentSoft else colors.bg)
            .border(
                width = 1.dp,
                color = if (selected) colors.accent else colors.line,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) colors.accent else colors.fg
        )
    }
}
