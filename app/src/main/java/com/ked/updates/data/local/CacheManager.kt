package com.ked.updates.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

private val Context.dataStore by preferencesDataStore(name = "cache_preferences")

class CacheManager(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        private const val CACHE_EXPIRY_HOURS = 12L
        private val KEY_CACHED_CHANNELS = stringSetPreferencesKey("cached_channels")
    }

    suspend fun isCacheValid(channel: String): Boolean {
        val lastCacheTime = getLastCacheTime(channel)
        if (lastCacheTime == null) return false

        val currentTime = System.currentTimeMillis()
        val expiryTime = TimeUnit.HOURS.toMillis(CACHE_EXPIRY_HOURS)

        return (currentTime - lastCacheTime) < expiryTime
    }

    suspend fun updateCacheTime(channel: String) {
        dataStore.edit { preferences ->
            val currentTime = System.currentTimeMillis().toString()

            // Update last cache time for this channel
            preferences[stringPreferencesKey("${channel}_last_cache")] = currentTime

            // Add to cached channels set
            val channels = preferences[KEY_CACHED_CHANNELS] ?: setOf()
            preferences[KEY_CACHED_CHANNELS] = channels + channel
        }
    }

    suspend fun getLastCacheTime(channel: String): Long? {
        val key = stringPreferencesKey("${channel}_last_cache")
        return dataStore.data.map { preferences ->
            preferences[key]?.toLongOrNull()
        }.first()
    }

    suspend fun getCachedChannels(): Set<String> {
        return dataStore.data.map { preferences ->
            preferences[KEY_CACHED_CHANNELS] ?: setOf()
        }.first()
    }

    suspend fun clearExpiredCache(newsDao: NewsDao) {
        val expiryTime = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(CACHE_EXPIRY_HOURS)
        newsDao.deleteOldCache(expiryTime)
    }

    // Blocking version for ViewModel init
    fun isCacheValidBlocking(channel: String): Boolean = runBlocking {
        isCacheValid(channel)
    }

    // Check if cache exists in database
    suspend fun hasCacheInDatabase(channel: String, newsDao: NewsDao): Boolean {
        return newsDao.getCacheCount(channel) > 0
    }
}
