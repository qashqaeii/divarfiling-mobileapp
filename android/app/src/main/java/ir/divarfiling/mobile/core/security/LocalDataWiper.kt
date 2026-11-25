package ir.divarfiling.mobile.core.security

import ir.divarfiling.mobile.core.database.AppDatabase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataWiper @Inject constructor(
    private val database: AppDatabase,
) {
    suspend fun wipeUserCache() {
        database.contactCacheDao().clear()
        database.datasetCacheDao().clear()
        database.dealCacheDao().clear()
        database.propertyCacheDao().clear()
        database.reminderCacheDao().clear()
        database.dashboardCacheDao().clear()
    }

    /** Explicit destructive reset; normal logout keeps account-owned pending operations. */
    suspend fun wipeUserData() {
        wipeUserCache()
        database.syncQueueDao().clear()
    }
}
