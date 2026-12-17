package com.example.data.rag

import com.example.data.corpus.HumanMicrocosmQuranCorpus
import com.example.data.corpus.MuqattaatCorpus
import com.example.data.corpus.SurahCatalog
import com.example.data.model.AyahDisplayItem
import com.example.data.model.BioSystemChapter
import com.example.data.model.MuqattaatAnalysis
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.ln

data class ScoredAyah(
    val ayah: AyahDisplayItem,
    val surahNameRussian: String,
    val score: Double
)

data class RagRetrievalResult(
    val query: String,
    val expandedTerms: List<String>,
    val matchedAyahs: List<ScoredAyah>,
    val matchedBioChapters: List<BioSystemChapter>,
    val matchedMuqattaat: List<MuqattaatAnalysis>,
    val retrievalTimeMs: Long
)

class QuranRagRetriever(
    private val repository: QuranRepository
) {
    private val indexMutex = Mutex()

    private class IndexedDoc(
        val ayah: AyahDisplayItem,
        val surahName: String,
        val termFreq: Map<String, Int>,
        val docLength: Int
    )

    @Volatile
    private var indexedDocs: List<IndexedDoc>? = null
    private var idfMap: Map<String, Double> = emptyMap()
    private var avgDocLength: Double = 1.0

    private val stopWords = setOf(
        "и", "в", "во", "на", "с", "со", "к", "ко", "по", "о", "об", "от", "до",
        "из", "у", "за", "над", "под", "при", "для", "про", "без", "через", "как",
        "что", "кто", "где", "когда", "чем", "или", "но", "а", "да", "не", "ни",
        "то", "же", "ли", "бы", "это", "тот", "те", "они", "мы", "вы", "он", "она",
        "оно", "их", "его", "ее", "её", "им", "нам", "вам", "все", "всё", "всех",
        "если", "так", "уже", "только", "лишь", "ведь", "есть", "быть", "был"
    )

    private val conceptExpansion = mapOf(
        "сердц" to listOf("сердц", "кальб", "груд", "садр", "фуад", "яремн", "вен", "кров"),
        "мозг" to listOf("разум", "мысл", "лобн", "наси", "фуад", "размышл", "сердц", "сон"),
        "нейро" to listOf("разум", "мысл", "лобн", "наси", "слух", "зрен", "фуад"),
        "стресс" to listOf("тесн", "груд", "страх", "печал", "спокой", "терпен", "успок"),
        "дыхан" to listOf("дух", "рух", "вдун", "ветер", "рассвет", "груд", "тесн"),
        "легк" to listOf("груд", "вдун", "дух", "воздух", "подним"),
        "иммун" to listOf("осмотрит", "богобоязн", "различ", "фуркан", "защит", "кож", "порог"),
        "таква" to listOf("осмотрит", "богобоязн", "различ", "фуркан", "одеян", "защит"),
        "днк" to listOf("капл", "сгуст", "смешан", "пальц", "этап", "книг", "свитк", "мер"),
        "эмбрион" to listOf("капл", "сгуст", "кусоч", "кост", "плоть", "мяс", "утроб", "мрак"),
        "метабол" to listOf("пищ", "пейте", "ешьте", "излишеств", "молок", "мед", "кров", "мер"),
        "желуд" to listOf("содержим", "кров", "молок", "пить", "пищ", "излишеств"),
        "кров" to listOf("кров", "яремн", "вен", "желез", "сердц", "сгуст"),
        "желез" to listOf("желез", "низвел", "мощ", "польз"),
        "вод" to listOf("вод", "жив", "дожд", "земл", "капл"),
        "сон" to listOf("сон", "спят", "ноч", "покой", "забира", "душ", "переворач"),
        "кож" to listOf("кож", "свидетель", "вкус", "замен", "огн"),
        "слух" to listOf("слух", "слыш", "уш", "взор", "зрен", "сердц"),
        "зрен" to listOf("взор", "зрен", "глаз", "свет", "пелен"),
        "судьб" to listOf("книг", "ше", "пылин", "врем", "мер", "измен", "полож", "душ"),
        "латиф" to listOf("тончайш", "проница", "зерн", "веда", "скрыт", "милост"),
        "алиф" to listOf("писан", "книг", "сомнен", "аят", "мудр", "тончайш"),
        "мукаттаат" to listOf("писан", "книг", "сомнен", "ясн", "аят", "разъясн"),
        "юсуф" to listOf("юсуф", "иосиф", "колод", "темниц", "терпен", "сны", "толкован"),
        "айюб" to listOf("айюб", "иов", "прохладн", "вод", "омовен", "терпен"),
        "муса" to listOf("мус", "моисе", "фараон", "раскр", "груд", "посох"),
        "ибрахим" to listOf("ибрахим", "авраам", "идол", "цельн", "сердц", "звезд")
    )

    private suspend fun ensureIndexed() {
        if (indexedDocs != null) return
        indexMutex.withLock {
            if (indexedDocs != null) return@withLock
            withContext(Dispatchers.Default) {
                val allMap = repository.getAllAyahsMap()
                val surahNames = SurahCatalog.allSurahs.associate { it.number to it.nameRussian }
                val docs = ArrayList<IndexedDoc>(6240)
                val df = HashMap<String, Int>(16384)
                var totalLen = 0L

                for (surahNum in 1..114) {
                    val ayahs = allMap[surahNum] ?: continue
                    val sName = surahNames[surahNum] ?: "Сура $surahNum"
                    for (ayah in ayahs) {
                        val combined = buildString {
                            append(ayah.russianTranslation)
                            if (!ayah.directQuranistTafsir.isNullOrBlank()) {
                                append(' ')
                                append(ayah.directQuranistTafsir)
                            }
                        }
                        val tokens = tokenizeAndStem(combined)
                        val tf = HashMap<String, Int>()
                        for (t in tokens) {
                            tf[t] = (tf[t] ?: 0) + 1
                        }
                        for (uniqueTerm in tf.keys) {
                            df[uniqueTerm] = (df[uniqueTerm] ?: 0) + 1
                        }
                        totalLen += tokens.size
                        docs.add(
                            IndexedDoc(
                                ayah = ayah,
                                surahName = sName,
                                termFreq = tf,
                                docLength = tokens.size.coerceAtLeast(1)
                            )
                        )
                    }
                }

                val nDocs = docs.size.coerceAtLeast(1)
                val idf = HashMap<String, Double>(df.size)
                for ((term, freq) in df) {
                    idf[term] = ln((nDocs - freq + 0.5) / (freq + 0.5) + 1.0)
                }

                avgDocLength = totalLen.toDouble() / nDocs.toDouble()
                idfMap = idf
                indexedDocs = docs
            }
        }
    }

    suspend fun retrieveContext(query: String, topAyahsCount: Int = 10): RagRetrievalResult {
        val startMs = System.currentTimeMillis()
        ensureIndexed()

        return withContext(Dispatchers.Default) {
            val docs = indexedDocs.orEmpty()
            val rawTokens = tokenizeAndStem(query)
            val queryWeights = LinkedHashMap<String, Double>()

            // Direct exact reference boost (e.g., "31:16" or "2:255")
            val explicitRefs = Regex("\\b(\\d{1,3}):(\\d{1,3})\\b")
                .findAll(query)
                .map { it.groupValues[1].toInt() to it.groupValues[2].toInt() }
                .toSet()

            for (tok in rawTokens) {
                queryWeights[tok] = (queryWeights[tok] ?: 0.0) + 1.0
                for ((key, synonyms) in conceptExpansion) {
                    if (tok.startsWith(key) || key.startsWith(tok)) {
                        for (syn in synonyms) {
                            val stemmedSyn = stemRussian(syn)
                            if (stemmedSyn !in queryWeights) {
                                queryWeights[stemmedSyn] = 0.55
                            }
                        }
                    }
                }
            }

            val k1 = 1.4
            val b = 0.75
            val scored = ArrayList<ScoredAyah>(64)

            for (doc in docs) {
                var score = 0.0
                if ((doc.ayah.surahNumber to doc.ayah.ayahNumber) in explicitRefs) {
                    score += 50.0
                }
                for ((term, qWeight) in queryWeights) {
                    val tf = doc.termFreq[term] ?: continue
                    val idf = idfMap[term] ?: 0.5
                    val numerator = tf * (k1 + 1.0)
                    val denom = tf + k1 * (1.0 - b + b * (doc.docLength / avgDocLength))
                    score += qWeight * idf * (numerator / denom)
                }
                if (score > 0.0) {
                    if (!doc.ayah.directQuranistTafsir.isNullOrBlank()) {
                        score *= 1.15
                    }
                    scored.add(ScoredAyah(doc.ayah, doc.surahName, score))
                }
            }

            scored.sortByDescending { it.score }
            val topAyahs = scored.take(topAyahsCount)

            // Also score Bio-Microcosm chapters & Muqatta'at formulas
            val bioMatches = HumanMicrocosmQuranCorpus.chapters.map { ch ->
                val text = "${ch.title} ${ch.subtitle} ${ch.quranicTermRussian} ${ch.organsAndTissues.joinToString(" ")} ${ch.biologicalMechanism} ${ch.lifeAndDestinyProjection}"
                val chTokens = tokenizeAndStem(text).toSet()
                val hits = queryWeights.entries.sumOf { (t, w) -> if (t in chTokens) w else 0.0 }
                ch to hits
            }.filter { it.second > 0.5 }
                .sortedByDescending { it.second }
                .take(2)
                .map { it.first }

            val muqMatches = MuqattaatCorpus.allAnalyses.map { muq ->
                val text = "${muq.lettersRussian} ${muq.surahNamesRussian} ${muq.missingMeaningsSynthesis} ${muq.structuralContextualMethod}"
                val mTokens = tokenizeAndStem(text).toSet()
                val hits = queryWeights.entries.sumOf { (t, w) -> if (t in mTokens) w else 0.0 }
                muq to hits
            }.filter { it.second > 0.6 }
                .sortedByDescending { it.second }
                .take(2)
                .map { it.first }

            RagRetrievalResult(
                query = query,
                expandedTerms = queryWeights.keys.take(10),
                matchedAyahs = topAyahs,
                matchedBioChapters = bioMatches,
                matchedMuqattaat = muqMatches,
                retrievalTimeMs = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            )
        }
    }

    fun buildCompactRagPrompt(result: RagRetrievalResult): String = buildString {
        appendLine("Вопрос пользователя: ${result.query}")
        appendLine()
        if (result.matchedAyahs.isNotEmpty()) {
            appendLine("Найденные аяты из всего Корана (используй только эти ссылки и не выдумывай номера):")
            result.matchedAyahs.forEach { item ->
                val a = item.ayah
                append("- [${a.surahNumber}:${a.ayahNumber} ${item.surahNameRussian}] ${a.russianTranslation}")
                if (!a.directQuranistTafsir.isNullOrBlank()) {
                    append(" | Коранический ключ: ${a.directQuranistTafsir.take(180)}")
                }
                appendLine()
            }
        }
        if (result.matchedMuqattaat.isNotEmpty()) {
            appendLine()
            appendLine("Связанные коды Мукаттаат:")
            result.matchedMuqattaat.forEach { muq ->
                appendLine("- ${muq.lettersRussian} (${muq.lettersArabic}): ${muq.missingMeaningsSynthesis.take(220)}")
            }
        }
        if (result.matchedBioChapters.isNotEmpty()) {
            appendLine()
            appendLine("Соотнесение с системами организма и судьбой (Био-Коран):")
            result.matchedBioChapters.forEach { ch ->
                appendLine("- ${ch.title} (${ch.quranicTermRussian}): ${ch.biologicalMechanism.take(220)}")
            }
        }
        appendLine()
        appendLine("Задача: опираясь строго на приведённые аяты («Коран объясняет сам себя»), кратко и ясно:")
        appendLine("1) Раскрой прямой коранический контекст ответа.")
        appendLine("2) Восполни скрытые смысловые связки между найденными аятами.")
        appendLine("3) Покажи, как это проявляется в организме, биологии и судьбе человека.")
    }

    private fun tokenizeAndStem(text: String): List<String> {
        val result = ArrayList<String>()
        val sb = StringBuilder()
        for (ch in text.lowercase()) {
            if (ch.isLetter()) {
                sb.append(if (ch == 'ё') 'е' else ch)
            } else if (sb.isNotEmpty()) {
                val word = sb.toString()
                sb.clear()
                if (word.length >= 3 && word !in stopWords) {
                    result.add(stemRussian(word))
                }
            }
        }
        if (sb.isNotEmpty()) {
            val word = sb.toString()
            if (word.length >= 3 && word !in stopWords) {
                result.add(stemRussian(word))
            }
        }
        return result
    }

    private fun stemRussian(word: String): String {
        if (word.length <= 4) return word
        val suffixes = listOf(
            "иями", "ями", "ами", "ость", "ение", "ание", "ться", "ется", "ются",
            "ился", "ался", "ого", "его", "ому", "ему", "ыми", "ими", "иях",
            "ах", "ях", "ов", "ев", "ей", "ом", "ем", "ой", "ий", "ый", "ая",
            "яя", "ое", "ее", "ые", "ие", "ут", "ют", "ат", "ят", "ишь", "ешь",
            "ал", "ил", "ла", "ло", "ли", "ся", "ть", "у", "ю", "а", "я", "о", "е", "и", "ы"
        )
        for (suf in suffixes) {
            if (word.length - suf.length >= 3 && word.endsWith(suf)) {
                return word.substring(0, word.length - suf.length)
            }
        }
        return word
    }
}
