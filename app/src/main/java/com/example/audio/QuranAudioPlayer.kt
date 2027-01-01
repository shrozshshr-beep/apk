package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AudioPlaybackState(
    val surahNumber: Int? = null,
    val ayahNumber: Int? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val errorMessage: String? = null
)

class QuranAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var onCompletedCallback: (() -> Unit)? = null

    fun play(
        url: String,
        surahNumber: Int,
        ayahNumber: Int,
        onCompleted: () -> Unit
    ) {
        releasePlayer()
        onCompletedCallback = onCompleted
        _state.value = AudioPlaybackState(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            isPlaying = false,
            isBuffering = true,
            errorMessage = null
        )

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isBuffering = false,
                        errorMessage = null
                    )
                }
                setOnCompletionListener {
                    _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
                    onCompletedCallback?.invoke()
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "تعذر تشغيل التلاوة الصوتية لهذه الآية. تحقق من الإنترنت وحاول مجددًا."
                    )
                    releasePlayer()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            releasePlayer()
            _state.value = AudioPlaybackState(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                isPlaying = false,
                isBuffering = false,
                errorMessage = "تعذر بدء تشغيل الصوت. تأكد من الاتصال بالشبكة."
            )
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        try {
            if (player.isPlaying) {
                player.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                player.start()
                _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
            }
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                isPlaying = false,
                errorMessage = "حدث خطأ أثناء التحكم في التلاوة."
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun stop() {
        releasePlayer()
        _state.value = AudioPlaybackState()
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
