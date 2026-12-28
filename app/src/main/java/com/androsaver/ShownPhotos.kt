package com.androsaver

import android.content.Context
import java.io.File

/** Remembers which photos have been displayed in the current cycle, across screensaver restarts. */
internal class ShownPhotos(context: Context) {
    private val file = File(context.filesDir, "shown_photos.txt")
    private val keys = HashSet<String>()

    init {
        try {
            if (file.exists()) file.forEachLine { keys.add(it) }
        } catch (_: java.io.IOException) {
            keys.clear()
        }
    }

    // Hashed so that URLs carrying credentials are never written to disk.
    private fun key(url: String) = "%08x%08x".format(url.hashCode(), url.reversed().hashCode())

    fun contains(url: String) = key(url) in keys

    fun add(url: String) {
        val key = key(url)
        if (!keys.add(key)) return
        try {
            file.appendText(key + "\n")
        } catch (_: java.io.IOException) {
        }
    }

    fun clear() {
        keys.clear()
        file.delete()
    }
}
