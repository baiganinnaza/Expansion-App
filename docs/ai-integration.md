# AI Integration Guide

## Overview

ExpansionApp uses local AI models to generate mini-applications from natural language descriptions. The AI integration is built around the Gemma model running locally on the device for privacy and offline functionality.

## AI Architecture Components

### 1. Model Management (`GemmaModelManager`)

The `GemmaModelManager` handles the lifecycle of the AI model:

```kotlin
// Located at: data/ai/GemmaModelManager.kt
class GemmaModelManager {
    fun loadModel(modelPath: String): Boolean
    fun unloadModel()
    fun isModelLoaded(): Boolean
    fun getModelInfo(): ModelInfo
}
```

#### Features:
- **Model Loading**: Loads GGUF format models from local storage
- **Memory Management**: Optimizes memory usage for mobile devices
- **Model Validation**: Verifies model integrity and compatibility
- **Error Handling**: Graceful fallbacks for model loading failures

### 2. Inference Engine (`LLMInference`)

Core AI processing component that handles text generation:

```kotlin
// Located at: data/ai/LLMInference.kt
class LLMInference {
    suspend fun generateResponse(prompt: String): String
    fun setGenerationParameters(params: GenerationParams)
    fun cancelGeneration()
}
```

#### Capabilities:
- **Text Generation**: Processes natural language prompts
- **Parameter Control**: Adjustable temperature, top-k, top-p
- **Streaming Support**: Real-time response generation
- **Cancellation**: Interrupt long-running inference

### 3. Prompt Processing (`PromptProcessor`)

Manages prompt engineering and template systems:

```kotlin
// Located at: data/ai/PromptProcessor.kt
class PromptProcessor {
    fun buildPrompt(userInput: String, context: PromptContext): String
    fun validatePrompt(prompt: String): ValidationResult
    fun applyTemplate(template: PromptTemplate, data: Map<String, Any>): String
}
```

#### Prompt Templates:

##### System Prompts (`ai/prompts/SystemPrompts.kt`):
- **App Generation**: Creates complete mini-applications
- **UI Design**: Generates Jetpack Compose UI code
- **Logic Implementation**: Creates business logic and data handling

##### Template Prompts (`ai/prompts/TemplatePrompts.kt`):
- **Productivity Apps**: To-do lists, note-taking, calculators
- **Entertainment**: Games, media players, drawing apps
- **Utility Apps**: Weather, currency converter, unit converter

##### UI Prompts (`ai/prompts/UIPrompts.kt`):
- **Component Generation**: Individual UI component creation
- **Layout Design**: Screen layout and navigation
- **Styling**: Material Design theming and colors

### 4. Response Parsing (`ResponseParser`)

Processes AI responses into structured data:

```kotlin
// Located at: data/ai/ResponseParser.kt
class ResponseParser {
    fun parseResponse(response: String): ParsedResponse
    fun extractCode(response: String): List<CodeBlock>
    fun validateCode(code: String): ValidationResult
}
```

#### Parsing Capabilities:
- **Code Extraction**: Identifies and extracts Kotlin/Compose code
- **JSON Parsing**: Handles structured data responses
- **Error Detection**: Validates generated code syntax
- **Metadata Extraction**: Parses app descriptions and requirements

## Agent System

### 1. System Agent (`ai/agent/SystemAgent.kt`)

Main coordinator for AI operations:
- Orchestrates the entire AI workflow
- Manages conversation context
- Handles error recovery and retries
- Coordinates with other agents

### 2. Intent Classifier (`ai/agent/IntentClassifier.kt`)

Determines user intent from natural language:
- **App Creation**: User wants to create a new mini-app
- **UI Modification**: User wants to modify existing UI
- **Feature Addition**: User wants to add functionality
- **Bug Reporting**: User reports issues or problems

### 3. Action Executor (`ai/agent/ActionExecutor.kt`)

Executes AI-generated actions:
- Code compilation and validation
- Dynamic UI component creation
- Database operations
- File system modifications

## Code Generators

### 1. UI Generator (`ai/generators/UIGenerator.kt`)

Generates Jetpack Compose UI code:
- Creates composable functions
- Implements Material Design components
- Handles state management
- Applies proper styling and theming

