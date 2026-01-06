
package com.ked.updates.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.repository.PreferencesRepository
import com.ked.updates.data.websocket.NewsWebSocketManager
import com.ked.updates.ui.article.ArticleDetailViewModel
import com.ked.updates.ui.explore.ExploreViewModel
import com.ked.updates.ui.home.HomeViewModel
import com.ked.updates.ui.settings.SettingsViewModel
import com.ked.updates.ui.tv.LiveTVViewModel

class ViewModelFactory(
    private val webSocketManager: NewsWebSocketManager? = null,
    private val newsDao: NewsDao? = null,
    private val preferencesRepository: PreferencesRepository? = null,
    private val context: Context? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(webSocketManager!!, newsDao!!, context!!) as T

            modelClass.isAssignableFrom(ExploreViewModel::class.java) ->
                ExploreViewModel(webSocketManager!!, newsDao!!, context!!) as T

            modelClass.isAssignableFrom(LiveTVViewModel::class.java) ->
                LiveTVViewModel(webSocketManager!!, newsDao!!) as T

            modelClass.isAssignableFrom(ArticleDetailViewModel::class.java) ->
                ArticleDetailViewModel(webSocketManager!!, newsDao!!) as T

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(preferencesRepository!!) as T

            modelClass.isAssignableFrom(IntroViewModel::class.java) ->
                IntroViewModel(preferencesRepository!!, webSocketManager) as T

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
