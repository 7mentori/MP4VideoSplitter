package com.example.mp4videosplitter.data

import com.example.mp4videosplitter.R
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import com.example.mp4videosplitter.util.FileNameHelper

class PendingMediaOutput internal constructor(
    val uri: Uri,
    val displayName: String,
    val descriptor: ParcelFileDescriptor
) : AutoCloseable {
    override fun close() = descriptor.close()
}

/** Writes only app-owned pending media. A file becomes visible after verification. */
class MediaStoreExporter(private val context: Context) {
    private val resolver = context.contentResolver
    private val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    private val relativePath = "${android.os.Environment.DIRECTORY_MOVIES}/VideoSplitter/"

    fun createPending(sourceName: String, segmentNumber: Int): PendingMediaOutput {
        for (duplicateNumber in 1..10_000) {
            val candidate = FileNameHelper.segmentName(
                sourceDisplayName = sourceName,
                segmentNumber = segmentNumber,
                duplicateNumber = duplicateNumber.takeIf { it > 1 }
            )
            if (nameExists(candidate)) continue

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, candidate)
                put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(collection, values)
                ?: throw IllegalStateException(context.getString(R.string.create_output))

            try {
                val descriptor = resolver.openFileDescriptor(uri, "rw")
                    ?: throw IllegalStateException(context.getString(R.string.write_output))
                return PendingMediaOutput(uri, candidate, descriptor)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
        }
        throw IllegalStateException(context.getString(R.string.no_filename))
    }

    fun publish(uri: Uri) {
        val values = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
        val updated = resolver.update(uri, values, null, null)
        if (updated <= 0) throw IllegalStateException(context.getString(R.string.publish_error))
    }

    fun delete(uri: Uri) {
        try { resolver.delete(uri, null, null) } catch (_: Exception) { }
    }

    /** Removes abandoned pending entries left behind by a process killed mid-export. */
    fun cleanupAbandonedPendingFiles() {
        val selection = "${MediaStore.MediaColumns.RELATIVE_PATH}=? AND ${MediaStore.MediaColumns.IS_PENDING}=1"
        resolver.query(
            collection,
            arrayOf(MediaStore.MediaColumns._ID),
            selection,
            arrayOf(relativePath),
            null
        )?.use { cursor ->
            val ids = mutableListOf<Long>()
            while (cursor.moveToNext()) ids += cursor.getLong(0)
            ids.forEach { id -> delete(ContentUris.withAppendedId(collection, id)) }
        }
    }

    private fun nameExists(name: String): Boolean {
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?"
        val cursor = resolver.query(
            collection,
            arrayOf(MediaStore.MediaColumns._ID),
            selection,
            arrayOf(name, relativePath),
            null
        ) ?: throw IllegalStateException(context.getString(R.string.check_name))
        return cursor.use { it.moveToFirst() }
    }
}
