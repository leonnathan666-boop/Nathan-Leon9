package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Translate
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.StudioViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ChamAlphabetScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ChamGoldContainer
import com.example.ui.theme.LeonKaraokeTheme
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StudioSlate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LeonKaraokeTheme {
                LeonKaraokeApp()
            }
        }
    }
}

private data class NavDestinationItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appDestinations = listOf(
    NavDestinationItem(
        tab = MainTab.STUDIO,
        labelRes = R.string.nav_studio,
        selectedIcon = Icons.Filled.FolderOpen,
        unselectedIcon = Icons.Outlined.FolderOpen,
        testTag = "nav_studio"
    ),
    NavDestinationItem(
        tab = MainTab.EDITOR,
        labelRes = R.string.nav_editor,
        selectedIcon = Icons.Filled.Layers,
        unselectedIcon = Icons.Outlined.Layers,
        testTag = "nav_editor"
    ),
    NavDestinationItem(
        tab = MainTab.CHAM_ALPHABET,
        labelRes = R.string.nav_cham,
        selectedIcon = Icons.Filled.Translate,
        unselectedIcon = Icons.Outlined.Translate,
        testTag = "nav_cham"
    ),
    NavDestinationItem(
        tab = MainTab.ABOUT,
        labelRes = R.string.nav_about,
        selectedIcon = Icons.Filled.Info,
        unselectedIcon = Icons.Outlined.Info,
        testTag = "nav_about"
    )
)

@Composable
fun LeonKaraokeApp(
    viewModel: StudioViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val editorToolTab by viewModel.editorToolTab.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val activeProjectId by viewModel.activeProjectId.collectAsStateWithLifecycle()
    val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
    val activeLyrics by viewModel.activeLyrics.collectAsStateWithLifecycle()
    val activeLayers by viewModel.activeLayers.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val positionMs by viewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()
    val audioError by viewModel.audioError.collectAsStateWithLifecycle()
    val selectedLineId by viewModel.selectedLineId.collectAsStateWithLifecycle()
    val timelineZoom by viewModel.timelineZoom.collectAsStateWithLifecycle()
    val tapSyncActive by viewModel.tapSyncActive.collectAsStateWithLifecycle()
    val tapSyncIndex by viewModel.tapSyncIndex.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val exportedLrcPreview by viewModel.exportedLrcPreview.collectAsStateWithLifecycle()
    val chamSandboxText by viewModel.chamSandboxText.collectAsStateWithLifecycle()

    if (currentTab != MainTab.STUDIO) {
        BackHandler {
            viewModel.selectTab(MainTab.STUDIO)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(containerColor = StudioSlate) {
                        appDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChamGold,
                                    selectedTextColor = ChamGold,
                                    indicatorColor = ChamGoldContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(containerColor = StudioSlate) {
                        appDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChamGold,
                                    selectedTextColor = ChamGold,
                                    indicatorColor = ChamGoldContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 840.dp)) {
                        when (currentTab) {
                            MainTab.STUDIO -> ProjectsScreen(
                                projects = projects,
                                activeProjectId = activeProjectId,
                                onOpenProject = { viewModel.openProject(it, switchToEditor = true) },
                                onCreateProject = { title, artist, lang ->
                                    viewModel.createNewProject(title, artist, lang)
                                },
                                onDeleteProject = { viewModel.deleteProject(it) }
                            )

                            MainTab.EDITOR -> EditorScreen(
                                project = activeProject,
                                lyrics = activeLyrics,
                                layers = activeLayers,
                                isPlaying = isPlaying,
                                positionMs = positionMs,
                                durationMs = durationMs,
                                audioError = audioError,
                                selectedLineId = selectedLineId,
                                timelineZoom = timelineZoom,
                                editorToolTab = editorToolTab,
                                tapSyncActive = tapSyncActive,
                                tapSyncIndex = tapSyncIndex,
                                aiUiState = aiUiState,
                                aiModeNotice = viewModel.aiRepository.modeNotice,
                                exportedLrcPreview = exportedLrcPreview,
                                onSelectToolTab = viewModel::selectEditorToolTab,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSeek = viewModel::seekTo,
                                onZoomChange = viewModel::setTimelineZoom,
                                onSelectLine = viewModel::selectLyricLine,
                                onNudgeLine = viewModel::nudgeLineTiming,
                                onAddLine = viewModel::addLyricLine,
                                onUpdateLine = viewModel::updateLyricLine,
                                onDeleteLine = viewModel::deleteLyricLine,
                                onToggleTapSync = viewModel::toggleTapSyncMode,
                                onStampTapSync = viewModel::stampNextLineOnBeat,
                                onToggleMute = viewModel::toggleLayerMute,
                                onToggleVisibility = viewModel::toggleLayerVisibility,
                                onToggleLock = viewModel::toggleLayerLock,
                                onAttachAudioUri = viewModel::attachAudioFile,
                                onAttachPhotoUri = viewModel::attachBackdropPhoto,
                                onUpdateStyle = { backdrop, sweep, font, dual, glow ->
                                    viewModel.updateStageStyle(backdrop, sweep, font, dual, glow)
                                },
                                onSegmentLyricsAi = viewModel::requestAiSegmentLyrics,
                                onGenerateChamDraftAi = viewModel::requestAiChamDraft,
                                onAnalyzeStyleAi = viewModel::requestAiTimingStyleCheck,
                                onApplyAiSuggestions = viewModel::applyAiSuggestionsToProject,
                                onOpenLrcExport = viewModel::openLrcExportPreview,
                                onDismissLrcExport = viewModel::dismissLrcExportPreview,
                                onBackToProjects = { viewModel.selectTab(MainTab.STUDIO) }
                            )

                            MainTab.CHAM_ALPHABET -> ChamAlphabetScreen(
                                sandboxText = chamSandboxText,
                                hasActiveProject = activeProject != null,
                                onSandboxChange = viewModel::updateChamSandboxText,
                                onAppendGlyph = viewModel::appendGlyphToSandbox,
                                onInsertIntoProject = viewModel::insertSandboxIntoActiveProject
                            )

                            MainTab.ABOUT -> AboutScreen()
                        }
                    }
                }
            }
        }
    }
}
