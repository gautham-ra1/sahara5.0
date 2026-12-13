package com.sahara.seniorcare.device

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.util.Log
import java.io.File

/**
 * Native Android Voice Note Recorder (.m4a AAC), Audio Player & Telephony Bridge for SAHARA.
 *
 * Powers:
 * 1. Recording a Senior Citizen's spoken voice note on Medical / Essential / Travel / Grocery / Other pages
 * 2. Playing back local voice notes on the Volunteer Dashboard waveform bar
 * 3. Launching the Android Phone Dialer (`Intent.ACTION_DIAL`) for Emergency SOS (Family, Doctor, 108) & Volunteer calls
 */
object SaharaVoiceAudioEngine {

    private const val TAG = "SaharaVoiceAudio"
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    var lastRecordedFilePath: String? = null
        private set

    fun startRecordingVoiceNote(context: Context): String? {
        stopRecordingVoiceNote()
        lastRecordedFilePath = null
        return try {
            val outFile = File(context.cacheDir, "sahara_voice_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            lastRecordedFilePath = outFile.absolutePath
            outFile.absolutePath
        } catch (e: Exception) {
            Log.w(TAG, "Mic recording fallback (permission or emulator mic unavailable): ${e.message}")
            recorder = null
            lastRecordedFilePath = null
            null
        }
    }

    fun clearLastRecordedFile() {
        lastRecordedFilePath = null
    }

    fun stopRecordingVoiceNote(): String? {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            recorder = null
        }
        return lastRecordedFilePath
    }

    fun playVoiceNote(audioSourcePathOrUrl: String?, onFinished: () -> Unit = {}) {
        stopPlayingVoiceNote()
        if (audioSourcePathOrUrl.isNullOrBlank()) {
            // Play a pleasant audio feedback tone if playing a demo/simulated voice note
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 400)
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    runCatching { tone.release() }
                    onFinished()
                }, 450L)
            } catch (_: Exception) {
                onFinished()
            }
            return
        }
        try {
            val mp = MediaPlayer().apply {
                setDataSource(audioSourcePathOrUrl)
                setOnCompletionListener {
                    stopPlayingVoiceNote()
                    onFinished()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayingVoiceNote()
                    onFinished()
                    true
                }
                setOnPreparedListener { it.start() }
                prepareAsync()
            }
            player = mp
        } catch (e: Exception) {
            Log.w(TAG, "Playback fallback: ${e.message}")
            onFinished()
        }
    }

    fun stopPlayingVoiceNote() {
        try {
            player?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            player = null
        }
    }

    /**
     * Opens the native Android Phone Dialer pre-filled with the target phone number
     * (Family Emergency Contact, Family Doctor, 108 Ambulance, Volunteer, or Senior Citizen).
     */
    fun openPhoneDialer(context: Context, phoneNumber: String) {
        try {
            val clean = phoneNumber.replace(Regex("[^0-9+]"), "")
            if (clean.isBlank()) return
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(dialIntent)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to launch phone dialer: ${e.message}")
        }
    }
}
