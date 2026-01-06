package com.ked.updates.data.websocket

import android.util.Log
import com.ked.updates.data.models.*
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import okhttp3.*

class NewsWebSocketManager(private val client: OkHttpClient) {
    private var webSocket: WebSocket? = null
    private val json = Json { ignoreUnknownKeys = true }
    private val TAG = "NewsWebSocket"

    // Use 10.0.2.2 for Android Emulator to connect to localhost on host machine
    private val BASE_URL = "ws://news-socket.onrender.com/ws"

    private val _messages = MutableSharedFlow<WebSocketResponse>(
        extraBufferCapacity = 10,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val messages: SharedFlow<WebSocketResponse> = _messages

    fun connect(channel: String) {
        val url = "$BASE_URL/$channel"
        Log.d(TAG, "Connecting to WebSocket: $url")
        
        val request = Request.Builder()
            .url(url)
            .build()

        webSocket?.close(1000, "Switching channels")
        
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket Connected to $channel")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Message received: ${text.take(100)}...")
                try {
                    val response = json.decodeFromString<WebSocketResponse>(text)
                    _messages.tryEmit(response)
                } catch (e: Exception) {
                    Log.e(TAG, "Error decoding message", e)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket Failure: ${t.message}", t)
                _messages.tryEmit(WebSocketResponse(type = "error", error = t.message))
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket Closing: $reason")
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket Closed")
            }
        })
    }

    fun disconnect() {
        webSocket?.close(1000, "User disconnect")
        webSocket = null
    }
}
