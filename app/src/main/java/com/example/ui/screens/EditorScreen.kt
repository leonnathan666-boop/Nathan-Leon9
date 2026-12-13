package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.LyricLineEntity
import com.example.data.model.StageBackdropPreset
import com.example.data.model.SweepColorPreset
import com.example.data.model.TrackLayerEntity
import com.example.data.repository.AiLyricSuggestion
import com.example.data.repository.AiUiState
import com.example.ui.EditorToolTab
import com.example.ui.components.ChamKeyboardPad
import com.example.ui.components.KaraokeStagePreview
import com.example.ui.components.MultiLayerTimelinePanel
import com.example.ui.components.formatTimecode
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ChamGoldContainer
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CoralPulseContainer
import com.example.ui.theme.CrispLight
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NotoSansChamFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StageCyan
import com.example.ui.theme.StageCyanContainer
import com.example.ui.theme.StudioSlate

@Composable
fun EditorScreen(
    project: KaraokeProjectEntity?,
    lyrics: List<LyricLineEntity>,
    layers: List<TrackLayerEntity>,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    audioError: String?,
    selectedLineId: Long?,
    timelineZoom: Float,
    editorToolTab: EditorToolTab,
    tapSyncActive: Boolean,
    tapSyncIndex: Int,
    aiUiState: AiUiState,
    aiModeNotice: String,
    exportedLrcPreview: String?,
    onSelectToolTab: (EditorToolTab) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onZoomChange: (Float) -> Unit,
    onSelectLine: (Long?) -> Unit,
    onNudgeLine: (LyricLineEntity, Long, Long) -> Unit,
    onAddLine: (String, String, String) -> Unit,
    onUpdateLine: (LyricLineEntity) -> Unit,
    onDeleteLine: (LyricLineEntity) -> Unit,
    onToggleTapSync: () -> Unit,
    onStampTapSync: () -> Unit,
    onToggleMute: (TrackLayerEntity) -> Unit,
    onToggleVisibility: (TrackLayerEntity) -> Unit,
    onToggleLock: (TrackLayerEntity) -> Unit,
    onAttachAudioUri: (android.net.Uri) -> Unit,
    onAttachPhotoUri: (android.net.Uri) -> Unit,
    onUpdateStyle: (StageBackdropPreset?, SweepColorPreset?, Float?, Boolean?, Boolean?) -> Unit,
    onSegmentLyricsAi: (String) -> Unit,
    onGenerateChamDraftAi: (String) -> Unit,
    onAnalyzeStyleAi: () -> Unit,
    onApplyAiSuggestions: (List<AiLyricSuggestion>) -> Unit,
    onOpenLrcExport: () -> Unit,
    onDismissLrcExport: () -> Unit,
    onBackToProjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (project == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Chưa chọn dự án nào", style = MaterialTheme.typography.titleLarge, color = CrispLight)
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = onBackToProjects) {
                Text("Quay lại Studio Dự án")
            }
        }
        return
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onAttachAudioUri) }
    )
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onAttachPhotoUri) }
    )

    var editingLine by remember { mutableStateOf<LyricLineEntity?>(null) }
    var showAddLineDialog by remember { mutableStateOf(false) }

    if (editingLine != null) {
        val target = editingLine!!
        BackHandler { editingLine = null }
        LyricLineEditorDialog(
            title = "Chỉnh sửa câu hát",
            initialPrimary = target.primaryText,
            initialCham = target.chamScriptText,
            initialSecondary = target.secondaryText,
            onDismiss = { editingLine = null },
            onSave = { primary, cham, secondary ->
                onUpdateLine(
                    target.copy(
                        primaryText = primary,
                        chamScriptText = cham,
                        secondaryText = secondary
                    )
                )
                editingLine = null
            }
        )
    }

    if (showAddLineDialog) {
        BackHandler { showAddLineDialog = false }
        LyricLineEditorDialog(
            title = "Thêm câu Karaoke mới",
            initialPrimary = "",
            initialCham = "",
            initialSecondary = "",
            onDismiss = { showAddLineDialog = false },
            onSave = { primary, cham, secondary ->
                onAddLine(primary, cham, secondary)
                showAddLineDialog = false
            }
        )
    }

    if (exportedLrcPreview != null) {
        BackHandler { onDismissLrcExport() }
        val clipboard = LocalClipboardManager.current
        AlertDialog(
            onDismissRequest = onDismissLrcExport,
            containerColor = StudioSlate,
            title = { Text("Xuất phụ đề Karaoke (.LRC)", color = CrispLight) },
            text = {
                OutlinedTextField(
                    value = exportedLrcPreview,
                    onValueChange = {},
                    readOnly = true,
                    minLines = 6,
                    maxLines = 10,
                    textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = StageCyan),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(exportedLrcPreview))
                        onDismissLrcExport()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChamGold, contentColor = ObsidianVoid)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sao chép LRC", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissLrcExport) { Text("Đóng", color = MutedSlate) }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("editor_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Media & Export Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(project.audioDisplayName ?: "Chọn nhạc nền")
                }
                OutlinedButton(
                    onClick = onOpenLrcExport,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Xuất .LRC")
                }
            }
            if (!audioError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(audioError, style = MaterialTheme.typography.labelSmall, color = CoralPulse)
            }
        }

        // Live 16:9 Stage Preview
        item {
            KaraokeStagePreview(
                project = project,
                lyrics = lyrics,
                layers = layers,
                positionMs = positionMs,
                isPlaying = isPlaying
            )
        }

        // Transport Controls Bar
        item {
            Surface(
                color = StudioSlate,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ConsoleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onTogglePlayPause,
                        color = ChamGold,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Tạm dừng" else "Phát Karaoke",
                            tint = ObsidianVoid,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Text(
                        text = formatTimecode(positionMs),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = StageCyan
                    )

                    Slider(
                        value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat().coerceAtLeast(1f)),
                        onValueChange = { onSeek(it.toLong()) },
                        valueRange = 0f..durationMs.toFloat().coerceAtLeast(1000f),
                        colors = SliderDefaults.colors(
                            thumbColor = StageCyan,
                            activeTrackColor = StageCyan
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = formatTimecode(durationMs),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = MutedSlate
                    )
                }
            }
        }

        // Editor Workspace Sub-Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorToolTab.entries.forEach { tab ->
                    FilterChip(
                        selected = editorToolTab == tab,
                        onClick = { onSelectToolTab(tab) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChamGoldContainer,
                            selectedLabelColor = ChamGold
                        )
                    )
                }
            }
        }

        // Active Tool Panel
        item {
            when (editorToolTab) {
                EditorToolTab.TIMELINE -> {
                    MultiLayerTimelinePanel(
                        project = project,
                        layers = layers,
                        lyrics = lyrics,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        timelineZoom = timelineZoom,
                        selectedLineId = selectedLineId,
                        onZoomChange = onZoomChange,
                        onSeek = onSeek,
                        onSelectLine = { onSelectLine(it) },
                        onNudgeLine = onNudgeLine,
                        onEditLine = { editingLine = it },
                        onToggleMute = onToggleMute,
                        onToggleVisibility = onToggleVisibility,
                        onToggleLock = onToggleLock
                    )
                }

                EditorToolTab.LYRICS -> {
                    LyricsAndSyncPanel(
                        lyrics = lyrics,
                        positionMs = positionMs,
                        tapSyncActive = tapSyncActive,
                        tapSyncIndex = tapSyncIndex,
                        onToggleTapSync = onToggleTapSync,
                        onStampTapSync = onStampTapSync,
                        onAddLineClick = { showAddLineDialog = true },
                        onEditLine = { editingLine = it },
                        onDeleteLine = onDeleteLine,
                        onSeekToLine = {
                            onSelectLine(it.id)
                            onSeek(it.startTimeMs)
                        }
                    )
                }

                EditorToolTab.STYLE -> {
                    StageStylePanel(
                        project = project,
                        onSelectSweep = { onUpdateStyle(null, it, null, null, null) },
                        onSelectBackdrop = { onUpdateStyle(it, null, null, null, null) },
                        onPickCustomPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onFontSizeChange = { onUpdateStyle(null, null, it, null, null) },
                        onToggleDualSubtitle = { onUpdateStyle(null, null, null, it, null) },
                        onToggleGlow = { onUpdateStyle(null, null, null, null, it) }
                    )
                }

                EditorToolTab.AI_ASSISTANT -> {
                    SmartLyricsAiPanel(
                        aiUiState = aiUiState,
                        modeNotice = aiModeNotice,
                        onSegmentLyrics = onSegmentLyricsAi,
                        onGenerateChamDraft = onGenerateChamDraftAi,
                        onAnalyzeStyle = onAnalyzeStyleAi,
                        onApplySuggestions = onApplyAiSuggestions
                    )
                }
            }
        }
    }
}

