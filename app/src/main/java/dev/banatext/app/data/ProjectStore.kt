package dev.banatext.app.data

import android.content.Context
import android.graphics.Bitmap
import dev.banatext.app.model.EditorDocument
import java.io.File

/** Offline project files, compact thumbnails and an always-current autosave. */
object ProjectStore {
    private fun folder(context: Context): File = File(context.filesDir, "projects").apply { mkdirs() }
    private fun projectFile(context: Context, id: String) = File(folder(context), "$id.banatext")
    private fun thumbnailFile(context: Context, id: String) = File(folder(context), "$id.png")

    fun save(context: Context, document: EditorDocument, thumbnail: Bitmap? = null) {
        val updated = document.copy(updatedAt = System.currentTimeMillis())
        val projectFolder = folder(context)
        writeTextAtomically(projectFile(context, updated.id), updated.toJson())

        val autosave = File(projectFolder, "autosave.banatext")
        writeTextAtomically(autosave, updated.toJson())

        thumbnail?.let { bitmap ->
            writeBitmapAtomically(thumbnailFile(context, updated.id), bitmap)
            writeBitmapAtomically(File(projectFolder, "autosave.png"), bitmap)
        }

        context.getSharedPreferences("banatext-projects", Context.MODE_PRIVATE)
            .edit()
            .putString("last_project_id", updated.id)
            .apply()
    }

    fun load(context: Context, id: String): EditorDocument? = runCatching {
        val file = projectFile(context, id)
        if (file.isFile) EditorDocument.fromJson(file.readText(Charsets.UTF_8)) else null
    }.getOrNull()

    fun loadAutosave(context: Context): EditorDocument? = runCatching {
        val file = File(folder(context), "autosave.banatext")
        if (file.isFile) EditorDocument.fromJson(file.readText(Charsets.UTF_8)) else null
    }.getOrNull()

    fun listRecent(context: Context, limit: Int = 20): List<ProjectSummary> {
        val root = folder(context)
        val autosaveId = loadAutosave(context)?.id
        return root.listFiles()
            .orEmpty()
            .asSequence()
            .filter { it.isFile && it.extension == "banatext" && it.nameWithoutExtension != autosaveId }
            .mapNotNull { file ->
                runCatching {
                    val doc = EditorDocument.fromJson(file.readText(Charsets.UTF_8))
                    ProjectSummary(
                        id = doc.id,
                        title = doc.title.ifBlank { "Untitled" },
                        updatedAt = doc.updatedAt,
                        thumbnailPath = thumbnailFile(context, doc.id).takeIf(File::isFile)?.absolutePath,
                    )
                }.getOrNull()
            }
            .sortedByDescending { it.updatedAt }
            .take(limit.coerceIn(1, 50))
            .toList()
    }

    fun autosaveThumbnailPath(context: Context): String? =
        File(folder(context), "autosave.png").takeIf(File::isFile)?.absolutePath

    fun hasAutosave(context: Context): Boolean =
        File(folder(context), "autosave.banatext").isFile

    private fun writeTextAtomically(target: File, value: String) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeText(value, Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            check(temp.delete() || !temp.exists()) { "Could not remove temporary project file." }
        }
    }

    private fun writeBitmapAtomically(target: File, bitmap: Bitmap) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.outputStream().use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) { "Could not encode project thumbnail." }
        }
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            check(temp.delete() || !temp.exists()) { "Could not remove temporary thumbnail file." }
        }
    }
}
