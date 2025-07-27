package com.expansion.core.di

// AIModule disabled temporarily for minimal build
// All AI functionality commented out until DI is properly configured

/*
import android.content.Context
import com.expansion.ai.agent.ActionExecutor
import com.expansion.ai.agent.IntentClassifier
import com.expansion.ai.agent.SystemAgent
import com.expansion.ai.generators.CodeGenerator
import com.expansion.ai.generators.TemplateGenerator
import com.expansion.ai.generators.UIGenerator
import com.expansion.core.constants.AppConstants
import com.expansion.data.ai.GemmaModelManager
import com.expansion.data.ai.LLMInference
import com.expansion.data.ai.PromptProcessor
import com.expansion.data.ai.ResponseParser
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import java.io.File
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ModelFilePath

@Module
@InstallIn(SingletonComponent::class)
object AIModule {

    @Provides
    @Singleton
    fun provideGemmaModelManager(
        @ApplicationContext context: Context,
        @ModelFilePath modelPath: String,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): GemmaModelManager {
        return GemmaModelManager(
            context = context,
            modelPath = modelPath,
            ioDispatcher = dispatcher
        )
    }

    @Provides
    @ModelFilePath
    fun provideModelFilePath(
        @ApplicationContext context: Context
    ): String {
        return File(
            File(context.filesDir, AppConstants.DIR_MODELS),
            AppConstants.MODEL_FILE_NAME
        ).absolutePath
    }

    @Provides
    @Singleton
    fun provideLLMInference(
        modelManager: GemmaModelManager,
        promptProcessor: PromptProcessor,
        responseParser: ResponseParser,
        @DefaultDispatcher dispatcher: CoroutineDispatcher
    ): LLMInference {
        return LLMInference(
            modelManager = modelManager,
            promptProcessor = promptProcessor,
            responseParser = responseParser,
            defaultDispatcher = dispatcher
        )
    }

    @Provides
    @Singleton
    fun providePromptProcessor(): PromptProcessor {
        return PromptProcessor()
    }

    @Provides
    @Singleton
    fun provideResponseParser(gson: Gson): ResponseParser {
        return ResponseParser(gson)
    }

    @Provides
    @Singleton
    fun provideIntentClassifier(
        llmInference: LLMInference,
        gson: Gson
    ): IntentClassifier {
        return IntentClassifier(llmInference, gson)
    }

    @Provides
    @Singleton
    fun provideActionExecutor(
        codeGenerator: CodeGenerator,
        uiGenerator: UIGenerator,
        templateGenerator: TemplateGenerator,
        gson: Gson
    ): ActionExecutor {
        return ActionExecutor(
            codeGenerator = codeGenerator,
            uiGenerator = uiGenerator,
            templateGenerator = templateGenerator,
            gson = gson
        )
    }

    @Provides
    @Singleton
    fun provideSystemAgent(
        llmInference: LLMInference,
        intentClassifier: IntentClassifier,
        actionExecutor: ActionExecutor
    ): SystemAgent {
        return SystemAgent(
            llmInference = llmInference,
            intentClassifier = intentClassifier,
            actionExecutor = actionExecutor
        )
    }

    @Provides
    @Singleton
    fun provideCodeGenerator(): CodeGenerator {
        return CodeGenerator()
    }

    @Provides
    @Singleton
    fun provideUIGenerator(): UIGenerator {
        return UIGenerator()
    }

    @Provides
    @Singleton
    fun provideTemplateGenerator(
        codeGenerator: CodeGenerator,
        uiGenerator: UIGenerator
    ): TemplateGenerator {
        return TemplateGenerator(
            codeGenerator = codeGenerator,
            uiGenerator = uiGenerator
        )
    }

    @Provides
    @Singleton
    fun provideModelConfig(): ModelConfig {
        return ModelConfig(
            maxTokens = AppConstants.DEFAULT_MAX_TOKENS,
            temperature = AppConstants.DEFAULT_TEMPERATURE,
            topP = AppConstants.DEFAULT_TOP_P,
            topK = AppConstants.DEFAULT_TOP_K,
            contextSize = AppConstants.DEFAULT_CONTEXT_SIZE,
            threads = Runtime.getRuntime().availableProcessors(),
            useGpu = false,
            useMmap = true,
            useMlock = false
        )
    }
}

data class ModelConfig(
    val maxTokens: Int,
    val temperature: Float,
    val topP: Float,
    val topK: Int,
    val contextSize: Int,
    val threads: Int,
    val useGpu: Boolean,
    val useMmap: Boolean,
    val useMlock: Boolean
)
*/