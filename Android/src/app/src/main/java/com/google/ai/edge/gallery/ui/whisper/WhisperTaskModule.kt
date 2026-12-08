package com.google.ai.edge.gallery.ui.whisper

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.runtime.Composable
import com.google.ai.edge.gallery.customtasks.common.CustomTask
import com.google.ai.edge.gallery.customtasks.common.CustomTaskData
import com.google.ai.edge.gallery.data.BuiltInTaskId
import com.google.ai.edge.gallery.data.Category
import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.data.Task
import com.google.ai.edge.gallery.whisper.WhisperEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Model URLs sourced from ggerganov/whisper.cpp on HuggingFace
private fun whisperModel(
    name: String,
    modelFile: String,
    description: String,
    sizeInBytes: Long,
): Model = Model(
    name = name,
    info = description,
    url = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/$modelFile?download=true",
    sizeInBytes = sizeInBytes,
    downloadFileName = modelFile,
    version = "main",
    showBenchmarkButton = false,
    showRunAgainButton = false,
)

class WhisperTask @Inject constructor() : CustomTask {
    override val task: Task = Task(
        id = BuiltInTaskId.WHISPER,
        label = "Sesli Giriş",
        category = Category.VOICE,
        icon = Icons.Outlined.Mic,
        description = "Whisper ile cihaz üzerinde konuşmayı yazıya çevirme. Tamamen çevrimdışı — ses cihazınızdan asla çıkmaz.",
        shortDescription = "On-device speech transcription",
        models = mutableListOf(
            whisperModel(
                name = "Whisper Tiny (English)",
                modelFile = "ggml-tiny.en.bin",
                description = "En hızlısı, yalnızca İngilizce (~75 MB). Hızlı yazıya dökme için en iyisi.",
                sizeInBytes = 75_000_000L,
            ),
            whisperModel(
                name = "Whisper Tiny",
                modelFile = "ggml-tiny.bin",
                description = "Hızlı, çok dilli (~75 MB).",
                sizeInBytes = 75_000_000L,
            ),
            whisperModel(
                name = "Whisper Base (English)",
                modelFile = "ggml-base.en.bin",
                description = "Daha iyi doğruluk, yalnızca İngilizce (~142 MB).",
                sizeInBytes = 142_000_000L,
            ),
            whisperModel(
                name = "Whisper Base",
                modelFile = "ggml-base.bin",
                description = "Daha iyi doğruluk, çok dilli (~142 MB).",
                sizeInBytes = 142_000_000L,
            ),
            whisperModel(
                name = "Whisper Small (English)",
                modelFile = "ggml-small.en.bin",
                description = "Yüksek doğruluk, yalnızca İngilizce (~466 MB).",
                sizeInBytes = 466_000_000L,
            ),
        ),
    )

    override fun initializeModelFn(
        context: Context,
        coroutineScope: CoroutineScope,
        model: Model,
        onDone: (String) -> Unit,
    ) {
        coroutineScope.launch(Dispatchers.Default) {
            val engine = WhisperEngine()
            val modelPath = model.getPath(context)
            val ok = engine.loadModel(modelPath)
            if (ok) {
                model.instance = engine
                onDone("")
            } else {
                onDone("Whisper modeli şuradan yüklenemedi: $modelPath")
            }
        }
    }

    override fun cleanUpModelFn(
        context: Context,
        coroutineScope: CoroutineScope,
        model: Model,
        onDone: () -> Unit,
    ) {
        val engine = model.instance as? WhisperEngine ?: run { onDone(); return }
        coroutineScope.launch(Dispatchers.Default) {
            engine.freeModel()
            onDone()
        }
    }

    @Composable
    override fun MainScreen(data: Any) {
        val myData = data as CustomTaskData
        WhisperScreen(modelManagerViewModel = myData.modelManagerViewModel)
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal object WhisperTaskModule {
    @Provides
    @IntoSet
    fun provideTask(): CustomTask = WhisperTask()
}
