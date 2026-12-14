package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.PulsoEngine
import com.example.domain.StudyCategory
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.GoalEditorDialog
import com.example.ui.components.HabitEditorDialog
import com.example.ui.components.ImportBackupConfirmDialog
import com.example.ui.components.PulsoBrandMark
import com.example.ui.components.PulsoToastBanner
import com.example.ui.components.QuickThemeSegmentedControl
import com.example.ui.components.RoutineBlockEditorDialog
import com.example.ui.components.SessionEditorDialog
import com.example.ui.components.StepsEditorDialog
import com.example.ui.components.StudyPlanDayEditorDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.state.PulsoDialog
import com.example.ui.state.PulsoTab
import com.example.ui.state.PulsoUiState
import com.example.ui.state.PulsoViewModel
import com.example.ui.theme.PulsoTheme
import com.example.ui.theme.PulsoThemeTokens

private data class NavDestination(
    val tab: PulsoTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val Destinations = listOf(
    NavDestination(PulsoTab.DASHBOARD, "Resumen", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(PulsoTab.SCHEDULE, "Horario", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDestination(PulsoTab.STUDY, "Estudio", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavDestination(PulsoTab.GOALS, "Objetivos", Icons.Filled.TrackChanges, Icons.Outlined.TrackChanges),
    NavDestination(PulsoTab.SETTINGS, "Ajustes", Icons.Filled.Tune, Icons.Outlined.Tune),
)

@Composable
fun PulsoApp(viewModel: PulsoViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeDialog by viewModel.activeDialog.collectAsStateWithLifecycle()

    // Zero-permission SAF launchers for JSON export/import
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) viewModel.exportBackupToUri(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.inspectImportUri(uri)
    }

    val launchExport = {
        exportLauncher.launch("pulso-respaldo-${PulsoEngine.todayISO()}.json")
    }
    val launchImport = {
        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
    }

    // Back button returns from secondary tabs to Dashboard
    BackHandler(enabled = state.activeTab != PulsoTab.DASHBOARD) {
        viewModel.selectTab(PulsoTab.DASHBOARD)
    }

    PulsoTheme(themeMode = state.themeMode) {
        val colors = PulsoThemeTokens.colors

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg),
        ) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                containerColor = colors.bg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    PulsoTopBar(
                        state = state,
                        onBrandClick = { viewModel.selectTab(PulsoTab.DASHBOARD) },
                        onSelectTheme = viewModel::setTheme,
                        onAvatarClick = { viewModel.selectTab(PulsoTab.SETTINGS) },
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = colors.sidebarBg,
                            contentColor = colors.text,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            Destinations.forEach { dest ->
                                val selected = state.activeTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            letterSpacing = 0.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.accent,
                                        selectedTextColor = colors.accent,
                                        indicatorColor = colors.panelActive,
                                        unselectedIconColor = colors.muted,
                                        unselectedTextColor = colors.muted,
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = colors.sidebarBg,
                                contentColor = colors.text,
                                modifier = Modifier.fillMaxHeight(),
                            ) {
                                Spacer(Modifier.height(12.dp))
                                Destinations.forEach { dest ->
                                    val selected = state.activeTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label,
                                            )
                                        },
                                        label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = colors.accent,
                                            selectedTextColor = colors.accent,
                                            indicatorColor = colors.panelActive,
                                            unselectedIconColor = colors.muted,
                                            unselectedTextColor = colors.muted,
                                        ),
                                        modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            val contentModifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 980.dp)

                            when (state.activeTab) {
                                PulsoTab.DASHBOARD -> DashboardScreen(
                                    state = state,
                                    onYearChange = { viewModel.changeMonth(state.month, it) },
                                    onMonthChange = { viewModel.changeMonth(it, state.year) },
                                    onGoToday = viewModel::goToday,
                                    onSelectDay = viewModel::selectDay,
                                    onSelectWeek = viewModel::selectWeek,
                                    onToggleSemester = viewModel::toggleSemester,
                                    onSelectGroup = viewModel::selectHabitGroup,
                                    onToggleHabitCheck = viewModel::toggleHabitCheck,
                                    onAddHabit = { viewModel.openDialog(PulsoDialog.HabitEditor(null)) },
                                    onEditHabit = { viewModel.openDialog(PulsoDialog.HabitEditor(it)) },
                                    onEditSteps = { viewModel.openDialog(PulsoDialog.StepsEditor) },
                                    onAddSession = { viewModel.openDialog(PulsoDialog.SessionEditor(null)) },
                                    onAddGoal = { viewModel.openDialog(PulsoDialog.GoalEditor(null)) },
                                    onEditGoal = { viewModel.openDialog(PulsoDialog.GoalEditor(it)) },
                                    onToggleGoal = viewModel::toggleGoal,
                                    onDeleteGoal = { goal ->
                                        viewModel.openDialog(
                                            PulsoDialog.DeleteConfirm(
                                                title = "¿Eliminar este objetivo?",
                                                description = "Se eliminará este objetivo del mes activo.",
                                                preview = goal.text,
                                                onConfirm = { viewModel.deleteGoal(goal.id) },
                                            ),
                                        )
                                    },
                                    onNotesChange = viewModel::updateNotes,
                                    onOpenSchedule = { viewModel.selectTab(PulsoTab.SCHEDULE) },
                                    modifier = contentModifier,
                                )

                                PulsoTab.SCHEDULE -> ScheduleScreen(
                                    state = state,
                                    onAddRoutine = { viewModel.openDialog(PulsoDialog.RoutineEditor(null)) },
                                    onEditRoutine = { viewModel.openDialog(PulsoDialog.RoutineEditor(it)) },
                                    onDeleteRoutine = { block ->
                                        viewModel.openDialog(
                                            PulsoDialog.DeleteConfirm(
                                                title = "¿Eliminar este bloque de horario?",
                                                description = "Este bloque desaparecerá de tu rutina de lunes a viernes.",
                                                preview = "${block.start} – ${block.end} · ${block.title}",
                                                onConfirm = { viewModel.deleteRoutineBlock(block.id) },
                                            ),
                                        )
                                    },
                                    onSelectStudyDay = viewModel::selectStudyDay,
                                    onEditStudyDay = { idx -> viewModel.openDialog(PulsoDialog.StudyPlanDayEditor(idx)) },
                                    modifier = contentModifier,
                                )

                                PulsoTab.STUDY -> StudyScreen(
                                    state = state,
                                    onYearChange = { viewModel.changeMonth(state.month, it) },
                                    onMonthChange = { viewModel.changeMonth(it, state.year) },
                                    onGoToday = viewModel::goToday,
                                    onAddSession = { viewModel.openDialog(PulsoDialog.SessionEditor(null)) },
                                    onEditSession = { viewModel.openDialog(PulsoDialog.SessionEditor(it)) },
                                    onDeleteSession = { session ->
                                        val catName = StudyCategory.fromId(session.category)?.displayName ?: session.category
                                        viewModel.openDialog(
                                            PulsoDialog.DeleteConfirm(
                                                title = "¿Eliminar esta sesión?",
                                                description = "Se eliminarán los minutos y el aprendizaje de esta sesión.",
                                                preview = "$catName · ${PulsoEngine.formatMinutes(session.minutes)}",
                                                onConfirm = { viewModel.deleteSession(session.id) },
                                            ),
                                        )
                                    },
                                    modifier = contentModifier,
                                )

                                PulsoTab.GOALS -> GoalsScreen(
                                    state = state,
                                    onYearChange = { viewModel.changeMonth(state.month, it) },
                                    onMonthChange = { viewModel.changeMonth(it, state.year) },
                                    onGoToday = viewModel::goToday,
                                    onAddGoal = { viewModel.openDialog(PulsoDialog.GoalEditor(null)) },
                                    onEditGoal = { viewModel.openDialog(PulsoDialog.GoalEditor(it)) },
                                    onToggleGoal = viewModel::toggleGoal,
                                    onDeleteGoal = { goal ->
                                        viewModel.openDialog(
                                            PulsoDialog.DeleteConfirm(
                                                title = "¿Eliminar este objetivo?",
                                                description = "Se eliminará este objetivo del mes activo.",
                                                preview = goal.text,
                                                onConfirm = { viewModel.deleteGoal(goal.id) },
                                            ),
                                        )
                                    },
                                    onNotesChange = viewModel::updateNotes,
                                    modifier = contentModifier,
                                )

                                PulsoTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onSelectTheme = viewModel::setTheme,
                                    onSaveProfile = viewModel::saveProfile,
                                    onExportBackup = launchExport,
                                    onImportBackup = launchImport,
                                    modifier = contentModifier,
                                )
                            }
                        }
                    }

                    // Floating Toast Banner
                    PulsoToastBanner(
                        toast = state.toast,
                        onDismiss = viewModel::dismissToast,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                    )
                }
            }

            // Active Modal Dialogs
            when (val dlg = activeDialog) {
                is PulsoDialog.HabitEditor -> HabitEditorDialog(
                    existing = dlg.existing,
                    hasStepsHabit = state.data.habits.any { it.isStepsLinked },
                    stepGoal = state.data.profile.stepGoal,
                    onDismiss = viewModel::dismissDialog,
                    onSave = { emoji, name, group, days, linkSteps ->
                        viewModel.saveHabit(dlg.existing?.id, emoji, name, group, days, linkSteps)
                    },
                    onRequestDelete = { habit ->
                        viewModel.openDialog(
                            PulsoDialog.DeleteConfirm(
                                title = "¿Eliminar este hábito?",
                                description = "Se eliminarán el hábito y sus checks de todos los meses. Los registros numéricos de pasos se conservan.",
                                preview = "${habit.emoji} ${habit.name}",
                                onConfirm = { viewModel.deleteHabit(habit.id) },
                            ),
                        )
                    },
                )

                PulsoDialog.StepsEditor -> StepsEditorDialog(
                    year = state.year,
                    month = state.month,
                    initialDay = state.selectedDay,
                    daysInMonth = state.daysInActiveMonth,
                    stepsByDay = state.currentRecord.steps,
                    stepGoal = state.data.profile.stepGoal,
                    onDismiss = viewModel::dismissDialog,
                    onSave = viewModel::saveSteps,
                )

                is PulsoDialog.SessionEditor -> SessionEditorDialog(
                    year = state.year,
                    month = state.month,
                    defaultDay = state.selectedDay,
                    daysInMonth = state.daysInActiveMonth,
                    existing = dlg.existing,
                    onDismiss = viewModel::dismissDialog,
                    onSave = { day, minutes, categoryId, learning ->
                        viewModel.saveSession(dlg.existing?.id, day, minutes, categoryId, learning)
                    },
                )

                is PulsoDialog.GoalEditor -> GoalEditorDialog(
                    year = state.year,
                    month = state.month,
                    existing = dlg.existing,
                    onDismiss = viewModel::dismissDialog,
                    onSave = { text -> viewModel.saveGoal(dlg.existing?.id, text) },
                )

                is PulsoDialog.RoutineEditor -> RoutineBlockEditorDialog(
                    existing = dlg.existing,
                    onDismiss = viewModel::dismissDialog,
                    onSave = { emoji, title, start, end, type, note ->
                        viewModel.saveRoutineBlock(dlg.existing?.id, emoji, title, start, end, type, note)
                    },
                )

                is PulsoDialog.StudyPlanDayEditor -> {
                    val plan = state.data.studyPlan.getOrNull(dlg.dayIndex)
                    if (plan != null) {
                        StudyPlanDayEditorDialog(
                            plan = plan,
                            onDismiss = viewModel::dismissDialog,
                            onSave = { emoji, title, cat, b1t, b1, b1m, brk, b2t, b2, b2m, det ->
                                viewModel.saveStudyPlanDay(dlg.dayIndex, emoji, title, cat, b1t, b1, b1m, brk, b2t, b2, b2m, det)
                            },
                        )
                    }
                }

                is PulsoDialog.DeleteConfirm -> ConfirmDeleteDialog(
                    title = dlg.title,
                    description = dlg.description,
                    previewText = dlg.preview,
                    onDismiss = viewModel::dismissDialog,
                    onConfirm = dlg.onConfirm,
                )

                null -> Unit
            }

            // Pending Backup Import Preview Dialog
            state.pendingImportData?.let { incoming ->
                ImportBackupConfirmDialog(
                    incoming = incoming,
                    onExportCurrentFirst = launchExport,
                    onDismiss = viewModel::cancelPendingImport,
                    onConfirm = viewModel::confirmPendingImport,
                )
            }
        }
    }
}

@Composable
private fun PulsoTopBar(
    state: PulsoUiState,
    onBrandClick: () -> Unit,
    onSelectTheme: (com.example.domain.PulsoThemeMode) -> Unit,
    onAvatarClick: () -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onBrandClick() }
                    .padding(end = 6.dp),
            ) {
                PulsoBrandMark(size = 30.dp)
                Text(
                    text = buildAnnotatedString {
                        append("PULSO")
                        withStyle(SpanStyle(color = colors.accent)) { append(".") }
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = colors.text,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickThemeSegmentedControl(
                    activeTheme = state.themeMode,
                    onSelect = onSelectTheme,
                    compact = true,
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.panel2)
                        .border(1.dp, colors.borderStrong, CircleShape)
                        .clickable { onAvatarClick() }
                        .testTag("topbar_avatar_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.data.profile.avatar,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.text,
                    )
                }
            }
        }
        HorizontalDivider(color = colors.border)
    }
}
