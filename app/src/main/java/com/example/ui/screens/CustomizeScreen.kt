package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccentColorKey
import com.example.data.CalendarFontStyle
import com.example.data.CalendarMode
import com.example.data.CalendarSettings
import com.example.data.HolidayContentProvider
import com.example.data.HolidayEvent
import com.example.data.PaperTheme
import com.example.ui.components.CalendarModeSwitcher
import com.example.ui.theme.AmberCanvas
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.EidCanvas
import com.example.ui.theme.LocalCalendarColors
import com.example.ui.theme.MidnightPaper
import com.example.ui.theme.RepublicCanvas
import com.example.ui.theme.RoseCanvas
import com.example.ui.theme.SageCanvas
import com.example.ui.theme.SkyCanvas
import com.example.ui.theme.SpringCanvas
import com.example.ui.theme.WinterCanvas
import com.example.ui.theme.toColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
    settings: CalendarSettings,
    isGuest: Boolean,
    userDisplayName: String,
    userEmail: String,
    onModeChange: (CalendarMode) -> Unit,
    onThemeChange: (PaperTheme) -> Unit,
    onOpenHoliday: (HolidayEvent) -> Unit,
    onAccentChange: (AccentColorKey) -> Unit,
    onFontChange: (CalendarFontStyle) -> Unit,
    onToggleFlag: (String, Boolean) -> Unit,
    onGoogleSignInFromGuest: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = LocalCalendarColors.current
    val starterThemes = PaperTheme.entries.filter { !it.isUnlockable }
    val holidayThemes = PaperTheme.entries.filter { it.isUnlockable }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isTwoPane = maxWidth >= 820.dp
        val isWide = maxWidth >= 680.dp
        val horizontalPadding = if (isWide) 24.dp else 16.dp
    val headerBlock: @Composable () -> Unit = {
        Column {
            Text(
                text = "Takvimini Özelleştir",
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = "Kağıt dokusu, bayram temaları, renk ve yazı tipi ayarları",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    val previewAndModeContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Live Mini Preview Leaf
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.accentHeader)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "ÖNİZLEME • ARALIK 2026",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "26",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "CUMARTESİ",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accentHeader,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${settings.themeEnum.emoji} ${settings.themeEnum.labelTr}".trim(),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${settings.accentEnum.labelTr} • ${settings.fontEnum.labelTr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Default Mode
            SettingsSectionCard(title = "Varsayılan Takvim Modu") {
                CalendarModeSwitcher(
                    mode = settings.modeEnum,
                    onModeChange = onModeChange,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (settings.modeEnum == CalendarMode.TEAR_OFF) {
                        "Duvar Yaprağı: Klasik Karadeniz takvimi gibi aşağı doğru çekerek koparılan günlük yaprak."
                    } else {
                        "Masa Takvimi: Üstten spiralli, yukarı/aşağı çevrilen ve sadece günleri gösteren sade masa takvimi."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    val themesAndStyleContent: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Starter Paper Themes
            SettingsSectionCard(title = "Klasik Kağıt Temaları") {
                ThemeGrid(
                    themes = starterThemes,
                    settings = settings,
                    onSelect = { theme -> onThemeChange(theme) },
                )
            }

            // Unlockable Holiday Themes
            val unlockedHolidayCount = holidayThemes.count { settings.isThemeUnlocked(it) }
            SettingsSectionCard(title = "Bayram Ödül Temaları ($unlockedHolidayCount/${holidayThemes.size})") {
                Text(
                    text = "Kilitli temaları açmak için üzerine dokunup ilgili bayram mini oyununu tamamla!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                ThemeGrid(
                    themes = holidayThemes,
                    settings = settings,
                    onSelect = { theme ->
                        if (settings.isThemeUnlocked(theme)) {
                            onThemeChange(theme)
                        } else {
                            HolidayContentProvider.holidayForTheme(theme)?.let { onOpenHoliday(it) }
                        }
                    },
                )
            }

            // Accent Color
            SettingsSectionCard(title = "Başlık & Vurgu Rengi") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AccentColorKey.entries.forEach { accent ->
                        val selected = settings.accentEnum == accent
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(accent.toColor())
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { onAccentChange(accent) }
                                    .testTag("accent_${accent.name.lowercase()}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(Icons.Outlined.Check, contentDescription = accent.labelTr, tint = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = accent.labelTr.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Typography Style
            SettingsSectionCard(title = "Yazı Tipi Stili") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CalendarFontStyle.entries.forEach { style ->
                        val selected = settings.fontEnum == style
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) colors.accentHeader else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onFontChange(style) }
                                .testTag("font_${style.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "Aa",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = style.labelTr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Display Toggles
            SettingsSectionCard(title = "Yaprak İçeriği & Deneyim") {
                ToggleRow("Canlı Saatte Saniyeyi Göster", settings.showClockSeconds) {
                    onToggleFlag("showClockSeconds", it)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ToggleRow("Günün Sözünü Göster", settings.showDailyQuote) {
                    onToggleFlag("showDailyQuote", it)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ToggleRow("Ay Evresini Göster", settings.showMoonPhase) {
                    onToggleFlag("showMoonPhase", it)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ToggleRow("Hafta ve Yılın Gününü Göster", settings.showWeekNumber) {
                    onToggleFlag("showWeekNumber", it)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ToggleRow("Yaprak Koparırken Titreşim", settings.hapticEnabled) {
                    onToggleFlag("hapticEnabled", it)
                }
            }
        }
    }

    val accountContent: @Composable () -> Unit = {
        // Account section
            SettingsSectionCard(title = "Hesap & Eşitleme") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = colors.accentHeader)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isGuest) "Misafir Modu" else userDisplayName.ifBlank { "Google Kullanıcısı" },
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = if (isGuest) {
                                "Veriler yalnızca bu cihazda saklanıyor"
                            } else {
                                userEmail.ifBlank { "Bulut eşitleme aktif" }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (isGuest) {
                    Button(
                        onClick = onGoogleSignInFromGuest,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accentHeader),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_upgrade_google_button"),
                    ) {
                        Text("Google ile Giriş Yap (Bulutta Eşitle)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button"),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isGuest) "Giriş Ekranına Dön" else "Çıkış Yap")
                }
            }
    }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isTwoPane) 1100.dp else 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            headerBlock()
            if (isTwoPane) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(0.42f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        previewAndModeContent()
                        accountContent()
                    }
                    Column(
                        modifier = Modifier.weight(0.58f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        themesAndStyleContent()
                    }
                }
            } else {
                previewAndModeContent()
                themesAndStyleContent()
                accountContent()
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ThemeGrid(
    themes: List<PaperTheme>,
    settings: CalendarSettings,
    onSelect: (PaperTheme) -> Unit,
) {
    val colors = LocalCalendarColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        themes.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { theme ->
                    val unlocked = settings.isThemeUnlocked(theme)
                    val selected = settings.themeEnum == theme && unlocked
                    val swatchColor = when (theme) {
                        PaperTheme.CLASSIC_CREAM -> CreamCanvas
                        PaperTheme.SAGE_MIST -> SageCanvas
                        PaperTheme.DUSTY_ROSE -> RoseCanvas
                        PaperTheme.MIDNIGHT_PAPER -> MidnightPaper
                        PaperTheme.WINTER_FESTIVE -> WinterCanvas
                        PaperTheme.EID_EMERALD -> EidCanvas
                        PaperTheme.FESTIVE_AMBER -> AmberCanvas
                        PaperTheme.APRIL_SKY -> SkyCanvas
                        PaperTheme.REPUBLIC_GOLD -> RepublicCanvas
                        PaperTheme.SPRING_BLOSSOM -> SpringCanvas
                    }
                    val isDarkSwatch = theme == PaperTheme.MIDNIGHT_PAPER || theme == PaperTheme.WINTER_FESTIVE
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) colors.accentHeader else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelect(theme) }
                            .testTag("theme_${theme.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    selected -> Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = if (isDarkSwatch) Color.White else Color.Black,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    !unlocked -> Icon(
                                        Icons.Outlined.Lock,
                                        contentDescription = "Kilitli",
                                        tint = if (isDarkSwatch) Color.White else Color.Black.copy(alpha = 0.7f),
                                        modifier = Modifier.size(14.dp),
                                    )
                                    theme.emoji.isNotEmpty() -> Text(theme.emoji, fontSize = 13.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(theme.labelTr, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                Text(
                                    text = if (unlocked) theme.subtitleTr else "Oyna & Aç",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (unlocked) MaterialTheme.colorScheme.onSurfaceVariant else colors.accentHeader,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
