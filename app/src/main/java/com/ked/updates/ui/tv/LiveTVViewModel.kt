package com.ked.updates.ui.tv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.models.LiveTV
import com.ked.updates.data.websocket.NewsWebSocketManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*

class LiveTVViewModel(
    private val webSocketManager: NewsWebSocketManager,
    private val newsDao: NewsDao
) : ViewModel() {

    private val _liveTVData = MutableStateFlow<LiveTV?>(null)
    val liveTVData: StateFlow<LiveTV?> = _liveTVData.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    init {
        connectToLiveTV()
    }

    private fun connectToLiveTV() {
        viewModelScope.launch {
            webSocketManager.connect("news:liveTV")
            webSocketManager.messages.collect { response ->
                if (response.type == "data") {
                    response.data?.let { dataElement ->
                        try {
                            val data = json.decodeFromJsonElement<LiveTV>(dataElement)
                            _liveTVData.value = data
                        } catch (e: Exception) { }
                    }
                }
            }
        }
    }

    fun refresh() {
        connectToLiveTV()
    }

    override fun onCleared() {
        super.onCleared()
        webSocketManager.disconnect()
    }
}
