package com.shivamsahu.plan.ui.components

import android.app.TimePickerDialog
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

private val PRESET_TIMES = listOf("08:00", "10:00", "14:00", "20:00")

@Composable
fun TimeChips(
    selectedTime: String,
    onTimeChange: (String) -> Unit,
    selectedMinutes: Int,
    onMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isCustom = selectedTime !in PRESET_TIMES

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PRESET_TIMES.forEach { preset ->
                PlanChip(
                    label = preset,
                    selected = selectedTime == preset,
                    onClick = { onTimeChange(preset) }
                )
            }
            PlanChip(
                label = if (isCustom) selectedTime else "Custom",
                selected = isCustom,
                onClick = {
                    val parsed = Dates.parseTime(selectedTime)
                    val hour = parsed?.hour ?: 10
                    val minute = parsed?.minute ?: 0
                    TimePickerDialog(
                        context,
                        { _, h, m -> onTimeChange(Dates.formatTime(h, m)) },
                        hour,
                        minute,
                        true
                    ).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Planner.ALLOWED_SLOT_MINUTES.forEach { mins ->
                PlanChip(
                    label = "$mins min",
                    selected = selectedMinutes == mins,
                    onClick = { onMinutesChange(mins) }
                )
            }
        }
    }
}

@Composable
fun PlanChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanColors.current
    val shape = RoundedCornerShape(PlanRadius)
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = PlanTapSize)
            .clip(shape)
            .background(if (selected) colors.accent else colors.surface)
            .border(
                width = 1.dp,
                color = if (selected) colors.accent else colors.line,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) Color.White else colors.fg
        )
    }
}
