package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ReaderSettings
import com.example.data.local.SavedAnalysisEntity
import com.example.data.model.BioSystemChapter
import com.example.data.rag.LocalLlmState
import com.example.data.rag.RagRetrievalResult
import com.example.ui.components.EditorialSectionCard
import com.example.ui.theme.arabicVerseStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LocalRagAndNotesScreen(
    ragQuery: String,
    ragResult: RagRetrievalResult?,
    isRetrievingRag: Boolean,
    llmState: LocalLlmState,
    savedNotes: List<SavedAnalysisEntity>,
    readerSettings: ReaderSettings,
    onRagQueryChange: (String) -> Unit,
    onRunRagSearch: (String) -> Unit,
    onPickModelUri: (android.net.Uri) -> Unit,
    onToggleGpuBackend: (Boolean) -> Unit,
    onCancelGeneration: () -> Unit,
    onDeleteModel: () -> Unit,
    onSaveLlmNote: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenBioChapter: (BioSystemChapter) -> Unit,
    onAddPersonalNote: (String, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onChangeFontSize: (Float) -> Unit
) {
    var subTabIndex by remember { mutableIntStateOf(0) }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }

    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onPickModelUri(uri)
        }
    }

    val quickQueries = listOf(
        "Сердце, яремная вена и судьба",
        "Алиф Лям Мим и Аль-Латиф",
        "Эмбрион, ДНК и капля",
        "Иммунитет, таква и Фуркан",
        "Сон и ночная перезагрузка",
        "Префронтальная кора и насия"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = subTabIndex,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Tab(
                selected = subTabIndex == 0,
                onClick = { subTabIndex = 0 },
                text = { Text("Контекст и LiteRT-LM") }
            )
            Tab(
                selected = subTabIndex == 1,
                onClick = { subTabIndex = 1 },
                text = { Text("Заметки (${savedNotes.size})") }
            )
        }

        if (subTabIndex == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LiteRtModelCard(
                        llmState = llmState,
                        onPickFile = { modelPickerLauncher.launch(arrayOf("*/*")) },
                        onToggleGpu = onToggleGpuBackend,
                        onDeleteModel = onDeleteModel
                    )
                }

                item {
                    OutlinedTextField(
                        value = ragQuery,
                        onValueChange = onRagQueryChange,
                        label = { Text("Контекстный поиск по всем 6 236 аятам") },
                        placeholder = { Text("Напр.: стресс и грудь, Аль-Латиф, сердце 22:46...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Поиск")
                        },
                        trailingIcon = {
                            if (ragQuery.isNotEmpty()) {
                                IconButton(onClick = { onRagQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Очистить")
                                }
                            }
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rag_query_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onRunRagSearch(ragQuery) },
                            enabled = ragQuery.isNotBlank() && !isRetrievingRag && !llmState.busy,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rag_run_button")
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (llmState.ready) "Найти и осмыслить (LiteRT-LM)"
                                else "Найти контекст (Офлайн RAG)"
                            )
                        }

                        if (llmState.busy) {
                            FilledTonalButton(
                                onClick = onCancelGeneration,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "Стоп")
                            }
                        }
                    }
                }

                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickQueries.forEach { sample ->
                            AssistChip(
                                onClick = { onRunRagSearch(sample) },
                                label = { Text(sample) }
                            )
                        }
                    }
                }

                if (llmState.busy || llmState.reply.isNotBlank() || llmState.error != null) {
                    item {
                        LiteRtReplyCard(
                            llmState = llmState,
                            onSaveNote = onSaveLlmNote
                        )
                    }
                }

                if (isRetrievingRag) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Индексируем и ищем по 6 236 аятам...")
                        }
                    }
                }

                if (ragResult != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Офлайн-RAG: найдено ${ragResult.matchedAyahs.size} аятов за ${ragResult.retrievalTimeMs} мс",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                if (ragResult.expandedTerms.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Корни и смысловые ключи: ${ragResult.expandedTerms.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    if (ragResult.matchedBioChapters.isNotEmpty()) {
                        items(ragResult.matchedBioChapters, key = { "bio_${it.id}" }) { ch ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenBioChapter(ch) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Био-Коран · ${ch.chapterRoman}: ${ch.title}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = ch.lifeAndDestinyProjection,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    items(
                        ragResult.matchedAyahs,
                        key = { "rag_${it.ayah.surahNumber}:${it.ayah.ayahNumber}" }
                    ) { scored ->
                        val ayah = scored.ayah
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSurah(ayah.surahNumber) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${ayah.surahNumber}:${ayah.ayahNumber} · ${scored.surahNameRussian}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "Открыть суру ->",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ayah.arabicText,
                                    style = arabicVerseStyle(19f),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = ayah.russianTranslation,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (!ayah.directQuranistTafsir.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = ayah.directQuranistTafsir,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    EditorialSectionCard(
                        title = "Добавить личную заметку (тадаббур)",
                        icon = Icons.Default.EditNote
                    ) {
                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            label = { Text("Заголовок заметки") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_note_title")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteBody,
                            onValueChange = { noteBody = it },
                            label = { Text("Ваши размышления или наблюдения") },
                            minLines = 2,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_note_body")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onAddPersonalNote(noteTitle, noteBody)
                                noteTitle = ""
                                noteBody = ""
                            },
                            enabled = noteTitle.isNotBlank() || noteBody.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_personal_note_button")
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Сохранить заметку офлайн")
                        }
                    }
                }

                item {
                    EditorialSectionCard(
                        title = "Настройки чтения",
                        icon = if (readerSettings.isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Ночной режим (Тёмный свиток)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Комфортное чтение в темноте",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = readerSettings.isDarkTheme,
                                onCheckedChange = onToggleDarkTheme,
                                modifier = Modifier.testTag("theme_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Размер арабского шрифта: ${readerSettings.arabicFontSize.roundToInt()} sp",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Slider(
                            value = readerSettings.arabicFontSize,
                            onValueChange = onChangeFontSize,
                            valueRange = 20f..36f,
                            steps = 7
                        )
                    }
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Сохранённые закладки и заметки (${savedNotes.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                items(savedNotes, key = { it.id }) { saved ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = saved.modeName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = saved.title,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                IconButton(onClick = { onDeleteNote(saved.id) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Удалить заметку"
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = saved.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiteRtModelCard(
    llmState: LocalLlmState,
    onPickFile: () -> Unit,
    onToggleGpu: (Boolean) -> Unit,
    onDeleteModel: () -> Unit
) {
    EditorialSectionCard(
        title = "Локальная модель LiteRT-LM на устройстве",
        icon = Icons.Default.Memory,
        accentColor = MaterialTheme.colorScheme.secondary
    ) {
        when {
            llmState.isImporting -> {
                Text(
                    text = "Копируем файл модели в хранилище приложения...",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { llmState.importProgress },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            llmState.isLoadingEngine -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Загружаем веса ${llmState.modelName} (${llmState.modelSizeMb} МБ)...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            llmState.ready -> {
                Text(
                    text = "Готова: ${llmState.modelName} (${llmState.modelSizeMb} МБ) · ${llmState.activeBackendLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = llmState.useGpu,
                        onClick = { onToggleGpu(true) },
                        label = { Text("GPU (OpenCL)") }
                    )
                    FilterChip(
                        selected = !llmState.useGpu,
                        onClick = { onToggleGpu(false) },
                        label = { Text("CPU") }
                    )
                    OutlinedButton(onClick = onPickFile) {
                        Text("Сменить файл")
                    }
                    OutlinedButton(onClick = onDeleteModel) {
                        Text("Удалить")
                    }
                }
            }

            else -> {
                Text(
                    text = "Подключите файл .litertlm (например, gemma-4-E2B-it.litertlm, Gemma 3/4B или Qwen3-0.6B) из памяти телефона. Модель работает 100% офлайн поверх найденных 10 аятов RAG-индекса.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = onPickFile,
                        modifier = Modifier.testTag("pick_litertlm_button")
                    ) {
                        Icon(
                            Icons.Default.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Выбрать .litertlm файл")
                    }

                    FilterChip(
                        selected = llmState.useGpu,
                        onClick = { onToggleGpu(!llmState.useGpu) },
                        label = { Text(if (llmState.useGpu) "GPU" else "CPU") }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiteRtReplyCard(
    llmState: LocalLlmState,
    onSaveNote: () -> Unit
) {
    if (llmState.error != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = llmState.error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        return
    }

    EditorialSectionCard(
        title = if (llmState.busy) "Синтез LiteRT-LM (${llmState.lastElapsedMs / 1000} с)..."
        else "Синтез LiteRT-LM · ${String.format("%.1f", llmState.lastElapsedMs / 1000.0)} с",
        icon = Icons.Default.AutoAwesome
    ) {
        if (llmState.busy && llmState.reply.isBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Читаем контекст аятов (prefill)...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            Text(
                text = llmState.reply,
                style = MaterialTheme.typography.bodyMedium
            )
            if (!llmState.busy && llmState.reply.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = onSaveNote) {
                    Icon(
                        Icons.Default.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Сохранить в заметки")
                }
            }
        }
    }
}
