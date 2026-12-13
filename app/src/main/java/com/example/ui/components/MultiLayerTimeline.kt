package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.LayerType
import com.example.data.model.LyricLineEntity
import com.example.data.model.TrackLayerEntity
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ChamGoldContainer
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CrispLight
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StageCyan
import com.example.ui.theme.StudioSlate
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun MultiLayerTimelinePanel(
    project: KaraokeProjectEntity,
    layers: List<TrackLayerEntity>,
    lyrics: List<LyricLineEntity>,
    positionMs: Long,
    durationMs: Long,
    timelineZoom: Float,
    selectedLineId: Long?,
    onZoomChange: (Float) -> Unit,
    onSeek: (Long) -> Unit,
    onSelectLine: (Long) -> Unit,
    onNudgeLine: (LyricLineEntity, Long, Long) -> Unit,
    onEditLine: (LyricLineEntity) -> Unit,
    onToggleMute: (TrackLayerEntity) -> Unit,
    onToggleVisibility: (TrackLayerEntity) -> Unit,
    onToggleLock: (TrackLayerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val effectiveDurationMs = maxOf(durationMs, 15_000L)
    val pxPerSecond = 26f * timelineZoom
    val totalWidthDp: Dp = ((effectiveDurationMs / 1000f) * pxPerSecond).dp.coerceAtLeast(320.dp)
    val density = LocalDensity.current
    val totalWidthPx = with(density) { totalWidthDp.toPx() }
    val playheadX = ((positionMs.toFloat() / effectiveDurationMs.toFloat()).coerceIn(0f, 1f)) * totalWidthPx
    val playheadOffsetDp = with(density) { playheadX.toDp() }

    val selectedLine = lyrics.firstOrNull { it.id == selectedLineId }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_layer_timeline")
    ) {
        // Timeline Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TIMELINE ĐA LỚP • ${layers.size} TRACKS",
                style = MaterialTheme.typography.labelLarge,
                color = ChamGold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.width(150.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomIn,
                    contentDescription = "Thu phóng Timeline",
                    tint = MutedSlate,
                    modifier = Modifier.size(16.dp)
                )
                Slider(
                    value = timelineZoom,
                    onValueChange = onZoomChange,
                    valueRange = 0.6f..2.6f,
                    colors = SliderDefaults.colors(
                        thumbColor = StageCyan,
                        activeTrackColor = StageCyan
                    ),
                    modifier = Modifier
                        .height(28.dp)
                        .padding(start = 6.dp)
                )
            }
        }

        // Main Timeline Frame
        Surface(
            color = StudioSlate,
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ConsoleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Left Fixed Track Headers
                Column(
                    modifier = Modifier
                        .width(102.dp)
                        .background(ElevatedConsole)
                ) {
                    // Ruler header corner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .border(0.5.dp, ConsoleBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatTimecode(positionMs),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = StageCyan
                        )
                    }

                    layers.forEach { layer ->
                        val type = LayerType.entries.firstOrNull { it.name == layer.layerType } ?: LayerType.LYRICS
                        val accent = layerAccentColor(type)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .border(0.5.dp, ConsoleBorder)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(accent)
                                )
                                Text(
                                    text = type.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (type == LayerType.AUDIO) {
                                    IconButton(
                                        onClick = { onToggleMute(layer) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (layer.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                            contentDescription = "Tắt/Bật tiếng lớp âm thanh",
                                            tint = if (layer.isMuted) CoralPulse else MutedSlate,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = { onToggleVisibility(layer) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (layer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Hiện/Ẩn lớp ${type.label}",
                                            tint = if (layer.isVisible) accent else MutedSlate,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onToggleLock(layer) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = if (layer.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = "Khóa lớp ${type.label}",
                                        tint = if (layer.isLocked) ChamGold else MutedSlate.copy(alpha = 0.65f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Right Scrollable Multi-Track Canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scrollState)
                ) {
                    Column(modifier = Modifier.width(totalWidthDp)) {
                        // Timecode Ruler (Tap to seek)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .background(ObsidianVoid)
                                .pointerInput(effectiveDurationMs, totalWidthPx) {
                                    detectTapGestures { offset ->
                                        val ratio = (offset.x / totalWidthPx).coerceIn(0f, 1f)
                                        onSeek((ratio * effectiveDurationMs).toLong())
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stepSec = 5
                                val totalSec = (effectiveDurationMs / 1000L).toInt()
                                for (s in 0..totalSec) {
                                    val x = (s.toFloat() / (effectiveDurationMs / 1000f)) * size.width
                                    val isMajor = s % stepSec == 0
                                    drawLine(
                                        color = if (isMajor) MutedSlate else ConsoleBorder,
                                        start = Offset(x, if (isMajor) 8f else 18f),
                                        end = Offset(x, size.height),
                                        strokeWidth = if (isMajor) 2f else 1f
                                    )
                                }
                            }
                            val totalSec = (effectiveDurationMs / 1000L).toInt()
                            for (s in 0..totalSec step 5) {
                                val xDp = (s * pxPerSecond).dp
                                Text(
                                    text = formatTimecode(s * 1000L, includeTenths = false),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = MutedSlate,
                                    modifier = Modifier
                                        .offset(x = xDp + 3.dp, y = 2.dp)
                                )
                            }
                        }

                        // Track Lanes
                        layers.forEach { layer ->
                            val type = LayerType.entries.firstOrNull { it.name == layer.layerType } ?: LayerType.LYRICS
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .border(0.5.dp, ConsoleBorder.copy(alpha = 0.65f))
                                    .background(
                                        if (layer.isLocked) ObsidianVoid.copy(alpha = 0.55f)
                                        else StudioSlate
                                    )
                            ) {
                                when (type) {
                                    LayerType.AUDIO -> AudioWaveformTrack(
                                        isMuted = layer.isMuted,
                                        audioTitle = project.audioDisplayName ?: "Nhịp chuẩn Studio (Demo)",
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    LayerType.LYRICS -> LyricsTrackLane(
                                        lyrics = lyrics,
                                        totalDurationMs = effectiveDurationMs,
                                        totalWidthDp = totalWidthDp,
                                        selectedLineId = selectedLineId,
                                        isVisible = layer.isVisible,
                                        isLocked = layer.isLocked,
                                        onSelectLine = { line ->
                                            onSelectLine(line.id)
                                            onSeek(line.startTimeMs)
                                        }
                                    )

                                    LayerType.BACKGROUND -> ContinuousClipTrack(
                                        label = "Nền: ${project.backdropPreset.replace("_", " ")}",
                                        accent = EmeraldGlow,
                                        isVisible = layer.isVisible
                                    )

                                    LayerType.EFFECT -> ContinuousClipTrack(
                                        label = "Hiệu ứng quét: ${project.sweepPreset.replace("_", " ")}",
                                        accent = StageCyan,
                                        isVisible = layer.isVisible
                                    )
                                }
                            }
                        }
                    }

                    // Glowing Vertical Playhead
                    Box(
                        modifier = Modifier
                            .offset(x = playheadOffsetDp)
                            .width(2.dp)
                            .height((28 + layers.size * 56).dp)
                            .background(StageCyan)
                    )
                }
            }
        }

        // Selected Lyric Block Precision Inspector
        if (selectedLine != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = ElevatedConsole,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ChamGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedLine.primaryText,
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatTimecode(selectedLine.startTimeMs)} → ${formatTimecode(selectedLine.endTimeMs)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = ChamGold
                            )
                        }
                        FilledTonalButton(
                            onClick = { onEditLine(selectedLine) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sửa lời")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TimingChipButton(
                            label = "Đầu -0.2s",
                            onClick = { onNudgeLine(selectedLine, -200L, 0L) },
                            modifier = Modifier.weight(1f)
                        )
                        TimingChipButton(
                            label = "Đầu +0.2s",
                            onClick = { onNudgeLine(selectedLine, 200L, 0L) },
                            modifier = Modifier.weight(1f)
                        )
                        TimingChipButton(
                            label = "Cuối -0.2s",
                            onClick = { onNudgeLine(selectedLine, 0L, -200L) },
                            modifier = Modifier.weight(1f)
                        )
                        TimingChipButton(
                            label = "Cuối +0.2s",
                            onClick = { onNudgeLine(selectedLine, 0L, 200L) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioWaveformTrack(
    isMuted: Boolean,
    audioTitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isMuted) ObsidianVoid else CoralPulse.copy(alpha = 0.16f))
            .border(1.dp, CoralPulse.copy(alpha = if (isMuted) 0.25f else 0.55f), RoundedCornerShape(8.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = (size.width / 7f).toInt().coerceIn(20, 220)
            val step = size.width / count
            val midY = size.height / 2f
            for (i in 0 until count) {
                val amp = abs(sin(i * 0.37f) * 0.65f + sin(i * 0.13f) * 0.35f).coerceIn(0.15f, 0.92f)
                val barH = size.height * amp * 0.78f
                drawRect(
                    color = CoralPulse.copy(alpha = if (isMuted) 0.2f else 0.68f),
                    topLeft = Offset(i * step + 1f, midY - barH / 2f),
                    size = Size((step * 0.55f).coerceAtLeast(2f), barH)
                )
            }
        }
        Text(
            text = if (isMuted) "$audioTitle (Đã tắt tiếng)" else audioTitle,
            style = MaterialTheme.typography.labelSmall,
            color = CrispLight.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun LyricsTrackLane(
    lyrics: List<LyricLineEntity>,
    totalDurationMs: Long,
    totalWidthDp: Dp,
    selectedLineId: Long?,
    isVisible: Boolean,
    isLocked: Boolean,
    onSelectLine: (LyricLineEntity) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        lyrics.forEach { line ->
            val startFraction = (line.startTimeMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
            val widthFraction = ((line.endTimeMs - line.startTimeMs).coerceAtLeast(800L).toFloat() / totalDurationMs.toFloat())
                .coerceIn(0.03f, 1f - startFraction)
            val startOffset = totalWidthDp * startFraction
            val clipWidth = (totalWidthDp * widthFraction).coerceAtLeast(48.dp)
            val isSelected = line.id == selectedLineId

            Box(
                modifier = Modifier
                    .offset(x = startOffset, y = 7.dp)
                    .width(clipWidth)
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            !isVisible -> ObsidianVoid.copy(alpha = 0.5f)
                            isSelected -> ChamGoldContainer
                            else -> ChamGold.copy(alpha = 0.18f)
                        }
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) ChamGold else ChamGold.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable(enabled = !isLocked) { onSelectLine(line) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = line.primaryText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isVisible) CrispLight else MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ContinuousClipTrack(
    label: String,
    accent: Color,
    isVisible: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isVisible) accent.copy(alpha = 0.14f) else ObsidianVoid)
            .border(1.dp, accent.copy(alpha = if (isVisible) 0.5f else 0.2f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (isVisible) label else "$label (Đang ẩn)",
            style = MaterialTheme.typography.labelSmall,
            color = if (isVisible) CrispLight else MutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TimingChipButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = StudioSlate,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ConsoleBorder),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = CrispLight,
                maxLines = 1
            )
        }
    }
}

private fun layerAccentColor(type: LayerType): Color = when (type) {
    LayerType.AUDIO -> CoralPulse
    LayerType.LYRICS -> ChamGold
    LayerType.BACKGROUND -> EmeraldGlow
    LayerType.EFFECT -> StageCyan
}
