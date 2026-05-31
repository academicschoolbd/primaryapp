package com.primaryschool.nbgps.data.repository

import android.content.Context
import com.google.gson.Gson
import com.primaryschool.nbgps.data.local.dao.BookDao
import com.primaryschool.nbgps.data.local.dao.QuizDao
import com.primaryschool.nbgps.data.local.entity.BookEntity
import com.primaryschool.nbgps.data.local.entity.QuizScoreEntity
import com.primaryschool.nbgps.data.model.Book
import com.primaryschool.nbgps.data.model.QuizPack
import com.primaryschool.nbgps.data.remote.ApiService
import com.primaryschool.nbgps.data.remote.NetworkResponse
import com.primaryschool.nbgps.di.NetworkConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Handles textbook download metadata + offline quiz packs.
 *
 * Books are cached in Room (so they remain available offline) and quiz
 * packs can be loaded either from the bundled assets file or — in the
 * future — from a remote source.
 */
@Singleton
class ContentRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: ApiService,
    private val networkConfig: NetworkConfig,
    private val bookDao: BookDao,
    private val quizDao: QuizDao,
    private val gson: Gson
) {

    /** Observe books from the local cache (single source of truth). */
    fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    /** Refresh books from the network and persist the result. */
    suspend fun refreshBooks(className: String? = null): NetworkResponse<Unit> {
        val url = networkConfig.appsScriptUrl
        if (url.isEmpty()) {
            // No backend yet — seed demo books so the UI isn't blank.
            seedDemoBooksIfEmpty()
            return NetworkResponse.Success(Unit)
        }
        return try {
            val res = api.getBooks(url, className)
            val list = res.data.orEmpty()
            if (list.isNotEmpty()) {
                bookDao.upsertAll(list.map(BookEntity::fromDomain))
            } else {
                seedDemoBooksIfEmpty()
            }
            NetworkResponse.Success(Unit)
        } catch (t: Throwable) {
            seedDemoBooksIfEmpty()
            NetworkResponse.Error(t.message ?: "Failed to refresh books", t)
        }
    }

    suspend fun markBookDownloaded(id: String, localPath: String?) {
        bookDao.markDownloaded(id, downloaded = localPath != null, localPath = localPath)
    }

    /** Load the bundled offline quiz pack from assets. */
    fun loadOfflineQuizPack(fileName: String = "quiz_sample.json"): QuizPack {
        val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
        return gson.fromJson(json, QuizPack::class.java)
    }

    fun observeQuizHistory(): Flow<List<QuizScoreEntity>> = quizDao.observeHistory()

    suspend fun saveQuizScore(packTitle: String, total: Int, correct: Int) {
        quizDao.insertScore(
            QuizScoreEntity(
                packTitle = packTitle,
                totalQuestions = total,
                correctAnswers = correct,
                playedAt = System.currentTimeMillis()
            )
        )
    }

    private suspend fun seedDemoBooksIfEmpty() {
        // Cheap check: if observeAll is empty, push a few demo rows.
        val current = bookDao.getById("demo-1")
        if (current != null) return
        bookDao.upsertAll(
            listOf(
                BookEntity(
                    id = "demo-1",
                    title = "আমার বাংলা বই (পঞ্চম শ্রেণি)",
                    classLevel = "Class 5",
                    subject = "বাংলা",
                    coverUrl = null,
                    pdfUrl = "https://example.com/bangla5.pdf",
                    sizeMb = 12.4,
                    downloaded = false,
                    localPath = null
                ),
                BookEntity(
                    id = "demo-2",
                    title = "Primary Math (Class 5)",
                    classLevel = "Class 5",
                    subject = "Math",
                    coverUrl = null,
                    pdfUrl = "https://example.com/math5.pdf",
                    sizeMb = 9.8,
                    downloaded = false,
                    localPath = null
                ),
                BookEntity(
                    id = "demo-3",
                    title = "English For Today (Class 5)",
                    classLevel = "Class 5",
                    subject = "English",
                    coverUrl = null,
                    pdfUrl = "https://example.com/english5.pdf",
                    sizeMb = 10.1,
                    downloaded = false,
                    localPath = null
                )
            )
        )
    }
}
