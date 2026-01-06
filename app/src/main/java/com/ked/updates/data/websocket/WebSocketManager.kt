package com.ked.updates.data.websocket

import android.util.Log
import com.ked.updates.data.models.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.json.Json
import okhttp3.*
import java.util.concurrent.TimeUnit

class WebSocketManager(
    private val baseUrl: String = "ws://news-socket.onrender.com/ws" // Android emulator localhost
) {
    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val activeConnections = mutableMapOf<String, WebSocket>()

    /**
     * Connect to a WebSocket channel and emit messages as Flow
     */
    fun <T> connectToChannel(
        channel: String,
        dataParser: (String) -> T?
    ): Flow<WebSocketEvent<T>> = callbackFlow {
        val request = Request.Builder()
            .url("$baseUrl/$channel")
            .build()

        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket opened: $channel")
                trySend(WebSocketEvent.Connected)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Message received on $channel: $text")
                try {
                    val response = json.decodeFromString<WebSocketResponse>(text)
                    
                    when (response.type) {
                        "status" -> {
                            val status = json.decodeFromString<WebSocketMessage.Status>(text)
                            trySend(WebSocketEvent.Status(status.data))
                        }
                        "data" -> {
                            val data = dataParser(text)
                            if (data != null) {
                                trySend(WebSocketEvent.Data(data))
                            }
                        }
                        "error" -> {
                            val error = json.decodeFromString<WebSocketMessage.Error>(text)
                            trySend(WebSocketEvent.Error(error.error))
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing message: ${e.message}", e)
                    trySend(WebSocketEvent.Error("Failed to parse message: ${e.message}"))
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure on $channel: ${t.message}", t)
                trySend(WebSocketEvent.Error(t.message ?: "Connection failed"))
                trySend(WebSocketEvent.Disconnected)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closing: $channel - $reason")
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $channel")
                trySend(WebSocketEvent.Disconnected)
            }
        }

        val webSocket = client.newWebSocket(request, listener)
        activeConnections[channel] = webSocket

        awaitClose {
            Log.d(TAG, "Closing WebSocket: $channel")
            webSocket.close(1000, "Flow closed")
            activeConnections.remove(channel)
        }
    }

    /**
     * Connect to headlines channel
     */
    fun connectToHeadlines(category: String): Flow<WebSocketEvent<List<Headline>>> {
        val channel = "news:$category:headline"
        return connectToChannel(channel) { text ->
            try {
                val response = json.decodeFromString<WebSocketResponse>(text)
                response.data?.let {
                    json.decodeFromString<List<Headline>>(it.toString())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing headlines: ${e.message}", e)
                null
            }
        }
    }

    /**
     * Connect to article detail channel
     */
    fun connectToArticleDetail(category: String, route: String): Flow<WebSocketEvent<ArticleDetail>> {
        val channel = "news:$category:topic_detail:$route"
        return connectToChannel(channel) { text ->
            try {
                val response = json.decodeFromString<WebSocketResponse>(text)
                response.data?.let {
                    json.decodeFromString<ArticleDetail>(it.toString())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing article detail: ${e.message}", e)
                null
            }
        }
    }

    /**
     * Connect to live TV channel
     */
    fun connectToLiveTV(): Flow<WebSocketEvent<LiveTV>> {
        val channel = "news:liveTV"
        return connectToChannel(channel) { text ->
            try {
                val response = json.decodeFromString<WebSocketResponse>(text)
                response.data?.let {
                    json.decodeFromString<LiveTV>(it.toString())
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing live TV: ${e.message}", e)
                null
            }
        }
    }

    /**
     * Disconnect from a specific channel
     */
    fun disconnect(channel: String) {
        activeConnections[channel]?.close(1000, "Manual disconnect")
        activeConnections.remove(channel)
    }

    /**
     * Disconnect all active connections
     */
    fun disconnectAll() {
        activeConnections.values.forEach { it.close(1000, "Disconnect all") }
        activeConnections.clear()
    }

    companion object {
        private const val TAG = "WebSocketManager"
    }
}

/**
 * Sealed class representing WebSocket events
 */
sealed class WebSocketEvent<out T> {
    object Connected : WebSocketEvent<Nothing>()
    object Disconnected : WebSocketEvent<Nothing>()
    data class Status(val data: WebSocketMessage.StatusData) : WebSocketEvent<Nothing>()
    data class Data<T>(val data: T) : WebSocketEvent<T>()
    data class Error(val message: String) : WebSocketEvent<Nothing>()
}
