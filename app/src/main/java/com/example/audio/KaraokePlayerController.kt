package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class KaraokePlayerController(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(45_000L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _hasExternalAudio = MutableStateFlow(false)
    val hasExternalAudio: StateFlow<Boolean> = _hasExternalAudio.asStateFlow()

    private val _audioError = MutableStateFlow<String?>(null)
    val audioError: StateFlow<String?> = _audioError.asStateFlow()

    fun configureFallbackDuration(durationMs: Long) {
        if (!_hasExternalAudio.value) {
            _durationMs.value = durationMs.coerceAtLeast(10_000L)
            if (_positionMs.value > _durationMs.value) {
                _positionMs.value = 0L
            }
        }
    }

    fun loadAudioUri(uriString: String?, fallbackDurationMs: Long): String? {
        releasePlayerOnly()
        _audioError.value = null
        if (uriString.isNullOrBlank()) {
            _hasExternalAudio.value = false
            _durationMs.value = fallbackDurationMs.coerceAtLeast(10_000L)
            _positionMs.value = 0L
            return null
        }

        return try {
            val uri = Uri.parse(uriString)
            val player = MediaPlayer().apply {
                setDataSource(context, uri)
                prepare()
                setOnCompletionListener {
                    _isPlaying.value = false
                    _positionMs.value = duration.toLong().coerceAtLeast(0L)
                    tickerJob?.cancel()
                }
            }
            mediaPlayer = player
            _hasExternalAudio.value = true
            _durationMs.value = player.duration.toLong().coerceAtLeast(10_000L)
            _positionMs.value = 0L
            resolveDisplayName(uri) ?: "Nhạc nền đã chọn"
        } catch (e: Exception) {
            Log.w("KaraokeAudio", "Failed to load audio URI, falling back to studio clock", e)
            _hasExternalAudio.value = false
            _durationMs.value = fallbackDurationMs.coerceAtLeast(10_000L)
            _audioError.value = "Không thể đọc tệp âm thanh đã chọn; đang dùng đồng hồ mô phỏng."
            null
        }
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        if (_isPlaying.value) return
        if (_positionMs.value >= _durationMs.value) {
            seekTo(0L)
        }
        val mp = mediaPlayer
        if (mp != null && _hasExternalAudio.value) {
            try {
                mp.start()
            } catch (e: Exception) {
                Log.w("KaraokeAudio", "MediaPlayer start failed", e)
            }
        }
        _isPlaying.value = true
        startTicker()
    }

    fun pause() {
        _isPlaying.value = false
        tickerJob?.cancel()
        val mp = mediaPlayer
        if (mp != null && _hasExternalAudio.value) {
            try {
                if (mp.isPlaying) {
                    mp.pause()
                }
            } catch (e: Exception) {
                Log.w("KaraokeAudio", "MediaPlayer pause failed", e)
            }
        }
    }

    fun seekTo(targetMs: Long) {
        val clamped = targetMs.coerceIn(0L, _durationMs.value)
        _positionMs.value = clamped
        val mp = mediaPlayer
        if (mp != null && _hasExternalAudio.value) {
            try {
                mp.seekTo(clamped.toInt())
            } catch (e: Exception) {
                Log.w("KaraokeAudio", "MediaPlayer seek failed", e)
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch(Dispatchers.Main.immediate) {
            var lastTick = System.currentTimeMillis()
            while (isActive && _isPlaying.value) {
                val mp = mediaPlayer
                if (mp != null && _hasExternalAudio.value) {
                    try {
                        _positionMs.value = mp.currentPosition.toLong().coerceIn(0L, _durationMs.value)
                    } catch (_: Exception) {
                        // Ignore transient state query errors
                    }
                } else {
                    val now = System.currentTimeMillis()
                    val delta = (now - lastTick).coerceAtLeast(0L)
                    lastTick = now
                    val next = _positionMs.value + delta
                    if (next >= _durationMs.value) {
                        _positionMs.value = _durationMs.value
                        _isPlaying.value = false
                        break
                    } else {
                        _positionMs.value = next
                    }
                }
                delay(32L)
            }
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    cursor.getString(nameIndex)
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun releasePlayerOnly() {
        tickerJob?.cancel()
        _isPlaying.value = false
        mediaPlayer?.let {
            try {
                it.stop()
            } catch (_: Exception) {
            }
            try {
                it.release()
            } catch (_: Exception) {
            }
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayerOnly()
    }
}
