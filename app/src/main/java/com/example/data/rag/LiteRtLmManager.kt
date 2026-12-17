package com.example.data.rag

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.LogSeverity
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

private const val TAG = "LiteRtLmManager"

data class LocalLlmState(
    val modelPath: String = "",
    val modelName: String = "",
    val modelSizeMb: Long = 0L,
    val useGpu: Boolean = true,
    val activeBackendLabel: String = "",
    val isImporting: Boolean = false,
    val importProgress: Float = 0f,
    val isLoadingEngine: Boolean = false,
    val ready: Boolean = false,
    val busy: Boolean = false,
    val reply: String = "",
    val lastElapsedMs: Long = 0L,
    val error: String? = null
)

class LiteRtLmManager(private val app: Application) {

    private val executor = Executors.newSingleThreadExecutor()
    private val scope = CoroutineScope(SupervisorJob() + executor.asCoroutineDispatcher())
    private val mutex = Mutex()

    private var engine: Engine? = null
    private var conversation: Conversation? = null

    private val _state = MutableStateFlow(LocalLlmState())
    val state: StateFlow<LocalLlmState> = _state.asStateFlow()

    private val systemPrompt = """
        Ты — офлайн-исследователь Корана (методология прямого толкования «Коран объясняет сам себя» и «Микрокосм человека»).
        Отвечай на русском языке, опираясь строго на переданные тебе аяты. Не придумывай несуществующие номера сур и аятов.
        Пиши структурно, ясно и по делу.
    """.trimIndent()

    fun importModelFromUri(
        uri: Uri,
        useGpu: Boolean,
        onImported: (path: String, name: String) -> Unit
    ) {
        scope.launch {
            _state.update { it.copy(isImporting = true, importProgress = 0f, error = null) }
            try {
                val (fileName, totalBytes) = withContext(Dispatchers.IO) {
                    queryFileMeta(uri)
                }
                val modelsDir = File(app.filesDir, "litert_models").apply { mkdirs() }
                // Clean old copied models to save device storage
                modelsDir.listFiles()?.forEach { old ->
                    if (old.name != fileName) {
                        old.delete()
                    }
                }
                val destFile = File(modelsDir, fileName)

                withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            val buffer = ByteArray(1024 * 512)
                            var copied = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                copied += read
                                if (totalBytes > 0L) {
                                    val progress = (copied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                    _state.update { it.copy(importProgress = progress) }
                                }
                            }
                            output.flush()
                        }
                    } ?: error("Не удалось открыть выбранный файл модели")
                }

