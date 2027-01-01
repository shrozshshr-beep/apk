package com.example.data.repository

import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.CachedSurahEntity
import com.example.data.local.QuranDao
import com.example.data.model.QuranAyah
import com.example.data.model.QuranReciter
import com.example.data.model.QuranSurahSummary
import com.example.data.remote.QuranApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class QuranRepository(
    private val dao: QuranDao,
    private val api: QuranApiService
) {
    val surahs: Flow<List<QuranSurahSummary>> = dao.observeSurahs().map { list ->
        list.map {
            QuranSurahSummary(
                number = it.number,
                name = it.name,
                englishName = it.englishName,
                revelationType = it.revelationType,
                numberOfAyahs = it.numberOfAyahs
            )
        }
    }

    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()

    suspend fun ensureSurahIndexLoaded(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (dao.getSurahCount() >= 114) {
                return@withContext Result.success(Unit)
            }
            val response = api.getAllSurahs()
            if (response.data.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("تعذر تحميل قائمة السور"))
            }
            dao.insertSurahs(
                response.data.map { dto ->
                    CachedSurahEntity(
                        number = dto.number,
                        name = dto.name,
                        englishName = dto.englishName,
                        revelationType = dto.revelationType,
                        numberOfAyahs = dto.numberOfAyahs
                    )
                }
            )
            Result.success(Unit)
        } catch (e: Exception) {
            if (dao.getSurahCount() > 0) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("تعذر الاتصال بخادم القرآن الكريم. تحقق من الإنترنت وأعد المحاولة."))
            }
        }
    }

    suspend fun loadSurahAyahs(surahNumber: Int): Result<List<QuranAyah>> = withContext(Dispatchers.IO) {
        try {
            val cached = dao.getAyahsForSurah(surahNumber)
            if (cached.isNotEmpty()) {
                return@withContext Result.success(
                    cached.map {
                        QuranAyah(
                            surahNumber = it.surahNumber,
                            numberInSurah = it.numberInSurah,
                            globalNumber = it.globalNumber,
                            text = it.text,
                            juz = it.juz,
                            page = it.page
                        )
                    }
                )
            }
            val response = api.getSurahText(surahNumber)
            val entities = response.data.ayahs.map { dto ->
                CachedAyahEntity(
                    surahNumber = surahNumber,
                    numberInSurah = dto.numberInSurah,
                    globalNumber = dto.number,
                    text = dto.text,
                    juz = dto.juz,
                    page = dto.page
                )
            }
            dao.insertAyahs(entities)
            Result.success(
                entities.map {
                    QuranAyah(
                        surahNumber = it.surahNumber,
                        numberInSurah = it.numberInSurah,
                        globalNumber = it.globalNumber,
                        text = it.text,
                        juz = it.juz,
                        page = it.page
                    )
                }
            )
        } catch (_: Exception) {
            Result.failure(Exception("تعذر تحميل آيات السورة. يرجى التأكد من الاتصال بالإنترنت."))
        }
    }

    suspend fun fetchSurahAudioUrls(
        surahNumber: Int,
        reciter: QuranReciter
    ): Result<Map<Int, String>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getSurahAudio(surahNumber, reciter.editionId)
            val map = response.data.ayahs.mapNotNull { dto ->
                dto.audio?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                    ?.replace("http://", "https://")
                    ?.let { dto.numberInSurah to it }
            }.toMap()
            if (map.isEmpty()) {
                Result.failure(Exception("لم يتوفر رابط التلاوة لهذه السورة"))
            } else {
                Result.success(map)
            }
        } catch (_: Exception) {
            Result.failure(Exception("تعذر تحميل التلاوة الصوتية. تحقق من اتصال الإنترنت."))
        }
    }

    suspend fun toggleBookmark(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        ayahText: String,
        isCurrentlyBookmarked: Boolean
    ) {
        val id = "$surahNumber:$ayahNumber"
        if (isCurrentlyBookmarked) {
            dao.deleteBookmark(id)
        } else {
            val snippet = if (ayahText.length > 90) ayahText.take(90) + "…" else ayahText
            dao.insertBookmark(
                BookmarkEntity(
                    id = id,
                    surahNumber = surahNumber,
                    surahName = surahName,
                    ayahNumber = ayahNumber,
                    ayahSnippet = snippet,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeBookmark(id: String) = dao.deleteBookmark(id)
}
