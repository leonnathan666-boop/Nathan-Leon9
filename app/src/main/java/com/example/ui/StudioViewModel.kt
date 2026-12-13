package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.KaraokePlayerController
import com.example.data.local.AppDatabase
import com.example.data.model.KaraokeLanguage
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.LyricLineEntity
import com.example.data.model.ProjectSummary
import com.example.data.model.StageBackdropPreset
import com.example.data.model.SweepColorPreset
import com.example.data.model.TrackLayerEntity
import com.example.data.repository.AiLyricSuggestion
import com.example.data.repository.AiRepository
import com.example.data.repository.AiUiState
import com.example.data.repository.KaraokeRepository
import com.example.data.repository.PlaceholderAiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    STUDIO,
    EDITOR,
    CHAM_ALPHABET,
    ABOUT
}

enum class EditorToolTab(val label: String) {
    TIMELINE("Timeline đa lớp"),
    LYRICS("Chỉnh lời & Đồng bộ"),
    STYLE("Hiệu ứng chữ"),
    AI_ASSISTANT("Trợ lý AI")
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = KaraokeRepository(database.karaokeDao())
    val aiRepository: AiRepository = PlaceholderAiRepository()
    private val playerController = KaraokePlayerController(application, viewModelScope)

    private val _currentTab = MutableStateFlow(MainTab.STUDIO)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _editorToolTab = MutableStateFlow(EditorToolTab.TIMELINE)
    val editorToolTab: StateFlow<EditorToolTab> = _editorToolTab.asStateFlow()

    private val _activeProjectId = MutableStateFlow<Long?>(null)
    val activeProjectId: StateFlow<Long?> = _activeProjectId.asStateFlow()

