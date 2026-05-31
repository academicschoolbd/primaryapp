package com.primaryschool.nbgps.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.primaryschool.nbgps.data.local.SchoolDatabase
import com.primaryschool.nbgps.data.local.dao.BookDao
import com.primaryschool.nbgps.data.local.dao.QuizDao
import com.primaryschool.nbgps.data.remote.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Provides app-wide singletons: networking, persistence and serialization.
 *
 * The network layer is wired against a Google Apps Script Web App. The
 * URL is supplied per-call via the @Url parameter on [ApiService], so
 * the [Retrofit] base URL below is just a placeholder required by the
 * builder.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /** Placeholder; the real URL is supplied at call time via @Url. */
    private const val DEFAULT_BASE_URL = "https://script.google.com/"

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .followRedirects(true)            // Apps Script redirects to googleusercontent.com
            .followSslRedirects(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl(DEFAULT_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SchoolDatabase =
        Room.databaseBuilder(context, SchoolDatabase::class.java, SchoolDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideBookDao(db: SchoolDatabase): BookDao = db.bookDao()

    @Provides
    fun provideQuizDao(db: SchoolDatabase): QuizDao = db.quizDao()
}
