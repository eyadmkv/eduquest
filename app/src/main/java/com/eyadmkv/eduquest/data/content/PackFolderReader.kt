package com.eyadmkv.eduquest.data.content

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File

/** What a picked folder turned into: a pack, or the reason it is not one. */
data class PackFolderRead(
    val source: PackSource? = null,
    val problem: String? = null,
)

/**
 * Reads a content pack from a folder the learner picked.
 *
 * Everything is bounded before it is read: five JSON files, at most [MAX_ASSET_BYTES] of images,
 * and a hard cap on how many files the walk will open. A picked folder is untrusted input, so the
 * caps are what stop a large or hostile folder from exhausting the device.
 */
interface PackFolderReader {
    fun read(): PackFolderRead

    companion object {
        const val MAX_JSON_BYTES = 4L * 1024 * 1024
        const val MAX_ASSET_BYTES = 32L * 1024 * 1024
        const val MAX_ASSET_FILES = 120
    }
}

/** Reads a pack from a plain directory. Used by tests and by anything holding a real path. */
class FilePackFolderReader(private val root: File) : PackFolderReader {

    override fun read(): PackFolderRead {
        if (!root.isDirectory) return PackFolderRead(problem = "not a folder")
        val files = mutableMapOf<String, String>()
        var total = 0L
        for (name in PackSource.REQUIRED_FILES) {
            val file = File(root, name)
            if (!file.isFile) return PackFolderRead(problem = "missing $name")
            if (file.length() > PackFolderReader.MAX_JSON_BYTES) {
                return PackFolderRead(problem = "$name is too large")
            }
            val text = runCatching { file.readText() }.getOrElse { return PackFolderRead(problem = "unreadable $name") }
            total += text.toByteArray().size
            files[name] = text
        }

        val binaries = mutableMapOf<String, ByteArray>()
        val assetRoot = File(root, "assets")
        if (assetRoot.isDirectory) {
            val walked = assetRoot.walkTopDown().filter { it.isFile }.take(PackFolderReader.MAX_ASSET_FILES + 1).toList()
            if (walked.size > PackFolderReader.MAX_ASSET_FILES) {
                return PackFolderRead(problem = "too many files in assets")
            }
            for (file in walked) {
                val relative = "assets/" + file.relativeTo(assetRoot).invariantSeparatorsPath
                if (file.length() > PackFolderReader.MAX_ASSET_BYTES) {
                    return PackFolderRead(problem = "$relative is too large")
                }
                if (total + file.length() > PackFolderReader.MAX_ASSET_BYTES) {
                    return PackFolderRead(problem = "the pack's images are too large")
                }
                total += file.length()
                binaries[relative] = runCatching { file.readBytes() }
                    .getOrElse { return PackFolderRead(problem = "unreadable $relative") }
            }
        }

        return PackFolderRead(
            source = PackSource(
                files = files,
                assetPaths = binaries.keys,
                totalBytes = total,
                binaries = binaries,
            ),
        )
    }
}

/**
 * Reads a pack from a folder chosen through the system picker.
 *
 * The tree is read one level deep for the five JSON files and recursively under `assets/`, which
 * is the layout CONTENT_SCHEMA describes. The reported MIME type is checked when the provider
 * gives one; a provider that reports nothing is accepted, because the validator parses every file
 * as JSON anyway and that is the stronger check.
 */
class DocumentPackFolderReader(
    private val resolver: ContentResolver,
    private val treeUri: Uri,
) : PackFolderReader {

    override fun read(): PackFolderRead {
        val rootId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }
            .getOrElse { return PackFolderRead(problem = "not a folder") }

        val rootChildren = children(rootId)
        val byName = rootChildren.associateBy { it.name }

        val files = mutableMapOf<String, String>()
        var total = 0L
        for (name in PackSource.REQUIRED_FILES) {
            val child = byName[name] ?: return PackFolderRead(problem = "missing $name")
            if (child.size > PackFolderReader.MAX_JSON_BYTES) {
                return PackFolderRead(problem = "$name is too large")
            }
            val mime = child.mime
            if (mime != null && !mime.contains("json") && !mime.startsWith("text/")) {
                return PackFolderRead(problem = "$name is not a JSON file")
            }
            val text = runCatching {
                resolver.openInputStream(child.uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull() ?: return PackFolderRead(problem = "unreadable $name")
            total += text.toByteArray().size
            files[name] = text
        }

        val binaries = mutableMapOf<String, ByteArray>()
        val assetsDir = byName["assets"]
        if (assetsDir != null && assetsDir.isDirectory) {
            val result = readAssets(assetsDir, "assets", total)
            result.problem?.let { return PackFolderRead(problem = it) }
            binaries.putAll(result.files)
            total = result.total
        }

        return PackFolderRead(
            source = PackSource(
                files = files,
                assetPaths = binaries.keys,
                totalBytes = total,
                binaries = binaries,
            ),
        )
    }

    private data class Child(
        val name: String,
        val documentId: String,
        val mime: String?,
        val size: Long,
        val isDirectory: Boolean,
        val uri: Uri,
    )

    private fun children(documentId: String): List<Child> {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
        )
        val out = mutableListOf<Child>()
        runCatching {
            resolver.query(uri, projection, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getString(0) ?: continue
                    val name = cursor.getString(1) ?: continue
                    val mime = cursor.getString(2)
                    val size = if (cursor.isNull(3)) 0L else cursor.getLong(3)
                    out += Child(
                        name = name,
                        documentId = id,
                        mime = mime,
                        size = size,
                        isDirectory = mime == DocumentsContract.Document.MIME_TYPE_DIR,
                        uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id),
                    )
                }
            }
        }
        return out
    }

    private data class AssetWalk(
        val files: Map<String, ByteArray> = emptyMap(),
        val total: Long = 0L,
        val problem: String? = null,
    )

    private fun readAssets(dir: Child, prefix: String, startTotal: Long): AssetWalk {
        val files = mutableMapOf<String, ByteArray>()
        var total = startTotal
        for (child in children(dir.documentId)) {
            val path = "$prefix/${child.name}"
            if (child.isDirectory) {
                val nested = readAssets(child, path, total)
                nested.problem?.let { return AssetWalk(problem = it) }
                files.putAll(nested.files)
                total = nested.total
                continue
            }
            if (files.size >= PackFolderReader.MAX_ASSET_FILES) {
                return AssetWalk(problem = "too many files in assets")
            }
            if (child.size > PackFolderReader.MAX_ASSET_BYTES) {
                return AssetWalk(problem = "$path is too large")
            }
            if (total + child.size > PackFolderReader.MAX_ASSET_BYTES) {
                return AssetWalk(problem = "the pack's images are too large")
            }
            val bytes = runCatching { resolver.openInputStream(child.uri)?.use { it.readBytes() } }
                .getOrNull() ?: return AssetWalk(problem = "unreadable $path")
            total += bytes.size
            files[path] = bytes
        }
        return AssetWalk(files = files, total = total)
    }
}
