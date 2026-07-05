package com.dryft.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.dryft.core.data.db.DryftDatabase
import com.dryft.core.data.db.LedgerDao
import com.dryft.core.data.repo.LedgerRepositoryImpl
import com.dryft.core.data.repo.LedgerStore
import com.dryft.core.data.repo.RoomLedgerStore
import com.dryft.core.data.repo.SystemPackages
import com.dryft.core.data.settings.SettingsDataStore
import com.dryft.core.data.usage.AndroidUsageEventSource
import com.dryft.core.data.usage.AppInfoResolver
import com.dryft.core.data.usage.CachingAppInfoResolver
import com.dryft.core.data.usage.loadAppInfoFromPackageManager
import com.dryft.core.domain.repo.LedgerRepository
import com.dryft.core.domain.repo.SettingsRepository
import com.dryft.core.domain.repo.UsageEventSource
import com.dryft.core.domain.time.Clock
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataProvidesModule {

    @Provides @Singleton
    fun database(@ApplicationContext ctx: Context): DryftDatabase =
        Room.databaseBuilder(ctx, DryftDatabase::class.java, "dryft.db")
            // The ledger is self-healing (rebuilt from UsageStats on every refresh — ADR-0009), so a
            // destructive schema migration loses nothing durable. Real migrations start at launch.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun ledgerDao(db: DryftDatabase): LedgerDao = db.ledgerDao()

    @Provides @Singleton
    fun dataStore(@ApplicationContext ctx: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { ctx.preferencesDataStoreFile("dryft_settings") }

    @Provides
    fun clock(): Clock = Clock { System.currentTimeMillis() }

    @Provides @Singleton
    fun appInfoResolver(@ApplicationContext ctx: Context): AppInfoResolver {
        val pm = ctx.packageManager
        return CachingAppInfoResolver(loader = { pkg -> loadAppInfoFromPackageManager(pm, pkg) })
    }

    @Provides @Singleton
    fun systemPackages(@ApplicationContext ctx: Context): SystemPackages = SystemPackages(
        runCatching {
            val home = android.content.Intent(android.content.Intent.ACTION_MAIN)
                .addCategory(android.content.Intent.CATEGORY_HOME)
            ctx.packageManager.queryIntentActivities(home, 0).map { it.activityInfo.packageName }.toSet()
        }.getOrDefault(emptySet()),
    )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindsModule {
    @Binds @Singleton abstract fun usageSource(impl: AndroidUsageEventSource): UsageEventSource
    @Binds @Singleton abstract fun settings(impl: SettingsDataStore): SettingsRepository
    @Binds @Singleton abstract fun ledgerStore(impl: RoomLedgerStore): LedgerStore
    @Binds @Singleton abstract fun ledgerRepository(impl: LedgerRepositoryImpl): LedgerRepository
}
