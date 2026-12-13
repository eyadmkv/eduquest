package com.eyadmkv.eduquest.data.profile

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * The name and picture on the About card.
 *
 * Kept out of the Room database on purpose: nothing here is learning data, it never needs a
 * migration, and losing it costs nothing but a tap to set again. The picture is copied into the
 * app's own files, so it survives the picker's permission and a reboot, and no external storage
 * permission is ever needed.
 */
data class LearnerProfile(
    val displayName: String? = null,
    val photoPath: String? = null,
) {
    val hasPhoto: Boolean get() = photoPath != null
}

class ProfileStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _profile = MutableStateFlow(read())
    val profile: StateFlow<LearnerProfile> = _profile.asStateFlow()

    private fun read(): LearnerProfile {
        val photo = prefs.getString(KEY_PHOTO, null)?.takeIf { File(it).isFile }
        return LearnerProfile(
            displayName = prefs.getString(KEY_NAME, null)?.trim()?.takeIf { it.isNotEmpty() },
            photoPath = photo,
        )
    }

    /** An empty name clears the name: the card falls back to the credit it shipped with. */
    fun setName(name: String) {
        prefs.edit().putString(KEY_NAME, name.trim().takeIf { it.isNotEmpty() }).apply()
        _profile.value = read()
    }

    fun clearName() {
        prefs.edit().remove(KEY_NAME).apply()
        _profile.value = read()
    }

    /**
     * Copies the chosen picture in, scaled down to a square-ish 512 px JPEG.
     *
     * A photo straight from the camera is several megabytes; the card shows it at 60 dp. Returns
     * false when the picture cannot be read, so the caller can say so instead of showing a blank.
     */
    fun setPhoto(uri: Uri, resolver: ContentResolver): Boolean {
        val bitmap = runCatching { decodeScaled(resolver, uri) }.getOrNull() ?: return false
        val dir = File(appContext.filesDir, "profile").apply { mkdirs() }
        val target = File(dir, "avatar.jpg")
        val written = runCatching {
            target.outputStream().use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out) }
        }.getOrDefault(false)
        bitmap.recycle()
        if (!written) return false
        prefs.edit().putString(KEY_PHOTO, target.absolutePath).apply()
        _profile.value = read()
        return true
    }

    fun clearPhoto() {
        prefs.getString(KEY_PHOTO, null)?.let { path -> runCatching { File(path).delete() } }
        prefs.edit().remove(KEY_PHOTO).apply()
        _profile.value = read()
    }

    private fun decodeScaled(resolver: ContentResolver, uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        if (longest <= 0) return null
        var sample = 1
        while (longest / sample > 1024) sample *= 2
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        val side = minOf(decoded.width, decoded.height)
        if (side <= 0) return decoded
        val square = Bitmap.createBitmap(
            decoded,
            (decoded.width - side) / 2,
            (decoded.height - side) / 2,
            side,
            side,
        )
        val scaled = Bitmap.createScaledBitmap(square, 512, 512, true)
        if (scaled !== decoded) decoded.recycle()
        return scaled
    }

    private companion object {
        const val PREFS = "learner_profile"
        const val KEY_NAME = "displayName"
        const val KEY_PHOTO = "photoPath"
    }
}
