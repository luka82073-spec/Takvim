package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.ViewDay
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarMode
import com.example.data.DailyContentProvider
import com.example.data.DailyGameProgress
import com.example.data.DailyNote
import com.example.data.LeafMood
import com.example.data.PuzzleKind
import com.example.data.ReminderCategory
import com.example.data.ReminderItem
import com.example.data.RepeatType
import com.example.ui.GameSheetKind
import com.example.ui.theme.LocalCalendarColors

@Composable
fun CalendarModeSwitcher(
    mode: CalendarMode,
    onModeChange: (CalendarMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CalendarMode.entries.forEach { item ->
                val selected = mode == item
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.accentHeader else Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onModeChange(item) }
                        .testTag(if (item == CalendarMode.TEAR_OFF) "mode_tear_off_button" else "mode_monthly_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (item == CalendarMode.TEAR_OFF) Icons.Outlined.ViewDay else Icons.Outlined.CalendarMonth,
                            contentDescription = item.labelTr,
                            tint = if (selected) colors.onAccentHeader else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (item == CalendarMode.TEAR_OFF) "Yaprak" else "Masa",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.onAccentHeader else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GamePlaySheet(
    dateKey: String,
    kind: GameSheetKind,
    progress: DailyGameProgress?,
    onDismiss: () -> Unit,
    onRiddleSolved: (Int) -> Unit,
    onPuzzleSolved: () -> Unit,
    onTaskSaved: (Boolean, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activities = remember(dateKey) { DailyContentProvider.getActivitiesForDate(dateKey) }
    val colors = LocalCalendarColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (kind) {
                                    GameSheetKind.RIDDLE -> Icons.Outlined.AutoAwesome
                                    GameSheetKind.PUZZLE -> Icons.Outlined.Extension
                                    GameSheetKind.TASK -> Icons.Outlined.TaskAlt
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = kind.labelTr,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = DailyContentProvider.formatReadableDateTr(dateKey),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Kapat")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (kind) {
                GameSheetKind.RIDDLE -> {
                    val riddle = activities.riddle
                    val alreadySolved = progress?.riddleSolved == true
                    var showHint by remember(dateKey) { mutableStateOf(false) }
                    var answerInput by remember(dateKey) { mutableStateOf("") }
                    var feedback by remember(dateKey) { mutableStateOf<String?>(null) }
                    var solvedNow by remember(dateKey) { mutableStateOf(alreadySolved) }
                    var showOptions by remember(dateKey) { mutableStateOf(false) }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "“${riddle.question}”",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (solvedNow) {
                        SolvedBanner(text = "Doğru cevap: ${riddle.answer} • Harikasın!")
                    } else {
                        OutlinedTextField(
                            value = answerInput,
                            onValueChange = {
                                answerInput = it
                                feedback = null
                            },
                            label = { Text("Cevabını yaz") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("riddle_answer_input"),
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showHint = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("riddle_hint_button"),
                            ) {
                                Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("İpucu Al")
                            }
                            OutlinedButton(
                                onClick = { showOptions = !showOptions },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(if (showOptions) "Şıkları Gizle" else "Şıkları Göster")
                            }
                        }

                        AnimatedVisibility(visible = showHint) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.brass.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                            ) {
                                Text(
                                    text = "İpucu: ${riddle.hint}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        AnimatedVisibility(visible = showOptions) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                riddle.options.forEach { opt ->
                                    FilterChip(
                                        selected = answerInput == opt,
                                        onClick = {
                                            answerInput = opt
                                            feedback = null
                                        },
                                        label = { Text(opt) },
                                    )
                                }
                            }
                        }

                        if (feedback != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = feedback ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val norm = DailyContentProvider.normalizeTurkish(answerInput)
                                val matched = riddle.acceptedKeywords.any { norm == it || norm.contains(it) } ||
                                    norm == DailyContentProvider.normalizeTurkish(riddle.answer)
                                if (matched) {
                                    solvedNow = true
                                    onRiddleSolved(if (showHint) 1 else 0)
                                } else {
                                    feedback = "Tam değil gibi! Bir kez daha dene ya da ipucu al."
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("riddle_submit_button"),
                        ) {
                            Text("Cevabı Kontrol Et (+30 Puan)")
                        }
                    }
                }

                GameSheetKind.PUZZLE -> {
                    val puzzle = activities.puzzle
                    val alreadySolved = progress?.puzzleSolved == true
                    var solvedNow by remember(dateKey) { mutableStateOf(alreadySolved) }
                    var showHint by remember(dateKey) { mutableStateOf(false) }
                    var feedback by remember(dateKey) { mutableStateOf<String?>(null) }

                    Text(
                        text = puzzle.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.accentHeader,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = puzzle.prompt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (solvedNow) {
                        SolvedBanner(text = "Çözüm: ${puzzle.answer} • Bulmaca tamamlandı!")
                    } else if (puzzle.kind == PuzzleKind.WORD_SCRAMBLE) {
                        val pickedIndices = remember(dateKey) { mutableStateListOf<Int>() }
                        val builtWord = pickedIndices.map { puzzle.scrambledLetters[it] }.joinToString("")

                        // Built word slot
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.5.dp, colors.accentHeader.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (builtWord.isEmpty()) "Harflere dokunarak kelimeyi oluştur" else builtWord,
                                    style = if (builtWord.isEmpty()) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.headlineMedium,
                                    color = if (builtWord.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    letterSpacing = if (builtWord.isEmpty()) 0.sp else 4.sp,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Letter tiles
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            puzzle.scrambledLetters.forEachIndexed { idx, ch ->
                                val used = idx in pickedIndices
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (used) MaterialTheme.colorScheme.surfaceVariant else colors.accentHeader,
                                    shadowElevation = if (used) 0.dp else 3.dp,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clickable(enabled = !used) {
                                            pickedIndices.add(idx)
                                            feedback = null
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = ch.toString(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) else Color.White,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { if (pickedIndices.isNotEmpty()) pickedIndices.removeAt(pickedIndices.lastIndex) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.Backspace, contentDescription = "Sil", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sil")
                            }
                            OutlinedButton(
                                onClick = { pickedIndices.clear() },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = "Sıfırla", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sıfırla")
                            }
                            OutlinedButton(
                                onClick = { showHint = true },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.Lightbulb, contentDescription = "İpucu", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("İpucu")
                            }
                        }

                        AnimatedVisibility(visible = showHint) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.brass.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                            ) {
                                Text(
                                    text = "İpucu: ${puzzle.hint}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        if (feedback != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = feedback ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (DailyContentProvider.normalizeTurkish(builtWord) ==
                                    DailyContentProvider.normalizeTurkish(puzzle.answer)
                                ) {
                                    solvedNow = true
                                    onPuzzleSolved()
                                } else {
                                    feedback = "Bu sıralama doğru değil, tekrar dene!"
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("puzzle_submit_button"),
                        ) {
                            Text("Kelimeyi Doğrula (+35 Puan)")
                        }
                    } else {
                        var selectedOpt by remember(dateKey) { mutableStateOf("") }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            puzzle.options.forEach { option ->
                                val isSel = selectedOpt == option
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        width = if (isSel) 2.dp else 1.dp,
                                        color = if (isSel) colors.accentHeader else MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedOpt = option
                                            feedback = null
                                        },
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(onClick = { showHint = true }) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("İpucu Göster")
                        }
                        AnimatedVisibility(visible = showHint) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.brass.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "İpucu: ${puzzle.hint}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        if (feedback != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = feedback ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                if (selectedOpt == puzzle.answer) {
                                    solvedNow = true
                                    onPuzzleSolved()
                                } else {
                                    feedback = if (selectedOpt.isEmpty()) "Lütfen bir seçenek belirle." else "Bir kez daha düşün!"
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("puzzle_option_submit_button"),
                        ) {
                            Text("Yanıtı Onayla (+35 Puan)")
                        }
                    }
                }

                GameSheetKind.TASK -> {
                    val task = activities.task
                    var completed by remember(dateKey, progress?.taskCompleted) {
                        mutableStateOf(progress?.taskCompleted == true)
                    }
                    var noteText by remember(dateKey, progress?.taskNote) {
                        mutableStateOf(progress?.taskNote ?: "")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = task.categoryLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = "⏱ ${task.durationLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { if (it.length <= 400) noteText = it },
                        label = { Text("Kısa notun (isteğe bağlı)") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    if (completed) {
                        SolvedBanner(text = "Bugünün görevini tamamladın!")
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Button(
                        onClick = {
                            completed = true
                            onTaskSaved(true, noteText)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (completed) colors.completed else colors.accentHeader,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("task_complete_button"),
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (completed) "Notu Güncelle" else "Görevi Tamamla (+25 Puan)")
                    }
                }
            }
        }
    }
}

@Composable
private fun SolvedBanner(text: String) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.completedContainer,
        border = BorderStroke(1.dp, colors.completed.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = colors.completed,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = colors.completed,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditorSheet(
    defaultDateKey: String,
    editing: ReminderItem?,
    onDismiss: () -> Unit,
    onSave: (
        editingId: String?,
        title: String,
        note: String,
        category: ReminderCategory,
        dateKey: String,
        hour: Int,
        minute: Int,
        repeatType: RepeatType,
        repeatDays: List<Int>,
        enabled: Boolean,
        notifySound: Boolean,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = LocalCalendarColors.current

    var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
    var note by remember(editing) { mutableStateOf(editing?.note ?: "") }
    var category by remember(editing) { mutableStateOf(editing?.categoryEnum ?: ReminderCategory.GENERAL) }
    var hour by remember(editing) { mutableIntStateOf(editing?.hour?.toInt() ?: 9) }
    var minute by remember(editing) { mutableIntStateOf(editing?.minute?.toInt() ?: 0) }
    var repeatType by remember(editing) { mutableStateOf(editing?.repeatEnum ?: RepeatType.DAILY) }
    val selectedDays = remember(editing) {
        mutableStateListOf<Int>().apply {
            editing?.repeatDays?.map { it.toInt() }?.let { addAll(it) }
            if (isEmpty()) addAll(listOf(1, 2, 3, 4, 5))
        }
    }
    var enabled by remember(editing) { mutableStateOf(editing?.enabled ?: true) }
    var notifySound by remember(editing) { mutableStateOf(editing?.notifySound ?: true) }
    var showTimePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (editing == null) "Yeni Hatırlatıcı" else "Hatırlatıcıyı Düzenle",
                    style = MaterialTheme.typography.titleLarge,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Kapat")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("Hatırlatıcı başlığı") },
                placeholder = { Text("Örn: Sabah çayı ve günün bilmecesi") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reminder_title_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 500) note = it },
                label = { Text("Not (isteğe bağlı)") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Time selector card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTimePicker = true }
                    .testTag("reminder_time_picker_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.accentHeader)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Bildirim Saati", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = "%02d:%02d".format(hour, minute),
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.accentHeader,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ReminderCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.labelTr) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Tekrar Sıklığı", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                RepeatType.entries.forEach { rep ->
                    FilterChip(
                        selected = repeatType == rep,
                        onClick = { repeatType = rep },
                        label = { Text(rep.labelTr) },
                    )
                }
            }

            AnimatedVisibility(visible = repeatType == RepeatType.ONCE) {
                Text(
                    text = "Tarih: ${DailyContentProvider.formatReadableDateTr(editing?.dateKey?.ifBlank { defaultDateKey } ?: defaultDateKey)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            AnimatedVisibility(visible = repeatType == RepeatType.CUSTOM) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    DailyContentProvider.weekdayHeadersShortTr.forEachIndexed { idx, label ->
                        val dayIndex = idx + 1
                        val isSel = dayIndex in selectedDays
                        Surface(
                            shape = CircleShape,
                            color = if (isSel) colors.accentHeader else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .clickable {
                                    if (isSel) selectedDays.remove(dayIndex) else selectedDays.add(dayIndex)
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label.take(2),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Bildirim Sesi ve Titreşim", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = notifySound, onCheckedChange = { notifySound = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Hatırlatıcı Aktif", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    val targetDate = editing?.dateKey?.ifBlank { defaultDateKey } ?: defaultDateKey
                    onSave(
                        editing?.id,
                        title,
                        note,
                        category,
                        targetDate,
                        hour,
                        minute,
                        repeatType,
                        if (repeatType == RepeatType.CUSTOM) selectedDays.sorted() else emptyList(),
                        enabled,
                        notifySound,
                    )
                    onDismiss()
                },
                enabled = title.trim().isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reminder_save_button"),
            ) {
                Text(if (editing == null) "Hatırlatıcıyı Kaydet" else "Değişiklikleri Kaydet")
            }
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Saat Seç") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(onClick = {
                    hour = pickerState.hour
                    minute = pickerState.minute
                    showTimePicker = false
                }) {
                    Text("Tamam")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Vazgeç")
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DailyNoteSheet(
    dateKey: String,
    existing: DailyNote?,
    onDismiss: () -> Unit,
    onSave: (String, LeafMood) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = LocalCalendarColors.current
    var text by remember(existing, dateKey) { mutableStateOf(existing?.content ?: "") }
    var mood by remember(existing, dateKey) { mutableStateOf(existing?.moodEnum ?: LeafMood.CALM) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Günlük Not",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = DailyContentProvider.formatReadableDateTr(dateKey),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text("Bugünün Ruh Hali", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LeafMood.entries.forEach { m ->
                    FilterChip(
                        selected = mood == m,
                        onClick = { mood = m },
                        label = { Text("${m.emoji} ${m.labelTr}") },
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 800) text = it },
                label = { Text("Bu güne ne not bırakmak istersin?") },
                minLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_note_input"),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    onSave(text, mood)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("daily_note_save_button"),
            ) {
                Text("Notu Kaydet")
            }
        }
    }
}
