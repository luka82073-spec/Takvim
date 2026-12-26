package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AccentColorKey
import com.example.data.CalendarFontStyle
import com.example.data.PaperTheme

@Immutable
data class CalendarExtendedColors(
    val accentHeader: Color = AccentCrimson,
    val onAccentHeader: Color = Color.White,
    val brass: Color = BrassGold,
    val brassDark: Color = BrassDark,
    val completed: Color = CompletedSage,
    val completedContainer: Color = CompletedSageContainer,
    val paperSurface: Color = CreamPaper,
    val paperRule: Color = CreamOutline,
    val isDark: Boolean = false,
)

val LocalCalendarColors = staticCompositionLocalOf { CalendarExtendedColors() }

fun AccentColorKey.toColor(): Color = when (this) {
    AccentColorKey.CRIMSON -> AccentCrimson
    AccentColorKey.COBALT -> AccentCobalt
    AccentColorKey.EMERALD -> AccentEmerald
    AccentColorKey.AMBER -> AccentAmber
    AccentColorKey.PLUM -> AccentPlum
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun YaprakTakvimTheme(
    paperTheme: PaperTheme = PaperTheme.CLASSIC_CREAM,
    accentKey: AccentColorKey = AccentColorKey.CRIMSON,
    fontStyle: CalendarFontStyle = CalendarFontStyle.SERIF,
    content: @Composable () -> Unit,
) {
    val accent = when (paperTheme) {
        PaperTheme.WINTER_FESTIVE -> WinterAccent
        PaperTheme.EID_EMERALD -> EidAccent
        PaperTheme.FESTIVE_AMBER -> AmberAccent
        PaperTheme.APRIL_SKY -> SkyAccent
        PaperTheme.REPUBLIC_GOLD -> RepublicAccent
        PaperTheme.SPRING_BLOSSOM -> SpringAccent
        else -> accentKey.toColor()
    }
    val isDark = paperTheme == PaperTheme.MIDNIGHT_PAPER || paperTheme == PaperTheme.WINTER_FESTIVE
    val accentSoft = accent.copy(alpha = if (isDark) 0.28f else 0.13f)

    val colorScheme: ColorScheme = when (paperTheme) {
        PaperTheme.CLASSIC_CREAM -> lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = accent,
            secondary = BrassDark,
            onSecondary = Color.White,
            secondaryContainer = BrassLight.copy(alpha = 0.4f),
            onSecondaryContainer = InkCharcoal,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = CreamCanvas,
            onBackground = InkCharcoal,
            surface = CreamPaper,
            onSurface = InkCharcoal,
            surfaceVariant = CreamPaperElevated,
            onSurfaceVariant = InkMuted,
            outline = CreamOutline,
            outlineVariant = CreamOutline.copy(alpha = 0.65f),
        )
        PaperTheme.SAGE_MIST -> lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = accent,
            secondary = BrassDark,
            onSecondary = Color.White,
            secondaryContainer = BrassLight.copy(alpha = 0.35f),
            onSecondaryContainer = SageInk,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = SageCanvas,
            onBackground = SageInk,
            surface = SagePaper,
            onSurface = SageInk,
            surfaceVariant = SageElevated,
            onSurfaceVariant = SageMuted,
            outline = SageOutline,
            outlineVariant = SageOutline.copy(alpha = 0.65f),
        )
        PaperTheme.DUSTY_ROSE -> lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = accent,
            secondary = BrassDark,
            onSecondary = Color.White,
            secondaryContainer = BrassLight.copy(alpha = 0.35f),
            onSecondaryContainer = RoseInk,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = RoseCanvas,
            onBackground = RoseInk,
            surface = RosePaper,
            onSurface = RoseInk,
            surfaceVariant = RoseElevated,
            onSurfaceVariant = RoseMuted,
            outline = RoseOutline,
            outlineVariant = RoseOutline.copy(alpha = 0.65f),
        )
        PaperTheme.MIDNIGHT_PAPER -> darkColorScheme(
            primary = accent.copy(alpha = 0.92f),
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.28f),
            onPrimaryContainer = Color(0xFFF6EFE2),
            secondary = BrassLight,
            onSecondary = MidnightCanvas,
            secondaryContainer = BrassDark.copy(alpha = 0.35f),
            onSecondaryContainer = BrassLight,
            tertiary = Color(0xFF7EC49A),
            onTertiary = MidnightCanvas,
            tertiaryContainer = Color(0xFF213C2C),
            onTertiaryContainer = Color(0xFFBCE8CC),
            background = MidnightCanvas,
            onBackground = MidnightInk,
            surface = MidnightPaper,
            onSurface = MidnightInk,
            surfaceVariant = MidnightElevated,
            onSurfaceVariant = MidnightMuted,
            outline = MidnightOutline,
            outlineVariant = MidnightOutline.copy(alpha = 0.6f),
        )
        PaperTheme.WINTER_FESTIVE -> darkColorScheme(
            primary = WinterAccent,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF4A2024),
            onPrimaryContainer = Color(0xFFFFEFEF),
            secondary = BrassLight,
            onSecondary = WinterCanvas,
            secondaryContainer = Color(0xFF3A4B37),
            onSecondaryContainer = BrassLight,
            tertiary = Color(0xFF8CD3A7),
            onTertiary = WinterCanvas,
            tertiaryContainer = Color(0xFF1F4D37),
            onTertiaryContainer = Color(0xFFD5F5E1),
            background = WinterCanvas,
            onBackground = WinterInk,
            surface = WinterPaper,
            onSurface = WinterInk,
            surfaceVariant = WinterElevated,
            onSurfaceVariant = WinterMuted,
            outline = WinterOutline,
            outlineVariant = WinterOutline.copy(alpha = 0.6f),
        )
        PaperTheme.EID_EMERALD -> lightColorScheme(
            primary = EidAccent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = EidAccent,
            secondary = BrassDark,
            onSecondary = Color.White,
            secondaryContainer = BrassLight.copy(alpha = 0.4f),
            onSecondaryContainer = EidInk,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = EidCanvas,
            onBackground = EidInk,
            surface = EidPaper,
            onSurface = EidInk,
            surfaceVariant = EidElevated,
            onSurfaceVariant = EidMuted,
            outline = EidOutline,
            outlineVariant = EidOutline.copy(alpha = 0.65f),
        )
        PaperTheme.FESTIVE_AMBER -> lightColorScheme(
            primary = AmberAccent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = AmberAccent,
            secondary = BrassDark,
            onSecondary = Color.White,
            secondaryContainer = BrassLight.copy(alpha = 0.45f),
            onSecondaryContainer = AmberInk,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = AmberCanvas,
            onBackground = AmberInk,
            surface = AmberPaper,
            onSurface = AmberInk,
            surfaceVariant = AmberElevated,
            onSurfaceVariant = AmberMuted,
            outline = AmberOutline,
            outlineVariant = AmberOutline.copy(alpha = 0.65f),
        )
        PaperTheme.APRIL_SKY -> lightColorScheme(
            primary = SkyAccent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = SkyAccent,
            secondary = AccentCrimson,
            onSecondary = Color.White,
            secondaryContainer = AccentCrimson.copy(alpha = 0.14f),
            onSecondaryContainer = SkyInk,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = SkyCanvas,
            onBackground = SkyInk,
            surface = SkyPaper,
            onSurface = SkyInk,
            surfaceVariant = SkyElevated,
            onSurfaceVariant = SkyMuted,
            outline = SkyOutline,
            outlineVariant = SkyOutline.copy(alpha = 0.65f),
        )
        PaperTheme.REPUBLIC_GOLD -> lightColorScheme(
            primary = RepublicAccent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = RepublicAccent,
            secondary = BrassDark,
            onSecondary = Color.White,
            secondaryContainer = BrassLight.copy(alpha = 0.45f),
            onSecondaryContainer = RepublicInk,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = RepublicCanvas,
            onBackground = RepublicInk,
            surface = RepublicPaper,
            onSurface = RepublicInk,
            surfaceVariant = RepublicElevated,
            onSurfaceVariant = RepublicMuted,
            outline = RepublicOutline,
            outlineVariant = RepublicOutline.copy(alpha = 0.65f),
        )
        PaperTheme.SPRING_BLOSSOM -> lightColorScheme(
            primary = SpringAccent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = SpringAccent,
            secondary = CompletedSage,
            onSecondary = Color.White,
            secondaryContainer = CompletedSageContainer,
            onSecondaryContainer = SpringInk,
            tertiary = CompletedSage,
            onTertiary = Color.White,
            tertiaryContainer = CompletedSageContainer,
            onTertiaryContainer = CompletedSage,
            background = SpringCanvas,
            onBackground = SpringInk,
            surface = SpringPaper,
            onSurface = SpringInk,
            surfaceVariant = SpringElevated,
            onSurfaceVariant = SpringMuted,
            outline = SpringOutline,
            outlineVariant = SpringOutline.copy(alpha = 0.65f),
        )
    }

    val extended = CalendarExtendedColors(
        accentHeader = accent,
        onAccentHeader = Color.White,
        brass = if (isDark) BrassLight else BrassGold,
        brassDark = BrassDark,
        completed = if (isDark) Color(0xFF7EC49A) else CompletedSage,
        completedContainer = if (isDark) Color(0xFF213C2C) else CompletedSageContainer,
        paperSurface = colorScheme.surface,
        paperRule = colorScheme.outline,
        isDark = isDark,
    )

    CompositionLocalProvider(LocalCalendarColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildCalendarTypography(fontStyle),
            shapes = AppShapes,
            content = content,
        )
    }
}
