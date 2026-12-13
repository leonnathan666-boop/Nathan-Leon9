package com.example.data.repository

import com.example.data.model.KaraokeLanguage
import com.example.data.model.LyricLineEntity
import com.example.data.model.SweepColorPreset
import kotlinx.coroutines.delay

data class AiLyricSuggestion(
    val primaryText: String,
    val chamScriptText: String,
    val secondaryText: String,
    val suggestedDurationMs: Long
)

data class AiStyleRecommendation(
    val summary: String,
    val recommendedSweep: SweepColorPreset,
    val suggestedBpm: Int,
    val tips: List<String>
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class LyricsReady(
        val notice: String,
        val suggestions: List<AiLyricSuggestion>
    ) : AiUiState

    data class StyleReady(
        val notice: String,
        val recommendation: AiStyleRecommendation
    ) : AiUiState

    data class Error(val message: String) : AiUiState
}

interface AiRepository {
    val isPlaceholderMode: Boolean
    val modeNotice: String

    suspend fun segmentAndFormatLyrics(
        rawInput: String,
        language: KaraokeLanguage
    ): List<AiLyricSuggestion>

    suspend fun generateBilingualChamDraft(themePrompt: String): List<AiLyricSuggestion>

    suspend fun analyzeTimingAndStyle(
        lines: List<LyricLineEntity>,
        durationMs: Long
    ): AiStyleRecommendation
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Returns clearly labeled sample responses without calling external APIs or embedding keys.
 */
class PlaceholderAiRepository : AiRepository {
    override val isPlaceholderMode: Boolean = true
    override val modeNotice: String =
        "[Chế độ Mẫu] Kết nối Firebase (AI Logic) chưa được bật nên AI đang trả về dữ liệu minh họa cục bộ. Bật Firebase để dùng Gemini AI thật."

    override suspend fun segmentAndFormatLyrics(
        rawInput: String,
        language: KaraokeLanguage
    ): List<AiLyricSuggestion> {
        delay(450L)
        val cleanedLines = rawInput
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (cleanedLines.isEmpty()) {
            return generateBilingualChamDraft("Khúc hát quê hương Chăm")
        }

        return cleanedLines.mapIndexed { index, line ->
            val estimatedMs = (line.length.coerceIn(14, 48) * 145L).coerceIn(3_200L, 7_500L)
            val chamHint = if (language != KaraokeLanguage.VIETNAMESE) {
                "\uAA0E\uAA31\uAA20\uAA00 \uAA24\uAA2E\uAA45 (${index + 1})"
            } else {
                ""
            }
            val translationHint = if (language == KaraokeLanguage.CHAM_VIET) {
                "[Mẫu AI] Câu ${index + 1} – Nhịp chuẩn Karaoke"
            } else {
                ""
            }
            AiLyricSuggestion(
                primaryText = line,
                chamScriptText = chamHint,
                secondaryText = translationHint,
                suggestedDurationMs = estimatedMs
            )
        }
    }

    override suspend fun generateBilingualChamDraft(themePrompt: String): List<AiLyricSuggestion> {
        delay(500L)
        val cleanTheme = themePrompt.trim().ifEmpty { "Âm vang tháp cổ" }
        return listOf(
            AiLyricSuggestion(
                primaryText = "[Mẫu] $cleanTheme vang tiếng trống Ginăng",
                chamScriptText = "\uAA08\uAA2A\uAA18\uAA0A \uAA26\uAA29\uAA49 \uAA0C\uAA29\uAA4C",
                secondaryText = "Âm vang trống Ginăng ngày hội Kate",
                suggestedDurationMs = 5_500L
            ),
            AiLyricSuggestion(
                primaryText = "[Mẫu] Kèn Saranai gọi nắng trên tháp cổ",
                chamScriptText = "\uAA26\uAA23\uAA18\uAA2D \uAA1A\uAA2E\uAA06\uAA24\uAA2E\uAA0A",
                secondaryText = "Giai điệu Saranai hòa nhịp bước chân",
                suggestedDurationMs = 5_800L
            ),
            AiLyricSuggestion(
                primaryText = "[Mẫu] Lời ca kết nối văn hóa Chăm – Việt",
                chamScriptText = "\uAA0E\uAA31\uAA20\uAA00 \uAA24\uAA2E\uAA45 \uAA1A\uAA24\uAA2E\uAA08\uAA23",
                secondaryText = "Leon Nathan Karaoke – Sáng tạo âm nhạc",
                suggestedDurationMs = 6_200L
            )
        )
    }

    override suspend fun analyzeTimingAndStyle(
        lines: List<LyricLineEntity>,
        durationMs: Long
    ): AiStyleRecommendation {
        delay(400L)
        val avgGap = if (lines.isNotEmpty()) {
            lines.map { (it.endTimeMs - it.startTimeMs).coerceAtLeast(1000L) }.average().toLong()
        } else {
            5_000L
        }
        val hasCham = lines.any { it.chamScriptText.isNotBlank() }
        return AiStyleRecommendation(
            summary = "[Mẫu AI] Phát hiện ${lines.size} câu lời trên tổng thời lượng ${durationMs / 1000}s (trung bình ${avgGap / 1000.0}s/câu).",
            recommendedSweep = if (hasCham) SweepColorPreset.CHAM_GOLD else SweepColorPreset.NEON_CYAN,
            suggestedBpm = if (avgGap < 4_500L) 112 else 84,
            tips = listOf(
                "Giữ khoảng nghỉ 400–600ms trước mỗi câu điệp khúc để người hát lấy hơi.",
                if (hasCham) "Bật phụ đề song ngữ Chăm – Việt ở cỡ chữ 24–28sp để hiển thị rõ dấu Akhar Thrah."
                else "Dùng hiệu ứng quét màu Cyan hoặc Vàng Chăm trên nền sân khấu tối để tăng độ tương phản.",
                "Dùng chế độ 'Chạm đồng bộ' để khớp chính xác từng câu theo nhịp nhạc nền."
            )
        )
    }
}
