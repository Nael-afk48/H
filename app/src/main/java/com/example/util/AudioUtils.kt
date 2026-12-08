package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class RecordedAudioResult(
    val base64: String,
    val durationSec: Int
)

class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startMillis: Long = 0L

    fun startRecording(): Boolean {
        return try {
            stopAndCleanup()
            val dir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
            val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
            outputFile = file
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(32_000)
            mr.setAudioSamplingRate(16_000)
            mr.setMaxDuration(30_000)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            startMillis = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            stopAndCleanup()
            false
        }
    }

    suspend fun stopRecording(): RecordedAudioResult? = withContext(Dispatchers.IO) {
        val mr = recorder ?: return@withContext null
        val file = outputFile ?: return@withContext null
        val elapsedSec = (((System.currentTimeMillis() - startMillis) / 1000L).toInt()).coerceIn(1, 60)
        return@withContext try {
            mr.stop()
            mr.release()
            recorder = null
            if (!file.exists() || file.length() == 0L) {
                null
            } else {
                val bytes = file.readBytes()
                file.delete()
                val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
                if (encoded.length > 210_000) null else RecordedAudioResult(encoded, elapsedSec)
            }
        } catch (_: Exception) {
            stopAndCleanup()
            null
        }
    }

    fun stopAndCleanup() {
        try {
            recorder?.reset()
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        outputFile?.delete()
        outputFile = null
    }
}

object VoiceNotePlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var activeId: String? = null

    fun play(
        context: Context,
        messageId: String,
        audioBase64: String,
        onFinished: () -> Unit
    ): Boolean {
        stop()
        return try {
            val bytes = Base64.decode(audioBase64, Base64.DEFAULT)
            val dir = File(context.cacheDir, "voice_notes").apply { mkdirs() }
            val tempFile = File(dir, "play_${messageId.replace(Regex("[^a-zA-Z0-9_-]"), "")}.m4a")
            FileOutputStream(tempFile).use { it.write(bytes) }
            val player = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                setOnCompletionListener {
                    stop()
                    onFinished()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onFinished()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            activeId = messageId
            true
        } catch (_: Exception) {
            stop()
            false
        }
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        activeId = null
    }

    fun currentPlayingId(): String? = activeId
}
