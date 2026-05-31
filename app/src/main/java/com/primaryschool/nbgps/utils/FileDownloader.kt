package com.primaryschool.nbgps.utils

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.buffer
import okio.sink

/**
 * Streams remote PDFs (or any binary) to the app's private files directory
 * using OkHttp. Files are cached under `<appFiles>/books/`.
 */
@Singleton
class FileDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: OkHttpClient
) {

    /**
     * Downloads [url] to a deterministic filename derived from [id].
     *
     * @return absolute path of the downloaded file on success, or null on failure.
     */
    suspend fun downloadBook(id: String, url: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val booksDir = File(context.filesDir, "books").apply { mkdirs() }
            val outFile = File(booksDir, "$id.pdf")

            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body ?: return@withContext null
                outFile.sink().buffer().use { sink ->
                    body.source().use { source -> sink.writeAll(source) }
                }
            }
            outFile.absolutePath
        }.getOrNull()
    }

    fun isDownloaded(id: String): Boolean {
        val booksDir = File(context.filesDir, "books")
        return File(booksDir, "$id.pdf").exists()
    }

    fun localPathFor(id: String): String? {
        val file = File(File(context.filesDir, "books"), "$id.pdf")
        return file.takeIf { it.exists() }?.absolutePath
    }
}
