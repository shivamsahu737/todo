package com.shivamsahu.plan.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.shivamsahu.plan.data.BackupManager
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.CheckboxStyle
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.ListDensity
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanSerializer
import com.shivamsahu.plan.domain.Planner
import com.shivamsahu.plan.domain.PlannerTab
import com.shivamsahu.plan.domain.TextSize
import com.shivamsahu.plan.domain.ThemeMode
import com.shivamsahu.plan.ui.components.CardContent
import com.shivamsahu.plan.ui.components.ChoicePill
import com.shivamsahu.plan.ui.theme.LocalPlanStyle
import com.shivamsahu.plan.ui.theme.PlanCardRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize
import com.shivamsahu.plan.ui.theme.parseAccentColor

@Composable
fun SettingsScreen(
    doc: PlanDoc,
    store: PlanStore,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPlanStyle.current
    val colors = style.colors
    val context = LocalContext.current
    val settings = doc.settings

    var previewChecked by remember { mutableStateOf(false) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    fun ensureNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val importPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        BackupManager.readUriText(context, uri)
            .onSuccess { text ->
                PlanSerializer.fromJson(text)
                    .onSuccess { pendingImportJson = text }
                    .onFailure {
                        Toast.makeText(context, "Invalid backup file", Toast.LENGTH_SHORT).show()
                    }
            }
            .onFailure {
                Toast.makeText(context, "Could not open file", Toast.LENGTH_SHORT).show()
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(PlanTapSize)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.fg
                )
            }
            Text(
                text = "Personalize",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.fg,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        // Live preview card
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("Live preview")
            CardContent(
                text = if (previewChecked) "Preview checked item" else "Tap checkbox to preview your style",
                done = previewChecked,
                reorderMode = false,
                canMoveUp = false,
                canMoveDown = false,
                onToggle = { previewChecked = !previewChecked },
                onClick = { previewChecked = !previewChecked },
                onMoveUp = {},
                onMoveDown = {},
                onDragStart = {},
                onDragDelta = {},
                onDragEnd = {}
            )
        }

        // Appearance section
        SectionLabel("Appearance")
        SettingsCard {
            // Theme
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Theme", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val labels = mapOf(
                        ThemeMode.SYSTEM to "System",
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.DARK to "Dark",
                        ThemeMode.BLACK to "Black"
                    )
                    ThemeMode.entries.forEach { mode ->
                        ChoicePill(
                            label = labels.getValue(mode),
                            selected = settings.theme == mode,
                            onClick = { store.updateSettings(settings.copy(theme = mode)) }
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.line)

            // Accent color
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Accent color", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Planner.ACCENT_OPTIONS.forEach { (hex, name) ->
                        val swatch = parseAccentColor(hex)
                        val selected = settings.accentHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .then(
                                    if (selected) {
                                        Modifier.border(2.5.dp, colors.fg, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { store.updateSettings(settings.copy(accentHex = hex)) }
                                .semantics { contentDescription = name },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.line)

            // Checkbox shape
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Checkbox shape", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(
                        label = "Circle",
                        selected = settings.checkboxStyle == CheckboxStyle.CIRCLE,
                        onClick = { store.updateSettings(settings.copy(checkboxStyle = CheckboxStyle.CIRCLE)) }
                    )
                    ChoicePill(
                        label = "Rounded square",
                        selected = settings.checkboxStyle == CheckboxStyle.SQUARE,
                        onClick = { store.updateSettings(settings.copy(checkboxStyle = CheckboxStyle.SQUARE)) }
                    )
                }
            }

            HorizontalDivider(color = colors.line)

            // Text size
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Text size", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(
                        label = "Small",
                        selected = settings.textSize == TextSize.SMALL,
                        onClick = { store.updateSettings(settings.copy(textSize = TextSize.SMALL)) }
                    )
                    ChoicePill(
                        label = "Medium",
                        selected = settings.textSize == TextSize.MEDIUM,
                        onClick = { store.updateSettings(settings.copy(textSize = TextSize.MEDIUM)) }
                    )
                    ChoicePill(
                        label = "Large",
                        selected = settings.textSize == TextSize.LARGE,
                        onClick = { store.updateSettings(settings.copy(textSize = TextSize.LARGE)) }
                    )
                }
            }

            HorizontalDivider(color = colors.line)

            // Card spacing
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Card spacing", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(
                        label = "Cozy",
                        selected = settings.density == ListDensity.COMFORTABLE,
                        onClick = { store.updateSettings(settings.copy(density = ListDensity.COMFORTABLE)) }
                    )
                    ChoicePill(
                        label = "Compact",
                        selected = settings.density == ListDensity.COMPACT,
                        onClick = { store.updateSettings(settings.copy(density = ListDensity.COMPACT)) }
                    )
                }
            }
        }

        // Lists & behavior section
        SectionLabel("Lists & behavior")
        SettingsCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Start screen", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlannerTab.entries.forEach { tab ->
                        ChoicePill(
                            label = tab.shortLabel,
                            selected = settings.defaultTab == tab,
                            onClick = { store.updateSettings(settings.copy(defaultTab = tab)) }
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.line)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Week starts on", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill(
                        label = "Monday",
                        selected = !settings.weekStartsSunday,
                        onClick = { store.updateSettings(settings.copy(weekStartsSunday = false)) }
                    )
                    ChoicePill(
                        label = "Sunday",
                        selected = settings.weekStartsSunday,
                        onClick = { store.updateSettings(settings.copy(weekStartsSunday = true)) }
                    )
                }
            }

            HorizontalDivider(color = colors.line)

            SettingToggleRow(
                title = "Move checked to bottom",
                checked = settings.moveDoneToBottom,
                onCheckedChange = { store.updateSettings(settings.copy(moveDoneToBottom = it)) }
            )

            HorizontalDivider(color = colors.line)

            SettingToggleRow(
                title = "Hide completed items",
                checked = settings.hideCompleted,
                onCheckedChange = { store.updateSettings(settings.copy(hideCompleted = it)) }
            )

            HorizontalDivider(color = colors.line)

            SettingToggleRow(
                title = "Strikethrough checked text",
                checked = settings.strikethroughDone,
                onCheckedChange = { store.updateSettings(settings.copy(strikethroughDone = it)) }
            )

            HorizontalDivider(color = colors.line)

            SettingToggleRow(
                title = "Show time progress",
                checked = settings.showProgress,
                onCheckedChange = { store.updateSettings(settings.copy(showProgress = it)) }
            )
        }

        // Reminder & Backup section
        SectionLabel("Reminder & backup")
        SettingsCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = PlanTapSize),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily reminder", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                    Text(
                        text = if (settings.reminderOn) "Daily at ${settings.reminderTime} (tap to change)" else "Off",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                        modifier = Modifier.clickable {
                            val parsed = Dates.parseTime(settings.reminderTime)
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    store.updateSettings(
                                        settings.copy(reminderTime = Dates.formatTime(h, m))
                                    )
                                },
                                parsed?.hour ?: 21,
                                parsed?.minute ?: 0,
                                true
                            ).show()
                        }
                    )
                }
                Switch(
                    checked = settings.reminderOn,
                    onCheckedChange = { enabled ->
                        if (enabled) ensureNotificationPermissionIfNeeded()
                        store.updateSettings(settings.copy(reminderOn = enabled))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.accent
                    )
                )
            }

            HorizontalDivider(color = colors.line)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = {
                        BackupManager.shareBackup(context, store.exportJson())
                            .onFailure {
                                Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                            }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Export backup", color = colors.accent)
                }
                TextButton(
                    onClick = { importPickerLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Import backup", color = colors.fg)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    pendingImportJson?.let { json ->
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            containerColor = colors.card,
            shape = RoundedCornerShape(PlanCardRadius),
            title = {
                Text(
                    "Replace all data with this backup?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.fg
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingImportJson = null },
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Cancel", color = colors.muted)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        store.importJson(json)
                            .onSuccess {
                                Toast.makeText(context, "Backup restored", Toast.LENGTH_SHORT).show()
                            }
                            .onFailure {
                                Toast.makeText(context, "Invalid backup file", Toast.LENGTH_SHORT).show()
                            }
                        pendingImportJson = null
                    },
                    modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
                ) {
                    Text("Replace", color = colors.accent)
                }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = LocalPlanStyle.current.colors.muted,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val colors = LocalPlanStyle.current.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PlanCardRadius),
        color = colors.card,
        border = BorderStroke(0.75.dp, colors.line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalPlanStyle.current.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PlanTapSize),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.fg,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accent
            )
        )
    }
}
