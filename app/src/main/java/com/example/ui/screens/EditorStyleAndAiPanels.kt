package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.StageBackdropPreset
import com.example.data.model.SweepColorPreset
import com.example.data.repository.AiLyricSuggestion
import com.example.data.repository.AiUiState
import com.example.ui.theme.ChamGold
import com.example.ui.theme.ChamGoldContainer
import com.example.ui.theme.ConsoleBorder
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CrispLight
import com.example.ui.theme.ElevatedConsole
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NotoSansChamFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StageCyan
import com.example.ui.theme.StageCyanContainer
import com.example.ui.theme.StudioSlate

@Composable
fun StageStylePanel(
    project: KaraokeProjectEntity,
    onSelectSweep: (SweepColorPreset) -> Unit,
    onSelectBackdrop: (StageBackdropPreset) -> Unit,
    onPickCustomPhoto: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleDualSubtitle: (Boolean) -> Unit,
    onToggleGlow: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSweep = SweepColorPreset.entries.firstOrNull { it.name == project.sweepPreset }
        ?: SweepColorPreset.CHAM_GOLD
    val activeBackdrop = StageBackdropPreset.entries.firstOrNull { it.name == project.backdropPreset }
        ?: StageBackdropPreset.CHAM_GOLD_STAGE

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stage_style_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = StudioSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ConsoleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Màu quét chữ Karaoke", style = MaterialTheme.typography.titleMedium, color = CrispLight)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SweepColorPreset.entries.forEach { preset ->
                        val selected = preset == activeSweep
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSweep(preset) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .let { mod ->
                                            mod.padding(0.dp)
                                        }
                                ) {
                                    Surface(
                                        color = Color(preset.hex),
                                        shape = CircleShape,
                                        modifier = Modifier.size(12.dp)
                                    ) {}
                                }
                            },
                            label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElevatedConsole,
                                selectedLabelColor = Color(preset.hex)
                            )
                        )
                    }
                }

                Text(
                    text = "Cỡ chữ sân khấu: ${project.fontSizeSp.toInt()}sp",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChamGold
                )
                Slider(
                    value = project.fontSizeSp,
                    onValueChange = onFontSizeChange,
                    valueRange = 18f..34f,
                    colors = SliderDefaults.colors(
                        thumbColor = ChamGold,
                        activeTrackColor = ChamGold
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Phụ đề song ngữ Chăm – Việt", style = MaterialTheme.typography.bodyLarge, color = CrispLight)
                        Text("Hiển thị thêm dòng nghĩa hoặc chú thích", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                    }
                    Switch(
                        checked = project.showDualSubtitle,
                        onCheckedChange = onToggleDualSubtitle,
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = ChamGold)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hiệu ứng phát sáng & Sóng nhạc", style = MaterialTheme.typography.bodyLarge, color = CrispLight)
                        Text("Neon glow và thanh phổ âm thanh trên sân khấu", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                    }
                    Switch(
                        checked = project.glowEnabled,
                        onCheckedChange = onToggleGlow,
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = StageCyan)
                    )
                }
            }
        }

        Surface(
            color = StudioSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ConsoleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Hình nền sân khấu & Media", style = MaterialTheme.typography.titleMedium, color = CrispLight)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StageBackdropPreset.entries
                        .filter { it != StageBackdropPreset.CUSTOM_PHOTO || !project.customBackdropUri.isNullOrBlank() }
                        .forEach { preset ->
                            FilterChip(
                                selected = preset == activeBackdrop,
                                onClick = { onSelectBackdrop(preset) },
                                label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StageCyanContainer,
                                    selectedLabelColor = StageCyan
                                )
                            )
                        }
                }
                OutlinedButton(
                    onClick = onPickCustomPhoto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Chọn ảnh nền từ thư viện (Photo Picker)")
                }
            }
        }
    }
}

