package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CalendarSettings
import com.example.data.DailyContentProvider
import com.example.data.DailyGameProgress
import com.example.data.HolidayContentProvider
import com.example.data.HolidayEvent
import com.example.ui.GameSheetKind
import com.example.ui.theme.LocalCalendarColors
import androidx.compose.ui.unit.sp

@Composable
fun MiniGamesScreen(
    selectedDateKey: String,
    settings: CalendarSettings,
    gameProgressMap: Map<String, DailyGameProgress>,
    onSelectDate: (String) -> Unit,
    onOpenGame: (GameSheetKind) -> Unit,
    onOpenHoliday: (HolidayEvent) -> Unit,
) {
    val colors = LocalCalendarColors.current
    val activities = remember(selectedDateKey) { DailyContentProvider.getActivitiesForDate(selectedDateKey) }
    val progress = gameProgressMap[selectedDateKey]
    val completedCount = progress?.completedCount ?: 0

    val todayKey = remember { DailyContentProvider.todayDateKey() }
    val recentWeekKeys = remember(todayKey) {
        (-6..0).map { DailyContentProvider.shiftDateKey(todayKey, it) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isWide = maxWidth >= 680.dp
        val isTablet = maxWidth >= 880.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isTablet) 1080.dp else if (isWide) 840.dp else 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWide) 24.dp else 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "Günlük Oyunlar",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Her yaprakta zihnini tazeleyen bilmece, bulmaca ve görevler",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Editorial Banner Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_games_banner_1798296619214)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_games_banner_1798296619214,
                        contentDescription = "Bulmaca ve bilmece illüstrasyonu",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (isWide) 16f / 5.2f else 16f / 7.5f),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
                                )
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatPill(
                                icon = Icons.Outlined.LocalFireDepartment,
                                value = "${settings.currentStreak} Gün",
                                label = "Seri",
                            )
                            StatPill(
                                icon = Icons.Outlined.Star,
                                value = "${settings.totalPoints}",
                                label = "Puan",
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.accentHeader,
                        ) {
                            Text(
                                text = "$completedCount / 3",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 7-day strip selector
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Son 7 Günlük Yapraklar",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = DailyContentProvider.formatReadableDateTr(selectedDateKey),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.accentHeader,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        recentWeekKeys.forEach { dk ->
                            val dInfo = remember(dk) { DailyContentProvider.getDateInfo(dk) }
                            val isSel = dk == selectedDateKey
                            val count = gameProgressMap[dk]?.completedCount ?: 0

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isSel -> colors.accentHeader
                                    count == 3 -> colors.completedContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                                    .clickable { onSelectDate(dk) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = dInfo.dayShortTr.take(2),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSel) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = dInfo.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(3) { i ->
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            i < count && isSel -> Color.White
                                                            i < count -> colors.completed
                                                            isSel -> Color.White.copy(alpha = 0.35f)
                                                            else -> MaterialTheme.colorScheme.outline
                                                        },
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { completedCount / 3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = if (completedCount == 3) colors.completed else colors.accentHeader,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Activity Cards
            val riddleCard: @Composable () -> Unit = {
                GameActivityCard(
                    title = "Günün Bilmecesi",
                    subtitle = "“${activities.riddle.question}”",
                    rewardText = "+30 Puan",
                    icon = Icons.Outlined.AutoAwesome,
                    completed = progress?.riddleSolved == true,
                    onClick = { onOpenGame(GameSheetKind.RIDDLE) },
                    testTag = "games_riddle_card",
                )
            }
            val puzzleCard: @Composable () -> Unit = {
                GameActivityCard(
                    title = "Günün Bulmacası • ${activities.puzzle.kind.labelTr}",
                    subtitle = activities.puzzle.prompt.lineSequence().firstOrNull() ?: "",
                    rewardText = "+35 Puan",
                    icon = Icons.Outlined.Extension,
                    completed = progress?.puzzleSolved == true,
                    onClick = { onOpenGame(GameSheetKind.PUZZLE) },
                    testTag = "games_puzzle_card",
                )
            }
            val taskCard: @Composable () -> Unit = {
                GameActivityCard(
                    title = "Günlük Görev • ${activities.task.durationLabel}",
                    subtitle = activities.task.title,
                    rewardText = "+25 Puan",
                    icon = Icons.Outlined.TaskAlt,
                    completed = progress?.taskCompleted == true,
                    onClick = { onOpenGame(GameSheetKind.TASK) },
                    testTag = "games_task_card",
                )
            }

            if (isTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(modifier = Modifier.weight(1f)) { riddleCard() }
                    Box(modifier = Modifier.weight(1f)) { puzzleCard() }
                    Box(modifier = Modifier.weight(1f)) { taskCard() }
                }
            } else if (isWide) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(modifier = Modifier.weight(1f)) { riddleCard() }
                        Box(modifier = Modifier.weight(1f)) { puzzleCard() }
                    }
                    taskCard()
                }
            } else {
                riddleCard()
                Spacer(modifier = Modifier.height(12.dp))
                puzzleCard()
                Spacer(modifier = Modifier.height(12.dp))
                taskCard()
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Holiday Mini-Games & Theme Rewards Section
            val unlockedCount = HolidayContentProvider.allHolidays.count {
                settings.isThemeUnlocked(it.unlockTheme)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bayram Özel Oyunları",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Mini oyunları tamamla, özel takvim temaları kazan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.brass.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = "$unlockedCount / ${HolidayContentProvider.allHolidays.size} Tema",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isWide) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HolidayContentProvider.allHolidays.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { holiday ->
                                Box(modifier = Modifier.weight(1f)) {
                                    HolidayCard(
                                        holiday = holiday,
                                        isUnlocked = settings.isThemeUnlocked(holiday.unlockTheme),
                                        onOpenHoliday = onOpenHoliday,
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                HolidayContentProvider.allHolidays.forEach { holiday ->
                    HolidayCard(
                        holiday = holiday,
                        isUnlocked = settings.isThemeUnlocked(holiday.unlockTheme),
                        onOpenHoliday = onOpenHoliday,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HolidayCard(
    holiday: HolidayEvent,
    isUnlocked: Boolean,
    onOpenHoliday: (HolidayEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUnlocked) colors.completed.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenHoliday(holiday) }
            .testTag("holiday_card_${holiday.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = if (isUnlocked) colors.completedContainer else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(holiday.emoji, fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(holiday.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${holiday.gameTitle} • ${holiday.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (isUnlocked) {
                        "✓ Kazanıldı: ${holiday.unlockTheme.labelTr}"
                    } else {
                        "🎁 Ödül: ${holiday.unlockTheme.labelTr} (+${holiday.rewardPoints} puan)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) colors.completed else colors.accentHeader,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            Button(
                onClick = { onOpenHoliday(holiday) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUnlocked) colors.completed else colors.accentHeader,
                ),
            ) {
                Text(if (isUnlocked) "Aç" else "Oyna")
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    value: String,
    label: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.5f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFFF3D28B), modifier = Modifier.size(16.dp))
            Column {
                Text(value, style = MaterialTheme.typography.labelLarge, color = Color.White)
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
            }
        }
    }
}

@Composable
private fun GameActivityCard(
    title: String,
    subtitle: String,
    rewardText: String,
    icon: ImageVector,
    completed: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalCalendarColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (completed) colors.completed.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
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
                        color = if (completed) colors.completedContainer else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (completed) Icons.Outlined.CheckCircle else icon,
                                contentDescription = title,
                                tint = if (completed) colors.completed else colors.accentHeader,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (completed) colors.completedContainer else colors.brass.copy(alpha = 0.16f),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Text(
                                text = if (completed) "Tamamlandı" else rewardText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (completed) colors.completed else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (completed) colors.completed else colors.accentHeader,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (completed) "Tekrar Gör" else "Hemen Başla")
            }
        }
    }
}
