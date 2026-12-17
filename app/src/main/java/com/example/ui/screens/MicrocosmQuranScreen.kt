package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.corpus.HumanMicrocosmQuranCorpus
import com.example.data.model.BioSystemCategory
import com.example.data.model.BioSystemChapter
import com.example.ui.components.ArabicPill
import com.example.ui.components.EditorialSectionCard
import com.example.ui.components.HeroBannerCard
import com.example.ui.theme.arabicVerseStyle

@Composable
fun MicrocosmQuranScreen(
    selectedCategory: BioSystemCategory,
    bioSearchQuery: String,
    selectedChapter: BioSystemChapter?,
    onSelectCategory: (BioSystemCategory) -> Unit,
    onBioSearchChange: (String) -> Unit,
    onOpenChapter: (BioSystemChapter) -> Unit,
    onCloseChapter: () -> Unit,
    onSaveChapterNote: (BioSystemChapter) -> Unit,
    onFindContext: (BioSystemChapter) -> Unit
) {
    if (selectedChapter != null) {
        BackHandler { onCloseChapter() }
        BioChapterDetailScreen(
            chapter = selectedChapter,
            onBack = onCloseChapter,
            onSaveNote = { onSaveChapterNote(selectedChapter) },
            onFindContext = { onFindContext(selectedChapter) }
        )
        return
    }

    val filteredChapters = remember(selectedCategory, bioSearchQuery) {
        val q = bioSearchQuery.trim().lowercase()
        HumanMicrocosmQuranCorpus.chapters.filter { chapter ->
            val matchesCat = selectedCategory == BioSystemCategory.ALL || chapter.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                chapter.title.lowercase().contains(q) ||
                chapter.subtitle.lowercase().contains(q) ||
                chapter.quranicTermRussian.lowercase().contains(q) ||
                chapter.organsAndTissues.any { it.lowercase().contains(q) } ||
                chapter.biologicalMechanism.lowercase().contains(q) ||
                chapter.lifeAndDestinyProjection.lowercase().contains(q) ||
                chapter.correlatedAyahs.any {
                    it.reference.contains(q) ||
                        it.directMeaning.lowercase().contains(q) ||
                        it.biologicalProcess.lowercase().contains(q)
                }
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HeroBannerCard(
                imageRes = R.drawable.img_hero_microcosm,
                badge = "ВТОРОЙ КОРАН · АЯТ 41:53 И 51:21",
                title = "Микрокосм Человека",
                subtitle = "12 глав кодекса: соотнесение всех тем Корана с внутренними органами, клетками, биологическими процессами и судьбой."
            )
        }

        item {
            OutlinedTextField(
                value = bioSearchQuery,
                onValueChange = onBioSearchChange,
                placeholder = { Text("Поиск по органу, клетке, аяту или судьбе...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Поиск")
                },
                trailingIcon = {
                    if (bioSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onBioSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bio_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BioSystemCategory.entries) { cat ->
                    FilterChip(
                        selected = cat == selectedCategory,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.labelRussian) }
                    )
                }
            }
        }

        if (filteredChapters.isEmpty()) {
            item {
                EditorialSectionCard(title = "Ничего не найдено") {
                    Text(
                        text = "По запросу «$bioSearchQuery» главы не найдены. Попробуйте слова: сердце, мозг, дыхание, железо, иммунитет, сон, кожа.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(filteredChapters, key = { it.id }) { chapter ->
                BioChapterSummaryCard(
                    chapter = chapter,
                    onClick = { onOpenChapter(chapter) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BioChapterSummaryCard(
    chapter: BioSystemChapter,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("bio_chapter_${chapter.id}"),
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
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = chapter.chapterRoman,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                ArabicPill(
                    arabicText = chapter.quranicTermArabic,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = chapter.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chapter.organsAndTissues.take(3).forEach { organ ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = organ,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = chapter.lifeAndDestinyProjection,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BioChapterDetailScreen(
    chapter: BioSystemChapter,
    onBack: () -> Unit,
    onSaveNote: () -> Unit,
    onFindContext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "${chapter.chapterRoman} · ${chapter.category.labelRussian}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("bio_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = chapter.quranicTermArabic,
                            style = arabicVerseStyle(24f),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = chapter.quranicTermRussian,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chapter.organsAndTissues.forEach { organ ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = organ,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onSaveNote,
                                modifier = Modifier.testTag("bio_detail_save_button")
                            ) {
                                Icon(
                                    Icons.Default.BookmarkAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Сохранить главу в заметки")
                            }

                            OutlinedButton(
                                onClick = onFindContext,
                                modifier = Modifier.testTag("bio_detail_context_button")
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Контекст (RAG)")
                            }
                        }
                    }
                }
            }

            item {
                EditorialSectionCard(
                    title = "Биология, органы и клеточные процессы",
                    icon = Icons.Outlined.Biotech,
                    accentColor = MaterialTheme.colorScheme.tertiary
                ) {
                    Text(
                        text = chapter.biologicalMechanism,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            item {
                EditorialSectionCard(
                    title = "Проекция на жизнь и судьбу человека",
                    icon = Icons.Outlined.Timeline,
                    accentColor = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = chapter.lifeAndDestinyProjection,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            item {
                EditorialSectionCard(
                    title = "Связь с притчами и пророческими архетипами",
                    icon = Icons.Default.Psychology
                ) {
                    Text(
                        text = chapter.propheticArchetypeLink,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                EditorialSectionCard(
                    title = "Коранические аяты в данной системе",
                    icon = Icons.Default.Favorite,
                    accentColor = MaterialTheme.colorScheme.tertiary
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        chapter.correlatedAyahs.forEachIndexed { idx, ayah ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            Column {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Аят ${ayah.reference}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ayah.arabicSnippet,
                                    style = arabicVerseStyle(21f),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = ayah.directMeaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Био-смысл: ${ayah.biologicalProcess}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }

            item {
                EditorialSectionCard(
                    title = "Практическая гармонизация",
                    icon = Icons.Outlined.Spa
                ) {
                    Text(
                        text = chapter.practicalIntegration,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
