package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyContentProvider
import com.example.data.DailyNote
import com.example.data.FountainInkColor
import com.example.data.FountainNibSize
import com.example.data.FountainPenMark
import com.example.data.HolidayContentProvider
import com.example.data.InkCodec
import com.example.data.InkStroke
import com.example.data.NormalizedPoint
import com.example.data.ReminderItem
import com.example.ui.theme.LocalCalendarColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.launch

private const val FLIP_THRESHOLD_PX = 95f

/**
 * Classic spiral-bound desk calendar (Masa Takvimi).
 * Pages flip vertically over the top metal spiral rings (rotationX).
 * Supports BOTH freehand fountain-pen writing across the entire sheet AND quick day stamps.
 */
@Composable
fun DeskFlipCalendarBlock(
    visibleYear: Int,
    visibleMonth: Int,
    selectedDateKey: String,
    todayKey: String,
    reminders: List<ReminderItem>,
    dailyNotesMap: Map<String, DailyNote>,
    deskInkMap: Map<String, String>,
    freehandModeActive: Boolean,
    stampModeActive: Boolean,
    activeInk: FountainInkColor,
    activeNib: FountainNibSize,
    onSelectDate: (String) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onAddStroke: (String, InkStroke) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalCalendarColors.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val pageKey = InkCodec.monthKey(visibleYear, visibleMonth)
    val flipAngle = remember(pageKey) { Animatable(0f) }
    val pageAlpha = remember(pageKey) { Animatable(1f) }
    var dragAccumulator by remember(pageKey) { mutableFloatStateOf(0f) }
    var buttonPeekPrevious by remember(pageKey) { mutableStateOf<Boolean?>(null) }
    var isFlipping by remember(pageKey) { mutableStateOf(false) }

    val nextPair = remember(visibleYear, visibleMonth) {
        DailyContentProvider.shiftMonth(visibleYear, visibleMonth, 1)
    }
    val prevPair = remember(visibleYear, visibleMonth) {
        DailyContentProvider.shiftMonth(visibleYear, visibleMonth, -1)
    }
    val peekIsPrevious = buttonPeekPrevious ?: (dragAccumulator > 4f)
    val peekYear = if (peekIsPrevious) prevPair.first else nextPair.first
    val peekMonth = if (peekIsPrevious) prevPair.second else nextPair.second
    val peekMonthKey = InkCodec.monthKey(peekYear, peekMonth)

    val currentStrokes = remember(deskInkMap[pageKey]) { InkCodec.decode(deskInkMap[pageKey].orEmpty()) }
    val peekStrokes = remember(deskInkMap[peekMonthKey]) { InkCodec.decode(deskInkMap[peekMonthKey].orEmpty()) }

    fun triggerMonthFlip(direction: Int) {
        if (isFlipping) return
        isFlipping = true
        buttonPeekPrevious = direction < 0
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            val targetAngle = if (direction > 0) 86f else -86f
            launch { flipAngle.animateTo(targetAngle, tween(durationMillis = 250)) }
            pageAlpha.animateTo(0.15f, tween(durationMillis = 230))
            onShiftMonth(direction)
            isFlipping = false
        }
    }

    val penAnyActive = freehandModeActive || stampModeActive

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Rear A-frame cardboard stand edges
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 18.dp, start = 14.dp, end = 14.dp)
                    .offset(y = 14.dp),
            ) {}
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 14.dp, start = 7.dp, end = 7.dp)
                    .offset(y = 7.dp),
            ) {}

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) {
                DeskDaysSheet(
                    year = peekYear,
                    month = peekMonth,
                    selectedDateKey = selectedDateKey,
                    todayKey = todayKey,
                    reminders = reminders,
                    dailyNotesMap = dailyNotesMap,
                    savedStrokes = peekStrokes,
                    freehandModeActive = false,
                    activeInk = activeInk,
                    activeNib = activeNib,
                    isBackSheet = true,
                    onSelectDate = {},
                    onPrevMonth = {},
                    onNextMonth = {},
                    onCommitStroke = {},
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (penAnyActive) 2.dp else 1.dp,
                        color = if (penAnyActive) Color(activeInk.hex) else MaterialTheme.colorScheme.outline,
                    ),
                    shadowElevation = if (abs(flipAngle.value) > 2f) 12.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            rotationX = flipAngle.value
                            cameraDistance = 14f * density
                            alpha = pageAlpha.value
                        }
                        .then(
                            if (!freehandModeActive) {
                                Modifier.pointerInput(pageKey, freehandModeActive) {
                                    detectVerticalDragGestures(
                                        onDragEnd = {
                                            when {
                                                dragAccumulator < -FLIP_THRESHOLD_PX -> triggerMonthFlip(1)
                                                dragAccumulator > FLIP_THRESHOLD_PX -> triggerMonthFlip(-1)
                                                else -> {
                                                    dragAccumulator = 0f
                                                    scope.launch {
                                                        flipAngle.animateTo(
                                                            0f,
                                                            spring(
                                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                                stiffness = Spring.StiffnessMedium,
                                                            ),
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            dragAccumulator = 0f
                                            scope.launch { flipAngle.animateTo(0f, spring()) }
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            if (!isFlipping) {
                                                change.consume()
                                                dragAccumulator = (dragAccumulator + dragAmount).coerceIn(-220f, 220f)
                                                val angle = (-dragAccumulator / 3.2f).coerceIn(-68f, 68f)
                                                scope.launch { flipAngle.snapTo(angle) }
                                            }
                                        },
                                    )
                                }
                            } else {
                                Modifier
                            }
                        ),
                ) {
                    DeskDaysSheet(
                        year = visibleYear,
                        month = visibleMonth,
                        selectedDateKey = selectedDateKey,
                        todayKey = todayKey,
                        reminders = reminders,
                        dailyNotesMap = dailyNotesMap,
                        savedStrokes = currentStrokes,
                        freehandModeActive = freehandModeActive,
                        activeInk = activeInk,
                        activeNib = activeNib,
                        isBackSheet = false,
                        onSelectDate = onSelectDate,
                        onPrevMonth = { triggerMonthFlip(-1) },
                        onNextMonth = { triggerMonthFlip(1) },
                        onCommitStroke = { stroke -> onAddStroke(pageKey, stroke) },
                    )
                }
            }

            SpiralBindingBar(
                ringCount = 9,
                ringColor = colors.brassDark,
                highlightColor = colors.brass,
                holeColor = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(28.dp),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (freehandModeActive) {
                Color(activeInk.hex).copy(alpha = 0.12f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            },
            border = BorderStroke(
                1.dp,
                if (freehandModeActive) Color(activeInk.hex).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            Text(
                text = when {
                    freehandModeActive -> "✍️ Serbest Yazım Açık: Takvimin istediğin yerine parmağınla yaz!"
                    stampModeActive -> "🖋️ Hızlı İşaret Açık: Bir güne dokunarak işaretle"
                    else -> "↕ Yukarı / aşağı kaydırarak masa yaprağını çevir"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (penAnyActive) Color(activeInk.hex) else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (penAnyActive) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun DeskDaysSheet(
    year: Int,
    month: Int,
    selectedDateKey: String,
    todayKey: String,
    reminders: List<ReminderItem>,
    dailyNotesMap: Map<String, DailyNote>,
    savedStrokes: List<InkStroke>,
    freehandModeActive: Boolean,
    activeInk: FountainInkColor,
    activeNib: FountainNibSize,
    isBackSheet: Boolean,
    onSelectDate: (String) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCommitStroke: (InkStroke) -> Unit,
) {
    val colors = LocalCalendarColors.current
    val gridCells = remember(year, month) {
        DailyContentProvider.daysInMonthGrid(year, month)
    }
    val weeks = remember(gridCells) { gridCells.chunked(7) }
    val livePoints = remember(year, month) { mutableStateListOf<NormalizedPoint>() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .alpha(if (isBackSheet) 0.9f else 1f),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.padding(start = 8.dp)) {
                    Text(
                        text = DailyContentProvider.monthNamesTr.getOrElse(month) { "OCAK" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.accentHeader,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = year.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.5.sp,
                    )
                }
                if (!isBackSheet && !freehandModeActive) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onPrevMonth,
                            modifier = Modifier.testTag("prev_month_button"),
                        ) {
                            Icon(
                                Icons.Outlined.KeyboardArrowUp,
                                contentDescription = "Önceki ay",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.testTag("next_month_button"),
                        ) {
                            Icon(
                                Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Sonraki ay",
                                tint = colors.accentHeader,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = colors.accentHeader.copy(alpha = 0.25f),
                thickness = 1.5.dp,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                DailyContentProvider.weekdayHeadersShortTr.forEachIndexed { idx, label ->
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx == 6) colors.accentHeader else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                weeks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        week.forEachIndexed { colIdx, cellDateKey ->
                            if (cellDateKey == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.02f),
                                )
                            } else {
                                val dayNum = cellDateKey.substringAfterLast("-").toIntOrNull() ?: 1
                                val isToday = cellDateKey == todayKey
                                val isSelected = cellDateKey == selectedDateKey
                                val isSunday = colIdx == 6
                                val noteForDay = dailyNotesMap[cellDateKey]
                                val hasNote = noteForDay != null && noteForDay.content.isNotBlank()
                                val penMark = noteForDay?.penMarkEnum ?: FountainPenMark.NONE
                                val inkColor = noteForDay?.penInkEnum?.let { Color(it.hex) } ?: Color(0xFF1D3E8A)
                                val hasReminder = reminders.any {
                                    it.enabled && DailyContentProvider.reminderAppliesToDate(it, cellDateKey)
                                }
                                val isHoliday = HolidayContentProvider.isHolidayDateKey(cellDateKey)

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isSelected -> colors.accentHeader
                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                        else -> Color.Transparent
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.02f)
                                        .border(
                                            width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                                            color = if (isToday && !isSelected) colors.accentHeader else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp),
                                        )
                                        .clickable(enabled = !isBackSheet && !freehandModeActive) {
                                            onSelectDate(cellDateKey)
                                        },
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        if (penMark != FountainPenMark.NONE) {
                                            FountainPenStrokeOverlay(
                                                mark = penMark,
                                                inkColor = if (isSelected) Color.White.copy(alpha = 0.92f) else inkColor,
                                                seed = cellDateKey.hashCode(),
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }

                                        if (hasNote) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(top = 4.dp, end = 4.dp)
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color(0xFFFFE082) else Color(0xFF1D3E8A)),
                                            )
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(2.dp),
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = if (isToday || isSelected || penMark != FountainPenMark.NONE) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Medium
                                                },
                                                color = when {
                                                    isSelected -> Color.White
                                                    isSunday -> colors.accentHeader
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                },
                                            )
                                            if (hasReminder || isHoliday) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    if (hasReminder) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) Color.White else colors.accentHeader),
                                                        )
                                                    }
                                                    if (isHoliday) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) Color(0xFFFFE082) else colors.brass),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Full-sheet FREEHAND FOUNTAIN PEN INK LAYER (always visible, interactive when freehandModeActive!)
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .testTag(if (!isBackSheet) "desk_freehand_canvas" else "desk_freehand_canvas_back")
                .then(
                    if (freehandModeActive && !isBackSheet) {
                        Modifier.pointerInput(year, month, activeInk, activeNib) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                livePoints.clear()
                                var lastPx = down.position
                                livePoints.add(
                                    NormalizedPoint(
                                        x = (lastPx.x / w).coerceIn(0f, 1f),
                                        y = (lastPx.y / h).coerceIn(0f, 1f),
                                    ),
                                )
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    change.consume()
                                    if (!change.pressed) {
                                        if (livePoints.isNotEmpty()) {
                                            val committed = InkStroke(
                                                ink = activeInk,
                                                nib = activeNib,
                                                points = livePoints.toList(),
                                            )
                                            livePoints.clear()
                                            onCommitStroke(committed)
                                        }
                                        break
                                    }
                                    val curr = change.position
                                    val dist = hypot(curr.x - lastPx.x, curr.y - lastPx.y)
                                    if (dist >= 4f && livePoints.size < 260) {
                                        lastPx = curr
                                        livePoints.add(
                                            NormalizedPoint(
                                                x = (curr.x / w).coerceIn(0f, 1f),
                                                y = (curr.y / h).coerceIn(0f, 1f),
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Modifier
                    }
                ),
        ) {
            savedStrokes.forEach { stroke ->
                drawCalligraphicStroke(
                    points = stroke.points,
                    inkColor = Color(stroke.ink.hex),
                    widthPx = stroke.nib.widthDp.dp.toPx(),
                )
            }
            if (livePoints.isNotEmpty()) {
                drawCalligraphicStroke(
                    points = livePoints,
                    inkColor = Color(activeInk.hex),
                    widthPx = activeNib.widthDp.dp.toPx(),
                )
            }
        }
    }
}

