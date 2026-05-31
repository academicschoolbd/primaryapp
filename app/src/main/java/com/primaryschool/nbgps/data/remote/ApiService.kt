package com.primaryschool.nbgps.data.remote

import com.primaryschool.nbgps.data.model.Book
import com.primaryschool.nbgps.data.model.ExamResult
import com.primaryschool.nbgps.data.model.Notice
import com.primaryschool.nbgps.data.model.RoutineEntry
import com.primaryschool.nbgps.data.model.SyllabusEntry
import com.primaryschool.nbgps.data.model.Teacher
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Backend API contract for NBGPS.
 *
 * The base URL is configured in [com.primaryschool.nbgps.di.AppModule].
 * Replace the placeholder URL with the school's real endpoint when wiring
 * up to a live backend.
 */
interface ApiService {

    @GET("notices")
    suspend fun getNotices(): List<Notice>

    @GET("results/{studentId}")
    suspend fun getResults(
        @Path("studentId") studentId: String,
        @Query("year") year: Int? = null
    ): List<ExamResult>

    @GET("routine/{className}")
    suspend fun getRoutine(@Path("className") className: String): List<RoutineEntry>

    @GET("syllabus/{className}")
    suspend fun getSyllabus(@Path("className") className: String): List<SyllabusEntry>

    @GET("books")
    suspend fun getBooks(@Query("class") className: String? = null): List<Book>

    @GET("teachers")
    suspend fun getTeachers(): List<Teacher>
}
