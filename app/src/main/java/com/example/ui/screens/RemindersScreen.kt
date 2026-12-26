package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CalendarSettings
import com.example.data.ReminderCategory
import com.example.data.ReminderItem
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCalendarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    settings: CalendarSettings,
    reminders: List<ReminderItem>,
    onAddClick: () -> Unit,
    onEditClick: (ReminderItem) -> Unit,
    onToggleEnabled: (ReminderItem, Boolean) -> Unit,
    onDeleteClick: (String) -> Unit,
    onUpdateMorningRoutine: (Boolean, Int, Int) -> Unit,
    onUpdateEveningRoutine: (Boolean, Int, Int) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalCalendarColors.current

    var hasNotifPermission by remember {
        mutableStateOf(ReminderScheduler.hasNotificationPermission(context))
    }
    var selectedFilter by remember { mutableStateOf<ReminderCategory?>(null) }
    var editingRoutine by remember { mutableStateOf<String?>(null) } // "morning" or "evening"

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted
        onShowMessage(
            if (granted) "Bildirim izni etkinleştirildi!" else "Bildirim izni reddedildi; ayarlardan açabilirsiniz.",
        )
    }

    val filtered = remember(reminders, selectedFilter) {
        if (selectedFilter == null) reminders
        else reminders.filter { it.categoryEnum == selectedFilter }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = maxWidth >= 680.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWide) 1040.dp else 620.dp),
            contentPadding = PaddingValues(
                start = if (isWide) 24.dp else 16.dp,
                end = if (isWide) 24.dp else 16.dp,
                top = 14.dp,
                bottom = 92.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "Hatırlatıcılar & Bildirim",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = "Günlük yaprak, oyun ve kişisel görev bildirimlerini yönet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Notification permission banner (Android 13+)
            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, colors.accentHeader.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.NotificationsOff,
                                    contentDescription = null,
                                    tint = colors.accentHeader,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Bildirim izni gerekli",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Günlük bilmeceleri ve kişisel hatırlatıcıları kaçırmamak için bildirimlere izin ver.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    permLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                                modifier = Modifier.testTag("request_notif_permission_button"),
                            ) {
                                Text("Bildirimlere İzin Ver")
                            }
                        }
                    }
                }
            }

            // Built-in Daily Routines card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Günlük Takvim & Oyun Rutini",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val morningRow: @Composable () -> Unit = {
                            RoutineRow(
                                icon = Icons.Outlined.WbSunny,
                                title = "Sabah Yaprak & Bilmece",
                                timeText = "%02d:%02d".format(
                                    settings.morningGameHour.toInt(),
                                    settings.morningGameMinute.toInt(),
                                ),
                                enabled = settings.morningGameEnabled,
                                onTimeClick = { editingRoutine = "morning" },
                                onToggle = { en ->
                                    onUpdateMorningRoutine(
                                        en,
                                        settings.morningGameHour.toInt(),
                                        settings.morningGameMinute.toInt(),
                                    )
                                },
                            )
                        }
                        val eveningRow: @Composable () -> Unit = {
                            RoutineRow(
                                icon = Icons.Outlined.NightlightRound,
                                title = "Akşam Görev Kontrolü",
                                timeText = "%02d:%02d".format(
                                    settings.eveningTaskHour.toInt(),
                                    settings.eveningTaskMinute.toInt(),
                                ),
                                enabled = settings.eveningTaskEnabled,
                                onTimeClick = { editingRoutine = "evening" },
                                onToggle = { en ->
                                    onUpdateEveningRoutine(
                                        en,
                                        settings.eveningTaskHour.toInt(),
                                        settings.eveningTaskMinute.toInt(),
                                    )
                                },
                            )
                        }

                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(modifier = Modifier.weight(1f)) { morningRow() }
                                Box(modifier = Modifier.weight(1f)) { eveningRow() }
                            }
                        } else {
                            morningRow()
                            Spacer(modifier = Modifier.height(8.dp))
                            eveningRow()
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                if (!ReminderScheduler.hasNotificationPermission(context) &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                ) {
                                    permLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val sent = ReminderScheduler.sendNotificationNow(
                                        context = context,
                                        notificationId = 8888,
                                        title = "Yaprak Takvim Hatırlatması",
                                        body = "Test bildirimi başarılı! Bugünün bilmecesi seni bekliyor.",
                                        withSound = true,
                                    )
                                    onShowMessage(
                                        if (sent) "Test bildirimi gönderildi" else "Bildirim gönderilemedi",
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("send_test_notification_button"),
                        ) {
                            Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Bildirimi Gönder")
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text("Tümü (${reminders.size})") },
                        )
                    }
                    items(ReminderCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedFilter == cat,
                            onClick = { selectedFilter = if (selectedFilter == cat) null else cat },
                            label = { Text(cat.labelTr) },
                        )
                    }
                }
            }

            // Reminders list or Empty State
            if (filtered.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Henüz hatırlatıcı eklenmemiş",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "Günlük görevlerin, özel günlerin veya oyun saatlerin için sağ alttaki + düğmesiyle yeni bir hatırlatıcı oluştur.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            } else if (isWide) {
                val pairs = filtered.chunked(2)
                items(pairs, key = { pair -> pair.joinToString("-") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { reminder ->
                            Box(modifier = Modifier.weight(1f)) {
                                ReminderCard(
                                    reminder = reminder,
                                    onEdit = { onEditClick(reminder) },
                                    onToggle = { onToggleEnabled(reminder, it) },
                                    onDelete = { onDeleteClick(reminder.id) },
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { reminder ->
                    ReminderCard(
                        reminder = reminder,
                        onEdit = { onEditClick(reminder) },
                        onToggle = { onToggleEnabled(reminder, it) },
                        onDelete = { onDeleteClick(reminder.id) },
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            containerColor = colors.accentHeader,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("fab_add_reminder"),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Hatırlatıcı Ekle")
        }
    }

    if (editingRoutine != null) {
        val isMorning = editingRoutine == "morning"
        val initialHour = if (isMorning) settings.morningGameHour.toInt() else settings.eveningTaskHour.toInt()
        val initialMin = if (isMorning) settings.morningGameMinute.toInt() else settings.eveningTaskMinute.toInt()
        val pickerState = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMin, is24Hour = true)

        AlertDialog(
            onDismissRequest = { editingRoutine = null },
            title = { Text(if (isMorning) "Sabah Hatırlatma Saati" else "Akşam Hatırlatma Saati") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(onClick = {
                    if (isMorning) {
                        onUpdateMorningRoutine(settings.morningGameEnabled, pickerState.hour, pickerState.minute)
                    } else {
                        onUpdateEveningRoutine(settings.eveningTaskEnabled, pickerState.hour, pickerState.minute)
                    }
                    editingRoutine = null
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingRoutine = null }) { Text("Vazgeç") }
            },
        )
    }
}

@Composable
private fun RoutineRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    timeText: String,
    enabled: Boolean,
    onTimeClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = colors.accentHeader, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Her gün • $timeText (değiştirmek için dokun)",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.accentHeader,
                    modifier = Modifier.clickable { onTimeClick() },
                )
            }
            Switch(checked = enabled, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun ReminderCard(
    reminder: ReminderItem,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (reminder.enabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = reminder.formattedTime,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (reminder.enabled) colors.accentHeader else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (reminder.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${reminder.categoryEnum.labelTr} • ${reminder.repeatEnum.labelTr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = reminder.enabled, onCheckedChange = onToggle)
            }
            if (reminder.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = reminder.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Sil",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
