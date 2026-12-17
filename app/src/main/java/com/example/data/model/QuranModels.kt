package com.example.data.model

data class SurahSummary(
    val number: Int,
    val nameArabic: String,
    val nameRussian: String,
    val meaningRussian: String,
    val revelationType: String,
    val ayahCount: Int,
    val quranistThesis: String,
    val openingMuqattaatId: String? = null
)

data class AyahDisplayItem(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val russianTranslation: String,
    val directQuranistTafsir: String? = null,
    val internalCrossRefs: List<String> = emptyList(),
    val keyArabicRoots: List<String> = emptyList()
)

data class MuqattaatAnalysis(
    val id: String,
    val lettersArabic: String,
    val lettersRussian: String,
    val surahNumbers: List<Int>,
    val surahNamesRussian: String,
    val openingContextSummary: String,
    val phoneticLinguisticMethod: String,
    val structuralContextualMethod: String,
    val mathematicalFrequencyMethod: String,
    val missingMeaningsSynthesis: String,
    val rootKeys: List<String>,
    val isSpecialLatifBridge: Boolean = false
)

enum class BioSystemCategory(val labelRussian: String) {
    ALL("Все системы"),
    CELL_WATER("Клетка и Матрица"),
    HEART_CIRCULATION("Сердце и Кровь"),
    BRAIN_CONSCIOUSNESS("Мозг и Сознание"),
    BREATH_ENERGY("Дыхание и Рух"),
    EMBRYO_GENETICS("Эмбриогенез и ДНК"),
    METABOLISM("Метаболизм и Ризк"),
    IMMUNITY("Иммунитет и Таква"),
    SLEEP_BIORHYTHMS("Сон и Циклы"),
    SENSORY_PERCEPTION("Органы чувств"),
    PROPHETIC_ARCHETYPES("Архетипы и Тело"),
    AGING_RENEWAL("Обновление и Время"),
    DESTINY_RECORD("Судьба и Свиток")
}

data class BioAyahCorrelation(
    val reference: String,
    val arabicSnippet: String,
    val directMeaning: String,
    val biologicalProcess: String
)

data class BioSystemChapter(
    val id: String,
    val chapterRoman: String,
    val title: String,
    val subtitle: String,
    val category: BioSystemCategory,
    val quranicTermArabic: String,
    val quranicTermRussian: String,
    val organsAndTissues: List<String>,
    val biologicalMechanism: String,
    val lifeAndDestinyProjection: String,
    val propheticArchetypeLink: String,
    val correlatedAyahs: List<BioAyahCorrelation>,
    val practicalIntegration: String
)

data class QuranicRootEntry(
    val rootArabic: String,
    val transliteration: String,
    val literalCoreMeaning: String,
    val quranistDirectReading: String,
    val biologicalEcho: String
)
