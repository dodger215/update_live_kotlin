package com.ked.updates.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "saved_articles")
@TypeConverters(Converters::class)
data class SavedArticleEntity(
    @PrimaryKey val url: String,
    val topic: String,
    val images: List<String>,
    val categories: List<String>,
    val route: String,
    val savedAt: Long = System.currentTimeMillis()
)

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return Json.decodeFromString(value)
    }
}
