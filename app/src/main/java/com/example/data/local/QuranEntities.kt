package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cached_ayahs",
    indices = [Index(value = ["surahNumber", "ayahNumber"], unique = true)]
)
data class CachedAyahEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val russianTranslation: String
)

@Entity(tableName = "saved_analyses")
data class SavedAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val modeName: String,
    val reference: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
