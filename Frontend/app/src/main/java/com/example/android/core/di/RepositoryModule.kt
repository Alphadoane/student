package com.example.android.com.example.android.core.di

import android.content.Context
import com.example.android.feature.academics.AcademicsRepository
import com.example.android.feature.auth.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAcademicsRepository(@ApplicationContext context: Context): AcademicsRepository {
        return AcademicsRepository(context)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(@ApplicationContext context: Context): AuthRepository {
        return AuthRepository(context)
    }
}
