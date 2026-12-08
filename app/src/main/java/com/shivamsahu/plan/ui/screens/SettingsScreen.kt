package com.shivamsahu.plan.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.shivamsahu.plan.data.BackupManager
import com.shivamsahu.plan.data.PlanStore
import com.shivamsahu.plan.domain.Dates
import com.shivamsahu.plan.domain.PlanDoc
import com.shivamsahu.plan.domain.PlanSerializer
import com.shivamsahu.plan.domain.ThemeMode
import com.shivamsahu.plan.ui.components.PlanChip
import com.shivamsahu.plan.ui.theme.LocalPlanColors
import com.shivamsahu.plan.ui.theme.PlanRadius
import com.shivamsahu.plan.ui.theme.PlanTapSize

private val DAY_NAMES = listOf(
    "Sunday",
    "Monday",
    "Tuesday",
    "Wednesday",
    "Thursday",
    "Friday",
    "Saturday"
)

@Composable
fun SettingsScreen(
    doc: PlanDoc,
    store: PlanStore,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPlanColors.current
    val context = LocalContext.current
    val settings = doc.settings

    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled gracefully; alarms fire when granted */ }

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
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.fg
            )
            TextButton(
                onClick = onClose,
                modifier = Modifier.defaultMinSize(minHeight = PlanTapSize)
            ) {
                Text("Done", color = colors.accent)
            }
        }

        // Evening planning reminder
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = PlanTapSize),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Evening planning reminder", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Text(
                    text = if (settings.eveningReminder.on) "Daily at ${settings.eveningReminder.time}" else "Off",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 32.dp)
                        .clickable {
                            val parsed = Dates.parseTime(settings.eveningReminder.time)
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    store.updateSettings(
                                        settings.copy(
                                            eveningReminder = settings.eveningReminder.copy(
                                                time = Dates.formatTime(h, m)
                                            )
                                        )
                                    )
                                },
                                parsed?.hour ?: 21,
                                parsed?.minute ?: 0,
                                true
                            ).show()
                        }
                        .padding(top = 2.dp)
                )
            }
            Switch(
                checked = settings.eveningReminder.on,
                onCheckedChange = { enabled ->
                    if (enabled) ensureNotificationPermissionIfNeeded()
                    store.updateSettings(
                        settings.copy(eveningReminder = settings.eveningReminder.copy(on = enabled))
                    )
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.accent
                )
            )
        }

        // Must-do start reminder
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = PlanTapSize),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Must-do start reminder", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
                Text(
                    text = if (settings.slotReminder) "Notify at slot start" else "Off",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted
                )
            }
            Switch(
                checked = settings.slotReminder,
                onCheckedChange = { enabled ->
                    if (enabled) ensureNotificationPermissionIfNeeded()
                    store.updateSettings(settings.copy(slotReminder = enabled))
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.accent
                )
            )
        }

        HorizontalDivider(color = colors.line)

        // Weekly reset day
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Weekly reset day", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DAY_NAMES.forEachIndexed { idx, name ->
                    PlanChip(
                        label = name.take(3),
                        selected = settings.resetDay == idx,
                        onClick = { store.updateSettings(settings.copy(resetDay = idx)) }
                    )
                }
            }
        }

        // "Plan tomorrow" appears after
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = PlanTapSize)
                .clickable {
                    val parsed = Dates.parseTime(settings.planTomorrowAfter)
                    TimePickerDialog(
                        context,
                        { _, h, m ->
                            store.updateSettings(
                                settings.copy(planTomorrowAfter = Dates.formatTime(h, m))
                            )
                        },
                        parsed?.hour ?: 18,
                        parsed?.minute ?: 0,
                        true
                    ).show()
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("\"Plan tomorrow\" appears after", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
            Text(settings.planTomorrowAfter, style = MaterialTheme.typography.bodyLarge, color = colors.accent)
        }

        HorizontalDivider(color = colors.line)

        // Theme
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Theme", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> "System"
                        ThemeMode.LIGHT -> "Light"
                        ThemeMode.DARK -> "Dark"
                    }
                    PlanChip(
                        label = label,
                        selected = settings.theme == mode,
                        onClick = { store.updateSettings(settings.copy(theme = mode)) }
                    )
                }
            }
        }

        HorizontalDivider(color = colors.line)

        // Backup
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Backup", style = MaterialTheme.typography.bodyLarge, color = colors.fg)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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

        Spacer(modifier = Modifier.height(12.dp))
    }

    pendingImportJson?.let { json ->
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            containerColor = colors.surface,
            shape = RoundedCornerShape(PlanRadius),
            title = {
                Text("Replace all data with this backup?", style = MaterialTheme.typography.titleMedium, color = colors.fg)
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
