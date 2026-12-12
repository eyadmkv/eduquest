package com.eyadmkv.eduquest.data.content

import java.io.File

/**
 * Where an imported pack's images live.
 *
 * Bundled packs read their images from the app's own drawables, because they ship inside the APK.
 * An imported pack has no drawables, so its images are written under the app's private files
 * directory at install time and read back from there. One place computes the path so the writer
 * and the reader cannot drift apart.
 */
object PackAssets {

    fun dir(filesDir: File, packId: String): File = File(File(filesDir, "packs"), packId)

    /** The file for an asset path as the pack declares it, e.g. `assets/fractions.png`. */
    fun file(filesDir: File, packId: String, assetPath: String): File =
        File(dir(filesDir, packId), assetPath.trimStart('/'))

    /**
     * Writes the pack's images, replacing any left by an earlier install of the same pack.
     * Returns the number of files written.
     */
    fun writeAll(filesDir: File, packId: String, binaries: Map<String, ByteArray>): Int {
        val root = dir(filesDir, packId)
        root.deleteRecursively()
        if (binaries.isEmpty()) return 0
        root.mkdirs()
        var written = 0
        for ((path, bytes) in binaries) {
            val target = File(root, path.trimStart('/'))
            // A pack path is untrusted input: refuse anything that would escape the pack's folder.
            if (!target.canonicalPath.startsWith(root.canonicalPath + File.separator)) continue
            target.parentFile?.mkdirs()
            target.writeBytes(bytes)
            written++
        }
        return written
    }

    fun remove(filesDir: File, packId: String) {
        dir(filesDir, packId).deleteRecursively()
    }
}
