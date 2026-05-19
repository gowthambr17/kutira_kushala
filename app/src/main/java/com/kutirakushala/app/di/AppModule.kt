package com.kutirakushala.app.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.kutirakushala.app.core.analytics.AnalyticsLogger
import com.kutirakushala.app.core.analytics.FirebaseAnalyticsLogger
import com.kutirakushala.app.data.local.KkDatabase
import com.kutirakushala.app.data.local.MarketplaceDao
import com.kutirakushala.app.data.local.SessionPreferences
import com.kutirakushala.app.data.repository.MarketplaceRepositoryImpl
import com.kutirakushala.app.data.repository.SessionRepositoryImpl
import com.kutirakushala.app.domain.repository.MarketplaceRepository
import com.kutirakushala.app.domain.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    abstract fun bindMarketplaceRepository(impl: MarketplaceRepositoryImpl): MarketplaceRepository

    @Binds
    abstract fun bindAnalyticsLogger(impl: FirebaseAnalyticsLogger): AnalyticsLogger
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KkDatabase = Room.databaseBuilder(
        context,
        KkDatabase::class.java,
        "kutira-kushala.db",
    ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideMarketplaceDao(database: KkDatabase): MarketplaceDao = database.marketplaceDao()

    @Provides
    @Singleton
    fun provideSessionPreferences(@ApplicationContext context: Context): SessionPreferences = SessionPreferences(context)

    @Provides
    @Singleton
    fun provideFirebaseAuth(@ApplicationContext context: Context): FirebaseAuth? =
        FirebaseApp.getApps(context).firstOrNull()?.let { FirebaseAuth.getInstance(it) }

    @Provides
    @Singleton
    fun provideFirestore(@ApplicationContext context: Context): FirebaseFirestore? =
        FirebaseApp.getApps(context).firstOrNull()?.let { FirebaseFirestore.getInstance(it) }

    @Provides
    @Singleton
    fun provideStorage(@ApplicationContext context: Context): FirebaseStorage? =
        FirebaseApp.getApps(context).firstOrNull()?.let { FirebaseStorage.getInstance(it) }

    @Provides
    @Singleton
    fun provideFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics? =
        FirebaseApp.getApps(context).firstOrNull()?.let { FirebaseAnalytics.getInstance(context) }
}