@Composable
fun SmartLyricsAiPanel(
    aiUiState: AiUiState,
    modeNotice: String,
    onSegmentLyrics: (String) -> Unit,
    onGenerateChamDraft: (String) -> Unit,
    onAnalyzeStyle: () -> Unit,
    onApplySuggestions: (List<AiLyricSuggestion>) -> Unit,
    modifier: Modifier = Modifier
) {
    var rawLyricsInput by remember { mutableStateOf("") }
    var chamTopicInput by remember { mutableStateOf("Đêm hội trống Ginăng Palei Cam") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_lyrics_ai_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Explicit notice required when Firebase AI Logic is not enabled
        Surface(
            color = ChamGoldContainer.copy(alpha = 0.75f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ChamGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = ChamGold, modifier = Modifier.size(18.dp))
                Text(
                    text = modeNotice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrispLight
                )
            }
        }

        Surface(
            color = StudioSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ConsoleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Smart Lyrics – Tách dòng & Định dạng", style = MaterialTheme.typography.titleMedium, color = CrispLight)
                OutlinedTextField(
                    value = rawLyricsInput,
                    onValueChange = { rawLyricsInput = it },
                    label = { Text("Dán lời bài hát thô (mỗi dòng 1 câu)") },
                    placeholder = { Text("Ví dụ:\nNắng chiều nghiêng bóng tháp cổ\nTiếng trống Ginăng ngân vang") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSegmentLyrics(rawLyricsInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = StageCyan, contentColor = ObsidianVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tách dòng Karaoke (Mẫu)", fontWeight = FontWeight.Bold)
                }
            }
        }

        Surface(
            color = StudioSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ConsoleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Gợi ý lời song ngữ Chăm – Việt", style = MaterialTheme.typography.titleMedium, color = CrispLight)
                OutlinedTextField(
                    value = chamTopicInput,
                    onValueChange = { chamTopicInput = it },
                    label = { Text("Chủ đề bài hát") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onGenerateChamDraft(chamTopicInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChamGold, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tạo lời mẫu", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onAnalyzeStyle,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gợi ý nhịp")
                    }
                }
            }
        }

        // AI Result Display
        when (aiUiState) {
            AiUiState.Idle -> Unit
            AiUiState.Loading -> {
                Surface(
                    color = ElevatedConsole,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = ChamGold, strokeWidth = 2.5.dp)
                        Text("Đang tạo bản mẫu Smart Lyrics...", style = MaterialTheme.typography.bodyMedium, color = CrispLight)
                    }
                }
            }

            is AiUiState.LyricsReady -> {
                Surface(
                    color = ElevatedConsole,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StageCyan.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Kết quả Smart Lyrics (Mẫu)", style = MaterialTheme.typography.titleMedium, color = StageCyan)
                        Text(aiUiState.notice, style = MaterialTheme.typography.labelSmall, color = ChamGold)
                        aiUiState.suggestions.forEach { item ->
                            Surface(
                                color = StudioSlate,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(item.primaryText, style = MaterialTheme.typography.bodyLarge, color = CrispLight)
                                    if (item.chamScriptText.isNotBlank()) {
                                        Text(
                                            text = item.chamScriptText,
                                            fontFamily = NotoSansChamFontFamily,
                                            color = ChamGold
                                        )
                                    }
                                    if (item.secondaryText.isNotBlank()) {
                                        Text(item.secondaryText, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { onApplySuggestions(aiUiState.suggestions) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGlow, contentColor = ObsidianVoid),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chèn tất cả vào Timeline", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            is AiUiState.StyleReady -> {
                Surface(
                    color = ElevatedConsole,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Phân tích sân khấu & nhịp (Mẫu)", style = MaterialTheme.typography.titleMedium, color = EmeraldGlow)
                        Text(aiUiState.notice, style = MaterialTheme.typography.labelSmall, color = ChamGold)
                        Text(aiUiState.recommendation.summary, style = MaterialTheme.typography.bodyLarge, color = CrispLight)
                        Text(
                            text = "Nhịp gợi ý: ${aiUiState.recommendation.suggestedBpm} BPM • Màu quét: ${aiUiState.recommendation.recommendedSweep.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = StageCyan
                        )
                        aiUiState.recommendation.tips.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }
            }

            is AiUiState.Error -> {
                Surface(
                    color = ElevatedConsole,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CoralPulse),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiUiState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralPulse,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
