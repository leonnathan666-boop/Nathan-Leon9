package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class KaraokeLanguage(val label: String) {
    CHAM_VIET("Chăm + Việt"),
    VIETNAMESE("Tiếng Việt"),
    CHAM_SCRIPT("Tiếng Chăm")
}

enum class SweepColorPreset(val label: String, val hex: Long) {
    CHAM_GOLD("Vàng Chăm", 0xFFFFB830),
    NEON_CYAN("Cyan Sân Khấu", 0xFF22D3EE),
    CORAL_ROSE("Hồng San Hô", 0xFFFB7185),
    EMERALD_PULSE("Lục Bảo", 0xFF34D399)
}

enum class StageBackdropPreset(val label: String) {
    CHAM_GOLD_STAGE("Sân khấu Chăm"),
    NEON_NIGHT_STAGE("Đêm Neon"),
    OBSIDIAN_STUDIO("Phòng thu"),
    CUSTOM_PHOTO("Ảnh tùy chọn")
}

enum class LayerType(val label: String, val shortCode: String) {
    AUDIO("Âm thanh", "AUD"),
    LYRICS("Lời Karaoke", "LYR"),
    BACKGROUND("Hình nền", "VID"),
    EFFECT("Hiệu ứng chữ", "FX")
}

@Entity(tableName = "karaoke_projects")
data class KaraokeProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val language: String = KaraokeLanguage.CHAM_VIET.name,
    val durationMs: Long = 120_000L,
    val audioUri: String? = null,
    val audioDisplayName: String? = null,
    val customBackdropUri: String? = null,
    val backdropPreset: String = StageBackdropPreset.CHAM_GOLD_STAGE.name,
    val sweepPreset: String = SweepColorPreset.CHAM_GOLD.name,
    val fontSizeSp: Float = 26f,
    val showDualSubtitle: Boolean = true,
    val glowEnabled: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "lyric_lines",
    foreignKeys = [
        ForeignKey(
            entity = KaraokeProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class LyricLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val orderIndex: Int,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val primaryText: String,
    val chamScriptText: String = "",
    val secondaryText: String = ""
)

@Entity(
    tableName = "track_layers",
    foreignKeys = [
        ForeignKey(
            entity = KaraokeProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class TrackLayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val layerType: String,
    val name: String,
    val orderIndex: Int,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val isVisible: Boolean = true
)

data class ProjectSummary(
    val project: KaraokeProjectEntity,
    val lineCount: Int,
    val layerCount: Int
)
