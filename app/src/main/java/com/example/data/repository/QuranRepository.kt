package com.example.data.repository

import android.content.Context
import com.example.data.corpus.QuranistTafsirCorpus
import com.example.data.corpus.SurahCatalog
import com.example.data.local.QuranDatabase
import com.example.data.local.SavedAnalysisEntity
import com.example.data.model.AyahDisplayItem
import com.example.data.model.SurahSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

class QuranRepository(
    private val context: Context
) {
    private val dao = QuranDatabase.getInstance(context).quranDao()
    private val loadMutex = Mutex()

    @Volatile
    private var bundledQuranCache: Map<Int, List<AyahDisplayItem>>? = null

    fun getAllSurahs(): List<SurahSummary> = SurahCatalog.allSurahs

    suspend fun getAllAyahsMap(): Map<Int, List<AyahDisplayItem>> = ensureAssetLoaded()

    private suspend fun ensureAssetLoaded(): Map<Int, List<AyahDisplayItem>> {
        bundledQuranCache?.let { return it }
        return loadMutex.withLock {
            bundledQuranCache?.let { return@withLock it }
            withContext(Dispatchers.IO) {
                val jsonText = context.assets.open("quran_ar_ru.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val rootObj = JSONObject(jsonText)
                val map = HashMap<Int, List<AyahDisplayItem>>(114)
                val keys = rootObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val surahNum = key.toIntOrNull() ?: continue
                    val arr = rootObj.getJSONArray(key)
                    val list = ArrayList<AyahDisplayItem>(arr.length())
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val rawItem = AyahDisplayItem(
                            surahNumber = surahNum,
                            ayahNumber = obj.getInt("n"),
                            arabicText = obj.getString("ar"),
                            russianTranslation = obj.getString("ru")
                        )
                        list.add(QuranistTafsirCorpus.enrichWithOverlay(rawItem))
                    }
                    map[surahNum] = list
                }
                bundledQuranCache = map
                map
            }
        }
    }

    suspend fun getSurahAyahs(surahNumber: Int): List<AyahDisplayItem> {
        return try {
            val all = ensureAssetLoaded()
            all[surahNumber] ?: QuranistTafsirCorpus.getOfflineFallbackAyahs(surahNumber)
        } catch (_: Exception) {
            QuranistTafsirCorpus.getOfflineFallbackAyahs(surahNumber)
        }
    }

    suspend fun searchAyahsOffline(query: String, limit: Int = 50): List<AyahDisplayItem> {
        val trimmed = query.trim().lowercase()
        if (trimmed.length < 2) return emptyList()
        val all = ensureAssetLoaded()
        return withContext(Dispatchers.Default) {
            val results = ArrayList<AyahDisplayItem>()
            for (surahNum in 1..114) {
                val ayahs = all[surahNum] ?: continue
                for (ayah in ayahs) {
                    val ref = "${ayah.surahNumber}:${ayah.ayahNumber}"
                    if (ref == trimmed ||
                        ayah.russianTranslation.lowercase().contains(trimmed) ||
                        (ayah.directQuranistTafsir?.lowercase()?.contains(trimmed) == true)
                    ) {
                        results.add(ayah)
                        if (results.size >= limit) return@withContext results
                    }
                }
            }
            results
        }
    }

    fun observeSavedNotes(): Flow<List<SavedAnalysisEntity>> = dao.observeSavedAnalyses()

    suspend fun saveNote(
        title: String,
        category: String,
        reference: String,
        content: String
    ) {
        withContext(Dispatchers.IO) {
            dao.insertSavedAnalysis(
                SavedAnalysisEntity(
                    title = title,
                    modeName = category,
                    reference = reference,
                    content = content
                )
            )
        }
    }

    suspend fun deleteSavedNote(id: Long) {
        withContext(Dispatchers.IO) {
            dao.deleteSavedAnalysis(id)
        }
    }
}
