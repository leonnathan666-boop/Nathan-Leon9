package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.KaraokeDao
import com.example.data.model.KaraokeLanguage
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.LyricLineEntity
import com.example.data.model.ProjectSummary
import com.example.data.model.StageBackdropPreset
import com.example.data.model.SweepColorPreset
import com.example.data.model.TrackLayerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class KaraokeRepository(private val dao: KaraokeDao) {

    fun observeProjectSummaries(): Flow<List<ProjectSummary>> {
        return dao.observeAllProjects().map { projects ->
            projects.map { project ->
                ProjectSummary(
                    project = project,
                    lineCount = dao.countLyrics(project.id),
                    layerCount = dao.countLayers(project.id)
                )
            }
        }
    }

    fun observeProject(projectId: Long): Flow<KaraokeProjectEntity?> =
        dao.observeProject(projectId)

    fun observeLyrics(projectId: Long): Flow<List<LyricLineEntity>> =
        dao.observeLyricsForProject(projectId)

    fun observeLayers(projectId: Long): Flow<List<TrackLayerEntity>> =
        dao.observeLayersForProject(projectId)

    suspend fun createProject(
        title: String,
        artist: String,
        language: KaraokeLanguage
    ): Long {
        val cleanTitle = title.trim().ifEmpty { "Dự án Karaoke Mới" }
        val cleanArtist = artist.trim().ifEmpty { "Leon Nathan Studio" }
        val projectId = dao.insertProject(
            KaraokeProjectEntity(
                title = cleanTitle,
                artist = cleanArtist,
                language = language.name,
                durationMs = 45_000L,
                backdropPreset = if (language == KaraokeLanguage.VIETNAMESE) {
                    StageBackdropPreset.NEON_NIGHT_STAGE.name
                } else {
                    StageBackdropPreset.CHAM_GOLD_STAGE.name
                },
                sweepPreset = if (language == KaraokeLanguage.VIETNAMESE) {
                    SweepColorPreset.NEON_CYAN.name
                } else {
                    SweepColorPreset.CHAM_GOLD.name
                },
                showDualSubtitle = language == KaraokeLanguage.CHAM_VIET,
                updatedAtMs = System.currentTimeMillis()
            )
        )
        dao.insertTrackLayers(AppDatabase.defaultLayersForProject(projectId))
        dao.insertLyricLines(
            listOf(
                LyricLineEntity(
                    projectId = projectId,
                    orderIndex = 0,
                    startTimeMs = 1_500L,
                    endTimeMs = 7_500L,
                    primaryText = if (language == KaraokeLanguage.CHAM_SCRIPT) {
                        "\uAA1A\uAA24\uAA2E\uAA08\uAA23 \uAA0C\uAA29\uAA4C"
                    } else {
                        "Câu hát mở đầu (chạm để chỉnh sửa)"
                    },
                    chamScriptText = if (language != KaraokeLanguage.VIETNAMESE) {
                        "\uAA0E\uAA31\uAA20\uAA00 \uAA24\uAA2E\uAA45"
                    } else {
                        ""
                    },
                    secondaryText = if (language == KaraokeLanguage.CHAM_VIET) {
                        "Bản dịch / chú thích tiếng Việt"
                    } else {
                        ""
                    }
                )
            )
        )
        return projectId
    }

    suspend fun updateProject(project: KaraokeProjectEntity) {
        dao.updateProject(project.copy(updatedAtMs = System.currentTimeMillis()))
    }

    suspend fun deleteProject(projectId: Long) {
        dao.deleteProjectById(projectId)
    }

    suspend fun addLyricLine(
        projectId: Long,
        primaryText: String,
        chamScriptText: String,
        secondaryText: String,
        startTimeMs: Long,
        endTimeMs: Long
    ) {
        val existing = dao.getLyricsOnce(projectId)
        val nextIndex = (existing.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val safeStart = startTimeMs.coerceAtLeast(0L)
        val safeEnd = endTimeMs.coerceAtLeast(safeStart + 1_200L)
        dao.insertLyricLine(
            LyricLineEntity(
                projectId = projectId,
                orderIndex = nextIndex,
                startTimeMs = safeStart,
                endTimeMs = safeEnd,
                primaryText = primaryText.trim(),
                chamScriptText = chamScriptText.trim(),
                secondaryText = secondaryText.trim()
            )
        )
        touchProject(projectId, safeEnd)
    }

    suspend fun updateLyricLine(line: LyricLineEntity) {
        val safeStart = line.startTimeMs.coerceAtLeast(0L)
        val safeEnd = line.endTimeMs.coerceAtLeast(safeStart + 600L)
        dao.updateLyricLine(line.copy(startTimeMs = safeStart, endTimeMs = safeEnd))
        touchProject(line.projectId, safeEnd)
    }

    suspend fun deleteLyricLine(lineId: Long, projectId: Long) {
        dao.deleteLyricLineById(lineId)
        touchProject(projectId, 0L)
    }

    suspend fun appendSuggestedLines(
        projectId: Long,
        suggestions: List<LyricLineEntity>
    ) {
        if (suggestions.isEmpty()) return
        dao.insertLyricLines(suggestions)
        val maxEnd = suggestions.maxOf { it.endTimeMs }
        touchProject(projectId, maxEnd)
    }

    suspend fun updateTrackLayer(layer: TrackLayerEntity) {
        dao.updateTrackLayer(layer)
        touchProject(layer.projectId, 0L)
    }

    private suspend fun touchProject(projectId: Long, minDurationMs: Long) {
        val project = dao.getProjectOnce(projectId) ?: return
        val newDuration = maxOf(project.durationMs, minDurationMs + 4_000L)
        dao.updateProject(
            project.copy(
                durationMs = newDuration,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    fun exportAsLrc(project: KaraokeProjectEntity, lines: List<LyricLineEntity>): String {
        val header = buildString {
            appendLine("[ti:${project.title}]")
            appendLine("[ar:${project.artist}]")
            appendLine("[by:LEON NATHAN KARAOKE 0.1.0-Alpha]")
            appendLine()
        }
        val body = lines.sortedBy { it.startTimeMs }.joinToString("\n") { line ->
            val min = (line.startTimeMs / 60_000L).toInt()
            val sec = ((line.startTimeMs % 60_000L) / 1000L).toInt()
            val cs = ((line.startTimeMs % 1000L) / 10L).toInt()
            val timestamp = String.format(Locale.US, "[%02d:%02d.%02d]", min, sec, cs)
            val chamPart = if (line.chamScriptText.isNotBlank()) " | ${line.chamScriptText}" else ""
            val subPart = if (line.secondaryText.isNotBlank()) " (${line.secondaryText})" else ""
            "$timestamp${line.primaryText}$chamPart$subPart"
        }
        return header + body
    }
}
