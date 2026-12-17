package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.LocalRagAndNotesScreen
import com.example.ui.screens.MicrocosmQuranScreen
import com.example.ui.screens.MuqattaatScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.theme.QuranSmyslTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.readerSettings.collectAsStateWithLifecycle()

            QuranSmyslTheme(darkTheme = settings.isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuranSmyslApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun QuranSmyslApp(viewModel: MainViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val settings by viewModel.readerSettings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterMuqattaatOnly by viewModel.filterMuqattaatOnly.collectAsStateWithLifecycle()
    val selectedSurah by viewModel.selectedSurah.collectAsStateWithLifecycle()
    val surahAyahs by viewModel.surahAyahs.collectAsStateWithLifecycle()
    val isSurahLoading by viewModel.isSurahLoading.collectAsStateWithLifecycle()

    val selectedMuqattaatId by viewModel.selectedMuqattaatId.collectAsStateWithLifecycle()
    val selectedBioCategory by viewModel.selectedBioCategory.collectAsStateWithLifecycle()
    val bioSearchQuery by viewModel.bioSearchQuery.collectAsStateWithLifecycle()
    val selectedBioChapter by viewModel.selectedBioChapter.collectAsStateWithLifecycle()

    val ragQuery by viewModel.ragQuery.collectAsStateWithLifecycle()
    val ragResult by viewModel.ragResult.collectAsStateWithLifecycle()
    val isRetrievingRag by viewModel.isRetrievingRag.collectAsStateWithLifecycle()
    val llmState by viewModel.localLlmState.collectAsStateWithLifecycle()
    val savedNotes by viewModel.savedNotes.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 680.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) {
                        when (activeTab) {
                            MainTab.QURAN -> QuranReaderScreen(
                                searchQuery = searchQuery,
                                filterMuqattaatOnly = filterMuqattaatOnly,
                                lastSurahNumber = settings.lastSurahNumber,
                                selectedSurah = selectedSurah,
                                surahAyahs = surahAyahs,
                                isSurahLoading = isSurahLoading,
                                arabicFontSize = settings.arabicFontSize,
                                onSearchChange = viewModel::updateSearchQuery,
                                onToggleMuqattaatFilter = viewModel::toggleFilterMuqattaatOnly,
                                onOpenSurah = viewModel::openSurah,
                                onCloseSurah = viewModel::closeSurah,
                                onOpenMuqattaat = viewModel::openMuqattaatTabFor,
                                onBookmarkAyah = viewModel::bookmarkAyah,
                                onFindContext = viewModel::runContextForAyah
                            )

                            MainTab.MUQATTAAT -> MuqattaatScreen(
                                selectedMuqattaatId = selectedMuqattaatId,
                                onSelectMuqattaat = viewModel::selectMuqattaat,
                                onOpenSurah = { surahNum ->
                                    viewModel.selectTab(MainTab.QURAN)
                                    viewModel.openSurah(surahNum)
                                },
                                onSaveNote = viewModel::saveMuqattaatNote,
                                onFindContext = viewModel::runContextForMuqattaat
                            )

                            MainTab.MICROCOSM -> MicrocosmQuranScreen(
                                selectedCategory = selectedBioCategory,
                                bioSearchQuery = bioSearchQuery,
                                selectedChapter = selectedBioChapter,
                                onSelectCategory = viewModel::selectBioCategory,
                                onBioSearchChange = viewModel::updateBioSearchQuery,
                                onOpenChapter = viewModel::openBioChapter,
                                onCloseChapter = viewModel::closeBioChapter,
                                onSaveChapterNote = viewModel::saveBioChapterNote,
                                onFindContext = viewModel::runContextForBioChapter
                            )

                            MainTab.CONTEXT_RAG -> LocalRagAndNotesScreen(
                                ragQuery = ragQuery,
                                ragResult = ragResult,
                                isRetrievingRag = isRetrievingRag,
                                llmState = llmState,
                                savedNotes = savedNotes,
                                readerSettings = settings,
                                onRagQueryChange = viewModel::updateRagQuery,
                                onRunRagSearch = { q -> viewModel.runContextSearch(q, navigateToTab = false) },
                                onPickModelUri = viewModel::importLocalModel,
                                onToggleGpuBackend = viewModel::setUseGpuBackend,
                                onCancelGeneration = viewModel::cancelLocalGeneration,
                                onDeleteModel = viewModel::deleteLocalModel,
                                onSaveLlmNote = viewModel::saveLlmSynthesisNote,
                                onOpenSurah = { surahNum ->
                                    viewModel.selectTab(MainTab.QURAN)
                                    viewModel.openSurah(surahNum)
                                },
                                onOpenBioChapter = { chapter ->
                                    viewModel.selectTab(MainTab.MICROCOSM)
                                    viewModel.openBioChapter(chapter)
                                },
                                onAddPersonalNote = viewModel::addPersonalNote,
                                onDeleteNote = viewModel::deleteSavedNote,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onChangeFontSize = viewModel::setArabicFontSize
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.QURAN -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    MainTab.MUQATTAAT -> if (selected) Icons.Filled.Key else Icons.Outlined.Key
    MainTab.MICROCOSM -> if (selected) Icons.Filled.Biotech else Icons.Outlined.Biotech
    MainTab.CONTEXT_RAG -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
}
