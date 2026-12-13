package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.KaraokeLanguage
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.LayerType
import com.example.data.model.LyricLineEntity
import com.example.data.model.StageBackdropPreset
import com.example.data.model.SweepColorPreset
import com.example.data.model.TrackLayerEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        KaraokeProjectEntity::class,
        LyricLineEntity::class,
        TrackLayerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun karaokeDao(): KaraokeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "leon_nathan_karaoke.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialStudioProjects(getInstance(context).karaokeDao())
                        }
                    }
                })
                .build()
        }

        private suspend fun seedInitialStudioProjects(dao: KaraokeDao) {
            val now = System.currentTimeMillis()

            // Project 1: Bilingual Cham + Vietnamese showcase
            val chamProjectId = dao.insertProject(
                KaraokeProjectEntity(
                    title = "Palei Cam Yêu Thương",
                    artist = "Leon Nathan Studio",
                    language = KaraokeLanguage.CHAM_VIET.name,
                    durationMs = 45_000L,
                    backdropPreset = StageBackdropPreset.CHAM_GOLD_STAGE.name,
                    sweepPreset = SweepColorPreset.CHAM_GOLD.name,
                    fontSizeSp = 26f,
                    showDualSubtitle = true,
                    glowEnabled = true,
                    updatedAtMs = now
                )
            )
            dao.insertTrackLayers(defaultLayersForProject(chamProjectId))
            dao.insertLyricLines(
                listOf(
                    LyricLineEntity(
                        projectId = chamProjectId,
                        orderIndex = 0,
                        startTimeMs = 1_000L,
                        endTimeMs = 7_500L,
                        primaryText = "Palei Cam mai padei jaya",
                        chamScriptText = "\uAA1A\uAA24\uAA2E\uAA08\uAA23 \uAA0C\uAA29\uAA4C \uAA20\uAA2D \uAA1A\uAA15\uAA2C",
                        secondaryText = "Quê hương Chăm vang khúc nhạc bình yên"
                    ),
                    LyricLineEntity(
                        projectId = chamProjectId,
                        orderIndex = 1,
                        startTimeMs = 8_000L,
                        endTimeMs = 15_000L,
                        primaryText = "Ginăng paranưng tơng bơng sang",
                        chamScriptText = "\uAA08\uAA2A\uAA18\uAA0A \uAA1A\uAA23\uAA18\uAA31\uAA0A \uAA26\uAA29\uAA0A",
                        secondaryText = "Tiếng trống Ginăng ngân vang rộn ràng"
                    ),
                    LyricLineEntity(
                        projectId = chamProjectId,
                        orderIndex = 2,
                        startTimeMs = 15_500L,
                        endTimeMs = 23_000L,
                        primaryText = "Saranai thổi khúc hát giao duyên",
                        chamScriptText = "\uAA26\uAA23\uAA18\uAA2D \uAA20\uAA2A\uAA18\uAA2E\uAA4C \uAA26\uAA29\uAA49",
                        secondaryText = "Kèn Saranai ngân nga tình đất Tháp"
                    ),
                    LyricLineEntity(
                        projectId = chamProjectId,
                        orderIndex = 3,
                        startTimeMs = 23_500L,
                        endTimeMs = 31_000L,
                        primaryText = "Tháp cổ nghiêng bóng nắng chiều Phan Rang",
                        chamScriptText = "\uAA1A\uAA2E\uAA06\uAA24\uAA2E\uAA0A \uAA1D\uAA2A\uAA20\uAA24\uAA2E\uAA0A",
                        secondaryText = "Ánh vàng di sản sáng mãi muôn đời"
                    ),
                    LyricLineEntity(
                        projectId = chamProjectId,
                        orderIndex = 4,
                        startTimeMs = 31_500L,
                        endTimeMs = 40_000L,
                        primaryText = "Cùng cất cao tiếng hát kết nối văn hóa",
                        chamScriptText = "\uAA0E\uAA31\uAA20\uAA00 \uAA24\uAA2E\uAA45 \uAA0C\uAA29\uAA4C",
                        secondaryText = "Leon Nathan Karaoke – Sáng tạo âm nhạc"
                    )
                )
            )

            // Project 2: Vietnamese Karaoke showcase
            val vietProjectId = dao.insertProject(
                KaraokeProjectEntity(
                    title = "Đêm Nhạc Sân Khấu",
                    artist = "Leon Nathan Mix",
                    language = KaraokeLanguage.VIETNAMESE.name,
                    durationMs = 36_000L,
                    backdropPreset = StageBackdropPreset.NEON_NIGHT_STAGE.name,
                    sweepPreset = SweepColorPreset.NEON_CYAN.name,
                    fontSizeSp = 28f,
                    showDualSubtitle = false,
                    glowEnabled = true,
                    updatedAtMs = now - 3_600_000L
                )
            )
            dao.insertTrackLayers(defaultLayersForProject(vietProjectId))
            dao.insertLyricLines(
                listOf(
                    LyricLineEntity(
                        projectId = vietProjectId,
                        orderIndex = 0,
                        startTimeMs = 1_500L,
                        endTimeMs = 8_500L,
                        primaryText = "Ánh đèn sân khấu rực rỡ đêm nay",
                        secondaryText = "Đoạn mở đầu nhịp chậm"
                    ),
                    LyricLineEntity(
                        projectId = vietProjectId,
                        orderIndex = 1,
                        startTimeMs = 9_000L,
                        endTimeMs = 17_000L,
                        primaryText = "Từng nốt nhạc ngân theo lời ca bay",
                        secondaryText = "Điệp khúc 1"
                    ),
                    LyricLineEntity(
                        projectId = vietProjectId,
                        orderIndex = 2,
                        startTimeMs = 17_500L,
                        endTimeMs = 26_000L,
                        primaryText = "Hòa nhịp con tim cùng giai điệu mới",
                        secondaryText = "Cao trào"
                    )
                )
            )
        }

        fun defaultLayersForProject(projectId: Long): List<TrackLayerEntity> = listOf(
            TrackLayerEntity(
                projectId = projectId,
                layerType = LayerType.AUDIO.name,
                name = "Nhạc nền Beat (Master)",
                orderIndex = 0
            ),
            TrackLayerEntity(
                projectId = projectId,
                layerType = LayerType.LYRICS.name,
                name = "Lời Karaoke Chăm / Việt",
                orderIndex = 1
            ),
            TrackLayerEntity(
                projectId = projectId,
                layerType = LayerType.BACKGROUND.name,
                name = "Video / Hình nền Sân khấu",
                orderIndex = 2
            ),
            TrackLayerEntity(
                projectId = projectId,
                layerType = LayerType.EFFECT.name,
                name = "Hiệu ứng quét chữ & Phát sáng",
                orderIndex = 3
            )
        )
    }
}