private fun DrawScope.drawCalligraphicStroke(
    points: List<NormalizedPoint>,
    inkColor: Color,
    widthPx: Float,
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        val p = Offset(points[0].x * size.width, points[0].y * size.height)
        drawCircle(color = inkColor.copy(alpha = 0.88f), radius = widthPx * 0.65f, center = p)
        return
    }
    val path = Path()
    val first = Offset(points[0].x * size.width, points[0].y * size.height)
    path.moveTo(first.x, first.y)
    for (i in 1 until points.size) {
        val prev = Offset(points[i - 1].x * size.width, points[i - 1].y * size.height)
        val curr = Offset(points[i].x * size.width, points[i].y * size.height)
        val mid = Offset((prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
        path.quadraticTo(prev.x, prev.y, mid.x, mid.y)
    }
    val last = Offset(points.last().x * size.width, points.last().y * size.height)
    path.lineTo(last.x, last.y)

    // Translucent outer fountain ink bleed + crisp darker core nib stroke
    drawPath(
        path = path,
        color = inkColor.copy(alpha = 0.45f),
        style = Stroke(width = widthPx * 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        path = path,
        color = inkColor.copy(alpha = 0.94f),
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

@Composable
private fun FountainPenStrokeOverlay(
    mark: FountainPenMark,
    inkColor: Color,
    seed: Int,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.padding(3.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val jitterA = ((seed and 0x7) - 3) * 0.012f
        val jitterB = (((seed shr 3) and 0x7) - 3) * 0.012f
        val baseStroke = (w * 0.075f).coerceIn(2.6.dp.toPx(), 4.dp.toPx())
        val nibStyle = Stroke(width = baseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val sheenStyle = Stroke(width = baseStroke * 0.55f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (mark) {
            FountainPenMark.NONE -> Unit

            FountainPenMark.CIRCLE -> {
                val path = Path()
                val rx = w * (0.41f + jitterA)
                val ry = h * (0.39f + jitterB)
                val segments = 28
                for (i in 0..segments) {
                    val t = -0.35 + (i.toFloat() / segments) * (Math.PI * 2.18)
                    val wobble = 1f + sin(t * 3.0 + seed * 0.2).toFloat() * 0.05f
                    val px = cx + (cos(t).toFloat() * rx * wobble)
                    val py = cy + (sin(t).toFloat() * ry * wobble) - (if (i > segments - 3) 2f else 0f)
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                drawPath(path = path, color = inkColor.copy(alpha = 0.85f), style = nibStyle)
                drawPath(path = path, color = inkColor, style = sheenStyle)
            }

            FountainPenMark.UNDERLINE -> {
                val y = h * (0.76f + jitterA)
                val path = Path().apply {
                    moveTo(w * 0.14f, y + h * 0.04f)
                    quadraticTo(cx, y - h * 0.05f, w * 0.86f, y + h * 0.01f)
                }
                drawPath(path = path, color = inkColor.copy(alpha = 0.88f), style = nibStyle)
                val echo = Path().apply {
                    moveTo(w * 0.22f, y + h * 0.11f)
                    quadraticTo(cx + w * 0.05f, y + h * 0.06f, w * 0.78f, y + h * 0.1f)
                }
                drawPath(path = echo, color = inkColor.copy(alpha = 0.45f), style = sheenStyle)
            }

            FountainPenMark.CHECK -> {
                val path = Path().apply {
                    moveTo(w * 0.18f, h * 0.56f)
                    quadraticTo(w * 0.34f, h * 0.72f, w * 0.42f, h * 0.78f)
                    quadraticTo(w * 0.62f, h * 0.42f, w * 0.86f, h * 0.16f)
                }
                drawPath(path = path, color = inkColor.copy(alpha = 0.9f), style = nibStyle)
                drawPath(path = path, color = inkColor, style = sheenStyle)
            }

            FountainPenMark.CROSS -> {
                val p1 = Path().apply {
                    moveTo(w * (0.18f + jitterA), h * 0.2f)
                    quadraticTo(cx, cy + h * 0.03f, w * (0.82f + jitterB), h * 0.8f)
                }
                val p2 = Path().apply {
                    moveTo(w * (0.82f - jitterA), h * 0.22f)
                    quadraticTo(cx - w * 0.03f, cy, w * (0.18f - jitterB), h * 0.82f)
                }
                drawPath(path = p1, color = inkColor.copy(alpha = 0.84f), style = nibStyle)
                drawPath(path = p2, color = inkColor.copy(alpha = 0.84f), style = nibStyle)
            }
        }
    }
}

@Composable
private fun SpiralBindingBar(
    ringCount: Int,
    ringColor: Color,
    highlightColor: Color,
    holeColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val spacing = size.width / (ringCount + 1)
        val wireBrush = Brush.verticalGradient(
            colors = listOf(highlightColor, ringColor, highlightColor),
        )
        for (i in 1..ringCount) {
            val cx = spacing * i
            drawCircle(
                color = holeColor,
                radius = 5.5.dp.toPx(),
                center = Offset(cx, size.height - 4.dp.toPx()),
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.45f),
                radius = 5.5.dp.toPx(),
                center = Offset(cx, size.height - 4.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawRoundRect(
                brush = wireBrush,
                topLeft = Offset(cx - 4.dp.toPx(), 1.dp.toPx()),
                size = Size(8.dp.toPx(), size.height - 5.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}
