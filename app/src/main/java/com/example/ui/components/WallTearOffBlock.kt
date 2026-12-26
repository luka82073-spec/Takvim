package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CalendarDateInfo
import com.example.data.CalendarSettings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCalendarColors
import java.util.Calendar
import kotlinx.coroutines.launch

private const val TEAR_THRESHOLD_PX = 140f

/**
 * Authentic Karadeniz / Saatli Maarif wall tear-off calendar block.
 * The top mount stays nailed in place; the paper leaf tears strictly straight DOWN
 * along the serrated perforation line, revealing tomorrow's real leaf underneath.
 * Zero horizontal swiping or sideways rotation.
 */
@Composable
fun WallTearOffBlock(
    currentInfo: CalendarDateInfo,
    nextInfo: CalendarDateInfo,
    currentTimeText: String,
    settings: CalendarSettings,
    onTearNextDay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalCalendarColors.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val tearOffsetY = remember(currentInfo.dateKey) { Animatable(0f) }
    val leafAlpha = remember(currentInfo.dateKey) { Animatable(1f) }
    var isTearing by remember(currentInfo.dateKey) { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "pull_down_cue")
    val cueOffsetY by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "arrow_bob",
    )

    fun performTearDrop() {
        if (isTearing) return
        isTearing = true
        if (settings.hapticEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        scope.launch {
            launch { tearOffsetY.animateTo(560f, tween(durationMillis = 280)) }
            leafAlpha.animateTo(0f, tween(durationMillis = 250))
            onTearNextDay()
            isTearing = false
        }
    }

    val leafProgress = (tearOffsetY.value / TEAR_THRESHOLD_PX).coerceIn(0f, 1f)
    val serratedTopShape = remember {
        GenericShape { size, _ ->
            val toothWidth = 18f
            val toothDepth = 9f
            val steps = (size.width / toothWidth).toInt().coerceAtLeast(1)
            val actualStep = size.width / steps
            moveTo(0f, toothDepth)
            for (i in 0 until steps) {
                lineTo(i * actualStep + actualStep / 2f, 0f)
                lineTo((i + 1) * actualStep, toothDepth)
            }
            lineTo(size.width, size.height - 28f)
            quadraticTo(size.width, size.height, size.width - 28f, size.height)
            lineTo(28f, size.height)
            quadraticTo(0f, size.height, 0f, size.height - 28f)
            close()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Wall hanging nail + cord visual (classic Black Sea wall calendar feel)
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(22.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(22.dp)) {
                val centerX = size.width / 2f
                drawLine(
                    color = colors.brassDark,
                    start = Offset(centerX - 42f, size.height),
                    end = Offset(centerX, 6f),
                    strokeWidth = 3f,
                )
                drawLine(
                    color = colors.brassDark,
                    start = Offset(centerX + 42f, size.height),
                    end = Offset(centerX, 6f),
                    strokeWidth = 3f,
                )
                drawCircle(
                    color = colors.brass,
                    radius = 6f,
                    center = Offset(centerX, 6f),
                )
                drawCircle(
                    color = colors.brassDark,
                    radius = 2.5f,
                    center = Offset(centerX, 6f),
                )
            }
        }

        // Fixed Top Cardboard/Metal Hanger Mount (stays nailed to the wall!)
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = colors.accentHeader,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                colors.accentHeader,
                                colors.accentHeader.copy(alpha = 0.88f),
                                colors.accentHeader,
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 13.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrassMountEyelet()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${currentInfo.monthNameTr} ${currentInfo.year}",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onAccentHeader,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (settings.showWeekNumber) {
                            Text(
                                text = "${currentInfo.weekOfYear}. HAFTA • YILIN ${currentInfo.dayOfYear}. GÜNÜ",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onAccentHeader.copy(alpha = 0.9f),
                            )
                        }
                    }
                    BrassMountEyelet()
                }
            }
        }

        // Perforated Stub Bar right under the fixed mount (shows live rip gap message)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PerforationSeam(color = MaterialTheme.colorScheme.outline)
                if (tearOffsetY.value > 18f) {
                    Text(
                        text = if (leafProgress >= 1f) "Bırak! Yaprak kopacak" else "↓ Aşağı çekmeye devam et",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accentHeader,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                    )
                }
            }
        }

        // Layered Paper Block: stacked back edges + real TOMORROW leaf + active tearing TODAY leaf
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Physical thickness of remaining paper block
            Surface(
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = 8.dp)
                    .offset(y = 8.dp),
            ) {}
            Surface(
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = 4.dp)
                    .offset(y = 4.dp),
            ) {}

            // Real TOMORROW leaf peeking right underneath as today's leaf tears DOWN
            WallPaperLeafContent(
                info = nextInfo,
                currentTimeText = currentTimeText,
                settings = settings,
                isUnderneath = true,
                pullArrowOffsetY = 0f,
                onTapTear = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)),
            )

            // Subtle tear shadow cast onto tomorrow's leaf as today's leaf peels down
            if (tearOffsetY.value > 2f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = (0.18f * (1f - leafProgress * 0.5f)).coerceAtLeast(0f)),
                                    Color.Transparent,
                                ),
                                startY = 0f,
                                endY = (tearOffsetY.value + 90f).coerceAtLeast(90f),
                            )
                        ),
                )
            }

            // Active TODAY leaf — strictly vertical downward tearing (translationX = 0!)
            Surface(
                shape = if (tearOffsetY.value > 4f) serratedTopShape else RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = if (tearOffsetY.value > 4f) 14.dp else 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = 0f // Strictly downward, never sideways!
                        translationY = tearOffsetY.value
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        rotationX = -(tearOffsetY.value / 28f).coerceIn(0f, 16f)
                        cameraDistance = 12f * density
                        alpha = leafAlpha.value
                    }
                    .pointerInput(currentInfo.dateKey) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var draggingDown = false
                            var decided = false
                            var totalY = 0f
                            var crossedHaptic = false

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (draggingDown) {
                                        if (tearOffsetY.value >= TEAR_THRESHOLD_PX) {
                                            performTearDrop()
                                        } else {
                                            scope.launch {
                                                tearOffsetY.animateTo(
                                                    0f,
                                                    spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium,
                                                    ),
                                                )
                                            }
                                        }
                                    }
                                    break
                                }

                                val delta = change.positionChange()
                                totalY += delta.y

                                if (!decided && kotlin.math.abs(totalY) > 10f) {
                                    // Only claim DOWNWARD drags; let UPWARD drags scroll the outer screen
                                    draggingDown = totalY > 0f && kotlin.math.abs(delta.y) >= kotlin.math.abs(delta.x) * 0.6f
                                    decided = true
                                }

                                if (draggingDown && !isTearing) {
                                    change.consume()
                                    val nextY = (tearOffsetY.value + delta.y * 0.92f).coerceIn(0f, 340f)
                                    if (!crossedHaptic && nextY >= TEAR_THRESHOLD_PX && settings.hapticEnabled) {
                                        crossedHaptic = true
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    } else if (crossedHaptic && nextY < TEAR_THRESHOLD_PX - 12f) {
                                        crossedHaptic = false
                                    }
                                    scope.launch {
                                        tearOffsetY.snapTo(nextY)
                                    }
                                }
                            }
                        }
                    },
            ) {
                WallPaperLeafContent(
                    info = currentInfo,
                    currentTimeText = currentTimeText,
                    settings = settings,
                    isUnderneath = false,
                    pullArrowOffsetY = cueOffsetY,
                    onTapTear = { performTearDrop() },
                )
            }
        }
    }
}