@Composable
private fun LyricsAndSyncPanel(
    lyrics: List<LyricLineEntity>,
    positionMs: Long,
    tapSyncActive: Boolean,
    tapSyncIndex: Int,
    onToggleTapSync: () -> Unit,
    onStampTapSync: () -> Unit,
    onAddLineClick: () -> Unit,
    onEditLine: (LyricLineEntity) -> Unit,
    onDeleteLine: (LyricLineEntity) -> Unit,
    onSeekToLine: (LyricLineEntity) -> Unit
) {
    val sorted = lyrics.sortedBy { it.orderIndex }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lyrics_sync_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tap-to-Sync Studio Card
        Surface(
            color = if (tapSyncActive) CoralPulseContainer else ElevatedConsole,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (tapSyncActive) CoralPulse else ConsoleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chế độ Chạm đồng bộ (Tap-to-Sync)",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispLight
                        )
                        Text(
                            text = if (tapSyncActive && tapSyncIndex < sorted.size) {
                                "Câu tiếp theo (${tapSyncIndex + 1}/${sorted.size}): ${sorted[tapSyncIndex].primaryText}"
                            } else {
                                "Bật để vừa nghe nhạc vừa chạm nhịp đánh dấu thời gian từng câu."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = onToggleTapSync,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(if (tapSyncActive) "Dừng" else "Bắt đầu")
                    }
                }

                if (tapSyncActive) {
                    Button(
                        onClick = onStampTapSync,
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("tap_sync_stamp_button")
                    ) {
                        Icon(Icons.Default.TouchApp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CHẠM KHỚP NHỊP (${formatTimecode(positionMs)})",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Add New Lyric Line Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Danh sách lời (${sorted.size} câu)",
                style = MaterialTheme.typography.titleMedium,
                color = CrispLight
            )
            Button(
                onClick = onAddLineClick,
                colors = ButtonDefaults.buttonColors(containerColor = ChamGold, contentColor = ObsidianVoid),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("add_lyric_line_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Thêm câu", fontWeight = FontWeight.Bold)
            }
        }

        sorted.forEachIndexed { index, line ->
            val isCurrentlyActive = positionMs in line.startTimeMs..line.endTimeMs
            Surface(
                color = if (isCurrentlyActive) StageCyanContainer else StudioSlate,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (isCurrentlyActive) StageCyan else ConsoleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSeekToLine(line) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${index + 1} • ${formatTimecode(line.startTimeMs)} → ${formatTimecode(line.endTimeMs)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = if (isCurrentlyActive) StageCyan else ChamGold
                        )
                        if (line.chamScriptText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = line.chamScriptText,
                                fontFamily = NotoSansChamFontFamily,
                                fontSize = 17.sp,
                                color = ChamGold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = line.primaryText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CrispLight
                        )
                        if (line.secondaryText.isNotBlank()) {
                            Text(
                                text = line.secondaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { onEditLine(line) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Sửa câu ${index + 1}", tint = StageCyan)
                        }
                        IconButton(
                            onClick = { onDeleteLine(line) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Xóa câu ${index + 1}", tint = CoralPulse)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricLineEditorDialog(
    title: String,
    initialPrimary: String,
    initialCham: String,
    initialSecondary: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var primaryText by remember { mutableStateOf(initialPrimary) }
    var chamText by remember { mutableStateOf(initialCham) }
    var secondaryText by remember { mutableStateOf(initialSecondary) }
    var showChamKeyboard by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSlate,
        title = { Text(title, color = CrispLight) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = primaryText,
                    onValueChange = { primaryText = it },
                    label = { Text("Lời Karaoke chính (Latin / Việt)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = chamText,
                    onValueChange = { chamText = it },
                    label = { Text("Chữ Chăm Akhar Thrah (tùy chọn)") },
                    textStyle = TextStyle(fontFamily = NotoSansChamFontFamily, fontSize = 19.sp, color = ChamGold),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showChamKeyboard = !showChamKeyboard },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showChamKeyboard) "Ẩn bàn phím Akhar Thrah" else "Mở bàn phím Akhar Thrah")
                }
                if (showChamKeyboard) {
                    ChamKeyboardPad(
                        onInsertGlyph = { chamText += it },
                        onBackspace = {
                            if (chamText.isNotEmpty()) {
                                val cp = chamText.codePointBefore(chamText.length)
                                chamText = chamText.dropLast(Character.charCount(cp))
                            }
                        }
                    )
                }
                OutlinedTextField(
                    value = secondaryText,
                    onValueChange = { secondaryText = it },
                    label = { Text("Phụ đề / Dịch nghĩa (tùy chọn)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(primaryText, chamText, secondaryText) },
                colors = ButtonDefaults.buttonColors(containerColor = ChamGold, contentColor = ObsidianVoid)
            ) {
                Text("Lưu câu hát", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = MutedSlate) }
        }
    )
}
