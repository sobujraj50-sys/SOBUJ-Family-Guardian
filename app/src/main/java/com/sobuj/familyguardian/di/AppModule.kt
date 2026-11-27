package com.sobuj.familyguardian.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.google.firebase.FirebaseApp
import com.sobuj.familyguardian.core.data.AuthRepository
import com.sobuj.familyguardian.core.data.DataStoreSettingsRepository
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.data.SettingsRepository
import com.sobuj.familyguardian.core.data.firebase.FirebaseAuthRepository
import com.sobuj.familyguardian.core.data.firebase.FirebaseAvailability
import com.sobuj.familyguardian.core.data.firebase.FirebaseFamilyRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Coroutine scope that lives as long as the app process. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { context.preferencesDataStoreFile("guardian_settings") },
    )

    @Provides
    @Singleton
    fun provideFirebaseAvailability(@ApplicationContext context: Context): FirebaseAvailability =
        FirebaseAvailability(isConfigured = FirebaseApp.getApps(context).isNotEmpty())

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindFamilyRepository(impl: FirebaseFamilyRepository): FamilyRepository
}