@Composable
private fun WallPaperLeafContent(
    info: CalendarDateInfo,
    currentTimeText: String,
    settings: CalendarSettings,
    isUnderneath: Boolean,
    pullArrowOffsetY: Float,
    onTapTear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalCalendarColors.current
    val isSunday = info.dayOfWeek == Calendar.SUNDAY

    Box(modifier = modifier.background(MaterialTheme.colorScheme.surface)) {
        if (!colors.isDark) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_paper_texture_1798296617509)
            } else null
            AsyncImage(
                model = R.drawable.img_paper_texture_1798296617509,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (isUnderneath) 0.22f else 0.34f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (isUnderneath) 0.92f else 1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Subtle month badge when peeking underneath at month rollover
            if (isUnderneath) {
                Text(
                    text = "${info.monthNameTr} ${info.year} • YARIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accentHeader,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Giant iconic Saatli Maarif / Karadeniz day numeral
            Text(
                text = info.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 112.sp,
                    lineHeight = 112.sp,
                ),
                color = if (isSunday) colors.accentHeader else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSunday) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
            ) {
                Text(
                    text = info.dayNameTr,
                    style = MaterialTheme.typography.titleMedium,
                    letterSpacing = 3.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSunday) colors.accentHeader else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live mechanical clock + moon phase strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = currentTimeText.ifEmpty { "--:--" },
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                if (settings.showMoonPhase) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            text = "${info.moonPhaseSymbol} ${info.moonPhaseName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Daily Quote ("Günün Sözü")
            if (settings.showDailyQuote) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "“${info.quote}”",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "— ${info.quoteAuthor}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }

            PerforationSeam(color = MaterialTheme.colorScheme.outline)

            // Bottom pull-down grip invitation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isUnderneath) { onTapTear() }
                    .padding(vertical = 13.dp)
                    .testTag("tear_off_action_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Aşağı çek ve yaprağı kopar",
                    tint = colors.accentHeader,
                    modifier = Modifier
                        .size(22.dp)
                        .offset(y = pullArrowOffsetY.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Aşağı Çekerek Yaprağı Kopar",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.accentHeader,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.accentHeader,
                    modifier = Modifier
                        .size(22.dp)
                        .offset(y = pullArrowOffsetY.dp),
                )
            }
        }
    }
}

@Composable
private fun BrassMountEyelet() {
    val colors = LocalCalendarColors.current
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background)
            .border(3.dp, colors.brass, CircleShape),
    )
}

@Composable
private fun PerforationSeam(color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .padding(horizontal = 6.dp),
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
        )
    }
}
