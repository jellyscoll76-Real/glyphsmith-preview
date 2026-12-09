package dev.banatext.app.data

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore

/** Images exported by BanaText into Pictures/BanaText. */
object SavedImageRepository {
    fun load(context: Context, limit: Int = 24): List<RecentMediaItem> {
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
        )
        val selection = if (Build.VERSION.SDK_INT >= 29) "${MediaStore.Images.Media.RELATIVE_PATH} = ?" else null
        val args = if (selection != null) arrayOf("Pictures/BanaText/") else null
        val order = "${MediaStore.Images.Media.DATE_ADDED} DESC"
        return runCatching {
            context.contentResolver.query(collection, projection, selection, args, order)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                val dateCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                buildList {
                    while (cursor.moveToNext() && size < limit.coerceIn(1, 100)) {
                        val id = cursor.getLong(idCol)
                        add(
                            RecentMediaItem(
                                uri = ContentUris.withAppendedId(collection, id),
                                displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else "BanaText image",
                                dateAddedSeconds = if (dateCol >= 0) cursor.getLong(dateCol) else 0L,
                            ),
                        )
                    }
                }
            }.orEmpty()
        }.getOrDefault(emptyList())
    }
}
