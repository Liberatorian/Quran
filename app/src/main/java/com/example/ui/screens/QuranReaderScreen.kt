package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.corpus.MuqattaatCorpus
import com.example.data.corpus.QuranistTafsirCorpus
import com.example.data.corpus.SurahCatalog
import com.example.data.model.AyahDisplayItem
import com.example.data.model.SurahSummary
import com.example.ui.components.ArabicPill
import com.example.ui.components.EditorialSectionCard
import com.example.ui.components.HeroBannerCard
import com.example.ui.theme.arabicVerseStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    searchQuery: String,
    filterMuqattaatOnly: Boolean,
    lastSurahNumber: Int,
    selectedSurah: SurahSummary?,
    surahAyahs: List<AyahDisplayItem>,
    isSurahLoading: Boolean,
    arabicFontSize: Float,
    onSearchChange: (String) -> Unit,
    onToggleMuqattaatFilter: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onCloseSurah: () -> Unit,
    onOpenMuqattaat: (String) -> Unit,
    onBookmarkAyah: (AyahDisplayItem, String) -> Unit,
    onFindContext: (AyahDisplayItem, String) -> Unit
) {
    if (selectedSurah != null) {
        BackHandler { onCloseSurah() }
        SurahDetailScreen(
            surah = selectedSurah,
            ayahs = surahAyahs,
            isLoading = isSurahLoading,
            arabicFontSize = arabicFontSize,
            onBack = onCloseSurah,
            onOpenMuqattaat = onOpenMuqattaat,
            onBookmarkAyah = { ayah -> onBookmarkAyah(ayah, selectedSurah.nameRussian) },
            onFindContext = { ayah -> onFindContext(ayah, selectedSurah.nameRussian) }
        )
        return
    }

    var subTabIndex by remember { mutableIntStateOf(0) }
    val filteredSurahs = remember(searchQuery, filterMuqattaatOnly) {
        SurahCatalog.allSurahs.filter { surah ->
            val matchesFilter = !filterMuqattaatOnly || surah.openingMuqattaatId != null
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                surah.number.toString() == q ||
                surah.nameRussian.lowercase().contains(q) ||
                surah.meaningRussian.lowercase().contains(q) ||
                surah.quranistThesis.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = subTabIndex,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Tab(
                selected = subTabIndex == 0,
                onClick = { subTabIndex = 0 },
                text = { Text("114 Сур") }
            )
            Tab(
                selected = subTabIndex == 1,
                onClick = { subTabIndex = 1 },
                text = { Text("Метод коранитов") }
            )
            Tab(
                selected = subTabIndex == 2,
                onClick = { subTabIndex = 2 },
                text = { Text("Корни") }
            )
        }

        when (subTabIndex) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        HeroBannerCard(
                            imageRes = R.drawable.img_hero_quran_tafsir,
                            badge = "ОФЛАЙН · 114 СУР · 6236 АЯТОВ",
                            title = "Коран объясняет Коран",
                            subtitle = "Полный текст на арабском и русском, прямое толкование через корни и ясные аяты (3:7) полностью офлайн."
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Поиск суры, номера или темы...") },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Поиск")
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Очистить")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("surah_search_input")
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = filterMuqattaatOnly,
                                onClick = onToggleMuqattaatFilter,
                                label = { Text("С кодами Мукаттаат (29)") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Key,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("filter_muqattaat_chip")
                            )

                            AssistChip(
                                onClick = { onOpenSurah(lastSurahNumber) },
                                label = { Text("Сура $lastSurahNumber") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }

                    items(filteredSurahs, key = { it.number }) { surah ->
                        SurahSummaryCard(
                            surah = surah,
                            onClick = { onOpenSurah(surah.number) },
                            onMuqattaatClick = { id -> onOpenMuqattaat(id) }
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Методология прямого толкования",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Принципы чтения Писания из него самого (Аль-Кур'ан юфассиру ба'духу ба'дан) с восстановлением контекстных связей.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(QuranistTafsirCorpus.principles) { principle ->
                        EditorialSectionCard(
                            title = "${principle.reference} · ${principle.title}",
                            icon = Icons.Default.MenuBook
                        ) {
                            Text(
                                text = principle.arabicKey,
                                style = arabicVerseStyle(20f),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = principle.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Ключевые трёхбуквенные корни",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Каждый арабский корень связывает прямой текстовый смысл с его живым откликом в биологии человека.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(QuranistTafsirCorpus.rootEntries) { entry ->
                        EditorialSectionCard(
                            title = entry.transliteration,
                            accentColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Исходный смысл: ${entry.literalCoreMeaning}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                ArabicPill(arabicText = entry.rootArabic)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Прямое чтение: ${entry.quranistDirectReading}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Биологическое эхо: ${entry.biologicalEcho}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahSummaryCard(
    surah: SurahSummary,
    onClick: () -> Unit,
    onMuqattaatClick: (String) -> Unit
) {
    val muqattaat = remember(surah.openingMuqattaatId) {
        surah.openingMuqattaatId?.let { id ->
            MuqattaatCorpus.allAnalyses.firstOrNull { it.id == id }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_card_${surah.number}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = surah.number.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${surah.nameRussian} · ${surah.meaningRussian}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${surah.revelationType} · ${surah.ayahCount} аятов",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = surah.nameArabic,
                    style = arabicVerseStyle(21f),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = surah.quranistThesis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (muqattaat != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = { onMuqattaatClick(muqattaat.id) },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Код: ${muqattaat.lettersArabic} (${muqattaat.lettersRussian}) -> Разбор",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SurahDetailScreen(
    surah: SurahSummary,
    ayahs: List<AyahDisplayItem>,
    isLoading: Boolean,
    arabicFontSize: Float,
    onBack: () -> Unit,
    onOpenMuqattaat: (String) -> Unit,
    onBookmarkAyah: (AyahDisplayItem) -> Unit,
    onFindContext: (AyahDisplayItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "${surah.number}. ${surah.nameRussian}",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${surah.meaningRussian} · ${surah.ayahCount} аятов",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("surah_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
            },
            actions = {
                Text(
                    text = surah.nameArabic,
                    style = arabicVerseStyle(22f),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 14.dp)
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EditorialSectionCard(
                    title = "Смысловой стержень (прямое прочтение)",
                    icon = Icons.Default.MenuBook
                ) {
                    Text(
                        text = surah.quranistThesis,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    surah.openingMuqattaatId?.let { id ->
                        val muq = MuqattaatCorpus.allAnalyses.firstOrNull { it.id == id }
                        if (muq != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onOpenMuqattaat(id) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Открыть разбор кода ${muq.lettersArabic}")
                            }
                        }
                    }
                }
            }

            if (isLoading && ayahs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            items(ayahs, key = { "${it.surahNumber}:${it.ayahNumber}" }) { ayah ->
                AyahCard(
                    ayah = ayah,
                    arabicFontSize = arabicFontSize,
                    onBookmark = { onBookmarkAyah(ayah) },
                    onFindContext = { onFindContext(ayah) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahCard(
    ayah: AyahDisplayItem,
    arabicFontSize: Float,
    onBookmark: () -> Unit,
    onFindContext: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = "${ayah.surahNumber}:${ayah.ayahNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onFindContext,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("context_ayah_${ayah.surahNumber}_${ayah.ayahNumber}")
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Контекст", style = MaterialTheme.typography.labelMedium)
                    }

                    FilledTonalButton(
                        onClick = onBookmark,
                        colors = ButtonDefaults.filledTonalButtonColors(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("bookmark_ayah_${ayah.surahNumber}_${ayah.ayahNumber}")
                    ) {
                        Icon(
                            Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("В заметки", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = ayah.arabicText,
                style = arabicVerseStyle(arabicFontSize),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = ayah.russianTranslation,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (ayah.directQuranistTafsir != null) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Прямое толкование:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ayah.directQuranistTafsir,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (ayah.internalCrossRefs.isNotEmpty() || ayah.keyArabicRoots.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ayah.internalCrossRefs.forEach { ref ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Ср. $ref",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        ayah.keyArabicRoots.forEach { root ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = root,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
