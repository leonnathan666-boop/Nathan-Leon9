package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.KaraokeProjectEntity
import com.example.data.model.LyricLineEntity
import com.example.data.model.TrackLayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KaraokeDao {
    @Query("SELECT * FROM karaoke_projects ORDER BY updatedAtMs DESC")
    fun observeAllProjects(): Flow<List<KaraokeProjectEntity>>

    @Query("SELECT * FROM karaoke_projects WHERE id = :projectId")
    fun observeProject(projectId: Long): Flow<KaraokeProjectEntity?>

    @Query("SELECT * FROM karaoke_projects WHERE id = :projectId")
    suspend fun getProjectOnce(projectId: Long): KaraokeProjectEntity?

    @Query("SELECT * FROM lyric_lines WHERE projectId = :projectId ORDER BY startTimeMs ASC, orderIndex ASC")
    fun observeLyricsForProject(projectId: Long): Flow<List<LyricLineEntity>>

    @Query("SELECT * FROM lyric_lines WHERE projectId = :projectId ORDER BY startTimeMs ASC, orderIndex ASC")
    suspend fun getLyricsOnce(projectId: Long): List<LyricLineEntity>

    @Query("SELECT * FROM track_layers WHERE projectId = :projectId ORDER BY orderIndex ASC")
    fun observeLayersForProject(projectId: Long): Flow<List<TrackLayerEntity>>

    @Query("SELECT COUNT(*) FROM lyric_lines WHERE projectId = :projectId")
    suspend fun countLyrics(projectId: Long): Int

    @Query("SELECT COUNT(*) FROM track_layers WHERE projectId = :projectId")
    suspend fun countLayers(projectId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: KaraokeProjectEntity): Long

    @Update
    suspend fun updateProject(project: KaraokeProjectEntity)

    @Query("DELETE FROM karaoke_projects WHERE id = :projectId")
    suspend fun deleteProjectById(projectId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLyricLine(line: LyricLineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLyricLines(lines: List<LyricLineEntity>)

    @Update
    suspend fun updateLyricLine(line: LyricLineEntity)

    @Query("DELETE FROM lyric_lines WHERE id = :lineId")
    suspend fun deleteLyricLineById(lineId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrackLayers(layers: List<TrackLayerEntity>)

    @Update
    suspend fun updateTrackLayer(layer: TrackLayerEntity)
}
