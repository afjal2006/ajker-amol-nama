package com.ajkeramolnama.app.util

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuranAudioState(
    val activeGlobalNumber: Int? = null,
    val activeSurahNumber: Int = 0,
    val activeNumberInSurah: Int = 0,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val repeatAyah: Boolean = false,
    val error: String? = null
)

class QuranAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var onAyahCompletedCallback: (() -> Unit)? = null

    private val _state = MutableStateFlow(QuranAudioState())
    val state: StateFlow<QuranAudioState> = _state.asStateFlow()

    fun setOnAyahCompleted(callback: () -> Unit) {
        onAyahCompletedCallback = callback
    }

    fun toggleRepeat() {
        _state.value = _state.value.copy(repeatAyah = !_state.value.repeatAyah)
    }

    fun playOrPauseAyah(globalNumber: Int, surahNumber: Int, numberInSurah: Int) {
        val cur = _state.value
        val mp = mediaPlayer
        if (cur.activeGlobalNumber == globalNumber && mp != null && !cur.isBuffering) {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = cur.copy(isPlaying = false, error = null)
            } else {
                mp.start()
                _state.value = cur.copy(isPlaying = true, error = null)
            }
            return
        }

        stop()
        _state.value = _state.value.copy(
            activeGlobalNumber = globalNumber,
            activeSurahNumber = surahNumber,
            activeNumberInSurah = numberInSurah,
            isPlaying = false,
            isBuffering = true,
            error = null
        )

        val url = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalNumber.mp3"
        val player = MediaPlayer()
        mediaPlayer = player
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setDataSource(url)
            player.setOnPreparedListener {
                it.start()
                _state.value = _state.value.copy(isPlaying = true, isBuffering = false, error = null)
            }
            player.setOnCompletionListener {
                if (_state.value.repeatAyah) {
                    it.seekTo(0)
                    it.start()
                } else {
                    _state.value = _state.value.copy(isPlaying = false)
                    onAyahCompletedCallback?.invoke()
                }
            }
            player.setOnErrorListener { _, _, _ ->
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    error = "Audio stream unavailable"
                )
                true
            }
            player.prepareAsync()
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isPlaying = false,
                isBuffering = false,
                error = e.localizedMessage ?: "Audio error"
            )
        }
    }

    fun stop() {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
        _state.value = _state.value.copy(
            activeGlobalNumber = null,
            isPlaying = false,
            isBuffering = false,
            error = null
        )
    }
}
