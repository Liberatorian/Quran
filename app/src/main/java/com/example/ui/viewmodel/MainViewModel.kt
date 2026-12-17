package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.PreferencesManager
import com.example.core.ReaderSettings
import com.example.data.corpus.MuqattaatCorpus
import com.example.data.corpus.SurahCatalog
import com.example.data.local.SavedAnalysisEntity
import com.example.data.model.AyahDisplayItem
import com.example.data.model.BioSystemCategory
import com.example.data.model.BioSystemChapter
import com.example.data.model.MuqattaatAnalysis
import com.example.data.model.SurahSummary
import com.example.data.rag.LiteRtLmManager
import com.example.data.rag.LocalLlmState
import com.example.data.rag.QuranRagRetriever
import com.example.data.rag.RagRetrievalResult
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab(val route: String, val label: String) {
    QURAN("quran", "Коран"),
    MUQATTAAT("muqattaat", "Мукаттаат"),
    MICROCOSM("microcosm", "Био-Коран"),
    CONTEXT_RAG("context_rag", "Контекст")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsManager = PreferencesManager(application)
    private val quranRepository = QuranRepository(application)
    private val ragRetriever = QuranRagRetriever(quranRepository)
    private val liteRtManager = LiteRtLmManager(application)

    val readerSettings: StateFlow<ReaderSettings> = prefsManager.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderSettings())

    val savedNotes: StateFlow<List<SavedAnalysisEntity>> = quranRepository.observeSavedNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val localLlmState: StateFlow<LocalLlmState> = liteRtManager.state

    private val _activeTab = MutableStateFlow(MainTab.QURAN)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    // Quran Reader State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterMuqattaatOnly = MutableStateFlow(false)
    val filterMuqattaatOnly: StateFlow<Boolean> = _filterMuqattaatOnly.asStateFlow()

    private val _selectedSurah = MutableStateFlow<SurahSummary?>(null)
    val selectedSurah: StateFlow<SurahSummary?> = _selectedSurah.asStateFlow()

    private val _surahAyahs = MutableStateFlow<List<AyahDisplayItem>>(emptyList())
    val surahAyahs: StateFlow<List<AyahDisplayItem>> = _surahAyahs.asStateFlow()

    private val _isSurahLoading = MutableStateFlow(false)
    val isSurahLoading: StateFlow<Boolean> = _isSurahLoading.asStateFlow()

    // Muqatta'at State
    private val _selectedMuqattaatId = MutableStateFlow(MuqattaatCorpus.allAnalyses.first().id)
    val selectedMuqattaatId: StateFlow<String> = _selectedMuqattaatId.asStateFlow()

    // Microcosm Bio-Quran State
    private val _selectedBioCategory = MutableStateFlow(BioSystemCategory.ALL)
    val selectedBioCategory: StateFlow<BioSystemCategory> = _selectedBioCategory.asStateFlow()

    private val _bioSearchQuery = MutableStateFlow("")
    val bioSearchQuery: StateFlow<String> = _bioSearchQuery.asStateFlow()

    private val _selectedBioChapter = MutableStateFlow<BioSystemChapter?>(null)
    val selectedBioChapter: StateFlow<BioSystemChapter?> = _selectedBioChapter.asStateFlow()

    // Offline RAG + LiteRT-LM State
    private val _ragQuery = MutableStateFlow("")
    val ragQuery: StateFlow<String> = _ragQuery.asStateFlow()

    private val _ragResult = MutableStateFlow<RagRetrievalResult?>(null)
    val ragResult: StateFlow<RagRetrievalResult?> = _ragResult.asStateFlow()

    private val _isRetrievingRag = MutableStateFlow(false)
    val isRetrievingRag: StateFlow<Boolean> = _isRetrievingRag.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = prefsManager.settingsFlow.first()
            if (saved.localModelPath.isNotBlank()) {
                liteRtManager.loadSavedModelIfExists(
                    modelPath = saved.localModelPath,
                    modelName = saved.localModelName,
                    useGpu = saved.useGpuBackend
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFilterMuqattaatOnly() {
        _filterMuqattaatOnly.value = !_filterMuqattaatOnly.value
    }

    fun openSurah(surahNumber: Int) {
        val summary = SurahCatalog.allSurahs.firstOrNull { it.number == surahNumber } ?: return
        _selectedSurah.value = summary
        _isSurahLoading.value = true

        viewModelScope.launch {
            prefsManager.setLastSurah(surahNumber)
            val ayahs = quranRepository.getSurahAyahs(surahNumber)
            _surahAyahs.value = ayahs
            _isSurahLoading.value = false
        }
    }

    fun closeSurah() {
        _selectedSurah.value = null
        _surahAyahs.value = emptyList()
    }

    fun selectMuqattaat(id: String) {
        _selectedMuqattaatId.value = id
    }

    fun openMuqattaatTabFor(id: String) {
        _selectedMuqattaatId.value = id
        _selectedSurah.value = null
        _activeTab.value = MainTab.MUQATTAAT
    }

    fun selectBioCategory(category: BioSystemCategory) {
        _selectedBioCategory.value = category
    }

    fun updateBioSearchQuery(query: String) {
        _bioSearchQuery.value = query
    }

    fun openBioChapter(chapter: BioSystemChapter) {
        _selectedBioChapter.value = chapter
    }

    fun closeBioChapter() {
        _selectedBioChapter.value = null
    }

    fun updateRagQuery(query: String) {
        _ragQuery.value = query
    }

    fun runContextSearch(query: String = _ragQuery.value, navigateToTab: Boolean = true) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        _ragQuery.value = trimmed
        if (navigateToTab) {
            _activeTab.value = MainTab.CONTEXT_RAG
        }

        viewModelScope.launch {
            _isRetrievingRag.value = true
            val result = ragRetriever.retrieveContext(trimmed)
            _ragResult.value = result
            _isRetrievingRag.value = false

            if (liteRtManager.state.value.ready) {
                val compactPrompt = ragRetriever.buildCompactRagPrompt(result)
                liteRtManager.generateSynthesis(compactPrompt)
            }
        }
    }

    fun runContextForAyah(ayah: AyahDisplayItem, surahName: String) {
        val query = "${ayah.surahNumber}:${ayah.ayahNumber} $surahName ${ayah.russianTranslation.take(120)}"
        runContextSearch(query, navigateToTab = true)
    }

    fun runContextForMuqattaat(item: MuqattaatAnalysis) {
        val query = "${item.lettersRussian} ${item.rootKeys.joinToString(" ")} ${item.surahNamesRussian}"
        runContextSearch(query, navigateToTab = true)
    }

    fun runContextForBioChapter(chapter: BioSystemChapter) {
        val query = "${chapter.title} ${chapter.quranicTermRussian} ${chapter.organsAndTissues.joinToString(" ")}"
        runContextSearch(query, navigateToTab = true)
    }

    fun importLocalModel(uri: Uri) {
        val useGpu = readerSettings.value.useGpuBackend
        liteRtManager.importModelFromUri(uri, useGpu) { path, name ->
            viewModelScope.launch {
                prefsManager.setLocalModel(path, name)
                _toastMessage.value = "Модель «$name» подключена"
            }
        }
    }

    fun setUseGpuBackend(useGpu: Boolean) {
        viewModelScope.launch {
            prefsManager.setUseGpuBackend(useGpu)
            liteRtManager.reloadWithBackend(useGpu)
        }
    }

    fun cancelLocalGeneration() {
        liteRtManager.cancelGeneration()
    }

    fun deleteLocalModel() {
        liteRtManager.deleteImportedModel {
            viewModelScope.launch {
                prefsManager.setLocalModel("", "")
                _toastMessage.value = "Файл модели удалён из памяти приложения"
            }
        }
    }

    fun saveLlmSynthesisNote() {
        val reply = localLlmState.value.reply
        val query = _ragQuery.value
        if (reply.isBlank()) return
        viewModelScope.launch {
            quranRepository.saveNote(
                title = "LiteRT-LM: ${query.take(40)}",
                category = "Локальный ИИ (RAG)",
                reference = localLlmState.value.modelName.ifBlank { "LiteRT-LM" },
                content = "Запрос: $query\n\n$reply"
            )
            _toastMessage.value = "Синтез сохранён в заметки"
        }
    }

    fun bookmarkAyah(ayah: AyahDisplayItem, surahName: String) {
        viewModelScope.launch {
            val content = buildString {
                append(ayah.arabicText)
                append("\n\n")
                append(ayah.russianTranslation)
                if (!ayah.directQuranistTafsir.isNullOrBlank()) {
                    append("\n\nПрямое толкование: ")
                    append(ayah.directQuranistTafsir)
                }
            }
            quranRepository.saveNote(
                title = "Аят ${ayah.surahNumber}:${ayah.ayahNumber} · $surahName",
                category = "Закладка аята",
                reference = "${ayah.surahNumber}:${ayah.ayahNumber}",
                content = content
            )
            _toastMessage.value = "Аят ${ayah.surahNumber}:${ayah.ayahNumber} сохранён в заметки"
        }
    }

    fun saveMuqattaatNote(item: MuqattaatAnalysis) {
        viewModelScope.launch {
            val content = buildString {
                append(item.surahNamesRussian)
                append("\n\nСинтез: ")
                append(item.missingMeaningsSynthesis)
                append("\n\nФонетика и корни: ")
                append(item.phoneticLinguisticMethod)
            }
            quranRepository.saveNote(
                title = "Мукаттаат: ${item.lettersRussian}",
                category = "Мукаттаат",
                reference = item.lettersArabic,
                content = content
            )
            _toastMessage.value = "Разбор «${item.lettersRussian}» сохранён в заметки"
        }
    }

    fun saveBioChapterNote(chapter: BioSystemChapter) {
        viewModelScope.launch {
            val content = buildString {
                append("${chapter.quranicTermRussian}\n")
                append("Органы: ${chapter.organsAndTissues.joinToString(", ")}\n\n")
                append("Биология: ${chapter.biologicalMechanism}\n\n")
                append("Жизнь и судьба: ${chapter.lifeAndDestinyProjection}")
            }
            quranRepository.saveNote(
                title = "${chapter.chapterRoman}: ${chapter.title}",
                category = "Био-Коран",
                reference = chapter.quranicTermRussian,
                content = content
            )
            _toastMessage.value = "Глава «${chapter.title}» сохранена в заметки"
        }
    }

    fun addPersonalNote(title: String, body: String) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            quranRepository.saveNote(
                title = title.ifBlank { "Личная заметка" },
                category = "Личная запись",
                reference = "Офлайн-заметка",
                content = body.ifBlank { title }
            )
            _toastMessage.value = "Заметка сохранена"
        }
    }

    fun deleteSavedNote(id: Long) {
        viewModelScope.launch {
            quranRepository.deleteSavedNote(id)
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setDarkTheme(enabled)
        }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch {
            prefsManager.setArabicFontSize(sizeSp)
        }
    }

    override fun onCleared() {
        liteRtManager.shutdown()
        super.onCleared()
    }
}
