package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOut
import com.example.data.CalendarMode
import com.example.data.CalendarRepository
import com.example.data.CalendarSettings
import com.example.data.HolidayEvent
import com.example.data.LocalGuestRepository
import com.example.data.PaperTheme
import com.example.data.ReminderItem
import com.example.data.UiState
import com.example.notifications.ReminderScheduler
import com.example.ui.AlarmSyncEvent
import com.example.ui.AppTab
import com.example.ui.CalendarViewModel
import com.example.ui.GameSheetKind
import com.example.ui.components.DailyNoteSheet
import com.example.ui.components.GamePlaySheet
import com.example.ui.components.HolidayGameSheet
import com.example.ui.components.ReminderEditorSheet
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.MiniGamesScreen
import com.example.ui.screens.MonthlyCalendarScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.TearOffCalendarScreen
import com.example.ui.theme.YaprakTakvimTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.ensureNotificationChannel(this)
        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestModeActive by remember {
        mutableStateOf(
            currentUser == null && LocalGuestRepository.isGuestModeEnabled(context),
        )
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                guestModeActive = false
                LocalGuestRepository.setGuestModeEnabled(context, false)
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                AuthenticatedCalendarApp(
                    sessionKey = user.uid,
                    isGuest = false,
                    userDisplayName = user.displayName.orEmpty(),
                    userEmail = user.email.orEmpty(),
                    onExitGuest = {},
                )
            }
        }
        guestModeActive -> {
            key(LocalGuestRepository.GUEST_USER_ID) {
                AuthenticatedCalendarApp(
                    sessionKey = LocalGuestRepository.GUEST_USER_ID,
                    isGuest = true,
                    userDisplayName = "Misafir",
                    userEmail = "",
                    onExitGuest = {
                        LocalGuestRepository.setGuestModeEnabled(context, false)
                        guestModeActive = false
                    },
                )
            }
        }
        else -> {
            YaprakTakvimTheme {
                AuthScreen(
                    onAuthSuccess = {
                        LocalGuestRepository.setGuestModeEnabled(context, false)
                        guestModeActive = false
                        currentUser = Firebase.auth.currentUser
                    },
                    onContinueAsGuest = {
                        LocalGuestRepository.setGuestModeEnabled(context, true)
                        guestModeActive = true
                    },
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedCalendarApp(
    sessionKey: String,
    isGuest: Boolean,
    userDisplayName: String,
    userEmail: String,
    onExitGuest: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CalendarViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dataSource = if (isGuest) {
                    LocalGuestRepository(app)
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    CalendarRepository(db)
                }
                CalendarViewModel(dataSource, sessionKey)
            }
        },
    )

    val settingsUi by viewModel.settingsState.collectAsStateWithLifecycle()
    val remindersUi by viewModel.remindersState.collectAsStateWithLifecycle()
    val progressUi by viewModel.gameProgressState.collectAsStateWithLifecycle()
    val notesUi by viewModel.dailyNotesState.collectAsStateWithLifecycle()
    val deskInkMap by viewModel.deskInkState.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val visibleMonth by viewModel.visibleMonth.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()

    val settings = (settingsUi as? UiState.Success)?.data ?: CalendarSettings(userId = sessionKey)
    val reminders = (remindersUi as? UiState.Success)?.data ?: emptyList()
    val gameProgressMap = (progressUi as? UiState.Success)?.data ?: emptyMap()
    val dailyNotesMap = (notesUi as? UiState.Success)?.data ?: emptyMap()

    val snackbarHostState = remember { SnackbarHostState() }
    var openGameKind by remember { mutableStateOf<GameSheetKind?>(null) }
    var openHoliday by remember { mutableStateOf<HolidayEvent?>(null) }
    var showReminderEditor by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderItem?>(null) }
    var showNoteSheet by remember { mutableStateOf(false) }

    LaunchedEffect(settingsUi is UiState.Success) {
        if (settingsUi is UiState.Success) {
            ReminderScheduler.syncRoutineAlarms(context, settings)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.alarmEvents.collect { event ->
            when (event) {
                is AlarmSyncEvent.SyncRoutines -> ReminderScheduler.syncRoutineAlarms(context, event.settings)
                is AlarmSyncEvent.ScheduleReminder -> ReminderScheduler.scheduleReminder(context, event.reminder)
                is AlarmSyncEvent.CancelReminder -> ReminderScheduler.cancelReminder(context, event.reminderId)
                is AlarmSyncEvent.ShowMessage -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
            }
        }
    }

    YaprakTakvimTheme(
        paperTheme = settings.themeEnum,
        accentKey = settings.accentEnum,
        fontStyle = settings.fontEnum,
    ) {
        val view = LocalView.current
        val isDarkPaper = settings.themeEnum == PaperTheme.MIDNIGHT_PAPER ||
            settings.themeEnum == PaperTheme.WINTER_FESTIVE
        SideEffect {
            val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDarkPaper
            controller.isAppearanceLightNavigationBars = !isDarkPaper
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.labelTr,
                                        )
                                    },
                                    label = { Text(tab.labelTr) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isExpanded) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            AppTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.labelTr,
                                        )
                                    },
                                    label = { Text(tab.labelTr) },
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (settingsUi is UiState.Loading && remindersUi is UiState.Loading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        } else {
                            when (activeTab) {
                                AppTab.CALENDAR -> {
                                    if (settings.modeEnum == CalendarMode.TEAR_OFF) {
                                        TearOffCalendarScreen(
                                            dateKey = selectedDateKey,
                                            settings = settings,
                                            reminders = reminders,
                                            gameProgress = gameProgressMap[selectedDateKey],
                                            dailyNote = dailyNotesMap[selectedDateKey],
                                            onModeChange = viewModel::setCalendarMode,
                                            onStepDay = viewModel::stepDay,
                                            onJumpToday = viewModel::jumpToToday,
                                            onOpenGame = { openGameKind = it },
                                            onOpenHoliday = { openHoliday = it },
                                            onOpenNote = { showNoteSheet = true },
                                            onAddReminder = {
                                                editingReminder = null
                                                showReminderEditor = true
                                            },
                                            onToggleReminderDone = { rem ->
                                                viewModel.toggleReminderDoneForDate(rem, selectedDateKey)
                                            },
                                        )
                                    } else {
                                        MonthlyCalendarScreen(
                                            selectedDateKey = selectedDateKey,
                                            visibleYear = visibleMonth.first,
                                            visibleMonth = visibleMonth.second,
                                            reminders = reminders,
                                            gameProgressMap = gameProgressMap,
                                            dailyNotesMap = dailyNotesMap,
                                            deskInkMap = deskInkMap,
                                            onModeChange = viewModel::setCalendarMode,
                                            onSelectDate = viewModel::selectDate,
                                            onShiftMonth = viewModel::shiftVisibleMonth,
                                            onJumpToday = viewModel::jumpToToday,
                                            onOpenInTearOff = { viewModel.setCalendarMode(CalendarMode.TEAR_OFF) },
                                            onOpenGame = { openGameKind = it },
                                            onOpenHoliday = { openHoliday = it },
                                            onOpenNote = { showNoteSheet = true },
                                            onApplyPenMark = viewModel::applyPenMark,
                                            onSaveDeskInkStrokes = viewModel::saveDeskInkStrokes,
                                            onClearDeskInk = viewModel::clearDeskInk,
                                            onAddReminder = {
                                                editingReminder = null
                                                showReminderEditor = true
                                            },
                                            onToggleReminderDone = { rem ->
                                                viewModel.toggleReminderDoneForDate(rem, selectedDateKey)
                                            },
                                        )
                                    }
                                }

                                AppTab.GAMES -> {
                                    MiniGamesScreen(
                                        selectedDateKey = selectedDateKey,
                                        settings = settings,
                                        gameProgressMap = gameProgressMap,
                                        onSelectDate = viewModel::selectDate,
                                        onOpenGame = { openGameKind = it },
                                        onOpenHoliday = { openHoliday = it },
                                    )
                                }

                                AppTab.REMINDERS -> {
                                    RemindersScreen(
                                        settings = settings,
                                        reminders = reminders,
                                        onAddClick = {
                                            editingReminder = null
                                            showReminderEditor = true
                                        },
                                        onEditClick = { rem ->
                                            editingReminder = rem
                                            showReminderEditor = true
                                        },
                                        onToggleEnabled = viewModel::toggleReminderEnabled,
                                        onDeleteClick = viewModel::deleteReminder,
                                        onUpdateMorningRoutine = viewModel::updateMorningRoutine,
                                        onUpdateEveningRoutine = viewModel::updateEveningRoutine,
                                        onShowMessage = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        },
                                    )
                                }

                                AppTab.CUSTOMIZE -> {
                                    CustomizeScreen(
                                        settings = settings,
                                        isGuest = isGuest,
                                        userDisplayName = userDisplayName,
                                        userEmail = userEmail,
                                        onModeChange = viewModel::setCalendarMode,
                                        onThemeChange = viewModel::setPaperTheme,
                                        onOpenHoliday = { openHoliday = it },
                                        onAccentChange = viewModel::setAccentColor,
                                        onFontChange = viewModel::setFontStyle,
                                        onToggleFlag = viewModel::toggleSettingFlag,
                                        onGoogleSignInFromGuest = {
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                onAuthSuccess = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("Google hesabıyla giriş yapıldı!")
                                                    }
                                                },
                                                onAuthError = { msg ->
                                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                                },
                                                onAuthCancelled = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("Giriş iptal edildi.")
                                                    }
                                                },
                                            )
                                        },
                                        onSignOut = {
                                            if (isGuest) {
                                                onExitGuest()
                                            } else {
                                                signOut(credentialManager, scope)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Mini-Game Modal Sheet
            val currentKind = openGameKind
            if (currentKind != null) {
                GamePlaySheet(
                    dateKey = selectedDateKey,
                    kind = currentKind,
                    progress = gameProgressMap[selectedDateKey],
                    onDismiss = { openGameKind = null },
                    onRiddleSolved = { hints -> viewModel.markRiddleSolved(selectedDateKey, hints) },
                    onPuzzleSolved = { viewModel.markPuzzleSolved(selectedDateKey) },
                    onTaskSaved = { completed, note ->
                        viewModel.saveDailyTaskCompletion(selectedDateKey, completed, note)
                    },
                )
            }

            // Holiday Special Mini-Game Modal Sheet (Unlocks Calendar Theme!)
            val currentHoliday = openHoliday
            if (currentHoliday != null) {
                HolidayGameSheet(
                    holiday = currentHoliday,
                    alreadyUnlocked = settings.isThemeUnlocked(currentHoliday.unlockTheme),
                    onDismiss = { openHoliday = null },
                    onCompleted = { holiday -> viewModel.completeHolidayGame(holiday) },
                    onApplyTheme = { theme -> viewModel.applyUnlockedTheme(theme) },
                )
            }

            // Reminder Creator / Editor Modal Sheet
            if (showReminderEditor) {
                ReminderEditorSheet(
                    defaultDateKey = selectedDateKey,
                    editing = editingReminder,
                    onDismiss = {
                        showReminderEditor = false
                        editingReminder = null
                    },
                    onSave = { id, title, note, category, dateKey, hour, minute, repeatType, repeatDays, enabled, sound ->
                        viewModel.saveReminder(
                            editingId = id,
                            title = title,
                            note = note,
                            category = category,
                            dateKey = dateKey,
                            hour = hour,
                            minute = minute,
                            repeatType = repeatType,
                            repeatDays = repeatDays,
                            enabled = enabled,
                            notifySound = sound,
                        )
                    },
                )
            }

            // Daily Leaf Note Modal Sheet
            if (showNoteSheet) {
                DailyNoteSheet(
                    dateKey = selectedDateKey,
                    existing = dailyNotesMap[selectedDateKey],
                    onDismiss = { showNoteSheet = false },
                    onSave = { content, mood ->
                        viewModel.saveDailyNote(selectedDateKey, content, mood)
                    },
                )
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.CALENDAR -> if (selected) Icons.Filled.CalendarToday else Icons.Outlined.CalendarToday
    AppTab.GAMES -> if (selected) Icons.Filled.Extension else Icons.Outlined.Extension
    AppTab.REMINDERS -> if (selected) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsActive
    AppTab.CUSTOMIZE -> if (selected) Icons.Filled.Palette else Icons.Outlined.Palette
}
