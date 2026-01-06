package com.ked.updates.data.models

//import kotlinx.serialization.Serializable
//import kotlinx.serialization.json.JsonElement
//
//sealed class WebSocketMessage {
//    @Serializable
//    data class Status(
//        val type: String = "status",
//        val data: StatusData
//    ) : WebSocketMessage()
//
//    @Serializable
//    data class StatusData(
//        val status: String, // loading, fetching, syncing, ready, error
//        val message: String? = null,
//        val timestamp: String
//    )
//
//    @Serializable
//    data class Data<T>(
//        val type: String = "data",
//        val data: T
//    ) : WebSocketMessage()
//
//    @Serializable
//    data class Error(
//        val type: String = "error",
//        val error: String
//    ) : WebSocketMessage()
//}
//
//@Serializable
//data class WebSocketResponse(
//    val type: String,
//    val data: JsonElement? = null,
//    val error: String? = null
//)
