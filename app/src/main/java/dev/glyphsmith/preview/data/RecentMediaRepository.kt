package dev.glyphsmith.preview.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore

data class RecentMediaItem(
    val uri: Uri,
    val displayName: String,
    val dateAddedSeconds: Long,
)

object RecentMediaRepository {
    fun load(context: Context, limit: Int = 18): List<RecentMediaItem> {
        val resolver = context.contentResolver
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
        )
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC LIMIT ${limit.coerceIn(1, 50)}"
        return runCatching {
            resolver.query(collection, projection, null, null, sortOrder)?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameColumn = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                val dateColumn = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                buildList {
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idColumn)
                        val name = if (nameColumn >= 0) cursor.getString(nameColumn).orEmpty() else "Image"
                        val date = if (dateColumn >= 0) cursor.getLong(dateColumn) else 0L
                        add(
                            RecentMediaItem(
                                uri = ContentUris.withAppendedId(collection, id),
                                displayName = name,
                                dateAddedSeconds = date,
                            )
                        )
                    }
                }
            }.orEmpty()
        }.getOrDefault(emptyList())
    }
}
