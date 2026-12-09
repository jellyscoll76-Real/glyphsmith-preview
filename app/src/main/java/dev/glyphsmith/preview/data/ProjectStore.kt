package dev.glyphsmith.preview.data

import android.content.Context
import dev.glyphsmith.preview.model.EditorDocument
import java.io.File

/** Atomic, offline project storage. A partial write never replaces the last good autosave. */
object ProjectStore {
    private fun folder(context: Context): File = File(context.filesDir, "projects").apply { mkdirs() }
    private fun projectFile(context: Context, id: String) = File(folder(context), "$id.glyph")

    fun save(context: Context, document: EditorDocument) {
        val updated = document.copy(updatedAt = System.currentTimeMillis())
        val target = projectFile(context, updated.id)
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeText(updated.toJson(), Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        val autosave = File(folder(context), "autosave.glyph")
        val autosaveTemp = File(folder(context), "autosave.glyph.tmp")
        autosaveTemp.writeText(updated.toJson(), Charsets.UTF_8)
        if (!autosaveTemp.renameTo(autosave)) {
            autosaveTemp.copyTo(autosave, overwrite = true)
            autosaveTemp.delete()
        }
        context.getSharedPreferences("glyphsmith-projects", Context.MODE_PRIVATE)
            .edit().putString("last_project_id", updated.id).apply()
    }

    fun load(context: Context, id: String): EditorDocument? = runCatching {
        val file = projectFile(context, id)
        if (file.isFile) EditorDocument.fromJson(file.readText(Charsets.UTF_8)) else null
    }.getOrNull()

    fun loadAutosave(context: Context): EditorDocument? = runCatching {
        val file = File(folder(context), "autosave.glyph")
        if (file.isFile) EditorDocument.fromJson(file.readText(Charsets.UTF_8)) else null
    }.getOrNull()

    fun hasAutosave(context: Context): Boolean = File(folder(context), "autosave.glyph").isFile
}
