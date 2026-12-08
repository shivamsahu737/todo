package com.shivamsahu.plan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

@Composable
fun AddInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "Add",
    showActionButton: Boolean = true
) {
    val colors = LocalPlanColors.current
    val shape = RoundedCornerShape(PlanRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PlanTapSize)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.fg),
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = {
                if (value.isNotBlank()) onSubmit()
            }),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.Enter -> {
                                if (value.isNotBlank()) onSubmit()
                                true
                            }
                            Key.Escape -> {
                                onValueChange("")
                                true
                            }
                            else -> false
                        }
                    } else false
                },
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.muted
                    )
                }
                inner()
            }
        )

        if (showActionButton && value.isNotBlank()) {
            Spacer(modifier = Modifier.width(6.dp))
            TextButton(
                onClick = onSubmit,
                modifier = Modifier.defaultMinSize(minWidth = PlanTapSize, minHeight = PlanTapSize)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.accent
                )
            }
        }
    }
}
