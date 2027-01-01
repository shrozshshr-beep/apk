package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val numberOfAyahs: Int
)

@Entity(
    tableName = "cached_ayahs",
    primaryKeys = ["surahNumber", "numberInSurah"]
)
data class CachedAyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val text: String,
    val juz: Int,
    val page: Int
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // "surah:ayah"
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahSnippet: String,
    val createdAt: Long
)

@Entity(
    tableName = "prayer_logs",
    primaryKeys = ["dateKey", "prayerId"]
)
data class PrayerLogEntity(
    val dateKey: String,
    val prayerId: String,
    val completed: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "tasbih_counters")
data class TasbihCounterEntity(
    @PrimaryKey val tasbihId: String,
    val currentCount: Int,
    val totalCount: Long,
    val updatedAt: Long
)

@Entity(tableName = "dhikr_progress")
data class DhikrProgressEntity(
    @PrimaryKey val dhikrId: String,
    val dateKey: String,
    val currentCount: Int,
    val updatedAt: Long
)

@Entity(tableName = "app_preferences")
data class AppPreferenceEntity(
    @PrimaryKey val key: String,
    val value: String
)
