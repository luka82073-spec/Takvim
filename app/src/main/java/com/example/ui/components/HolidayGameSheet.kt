package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.HolidayEvent
import com.example.data.HolidayMiniGameType
import com.example.data.PaperTheme
import com.example.ui.theme.LocalCalendarColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayGameSheet(
    holiday: HolidayEvent,
    alreadyUnlocked: Boolean,
    onDismiss: () -> Unit,
    onCompleted: (HolidayEvent) -> Unit,
    onApplyTheme: (PaperTheme) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = LocalCalendarColors.current
    var finished by remember(holiday.id) { mutableStateOf(false) }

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
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(holiday.emoji, fontSize = 22.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(holiday.gameTitle, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${holiday.title} • ${holiday.dateLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Kapat")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Theme reward chip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.brass.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, colors.brass.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = colors.brassDark, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (alreadyUnlocked || finished) {
                            "Ödül Kazanıldı: ${holiday.unlockTheme.emoji} ${holiday.unlockTheme.labelTr} teması açık!"
                        } else {
                            "Ödül: ${holiday.unlockTheme.emoji} ${holiday.unlockTheme.labelTr} teması + ${holiday.rewardPoints} Puan"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (finished) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.completedContainer,
                    border = BorderStroke(1.dp, colors.completed.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.completed,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Tebrikler! ${holiday.emoji}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.completed,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${holiday.unlockTheme.labelTr} takvim teması açıldı! Hemen takvimine uygulayabilirsin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                onApplyTheme(holiday.unlockTheme)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("apply_unlocked_theme_button"),
                        ) {
                            Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Temayı Hemen Uygula")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { finished = false },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tekrar Oyna")
                        }
                    }
                }
            } else {
                when (holiday.gameType) {
                    HolidayMiniGameType.MEMORY_MATCH -> {
                        MemoryMatchGameBody(
                            symbols = holiday.memorySymbols,
                            onWin = {
                                finished = true
                                onCompleted(holiday)
                            },
                        )
                    }
                    HolidayMiniGameType.QUIZ -> {
                        HolidayQuizGameBody(
                            holiday = holiday,
                            onWin = {
                                finished = true
                                onCompleted(holiday)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryMatchGameBody(
    symbols: List<String>,
    onWin: () -> Unit,
) {
    val colors = LocalCalendarColors.current
    var roundKey by remember { mutableIntStateOf(0) }
    val deck = remember(symbols, roundKey) {
        (symbols + symbols).shuffled()
    }
    val matchedIndices = remember(roundKey) { mutableStateListOf<Int>() }
    val flippedIndices = remember(roundKey) { mutableStateListOf<Int>() }
    var moves by remember(roundKey) { mutableIntStateOf(0) }
    var checking by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(flippedIndices.size, roundKey) {
        if (flippedIndices.size == 2 && !checking) {
            checking = true
            moves += 1
            val first = flippedIndices[0]
            val second = flippedIndices[1]
            if (deck[first] == deck[second]) {
                matchedIndices.add(first)
                matchedIndices.add(second)
                flippedIndices.clear()
                checking = false
                if (matchedIndices.size == deck.size) {
                    delay(350L)
                    onWin()
                }
            } else {
                delay(650L)
                flippedIndices.clear()
                checking = false
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Eşleşen: ${matchedIndices.size / 2} / ${symbols.size}",
                style = MaterialTheme.typography.titleSmall,
                color = colors.accentHeader,
            )
            Text(
                text = "Hamle: $moves",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Aynı sembollere sahip kartları eşleştirerek bayram temasını aç!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(14.dp))

        // 4 x 3 grid
        val rows = deck.indices.chunked(4)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowIndices ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowIndices.forEach { idx ->
                        val isMatched = idx in matchedIndices
                        val isFlipped = idx in flippedIndices || isMatched
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isMatched -> colors.completedContainer
                                isFlipped -> MaterialTheme.colorScheme.primaryContainer
                                else -> colors.accentHeader
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isMatched) colors.completed else MaterialTheme.colorScheme.outline,
                            ),
                            shadowElevation = if (isFlipped) 1.dp else 4.dp,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable(enabled = !isFlipped && !checking && flippedIndices.size < 2) {
                                    flippedIndices.add(idx)
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isFlipped) {
                                    Text(deck[idx], fontSize = 28.sp)
                                } else {
                                    Text(
                                        text = "?",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(onClick = { roundKey += 1 }) {
            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Kartları Karıştır")
        }
    }
}

@Composable
private fun HolidayQuizGameBody(
    holiday: HolidayEvent,
    onWin: () -> Unit,
) {
    val colors = LocalCalendarColors.current
    var qIndex by remember(holiday.id) { mutableIntStateOf(0) }
    var feedback by remember(holiday.id) { mutableStateOf<String?>(null) }
    var wrongSelected by remember(holiday.id) { mutableStateOf(-1) }
    val question = holiday.quizQuestions.getOrNull(qIndex) ?: return

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Soru ${qIndex + 1} / ${holiday.quizQuestions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.accentHeader,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                holiday.quizQuestions.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .size(width = if (i == qIndex) 20.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    i < qIndex -> colors.completed
                                    i == qIndex -> colors.accentHeader
                                    else -> MaterialTheme.colorScheme.outline
                                },
                            ),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(18.dp),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            question.options.forEachIndexed { idx, opt ->
                val isWrong = wrongSelected == idx
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isWrong) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        width = if (isWrong) 2.dp else 1.dp,
                        color = if (isWrong) colors.accentHeader else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (idx == question.correctIndex) {
                                wrongSelected = -1
                                feedback = null
                                if (qIndex + 1 >= holiday.quizQuestions.size) {
                                    onWin()
                                } else {
                                    qIndex += 1
                                }
                            } else {
                                wrongSelected = idx
                                feedback = "Bir kez daha dene!"
                            }
                        },
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
            }
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feedback ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.accentHeader,
            )
        }
    }
}
