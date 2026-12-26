package com.example.presently.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.presently.AppContainer
import com.example.presently.ui.components.AuroraBackgroundContainer
import com.example.presently.ui.components.AuroraBottomBar
import com.example.presently.ui.components.AuroraNavigationRail
import com.example.presently.ui.components.TopLevelDestination
import com.example.presently.ui.screens.home.HomeScreen
import com.example.presently.ui.screens.home.HomeViewModel
import com.example.presently.ui.screens.insights.InsightsScreen
import com.example.presently.ui.screens.insights.InsightsTab
import com.example.presently.ui.screens.insights.InsightsViewModel
import com.example.presently.ui.screens.planner.PlannerScreen
import com.example.presently.ui.screens.planner.PlannerViewModel
import com.example.presently.ui.screens.settings.AboutScreen
import com.example.presently.ui.screens.settings.SettingsScreen
import com.example.presently.ui.screens.settings.SettingsViewModel
import com.example.presently.ui.screens.subjecteditor.SubjectEditorScreen
import com.example.presently.ui.screens.subjecteditor.SubjectEditorViewModel
import com.example.presently.ui.screens.subjects.SubjectsScreen
import com.example.presently.ui.screens.subjects.SubjectsTab
import com.example.presently.ui.screens.subjects.SubjectsViewModel

private const val ROUTE_SUBJECT_EDITOR = "subject_editor"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_ABOUT = "about"
private const val ARG_SUBJECT_ID = "subjectId"

