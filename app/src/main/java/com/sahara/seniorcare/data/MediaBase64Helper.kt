package com.sahara.seniorcare.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File

object MediaBase64Helper {

    /**
     * Converts a recorded .m4a voice note file into a Base64 text string
     * so it can be saved directly inside a Firestore document field.
     */
    fun audioFileToBase64(audioFile: File): String? {
        if (!audioFile.exists()) return null
        val bytes = audioFile.readBytes()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    /**
     * Converts a Base64 string from Firestore back into a temporary .m4a file
     * so your MediaPlayer (VoiceNotePlayerBar) can play it!
     */
    fun base64ToTempAudioFile(context: Context, base64String: String, requestId: String): File {
        val bytes = Base64.decode(base64String, Base64.DEFAULT)
        val tempFile = File(context.cacheDir, "playing_$requestId.m4a")
        tempFile.writeBytes(bytes)
        return tempFile
    }

    /**
     * Compresses a Gallery Photo (Prescription / Avatar) and converts it to a Base64 string
     * under 150 KB so it fits easily inside a Firestore document.
     */
    fun imageUriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (originalBitmap == null) return null

            // Resize image to max 600px wide so Firestore stays fast and under the 1MB limit
            val ratio = 600.0 / originalBitmap.width.coerceAtLeast(1)
            val targetHeight = (originalBitmap.height * ratio).toInt().coerceAtLeast(1)
            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, 600, targetHeight, true)

            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 65, outputStream)
            Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
        } catch (e: Exception) {
            null
        }
    }
}
