package com.primaryschool.nbgps.data.remote

import com.primaryschool.nbgps.data.model.Book
import com.primaryschool.nbgps.data.model.ExamResult
import com.primaryschool.nbgps.data.model.Notice
import com.primaryschool.nbgps.data.model.RoutineEntry
import com.primaryschool.nbgps.data.model.Student
import com.primaryschool.nbgps.data.model.SyllabusEntry
import com.primaryschool.nbgps.data.model.Teacher
import com.primaryschool.nbgps.data.remote.dto.SubmitNoticeRequest
import com.primaryschool.nbgps.data.remote.dto.SubmitResultRequest
import com.primaryschool.nbgps.data.remote.dto.SubmitSubjectMarksRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * Backend API contract for NBGPS, served by a Google Apps Script
 * Web App that reads/writes a Google Sheet.
 *
 * Every method takes the deployed script's full URL via [Url] so the
 * caller can swap deployments without rebuilding (the URL is read from
 * `gradle.properties` at compile time and exposed via [com.primaryschool.nbgps.di.NetworkConfig]).
 *
 * Endpoint reference (the same URL handles both GET and POST):
 *
 * | HTTP | action          | params                                    |
 * |------|-----------------|-------------------------------------------|
 * | GET  | notices         | —                                         |
 * | GET  | results         | studentId? class? section? year?          |
 * | GET  | routine         | class                                     |
 * | GET  | syllabus        | class                                     |
 * | GET  | teachers        | —                                         |
 * | GET  | books           | class?                                    |
 * | POST | addResult       | (JSON body — see SubmitResultRequest)     |
 * | POST | addNotice       | (JSON body — see SubmitNoticeRequest)     |
 */
interface ApiService {

    @GET
    suspend fun getNotices(
        @Url url: String,
        @Query("action") action: String = "notices"
    ): SheetResponse<List<Notice>>

    @GET
    suspend fun getResults(
        @Url url: String,
        @Query("action") action: String = "results",
        @Query("studentId") studentId: String? = null,
        @Query("className") className: String? = null,
        @Query("section") section: String? = null,
        @Query("year") year: Int? = null
    ): SheetResponse<List<ExamResult>>

    @GET
    suspend fun getRoutine(
        @Url url: String,
        @Query("className") className: String,
        @Query("action") action: String = "routine"
    ): SheetResponse<List<RoutineEntry>>

    @GET
    suspend fun getSyllabus(
        @Url url: String,
        @Query("className") className: String,
        @Query("action") action: String = "syllabus"
    ): SheetResponse<List<SyllabusEntry>>

    @GET
    suspend fun getTeachers(
        @Url url: String,
        @Query("action") action: String = "teachers"
    ): SheetResponse<List<Teacher>>

    @GET
    suspend fun getBooks(
        @Url url: String,
        @Query("className") className: String? = null,
        @Query("action") action: String = "books"
    ): SheetResponse<List<Book>>

    @GET
    suspend fun getStudents(
        @Url url: String,
        @Query("className") className: String? = null,
        @Query("section") section: String? = null,
        @Query("action") action: String = "students"
    ): SheetResponse<List<Student>>

    @POST
    suspend fun submitResult(
        @Url url: String,
        @Body request: SubmitResultRequest
    ): SheetResponse<Unit>

    @POST
    suspend fun submitNotice(
        @Url url: String,
        @Body request: SubmitNoticeRequest
    ): SheetResponse<Unit>

    @POST
    suspend fun submitSubjectMarksBatch(
        @Url url: String,
        @Body request: SubmitSubjectMarksRequest
    ): SheetResponse<Unit>
}