                val sizeMb = (destFile.length() / (1024L * 1024L)).coerceAtLeast(1L)
                _state.update {
                    it.copy(
                        isImporting = false,
                        importProgress = 1f,
                        modelPath = destFile.absolutePath,
                        modelName = fileName,
                        modelSizeMb = sizeMb
                    )
                }
                onImported(destFile.absolutePath, fileName)
                loadInternal(destFile.absolutePath, fileName, useGpu)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed importing model file", e)
                _state.update {
                    it.copy(
                        isImporting = false,
                        error = "Ошибка импорта модели: ${e.localizedMessage ?: "неизвестная ошибка"}"
                    )
                }
            }
        }
    }

    fun loadSavedModelIfExists(modelPath: String, modelName: String, useGpu: Boolean) {
        if (modelPath.isBlank()) return
        val file = File(modelPath)
        if (!file.exists() || !file.canRead()) return
        scope.launch {
            loadInternal(modelPath, modelName.ifBlank { file.name }, useGpu)
        }
    }

    fun reloadWithBackend(useGpu: Boolean) {
        val path = _state.value.modelPath
        val name = _state.value.modelName
        if (path.isBlank()) {
            _state.update { it.copy(useGpu = useGpu) }
            return
        }
        scope.launch {
            loadInternal(path, name, useGpu, forceReload = true)
        }
    }

    private suspend fun loadInternal(
        modelPath: String,
        modelName: String,
        useGpu: Boolean,
        forceReload: Boolean = false
    ) {
        mutex.withLock {
            val file = File(modelPath)
            if (!file.exists()) {
                _state.update { it.copy(error = "Файл модели не найден: $modelPath", ready = false) }
                return
            }
            if (!forceReload && engine?.engineConfig?.modelPath == modelPath && _state.value.ready) {
                return
            }

            releaseInternal()
            val sizeMb = (file.length() / (1024L * 1024L)).coerceAtLeast(1L)
            _state.update {
                it.copy(
                    modelPath = modelPath,
                    modelName = modelName,
                    modelSizeMb = sizeMb,
                    useGpu = useGpu,
                    isLoadingEngine = true,
                    error = null
                )
            }

            try {
                Engine.setNativeMinLogSeverity(LogSeverity.ERROR)
                val requestedBackend = if (useGpu) Backend.GPU() else Backend.CPU()
                val initialized = tryInitEngine(modelPath, requestedBackend)
                if (initialized != null) {
                    engine = initialized
                    _state.update {
                        it.copy(
                            isLoadingEngine = false,
                            ready = true,
                            activeBackendLabel = if (useGpu) "GPU (OpenCL)" else "CPU",
                            error = null
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Primary backend (${if (useGpu) "GPU" else "CPU"}) failed", e)
                if (useGpu) {
                    // Graceful automatic fallback to CPU if GPU/OpenCL fails on device
                    try {
                        val cpuEngine = tryInitEngine(modelPath, Backend.CPU())
                        engine = cpuEngine
                        _state.update {
                            it.copy(
                                isLoadingEngine = false,
                                ready = true,
                                useGpu = false,
                                activeBackendLabel = "CPU (автопереход)",
                                error = null
                            )
                        }
                        return
                    } catch (cpuErr: Exception) {
                        Log.e(TAG, "CPU fallback also failed", cpuErr)
                        _state.update {
                            it.copy(
                                isLoadingEngine = false,
                                ready = false,
                                error = "Не удалось загрузить модель: ${cpuErr.localizedMessage ?: "проверьте формат .litertlm и ОЗУ"}"
                            )
                        }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoadingEngine = false,
                            ready = false,
                            error = "Ошибка загрузки модели: ${e.localizedMessage ?: "проверьте формат .litertlm"}"
                        )
                    }
                }
            }
        }
    }

    private fun tryInitEngine(modelPath: String, backend: Backend): Engine {
        val config = EngineConfig(
            modelPath = modelPath,
            backend = backend,
            cacheDir = app.cacheDir.path
        )
        val newEngine = Engine(config)
        newEngine.initialize()
        return newEngine
    }

    fun generateSynthesis(ragPrompt: String) {
        scope.launch {
            if (!_state.value.ready || _state.value.busy) return@launch
            val currentEngine = engine ?: return@launch

            _state.update { it.copy(busy = true, reply = "", error = null, lastElapsedMs = 0L) }
            val startMs = System.currentTimeMillis()
            try {
                // Close previous conversation so each RAG query starts with a fresh context window
                conversation?.close()
                conversation = null

                val newConv = currentEngine.createConversation(
                    ConversationConfig(
                        systemInstruction = Contents.of(systemPrompt),
                        samplerConfig = SamplerConfig(
                            topK = 24,
                            topP = 0.90,
                            temperature = 0.35
                        )
                    )
                )
                conversation = newConv

                newConv.sendMessageAsync(ragPrompt).collect { chunk ->
                    _state.update {
                        it.copy(
                            reply = it.reply + chunk.toString(),
                            lastElapsedMs = System.currentTimeMillis() - startMs
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Inference failed", e)
                _state.update {
                    it.copy(
                        error = "Ошибка генерации: ${e.localizedMessage ?: "недостаточно памяти или неподдерживаемый бэкенд"}"
                    )
                }
            } finally {
                _state.update {
                    it.copy(
                        busy = false,
                        lastElapsedMs = System.currentTimeMillis() - startMs
                    )
                }
            }
        }
    }

    fun cancelGeneration() {
        conversation?.cancelProcess()
    }

    fun deleteImportedModel(onDeleted: () -> Unit) {
        scope.launch {
            mutex.withLock {
                val path = _state.value.modelPath
                releaseInternal()
                if (path.isNotBlank()) {
                    val file = File(path)
                    if (file.exists() && file.absolutePath.startsWith(app.filesDir.absolutePath)) {
                        file.delete()
                    }
                }
                _state.update {
                    LocalLlmState(useGpu = it.useGpu)
                }
                onDeleted()
            }
        }
    }

    private suspend fun releaseInternal() {
        _state.update { it.copy(ready = false) }
        while (_state.value.busy) {
            conversation?.cancelProcess()
            delay(100)
        }
        conversation?.close()
        conversation = null
        engine?.close()
        engine = null
    }

    fun shutdown() {
        scope.launch {
            mutex.withLock { releaseInternal() }
            executor.shutdown()
        }.invokeOnCompletion { scope.cancel() }
    }

    private fun queryFileMeta(uri: Uri): Pair<String, Long> {
        var name = "model.litertlm"
        var size = -1L
        app.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    name = cursor.getString(nameIdx) ?: name
                }
                if (sizeIdx >= 0) {
                    size = cursor.getLong(sizeIdx)
                }
            }
        }
        val safeName = name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return safeName to size
    }
}