    val projects: StateFlow<List<ProjectSummary>> = repository.observeProjectSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val activeProject: StateFlow<KaraokeProjectEntity?> = _activeProjectId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.observeProject(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

    val activeLyrics: StateFlow<List<LyricLineEntity>> = _activeProjectId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeLyrics(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val activeLayers: StateFlow<List<TrackLayerEntity>> = _activeProjectId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeLayers(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val isPlaying: StateFlow<Boolean> = playerController.isPlaying
    val positionMs: StateFlow<Long> = playerController.positionMs
    val durationMs: StateFlow<Long> = playerController.durationMs
    val hasExternalAudio: StateFlow<Boolean> = playerController.hasExternalAudio
    val audioError: StateFlow<String?> = playerController.audioError

    private val _selectedLineId = MutableStateFlow<Long?>(null)
    val selectedLineId: StateFlow<Long?> = _selectedLineId.asStateFlow()

    private val _timelineZoom = MutableStateFlow(1.0f)
    val timelineZoom: StateFlow<Float> = _timelineZoom.asStateFlow()

    private val _tapSyncActive = MutableStateFlow(false)
    val tapSyncActive: StateFlow<Boolean> = _tapSyncActive.asStateFlow()

    private val _tapSyncIndex = MutableStateFlow(0)
    val tapSyncIndex: StateFlow<Int> = _tapSyncIndex.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiUiState: StateFlow<AiUiState> = _aiUiState.asStateFlow()

    private val _exportedLrcPreview = MutableStateFlow<String?>(null)
    val exportedLrcPreview: StateFlow<String?> = _exportedLrcPreview.asStateFlow()

    private val _chamSandboxText = MutableStateFlow("\uAA1A\uAA24\uAA2E\uAA08\uAA23 \uAA0C\uAA29\uAA4C")
    val chamSandboxText: StateFlow<String> = _chamSandboxText.asStateFlow()

    init {
        viewModelScope.launch {
            projects.filterNotNull().collect { list ->
                if (_activeProjectId.value == null && list.isNotEmpty()) {
                    openProject(list.first().project.id, switchToEditor = false)
                }
            }
        }
        viewModelScope.launch {
            activeProject.collect { project ->
                if (project != null) {
                    playerController.configureFallbackDuration(project.durationMs)
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun selectEditorToolTab(toolTab: EditorToolTab) {
        _editorToolTab.value = toolTab
    }

    fun openProject(projectId: Long, switchToEditor: Boolean = true) {
        if (_activeProjectId.value != projectId) {
            playerController.pause()
            _activeProjectId.value = projectId
            _selectedLineId.value = null
            _tapSyncActive.value = false
            _tapSyncIndex.value = 0
            viewModelScope.launch {
                val target = projects.value.firstOrNull { it.project.id == projectId }?.project
                if (target != null) {
                    playerController.loadAudioUri(target.audioUri, target.durationMs)
                } else {
                    playerController.loadAudioUri(null, 45_000L)
                }
            }
        }
        if (switchToEditor) {
            _currentTab.value = MainTab.EDITOR
        }
    }

    fun createNewProject(title: String, artist: String, language: KaraokeLanguage) {
        viewModelScope.launch {
            val newId = repository.createProject(title, artist, language)
            openProject(newId, switchToEditor = true)
            _editorToolTab.value = EditorToolTab.LYRICS
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            if (_activeProjectId.value == projectId) {
                playerController.pause()
                _activeProjectId.value = null
            }
            repository.deleteProject(projectId)
        }
    }

    fun togglePlayPause() = playerController.togglePlayPause()

    fun seekTo(ms: Long) = playerController.seekTo(ms)

    fun setTimelineZoom(zoom: Float) {
        _timelineZoom.value = zoom.coerceIn(0.6f, 2.6f)
    }

    fun selectLyricLine(lineId: Long?) {
        _selectedLineId.value = lineId
    }

    fun attachAudioFile(uri: Uri) {
        val project = activeProject.value ?: return
        try {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }
        val displayName = playerController.loadAudioUri(uri.toString(), project.durationMs)
        viewModelScope.launch {
            repository.updateProject(
                project.copy(
                    audioUri = uri.toString(),
                    audioDisplayName = displayName ?: "Nhạc nền Beat",
                    durationMs = playerController.durationMs.value
                )
            )
        }
    }

    fun attachBackdropPhoto(uri: Uri) {
        val project = activeProject.value ?: return
        try {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }
        viewModelScope.launch {
            repository.updateProject(
                project.copy(
                    customBackdropUri = uri.toString(),
                    backdropPreset = StageBackdropPreset.CUSTOM_PHOTO.name
                )
            )
        }
    }

    fun updateStageStyle(
        backdropPreset: StageBackdropPreset? = null,
        sweepPreset: SweepColorPreset? = null,
        fontSizeSp: Float? = null,
        showDualSubtitle: Boolean? = null,
        glowEnabled: Boolean? = null
    ) {
        val project = activeProject.value ?: return
        viewModelScope.launch {
            repository.updateProject(
                project.copy(
                    backdropPreset = backdropPreset?.name ?: project.backdropPreset,
                    sweepPreset = sweepPreset?.name ?: project.sweepPreset,
                    fontSizeSp = fontSizeSp ?: project.fontSizeSp,
                    showDualSubtitle = showDualSubtitle ?: project.showDualSubtitle,
                    glowEnabled = glowEnabled ?: project.glowEnabled
                )
            )
        }
    }

    fun addLyricLine(
        primaryText: String,
        chamScriptText: String,
        secondaryText: String
    ) {
        val projectId = _activeProjectId.value ?: return
        val currentLines = activeLyrics.value
        val suggestedStart = if (currentLines.isEmpty()) {
            1_000L
        } else {
            (currentLines.maxOf { it.endTimeMs } + 400L)
        }
        viewModelScope.launch {
            repository.addLyricLine(
                projectId = projectId,
                primaryText = primaryText.ifBlank { "Câu hát mới" },
                chamScriptText = chamScriptText,
                secondaryText = secondaryText,
                startTimeMs = suggestedStart,
                endTimeMs = suggestedStart + 5_000L
            )
        }
    }

    fun updateLyricLine(line: LyricLineEntity) {
        viewModelScope.launch {
            repository.updateLyricLine(line)
        }
    }

    fun nudgeLineTiming(line: LyricLineEntity, startDeltaMs: Long, endDeltaMs: Long) {
        val newStart = (line.startTimeMs + startDeltaMs).coerceAtLeast(0L)
        val newEnd = (line.endTimeMs + endDeltaMs).coerceAtLeast(newStart + 600L)
        viewModelScope.launch {
            repository.updateLyricLine(line.copy(startTimeMs = newStart, endTimeMs = newEnd))
        }
    }

    fun deleteLyricLine(line: LyricLineEntity) {
        viewModelScope.launch {
            if (_selectedLineId.value == line.id) {
                _selectedLineId.value = null
            }
            repository.deleteLyricLine(line.id, line.projectId)
        }
    }

    fun toggleTapSyncMode() {
        val next = !_tapSyncActive.value
        _tapSyncActive.value = next
        _tapSyncIndex.value = 0
        if (next && !isPlaying.value) {
            playerController.play()
        }
    }

    fun stampNextLineOnBeat() {
        val lines = activeLyrics.value.sortedBy { it.orderIndex }
        val idx = _tapSyncIndex.value
        if (idx >= lines.size) {
            _tapSyncActive.value = false
            return
        }
        val nowMs = positionMs.value
        viewModelScope.launch {
            if (idx > 0) {
                val prev = lines[idx - 1]
                val prevEnd = nowMs.coerceAtLeast(prev.startTimeMs + 700L)
                repository.updateLyricLine(prev.copy(endTimeMs = prevEnd))
            }
            val current = lines[idx]
            val newEnd = (nowMs + 4_500L).coerceAtMost(durationMs.value.coerceAtLeast(nowMs + 1_000L))
            repository.updateLyricLine(current.copy(startTimeMs = nowMs, endTimeMs = newEnd))
            _selectedLineId.value = current.id
            if (idx + 1 >= lines.size) {
                _tapSyncActive.value = false
            } else {
                _tapSyncIndex.value = idx + 1
            }
        }
    }

    fun toggleLayerMute(layer: TrackLayerEntity) {
        viewModelScope.launch {
            repository.updateTrackLayer(layer.copy(isMuted = !layer.isMuted))
        }
    }

    fun toggleLayerVisibility(layer: TrackLayerEntity) {
        viewModelScope.launch {
            repository.updateTrackLayer(layer.copy(isVisible = !layer.isVisible))
        }
    }

    fun toggleLayerLock(layer: TrackLayerEntity) {
        viewModelScope.launch {
            repository.updateTrackLayer(layer.copy(isLocked = !layer.isLocked))
        }
    }

    fun requestAiSegmentLyrics(rawLyrics: String) {
        val project = activeProject.value ?: return
        val language = KaraokeLanguage.entries.firstOrNull { it.name == project.language }
            ?: KaraokeLanguage.CHAM_VIET
        viewModelScope.launch {
            _aiUiState.value = AiUiState.Loading
            try {
                val suggestions = aiRepository.segmentAndFormatLyrics(rawLyrics, language)
                _aiUiState.value = AiUiState.LyricsReady(
                    notice = aiRepository.modeNotice,
                    suggestions = suggestions
                )
            } catch (e: Exception) {
                _aiUiState.value = AiUiState.Error(e.localizedMessage ?: "Không thể xử lý lời bài hát.")
            }
        }
    }

    fun requestAiChamDraft(topic: String) {
        viewModelScope.launch {
            _aiUiState.value = AiUiState.Loading
            try {
                val suggestions = aiRepository.generateBilingualChamDraft(topic)
                _aiUiState.value = AiUiState.LyricsReady(
                    notice = aiRepository.modeNotice,
                    suggestions = suggestions
                )
            } catch (e: Exception) {
                _aiUiState.value = AiUiState.Error(e.localizedMessage ?: "Không thể tạo mẫu lời Chăm.")
            }
        }
    }

    fun requestAiTimingStyleCheck() {
        val project = activeProject.value ?: return
        val lines = activeLyrics.value
        viewModelScope.launch {
            _aiUiState.value = AiUiState.Loading
            try {
                val recommendation = aiRepository.analyzeTimingAndStyle(lines, project.durationMs)
                _aiUiState.value = AiUiState.StyleReady(
                    notice = aiRepository.modeNotice,
                    recommendation = recommendation
                )
            } catch (e: Exception) {
                _aiUiState.value = AiUiState.Error(e.localizedMessage ?: "Không thể phân tích dự án.")
            }
        }
    }

    fun applyAiSuggestionsToProject(suggestions: List<AiLyricSuggestion>) {
        val projectId = _activeProjectId.value ?: return
        val currentLines = activeLyrics.value
        var cursorStart = if (currentLines.isEmpty()) 1_000L else currentLines.maxOf { it.endTimeMs } + 500L
        val baseOrder = (currentLines.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val newEntities = suggestions.mapIndexed { index, item ->
            val start = cursorStart
            val end = start + item.suggestedDurationMs
            cursorStart = end + 350L
            LyricLineEntity(
                projectId = projectId,
                orderIndex = baseOrder + index,
                startTimeMs = start,
                endTimeMs = end,
                primaryText = item.primaryText,
                chamScriptText = item.chamScriptText,
                secondaryText = item.secondaryText
            )
        }
        viewModelScope.launch {
            repository.appendSuggestedLines(projectId, newEntities)
            _editorToolTab.value = EditorToolTab.TIMELINE
        }
    }

    fun openLrcExportPreview() {
        val project = activeProject.value ?: return
        _exportedLrcPreview.value = repository.exportAsLrc(project, activeLyrics.value)
    }

    fun dismissLrcExportPreview() {
        _exportedLrcPreview.value = null
    }

    fun updateChamSandboxText(text: String) {
        _chamSandboxText.value = text
    }

    fun appendGlyphToSandbox(glyph: String) {
        _chamSandboxText.value += glyph
    }

    fun insertSandboxIntoActiveProject() {
        val text = _chamSandboxText.value.trim()
        if (text.isEmpty()) return
        addLyricLine(
            primaryText = "Lời hát tiếng Chăm",
            chamScriptText = text,
            secondaryText = "Chèn từ Bảng chữ Chăm"
        )
        _currentTab.value = MainTab.EDITOR
        _editorToolTab.value = EditorToolTab.LYRICS
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
    }
}
