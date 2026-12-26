package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarDateInfo
import com.example.data.CalendarMode
import com.example.data.CalendarSettings
import com.example.data.DailyContentProvider
import com.example.data.DailyGameProgress
import com.example.data.DailyNote
import com.example.data.HolidayContentProvider
import com.example.data.HolidayEvent
import com.example.data.ReminderItem
import com.example.ui.GameSheetKind
import com.example.ui.components.CalendarModeSwitcher
import com.example.ui.components.WallTearOffBlock
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCalendarColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun TearOffCalendarScreen(
    dateKey: String,
    settings: CalendarSettings,
    reminders: List<ReminderItem>,
    gameProgress: DailyGameProgress?,
    dailyNote: DailyNote?,
    onModeChange: (CalendarMode) -> Unit,
    onStepDay: (Int) -> Unit,
    onJumpToday: () -> Unit,
    onOpenGame: (GameSheetKind) -> Unit,
    onOpenHoliday: (HolidayEvent) -> Unit,
    onOpenNote: () -> Unit,
    onAddReminder: () -> Unit,
    onToggleReminderDone: (ReminderItem) -> Unit,
) {
    val colors = LocalCalendarColors.current

    val info = remember(dateKey) { DailyContentProvider.getDateInfo(dateKey) }
    val nextDateKey = remember(dateKey) { DailyContentProvider.shiftDateKey(dateKey, 1) }
    val nextInfo = remember(nextDateKey) { DailyContentProvider.getDateInfo(nextDateKey) }
    val holidayForDay = remember(dateKey) { HolidayContentProvider.holidayForDateKey(dateKey) }
    val todayKey = remember { DailyContentProvider.todayDateKey() }
    val dayReminders = remember(reminders, dateKey) {
        reminders.filter { DailyContentProvider.reminderAppliesToDate(it, dateKey) }
    }

    var currentTimeText by remember { mutableStateOf("") }
    LaunchedEffect(settings.showClockSeconds) {
        val pattern = if (settings.showClockSeconds) "HH:mm:ss" else "HH:mm"
        val fmt = SimpleDateFormat(pattern, Locale("tr", "TR"))
        while (true) {
            currentTimeText = fmt.format(Date())
            delay(1000L)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isTwoPane = maxWidth >= 820.dp

        if (isTwoPane) {
            // Tablet / Foldable / Landscape 2-Pane Canonical Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1140.dp)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            ) {
                TearOffTopBar(
                    streak = settings.currentStreak,
                    onModeChange = onModeChange,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        WallCalendarPane(
                            info = info,
                            nextInfo = nextInfo,
                            dateKey = dateKey,
                            todayKey = todayKey,
                            currentTimeText = currentTimeText,
                            settings = settings,
                            onStepDay = onStepDay,
                            onJumpToday = onJumpToday,
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        TearOffCompanionPane(
                            dateKey = dateKey,
                            settings = settings,
                            holidayForDay = holidayForDay,
                            gameProgress = gameProgress,
                            dailyNote = dailyNote,
                            dayReminders = dayReminders,
                            onOpenGame = onOpenGame,
                            onOpenHoliday = onOpenHoliday,
                            onOpenNote = onOpenNote,
                            onAddReminder = onAddReminder,
                            onToggleReminderDone = onToggleReminderDone,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        } else {
            // Phone / Compact / Portrait Single-Column Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TearOffTopBar(
                    streak = settings.currentStreak,
                    onModeChange = onModeChange,
                )
                Spacer(modifier = Modifier.height(6.dp))
                WallCalendarPane(
                    info = info,
                    nextInfo = nextInfo,
                    dateKey = dateKey,
                    todayKey = todayKey,
                    currentTimeText = currentTimeText,
                    settings = settings,
                    onStepDay = onStepDay,
                    onJumpToday = onJumpToday,
                )
                Spacer(modifier = Modifier.height(10.dp))
                TearOffCompanionPane(
                    dateKey = dateKey,
                    settings = settings,
                    holidayForDay = holidayForDay,
                    gameProgress = gameProgress,
                    dailyNote = dailyNote,
                    dayReminders = dayReminders,
                    onOpenGame = onOpenGame,
                    onOpenHoliday = onOpenHoliday,
                    onOpenNote = onOpenNote,
                    onAddReminder = onAddReminder,
                    onToggleReminderDone = onToggleReminderDone,
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun TearOffTopBar(
    streak: Long,
    onModeChange: (CalendarMode) -> Unit,
) {
    val colors = LocalCalendarColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CalendarModeSwitcher(
            mode = CalendarMode.TEAR_OFF,
            onModeChange = onModeChange,
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.brass.copy(alpha = 0.16f),
        ) {
            Text(
                text = "🔥 $streak gün",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
        }
    }
}

@Composable
private fun WallCalendarPane(
    info: CalendarDateInfo,
    nextInfo: CalendarDateInfo,
    dateKey: String,
    todayKey: String,
    currentTimeText: String,
    settings: CalendarSettings,
    onStepDay: (Int) -> Unit,
    onJumpToday: () -> Unit,
) {
    WallTearOffBlock(
        currentInfo = info,
        nextInfo = nextInfo,
        currentTimeText = currentTimeText,
        settings = settings,
        onTearNextDay = { onStepDay(1) },
    )
    Spacer(modifier = Modifier.height(14.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = { onStepDay(-1) },
            modifier = Modifier.testTag("prev_day_button"),
        ) {
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "Önceki gün",
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text("Önceki Gün")
        }

        if (dateKey != todayKey) {
            TextButton(
                onClick = onJumpToday,
                modifier = Modifier.testTag("back_today_button"),
            ) {
                Icon(Icons.Outlined.Today, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Bugüne Dön")
            }
        } else {
            Text(
                text = "Duvar Takvimi • Aşağı Çek",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TearOffCompanionPane(
    dateKey: String,
    settings: CalendarSettings,
    holidayForDay: HolidayEvent?,
    gameProgress: DailyGameProgress?,
    dailyNote: DailyNote?,
    dayReminders: List<ReminderItem>,
    onOpenGame: (GameSheetKind) -> Unit,
    onOpenHoliday: (HolidayEvent) -> Unit,
    onOpenNote: () -> Unit,
    onAddReminder: () -> Unit,
    onToggleReminderDone: (ReminderItem) -> Unit,
) {
    val colors = LocalCalendarColors.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (holidayForDay != null) {
            val unlocked = settings.isThemeUnlocked(holidayForDay.unlockTheme)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (unlocked) colors.completedContainer else colors.brass.copy(alpha = 0.16f),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (unlocked) colors.completed.copy(alpha = 0.5f) else colors.brass,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenHoliday(holidayForDay) }
                    .testTag("leaf_holiday_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(46.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(holidayForDay.emoji, fontSize = 24.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${holidayForDay.title} Özel Oyunu",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (unlocked) {
                                "${holidayForDay.unlockTheme.labelTr} teması kazanıldı! Tekrar oyna."
                            } else {
                                "Oyna ve ${holidayForDay.unlockTheme.labelTr} temasını kazan!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (unlocked) colors.completed else colors.accentHeader,
                    ) {
                        Text(
                            text = if (unlocked) "Açık" else "Oyna",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Günün Mini Oyunları",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${gameProgress?.completedCount ?: 0}/3 Tamamlandı",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentHeader,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiniGameTile(
                        label = "Bilmece",
                        icon = Icons.Outlined.AutoAwesome,
                        done = gameProgress?.riddleSolved == true,
                        onClick = { onOpenGame(GameSheetKind.RIDDLE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leaf_game_riddle"),
                    )
                    MiniGameTile(
                        label = "Bulmaca",
                        icon = Icons.Outlined.Extension,
                        done = gameProgress?.puzzleSolved == true,
                        onClick = { onOpenGame(GameSheetKind.PUZZLE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leaf_game_puzzle"),
                    )
                    MiniGameTile(
                        label = "Görev",
                        icon = Icons.Outlined.TaskAlt,
                        done = gameProgress?.taskCompleted == true,
                        onClick = { onOpenGame(GameSheetKind.TASK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leaf_game_task"),
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenNote() }
                .testTag("leaf_note_card"),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.brass.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (dailyNote != null && dailyNote.content.isNotBlank()) {
                            Text(dailyNote.moodEnum.emoji, fontSize = 18.sp)
                        } else {
                            Icon(Icons.Outlined.EditNote, contentDescription = null, tint = colors.brassDark)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (dailyNote != null && dailyNote.content.isNotBlank()) {
                            "Günlük Not • ${dailyNote.moodEnum.labelTr}"
                        } else {
                            "Bu Yaprağa Not Bırak"
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = dailyNote?.content?.ifBlank { "Bugünden küçük bir anı veya hedef yaz..." }
                            ?: "Bugünden küçük bir anı veya hedef yaz...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = colors.accentHeader,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Günün Hatırlatmaları",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    TextButton(
                        onClick = onAddReminder,
                        modifier = Modifier.testTag("leaf_add_reminder_button"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Ekle")
                    }
                }

                if (dayReminders.isEmpty()) {
                    Text(
                        text = "Bu gün için hatırlatıcı yok. Sağ üstten kolayca ekleyebilirsin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    dayReminders.forEach { reminder ->
                        val isDone = dateKey in reminder.completedDates
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleReminderDone(reminder) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = if (isDone) "Tamamlandı" else "Tamamla",
                                tint = if (isDone) colors.completed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reminder.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    ),
                                    color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${reminder.categoryEnum.labelTr} • ${reminder.repeatEnum.labelTr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = reminder.formattedTime,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accentHeader,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniGameTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    done: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (done) colors.completedContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (done) colors.completed.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.clickable { onClick() },
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = if (done) Icons.Outlined.CheckCircle else icon,
                contentDescription = label,
                tint = if (done) colors.completed else colors.accentHeader,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (done) colors.completed else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (done) "Çözüldü" else "Oyna",
                style = MaterialTheme.typography.bodySmall,
                color = if (done) colors.completed else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