@Composable
fun PresentlyApp(container: AppContainer) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentBaseRoute = currentRoute?.substringBefore('?')
    val showTopLevelChrome = TopLevelDestination.entries.any { it.route == currentBaseRoute }

    val navigateTopLevel: (TopLevelDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    AuroraBackgroundContainer {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && showTopLevelChrome) {
                    AuroraNavigationRail(
                        currentRoute = currentBaseRoute,
                        onNavigate = navigateTopLevel
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = TopLevelDestination.HOME.route,
                        enterTransition = { fadeIn(tween(220)) },
                        exitTransition = { fadeOut(tween(180)) }
                    ) {
                        composable(TopLevelDestination.HOME.route) {
                            val vm: HomeViewModel = viewModel(
                                factory = HomeViewModel.factory(container.repository, context)
                            )
                            val state by vm.uiState.collectAsState()
                            HomeScreen(
                                uiState = state,
                                onMarkAttendance = vm::markAttendance,
                                onClearMark = vm::clearMark,
                                onRemoveTodayHoliday = vm::removeTodayHoliday,
                                onRefreshReliability = vm::refreshReliability,
                                onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
                                onOpenTimetable = {
                                    navController.navigate("${TopLevelDestination.SUBJECTS.route}?tab=timetable") {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                },
                                onOpenSubjects = { navigateTopLevel(TopLevelDestination.SUBJECTS) },
                                onAddSubject = { navController.navigate("$ROUTE_SUBJECT_EDITOR?subjectId=0") },
                                onEditSubject = { id -> navController.navigate("$ROUTE_SUBJECT_EDITOR?subjectId=$id") }
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            val vm: SettingsViewModel = viewModel(
                                factory = SettingsViewModel.factory(
                                    container.repository,
                                    container.backupManager,
                                    context
                                )
                            )
                            val state by vm.uiState.collectAsState()
                            SettingsScreen(
                                uiState = state,
                                onBack = { navController.popBackStack() },
                                onRefreshReliability = vm::refreshReliability,
                                onSetMorningEnabled = vm::setMorningEnabled,
                                onSetMorningTime = vm::setMorningTime,
                                onSetClassNotificationsEnabled = vm::setClassNotificationsEnabled,
                                onAddHoliday = vm::addHoliday,
                                onRemoveHoliday = vm::removeHoliday,
                                onExportPdf = vm::exportPdfToUri,
                                onSharePdf = { vm.sharePdfReport(context) },
                                onExportBackup = vm::exportBackupToUri,
                                onPreviewRestore = vm::previewBackupFromUri,
                                onDismissRestore = vm::dismissRestoreConfirm,
                                onConfirmRestore = vm::confirmRestore,
                                onOpenAbout = { navController.navigate(ROUTE_ABOUT) }
                            )
                        }

                        composable(ROUTE_ABOUT) {
                            AboutScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "${TopLevelDestination.SUBJECTS.route}?tab={tab}",
                            arguments = listOf(
                                navArgument("tab") {
                                    type = NavType.StringType
                                    defaultValue = "subjects"
                                }
                            )
                        ) { entry ->
                            val initialTab = if (entry.arguments?.getString("tab") == "timetable") {
                                SubjectsTab.TIMETABLE
                            } else {
                                SubjectsTab.SUBJECTS
                            }
                            val vm: SubjectsViewModel = viewModel(
                                factory = SubjectsViewModel.factory(container.repository, initialTab)
                            )
                            val state by vm.uiState.collectAsState()
                            SubjectsScreen(
                                uiState = state,
                                onSelectTab = vm::selectTab,
                                onSearchChange = vm::updateSearch,
                                onSelectDay = vm::selectDay,
                                onAddSubject = { navController.navigate("$ROUTE_SUBJECT_EDITOR?subjectId=0") },
                                onEditSubject = { id -> navController.navigate("$ROUTE_SUBJECT_EDITOR?subjectId=$id") },
                                onRequestDelete = vm::requestDelete,
                                onDismissDelete = vm::dismissDelete,
                                onConfirmDelete = vm::confirmDelete
                            )
                        }

                        composable(TopLevelDestination.MARKS.route) {
                            val vm: InsightsViewModel = viewModel(
                                factory = InsightsViewModel.factory(container.repository, InsightsTab.CALENDAR)
                            )
                            val state by vm.uiState.collectAsState()
                            InsightsScreen(
                                uiState = state,
                                onSelectTab = vm::selectTab,
                                onSelectCalendarSubject = vm::selectCalendarSubject,
                                onPrevMonth = vm::previousMonth,
                                onNextMonth = vm::nextMonth,
                                onJumpToday = vm::jumpToToday,
                                onSelectDate = vm::selectDate,
                                onMarkEntry = vm::markCalendarEntry,
                                onClearEntry = vm::clearCalendarEntry,
                                onToggleHoliday = { vm.toggleSelectedDateHoliday() },
                                onSelectBunkSubject = vm::selectBunkSubject,
                                onBunkTargetChange = vm::setBunkTargetPercent,
                                onSaveDefaultTarget = vm::saveBunkTargetAsDefault,
                                onAttendDelta = vm::adjustWhatIfAttend,
                                onSkipDelta = vm::adjustWhatIfSkip,
                                onResetWhatIf = vm::resetWhatIf,
                                onSelectMarksSubjectFilter = vm::selectMarksSubjectFilter,
                                onAddMark = vm::openAddMark,
                                onEditMark = vm::openEditMark,
                                onDismissMarkEditor = vm::dismissMarkEditor,
                                onUpdateMarkEditor = vm::updateMarkEditor,
                                onSaveMark = vm::saveMark,
                                onRequestDeleteMark = vm::requestDeleteMark,
                                onDismissDeleteMark = vm::dismissDeleteMark,
                                onConfirmDeleteMark = vm::confirmDeleteMark
                            )
                        }

                        composable(TopLevelDestination.EXAMS.route) {
                            val vm: PlannerViewModel = viewModel(
                                factory = PlannerViewModel.factory(container.repository)
                            )
                            val state by vm.uiState.collectAsState()
                            PlannerScreen(
                                uiState = state,
                                onSelectTab = vm::selectTab,
                                onSelectExamFilter = vm::selectExamFilter,
                                onSelectAssignmentFilter = vm::selectAssignmentFilter,
                                onAddExam = vm::openAddExam,
                                onEditExam = vm::openEditExam,
                                onDismissExamEditor = vm::dismissExamEditor,
                                onUpdateExamEditor = vm::updateExamEditor,
                                onSaveExam = vm::saveExam,
                                onDeleteExam = vm::requestDeleteExam,
                                onAddAssignment = vm::openAddAssignment,
                                onEditAssignment = vm::openEditAssignment,
                                onToggleAssignmentCompleted = vm::toggleAssignmentCompleted,
                                onDismissAssignmentEditor = vm::dismissAssignmentEditor,
                                onUpdateAssignmentEditor = vm::updateAssignmentEditor,
                                onSaveAssignment = vm::saveAssignment,
                                onDeleteAssignment = vm::requestDeleteAssignment,
                                onDismissDelete = vm::dismissDelete,
                                onConfirmDelete = vm::confirmDelete
                            )
                        }

                        composable(
                            route = "$ROUTE_SUBJECT_EDITOR?$ARG_SUBJECT_ID={$ARG_SUBJECT_ID}",
                            arguments = listOf(
                                navArgument(ARG_SUBJECT_ID) {
                                    type = NavType.LongType
                                    defaultValue = 0L
                                }
                            )
                        ) { entry ->
                            val subjectId = entry.arguments?.getLong(ARG_SUBJECT_ID) ?: 0L
                            val vm: SubjectEditorViewModel = viewModel(
                                factory = SubjectEditorViewModel.factory(container.repository, subjectId)
                            )
                            val state by vm.uiState.collectAsState()
                            SubjectEditorScreen(
                                uiState = state,
                                onBack = { navController.popBackStack() },
                                onNameChange = vm::updateName,
                                onCodeChange = vm::updateCode,
                                onNotesChange = vm::updateNotes,
                                onColorSelect = vm::selectColor,
                                onToggleCustomTarget = vm::toggleCustomTarget,
                                onTargetPercentChange = vm::updateTargetPercentText,
                                onToggleDraftDay = vm::toggleDraftDay,
                                onDraftStartTimeChange = vm::updateDraftStartTime,
                                onDraftEndTimeChange = vm::updateDraftEndTime,
                                onDraftRoomChange = vm::updateDraftRoom,
                                onAddSlots = vm::addDraftSlots,
                                onRemoveSlot = vm::removeSlot,
                                onSave = vm::save,
                                onRequestDelete = vm::requestDelete,
                                onDismissDelete = vm::dismissDelete,
                                onConfirmDelete = vm::confirmDelete
                            )
                        }
                    }

                    if (!useRail && showTopLevelChrome) {
                        AuroraBottomBar(
                            currentRoute = currentBaseRoute,
                            onNavigate = navigateTopLevel,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
