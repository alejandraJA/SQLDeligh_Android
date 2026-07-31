package com.example.sqldelighandroid.di

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.sqldelight.cache.AppDatabase
import com.example.sqldelight.cache.MovieQueries
import com.example.sqldelighandroid.data.local.MovieLocalDataSource
import com.example.sqldelighandroid.data.local.SqlDelightMovieLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideSqlDriver(@ApplicationContext context: Context): SqlDriver {
        return AndroidSqliteDriver(AppDatabase.Schema, context, "movies.db")
    }

    @Provides
    @Singleton
    fun provideAppDatabase(driver: SqlDriver): AppDatabase = AppDatabase(driver)

    @Provides
    fun provideMovieQueries(database: AppDatabase): MovieQueries = database.movieQueries

    @Provides
    fun provideMovieLocalDataSource(movieQueries: MovieQueries): MovieLocalDataSource {
        return SqlDelightMovieLocalDataSource(movieQueries)
    }
}
