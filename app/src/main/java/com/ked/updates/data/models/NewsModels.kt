package com.ked.updates.data.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class Headline(
    val topic: String,
    val images: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val isLatest: Boolean = false,
    val url: String = "",
    val route: String = ""
)

@Serializable
data class ArticleDetail(
    val topic: String,
    val images: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val descriptions: List<String> = emptyList(),
    val url: String = ""
)

@Serializable
data class LiveTV(
    val video_url: String,
    val title: String
)

sealed class WebSocketMessage {
    @Serializable
    data class Status(
        val type: String = "status",
        val data: StatusData
    ) : WebSocketMessage()

    @Serializable
    data class StatusData(
        val status: String, // loading, fetching, syncing, ready, error
        val message: String? = null,
        val timestamp: String
    )

    @Serializable
    data class Data<T>(
        val type: String = "data",
        val data: T
    ) : WebSocketMessage()

    @Serializable
    data class Error(
        val type: String = "error",
        val error: String
    ) : WebSocketMessage()
}

@Serializable
data class WebSocketResponse(
    val type: String,
    val data: JsonElement? = null,
    val error: String? = null
)
