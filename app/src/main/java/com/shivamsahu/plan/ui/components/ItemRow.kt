package com.shivamsahu.plan.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ItemRow(
    text: String,
    done: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onLongPressDelete: () -> Unit,
    modifier: Modifier = Modifier,
    isMust: Boolean = false,
    subtitle: String? = null
) {
    val colors = LocalPlanColors.current
    val shape = RoundedCornerShape(PlanRadius)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PlanTapSize)
            .clip(shape)
            .background(if (isMust) colors.surface else colors.bg)
            .then(
                if (isMust) {
                    Modifier.border(1.dp, colors.line, shape)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Check / circle toggle with >= 48dp tap target
        Box(
            modifier = Modifier
                .size(PlanTapSize)
                .clip(CircleShape)
                .combinedClickable(
                    onClick = onToggle,
                    onLongClick = onLongPressDelete
                )
                .semantics {
                    contentDescription = if (done) "Mark $text not done" else "Mark $text done"
                },
            contentAlignment = Alignment.Center
        ) {
            if (isMust) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (done) colors.accent else colors.bg)
                        .border(
                            width = 1.5.dp,
                            color = if (done) colors.accent else colors.fg,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Text(
                            text = "✓",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "★",
                            color = colors.accent,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (done) colors.muted else colors.bg)
                        .border(
                            width = 1.5.dp,
                            color = if (done) colors.muted else colors.muted,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Text(
                            text = "✓",
                            color = colors.bg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Tap text to edit, long-press to delete
        Column(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = PlanTapSize)
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    role = Role.Button,
                    onClick = onEdit,
                    onLongClick = onLongPressDelete
                )
                .padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (isMust) FontWeight.Medium else FontWeight.Normal,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (done) colors.muted else colors.fg
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