### 2. Code Generator (`ai/generators/CodeGenerator.kt`)

Generates business logic and data handling:
- Creates data classes and models
- Implements repository patterns
- Generates use cases and view models
- Handles dependency injection

### 3. Template Generator (`ai/generators/TemplateGenerator.kt`)

Creates complete app templates:
- Combines UI and logic generation
- Applies architectural patterns
- Ensures code consistency
- Implements best practices

## Model Configuration

### Gemma Model Setup

1. **Model Location**: `models/gemma-3n/gemma-3n-E4B-it-Q2_K.gguf`
2. **Model Format**: GGUF (optimized for inference)
3. **Quantization**: Q2_K for reduced memory usage
4. **Context Length**: Configurable based on device memory

### Generation Parameters

```kotlin
data class GenerationParams(
    val temperature: Float = 0.7f,
    val topK: Int = 40,
    val topP: Float = 0.9f,
    val maxTokens: Int = 2048,
    val repeatPenalty: Float = 1.1f
)
```

## Native Integration

### C++ Bridge (`cpp/`)

The app uses JNI to integrate with C++ inference code:

- **`jni_bridge.cpp`**: JNI interface for Java-C++ communication
- **`llama_wrapper.cpp`**: Wrapper for the LLAMA.cpp inference engine
- **`llama_wrapper.h`**: C++ header definitions

### CMake Configuration

```cmake
# CMakeLists.txt configuration for native libraries
cmake_minimum_required(VERSION 3.22.1)
project("expansionapp")

# Link with LLAMA.cpp and other native dependencies
```

## Performance Optimization

### Memory Management
- **Model Quantization**: Uses Q2_K quantization for smaller memory footprint
- **Lazy Loading**: Models loaded only when needed
- **Memory Monitoring**: Tracks and optimizes memory usage
- **Garbage Collection**: Proper cleanup of resources

### Inference Speed
- **Native Execution**: C++ implementation for faster inference
- **Batch Processing**: Processes multiple requests efficiently
- **Caching**: Caches frequently used prompts and responses
- **Threading**: Background processing to maintain UI responsiveness

## Error Handling

### Model Loading Errors
- Invalid model file format
- Insufficient device memory
- Model corruption or incompatibility
- Missing native libraries

### Inference Errors
- Prompt validation failures
- Generation timeouts
- Out of memory during inference
- Invalid or malformed responses

### Fallback Mechanisms
- Retry with reduced parameters
- Use cached responses when available
- Provide user-friendly error messages
- Graceful degradation of functionality

## Privacy and Security

### Local Processing
- All AI processing happens on-device
- No data sent to external servers
- User privacy is maintained
- Offline functionality guaranteed

### Data Protection
- Secure model storage
- Encrypted user data
- Sandboxed code execution
- Permission-based access control

## Integration Examples

### Basic App Generation

```kotlin
// Example usage in CreationViewModel
class CreationViewModel @Inject constructor(
    private val aiRepo: AIRepo
) : ViewModel() {
    
    suspend fun generateApp(userRequest: String): MiniApp {
        val response = aiRepo.processUserInput(
            UserRequest(
                text = userRequest,
                context = getCurrentContext()
            )
        )
        return response.toMiniApp()
    }
}
```

### Custom Prompt Creation

```kotlin
// Example custom prompt for specific app type
val customPrompt = PromptProcessor.buildPrompt(
    userInput = "Create a weather app",
    context = PromptContext(
        appType = AppType.UTILITY,
        targetAudience = "general users",
        complexity = Complexity.MEDIUM
    )
)
```

## Troubleshooting

### Common Issues

1. **Model Loading Fails**
   - Check model file exists in `models/` directory
   - Verify sufficient device memory
   - Ensure NDK is properly configured

2. **Slow Inference**
   - Reduce model complexity
   - Lower generation parameters
   - Check device specifications

3. **Invalid Code Generation**
   - Improve prompt engineering
   - Add validation rules
   - Implement fallback templates

### Debugging Tools

- Model loading diagnostics
- Inference performance metrics
- Response validation logs
- Error reporting and analytics