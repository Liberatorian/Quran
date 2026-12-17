package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.corpus.MuqattaatCorpus
import com.example.data.model.MuqattaatAnalysis
import com.example.ui.components.EditorialSectionCard
import com.example.ui.theme.arabicVerseStyle

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MuqattaatScreen(
    selectedMuqattaatId: String,
    onSelectMuqattaat: (String) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onSaveNote: (MuqattaatAnalysis) -> Unit,
    onFindContext: (MuqattaatAnalysis) -> Unit
) {
    val allItems = MuqattaatCorpus.allAnalyses
    val selected = remember(selectedMuqattaatId) {
        allItems.firstOrNull { it.id == selectedMuqattaatId } ?: allItems.first()
    }
    var methodTabIndex by remember(selected.id) { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Мукаттаат и недостающие смыслы",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "14 из 28 букв алфавита (ровно половина) в 14 комбинациях открывают 29 сур. Полный офлайн-разбор фонетическим, структурно-контекстуальным, частотно-математическим методами и синтезом для Алиф-Лям-Мим, связки «Алиф — Аль-Латиф — Мим» и всех остальных формул.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item {
            Text(
                text = "Выберите формулу (14 + мост Латиф):",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allItems, key = { it.id }) { item ->
                    val isSelected = item.id == selected.id
                    Surface(
                        modifier = Modifier
                            .clickable { onSelectMuqattaat(item.id) }
                            .testTag("muqattaat_chip_${item.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            item.isSpecialLatifBridge -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                item.isSpecialLatifBridge -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = item.lettersArabic,
                                style = arabicVerseStyle(22f),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = if (item.isSpecialLatifBridge) "Алиф·Латиф·Мим" else item.lettersRussian,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selected.lettersRussian,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = selected.surahNamesRussian,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = selected.lettersArabic,
                            style = arabicVerseStyle(30f),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Контекст первых аятов:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selected.openingContextSummary,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onSaveNote(selected) },
                            modifier = Modifier.testTag("save_muqattaat_note")
                        ) {
                            Icon(
                                Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("В заметки")
                        }

                        OutlinedButton(
                            onClick = { onFindContext(selected) },
                            modifier = Modifier.testTag("context_muqattaat_button")
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Контекст (RAG)")
                        }

                        selected.surahNumbers.take(4).forEach { sNum ->
                            OutlinedButton(
                                onClick = { onOpenSurah(sNum) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Default.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Сура $sNum")
                            }
                        }
                    }
                }
            }
        }

        item {
            PrimaryScrollableTabRow(
                selectedTabIndex = methodTabIndex,
                containerColor = MaterialTheme.colorScheme.background,
                edgePadding = 0.dp
            ) {
                Tab(
                    selected = methodTabIndex == 0,
                    onClick = { methodTabIndex = 0 },
                    text = { Text("1. Фонетика и Корни") }
                )
                Tab(
                    selected = methodTabIndex == 1,
                    onClick = { methodTabIndex = 1 },
                    text = { Text("2. Контекст сур") }
                )
                Tab(
                    selected = methodTabIndex == 2,
                    onClick = { methodTabIndex = 2 },
                    text = { Text("3. Частотный код") }
                )
                Tab(
                    selected = methodTabIndex == 3,
                    onClick = { methodTabIndex = 3 },
                    text = { Text("4. Синтез смыслов") }
                )
            }
        }

        item {
            when (methodTabIndex) {
                0 -> EditorialSectionCard(
                    title = "Фоно-артикуляционный и лингво-корневой метод",
                    icon = Icons.Default.GraphicEq
                ) {
                    Text(
                        text = selected.phoneticLinguisticMethod,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                1 -> EditorialSectionCard(
                    title = "Структурно-контекстуальный метод",
                    icon = Icons.Default.MenuBook
                ) {
                    Text(
                        text = selected.structuralContextualMethod,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                2 -> EditorialSectionCard(
                    title = "Частотно-математический и симметрийный метод",
                    icon = Icons.Default.Functions,
                    accentColor = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = selected.mathematicalFrequencyMethod,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                else -> EditorialSectionCard(
                    title = "Восполнение недостающих смыслов (Синтез)",
                    icon = Icons.Default.Hub,
                    accentColor = MaterialTheme.colorScheme.tertiary
                ) {
                    Text(
                        text = selected.missingMeaningsSynthesis,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            EditorialSectionCard(
                title = "Ключевые смысловые корни формулы",
                accentColor = MaterialTheme.colorScheme.secondary
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selected.rootKeys.forEach { root ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = root,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
