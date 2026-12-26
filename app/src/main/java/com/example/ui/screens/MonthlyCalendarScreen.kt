package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.ViewDay
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarMode
import com.example.data.DailyContentProvider
import com.example.data.DailyGameProgress
import com.example.data.DailyNote
import com.example.data.FountainInkColor
import com.example.data.FountainNibSize
import com.example.data.FountainPenMark
import com.example.data.HolidayContentProvider
import com.example.data.HolidayEvent
import com.example.data.InkCodec
import com.example.data.InkStroke
import com.example.data.ReminderItem
import com.example.ui.GameSheetKind
import com.example.ui.components.CalendarModeSwitcher
import com.example.ui.components.DeskFlipCalendarBlock
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCalendarColors

private enum class PenToolMode(val labelTr: String) {
    FREEHAND("Serbest Yaz"),
    STAMP("Hızlı İşaret"),
}

@Composable
fun MonthlyCalendarScreen(
    selectedDateKey: String,
    visibleYear: Int,
    visibleMonth: Int,
    reminders: List<ReminderItem>,
    gameProgressMap: Map<String, DailyGameProgress>,
    dailyNotesMap: Map<String, DailyNote>,
    deskInkMap: Map<String, String>,
    onModeChange: (CalendarMode) -> Unit,
    onSelectDate: (String) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onJumpToday: () -> Unit,
    onOpenInTearOff: () -> Unit,
    onOpenGame: (GameSheetKind) -> Unit,
    onOpenHoliday: (HolidayEvent) -> Unit,
    onOpenNote: () -> Unit,
    onApplyPenMark: (String, FountainPenMark, FountainInkColor) -> Unit,
    onSaveDeskInkStrokes: (String, List<InkStroke>) -> Unit,
    onClearDeskInk: (String) -> Unit,
    onAddReminder: () -> Unit,
    onToggleReminderDone: (ReminderItem) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val todayKey = remember { DailyContentProvider.todayDateKey() }
    val selectedReminders = remember(reminders, selectedDateKey) {
        reminders.filter { DailyContentProvider.reminderAppliesToDate(it, selectedDateKey) }
    }
    val selectedProgress = gameProgressMap[selectedDateKey]
    val selectedNote = dailyNotesMap[selectedDateKey]

    val currentMonthKey = InkCodec.monthKey(visibleYear, visibleMonth)
    val currentStrokes = remember(deskInkMap[currentMonthKey]) {
        InkCodec.decode(deskInkMap[currentMonthKey].orEmpty())
    }

    var penModeActive by remember { mutableStateOf(false) }
    var penToolMode by remember { mutableStateOf(PenToolMode.FREEHAND) }
    var selectedMark by remember { mutableStateOf(FountainPenMark.CIRCLE) }
    var selectedInk by remember { mutableStateOf(FountainInkColor.ROYAL_BLUE) }
    var selectedNib by remember { mutableStateOf(FountainNibSize.MEDIUM) }

    val freehandActive = penModeActive && penToolMode == PenToolMode.FREEHAND
    val stampActive = penModeActive && penToolMode == PenToolMode.STAMP

    val calendarBlock: @Composable () -> Unit = {
        DeskFlipCalendarBlock(
            visibleYear = visibleYear,
            visibleMonth = visibleMonth,
            selectedDateKey = selectedDateKey,
            todayKey = todayKey,
            reminders = reminders,
            dailyNotesMap = dailyNotesMap,
            deskInkMap = deskInkMap,
            freehandModeActive = freehandActive,
            stampModeActive = stampActive,
            activeInk = selectedInk,
            activeNib = selectedNib,
            onSelectDate = { dateKey ->
                if (stampActive) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectDate(dateKey)
                    onApplyPenMark(dateKey, selectedMark, selectedInk)
                } else {
                    onSelectDate(dateKey)
                }
            },
            onShiftMonth = onShiftMonth,
            onAddStroke = { monthKey, stroke ->
                val existing = InkCodec.decode(deskInkMap[monthKey].orEmpty())
                onSaveDeskInkStrokes(monthKey, existing + stroke)
            },
        )
    }

    val companionColumn: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FountainPenToolbarCard(
                penModeActive = penModeActive,
                penToolMode = penToolMode,
                selectedMark = selectedMark,
                selectedInk = selectedInk,
                selectedNib = selectedNib,
                canUndoOrClear = currentStrokes.isNotEmpty(),
                freehandActive = freehandActive,
                stampActive = stampActive,
                onTogglePen = { penModeActive = !penModeActive },
                onToolModeChange = { penToolMode = it },
                onInkChange = { selectedInk = it },
                onNibChange = { selectedNib = it },
                onMarkChange = { selectedMark = it },
                onUndo = {
                    if (currentStrokes.isNotEmpty()) {
                        onSaveDeskInkStrokes(currentMonthKey, currentStrokes.dropLast(1))
                    }
                },
                onClear = { onClearDeskInk(currentMonthKey) },
            )

            DeskNoteCard(
                selectedDateKey = selectedDateKey,
                selectedNote = selectedNote,
                onOpenNote = onOpenNote,
            )

            DeskDaySummaryCard(
                selectedDateKey = selectedDateKey,
                selectedReminders = selectedReminders,
                selectedProgress = selectedProgress,
                onOpenInTearOff = onOpenInTearOff,
                onOpenGame = onOpenGame,
                onOpenHoliday = onOpenHoliday,
                onAddReminder = onAddReminder,
                onToggleReminderDone = onToggleReminderDone,
            )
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
            // Tablet / Foldable / Landscape 2-Pane Desk Calendar Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1180.dp)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            ) {
                DeskTopBar(onModeChange = onModeChange, onJumpToday = onJumpToday)
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        calendarBlock()
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        companionColumn()
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        } else {
            // Phone / Compact / Portrait Single-Column Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                DeskTopBar(onModeChange = onModeChange, onJumpToday = onJumpToday)
                Spacer(modifier = Modifier.height(14.dp))
                calendarBlock()
                Spacer(modifier = Modifier.height(14.dp))
                companionColumn()
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DeskTopBar(
    onModeChange: (CalendarMode) -> Unit,
    onJumpToday: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CalendarModeSwitcher(
            mode = CalendarMode.MONTHLY,
            onModeChange = onModeChange,
        )
        TextButton(onClick = onJumpToday) {
            Icon(Icons.Outlined.Today, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Bugün")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FountainPenToolbarCard(
    penModeActive: Boolean,
    penToolMode: PenToolMode,
    selectedMark: FountainPenMark,
    selectedInk: FountainInkColor,
    selectedNib: FountainNibSize,
    canUndoOrClear: Boolean,
    freehandActive: Boolean,
    stampActive: Boolean,
    onTogglePen: () -> Unit,
    onToolModeChange: (PenToolMode) -> Unit,
    onInkChange: (FountainInkColor) -> Unit,
    onNibChange: (FountainNibSize) -> Unit,
    onMarkChange: (FountainPenMark) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (penModeActive) 1.5.dp else 1.dp,
            color = if (penModeActive) Color(selectedInk.hex) else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onTogglePen() }
                    .padding(vertical = 4.dp)
                    .testTag("fountain_pen_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (penModeActive) {
                            Color(selectedInk.hex).copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Create,
                                contentDescription = "Dolma Kalem",
                                tint = if (penModeActive) Color(selectedInk.hex) else colors.accentHeader,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Dolma Kalem",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = when {
                                freehandActive -> "Serbest yazma açık • İstediğini çiz/yaz"
                                stampActive -> "Hızlı işaret açık • Güne dokun"
                                else -> "Tüm takvimin üzerine elinle yaz"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (penModeActive) Color(selectedInk.hex) else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = if (penModeActive) "Kapat" else "Aç",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (penModeActive) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            AnimatedVisibility(visible = penModeActive) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PenToolMode.entries.forEach { mode ->
                            FilterChip(
                                selected = penToolMode == mode,
                                onClick = { onToolModeChange(mode) },
                                label = {
                                    Text(
                                        text = if (mode == PenToolMode.FREEHAND) "✍️ ${mode.labelTr}" else "⭕ ${mode.labelTr}",
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pen_tool_${mode.name.lowercase()}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Mürekkep Rengi", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FountainInkColor.entries.forEach { ink ->
                            val isSel = selectedInk == ink
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(ink.hex))
                                        .border(
                                            width = if (isSel) 3.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape,
                                        )
                                        .clickable { onInkChange(ink) }
                                        .testTag("ink_${ink.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isSel) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = ink.labelTr,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = ink.labelTr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (penToolMode == PenToolMode.FREEHAND) {
                        Text("Kalem Ucu", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FountainNibSize.entries.forEach { nib ->
                                FilterChip(
                                    selected = selectedNib == nib,
                                    onClick = { onNibChange(nib) },
                                    label = { Text(nib.labelTr) },
                                    modifier = Modifier.testTag("nib_${nib.name.lowercase()}"),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onUndo,
                                enabled = canUndoOrClear,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ink_undo_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = "Geri al", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Geri Al")
                            }
                            OutlinedButton(
                                onClick = onClear,
                                enabled = canUndoOrClear,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ink_clear_button"),
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Temizle", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Temizle")
                            }
                        }
                    } else {
                        Text("İşaret Stili", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            listOf(
                                FountainPenMark.CIRCLE,
                                FountainPenMark.UNDERLINE,
                                FountainPenMark.CHECK,
                                FountainPenMark.CROSS,
                                FountainPenMark.NONE,
                            ).forEach { mark ->
                                FilterChip(
                                    selected = selectedMark == mark,
                                    onClick = { onMarkChange(mark) },
                                    label = { Text("${mark.symbol} ${mark.labelTr}") },
                                    modifier = Modifier.testTag("pen_mark_${mark.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeskNoteCard(
    selectedDateKey: String,
    selectedNote: DailyNote?,
    onOpenNote: () -> Unit,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenNote() }
            .testTag("desk_note_card"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = colors.brass.copy(alpha = 0.16f),
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (selectedNote != null && selectedNote.content.isNotBlank()) {
                        Text(selectedNote.moodEnum.emoji, fontSize = 18.sp)
                    } else {
                        Icon(Icons.Outlined.EditNote, contentDescription = null, tint = colors.brassDark)
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (selectedNote != null && selectedNote.content.isNotBlank()) {
                        "Masa Notu • ${DailyContentProvider.formatReadableDateTr(selectedDateKey)}"
                    } else {
                        "Bu Güne Kendine Not Bırak"
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = selectedNote?.content?.ifBlank { "Seçili gün için kısa bir not yaz..." }
                        ?: "Seçili gün için kısa bir not veya hatırlatma yaz...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Text(
                text = if (selectedNote != null && selectedNote.content.isNotBlank()) "Düzenle" else "Yaz",
                style = MaterialTheme.typography.labelLarge,
                color = colors.accentHeader,
            )
        }
    }
}

@Composable
private fun DeskDaySummaryCard(
    selectedDateKey: String,
    selectedReminders: List<ReminderItem>,
    selectedProgress: DailyGameProgress?,
    onOpenInTearOff: () -> Unit,
    onOpenGame: (GameSheetKind) -> Unit,
    onOpenHoliday: (HolidayEvent) -> Unit,
    onAddReminder: () -> Unit,
    onToggleReminderDone: (ReminderItem) -> Unit,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DailyContentProvider.formatReadableDateTr(selectedDateKey),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${selectedReminders.size} hatırlatıcı • ${selectedProgress?.completedCount ?: 0}/3 mini oyun",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = onOpenInTearOff,
                    modifier = Modifier.testTag("open_in_tear_off_button"),
                ) {
                    Icon(Icons.Outlined.ViewDay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Yaprakta Aç")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val selectedHoliday = remember(selectedDateKey) {
                HolidayContentProvider.holidayForDateKey(selectedDateKey)
            }
            if (selectedHoliday != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.brass.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, colors.brass.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenHoliday(selectedHoliday) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(selectedHoliday.emoji, fontSize = 18.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(selectedHoliday.title, style = MaterialTheme.typography.labelLarge)
                            Text(
                                "Özel mini oyun oyna, tema kazan!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text("Oyna →", style = MaterialTheme.typography.labelLarge, color = colors.accentHeader)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CompactStatusChip(
                    label = "Bilmece",
                    icon = Icons.Outlined.AutoAwesome,
                    done = selectedProgress?.riddleSolved == true,
                    onClick = { onOpenGame(GameSheetKind.RIDDLE) },
                    modifier = Modifier.weight(1f),
                )
                CompactStatusChip(
                    label = "Bulmaca",
                    icon = Icons.Outlined.Extension,
                    done = selectedProgress?.puzzleSolved == true,
                    onClick = { onOpenGame(GameSheetKind.PUZZLE) },
                    modifier = Modifier.weight(1f),
                )
                CompactStatusChip(
                    label = "Görev",
                    icon = Icons.Outlined.TaskAlt,
                    done = selectedProgress?.taskCompleted == true,
                    onClick = { onOpenGame(GameSheetKind.TASK) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Hatırlatıcılar", style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = onAddReminder) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Ekle")
                }
            }

            if (selectedReminders.isEmpty()) {
                Text(
                    text = "Seçili gün için planlanmış hatırlatıcı bulunmuyor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            } else {
                selectedReminders.forEach { reminder ->
                    val isDone = selectedDateKey in reminder.completedDates
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleReminderDone(reminder) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (isDone) "Tamamlandı" else "Tamamla",
                            tint = if (isDone) colors.completed else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = reminder.formattedTime,
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentHeader,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStatusChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    done: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (done) colors.completedContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (done) Icons.Outlined.CheckCircle else icon,
                contentDescription = label,
                tint = if (done) colors.completed else colors.accentHeader,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (done) colors.completed else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
