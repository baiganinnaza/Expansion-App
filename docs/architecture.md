# ExpansionApp Architecture

## Overview

ExpansionApp is an Android application built with modern Android development practices, following Clean Architecture principles and MVVM pattern. The app leverages AI to generate and customize mini-applications dynamically.

## Architecture Layers

### 1. Presentation Layer (`ui/`)

The presentation layer follows the MVVM pattern with Jetpack Compose for UI rendering.

#### Components:
- **Screens**: Main UI screens with ViewModels
  - `MainScreen` & `MainViewModel`: App entry point and navigation
  - `CreationScreen` & `CreationViewModel`: AI-powered app creation interface
  - `LibraryScreen` & `LibraryViewModel`: Created mini-apps library
  - `MiniAppScreen` & `MiniAppViewModel`: Dynamic mini-app execution

- **Components**: Reusable UI components
  - `common/`: Shared components (BottomNavigation, ErrorDialog, LoadingIndicator)
  - `dynamic/`: Dynamic UI components for AI-generated interfaces
  - `sensors/`: Hardware integration components (Camera, Audio, Location)

- **Navigation**: Compose Navigation with type-safe routing
- **Theme**: Material Design 3 theming system

### 2. Domain Layer (`domain/`)

Pure business logic layer with no Android dependencies.

#### Models:
- `MiniApp`: Core mini-application data structure
- `AIResponse`: AI processing result model
- `UserRequest`: User input processing model
- `UIComponent`: Dynamic UI component definitions
- `AppTemplate`: Pre-defined app templates

#### Repositories (Interfaces):
- `AIRepo`: AI processing operations
- `MiniAppRepo`: Mini-app persistence operations
- `TemplateRepo`: Template management operations

#### Use Cases:
- `ProcessUserInputUseCase`: Natural language processing
- `GenerateMAUC`: Mini-app generation logic
- `LoadMAUC` & `SaveMAUC`: Mini-app persistence
- `CustomizeUIUseCase`: Dynamic UI customization

### 3. Data Layer (`data/`)

Handles data sources and implements domain repositories.

#### AI Integration (`ai/`):
- `GemmaModelManager`: Local LLM model management
- `LLMInference`: AI inference engine
- `PromptProcessor`: Prompt engineering and processing
- `ResponseParser`: AI response parsing and validation

#### Local Storage (`local/`):
- **Database**: Room database with DAOs and entities
  - `ExpansionDatabase`: Main database configuration
  - `ComponentDao` & `MiniAppDao`: Data access objects
  - `ComponentEntity` & `MiniAppEntities`: Database entities

- **File Management**: `LocalFileManager` for asset handling
- **Preferences**: `AppPreferences` for user settings storage

#### Repository Implementations:
- `AIRepoImpl`: AI operations implementation
- `MiniAppRepoImpl`: Mini-app data operations
- `TemplateRepoImpl`: Template management implementation

### 4. Core Layer (`core/`)

Shared utilities and dependency injection.

#### Dependency Injection (`di/`):
- `AppModule`: Application-level dependencies
- `DataModule`: Data layer dependencies
- `AIModule`: AI-related dependencies
- `UIModule`: UI-specific dependencies

#### Utilities:
- `AudioUtils`: Audio recording and processing
- `ImageUtils`: Image manipulation utilities
- `FileUtils`: File system operations
- `PermissionUtils`: Runtime permission handling

#### Constants:
- `AppConstants`: Application-wide constants

## Technology Stack

### Core Technologies:
- **Kotlin**: Primary programming language
- **Jetpack Compose**: Modern UI toolkit
- **Coroutines**: Asynchronous programming
- **Hilt**: Dependency injection framework

### Architecture Components:
- **Navigation Compose**: Type-safe navigation
- **ViewModel**: UI state management
- **LiveData/StateFlow**: Reactive data streams
- **Room**: Local database
- **DataStore**: Preferences storage

### AI Integration:
- **Gemma Model**: Local language model
- **GGUF Format**: Optimized model format
- **JNI Bridge**: Native code integration
- **Custom Inference Engine**: AI processing pipeline

### Hardware Integration:
- **CameraX**: Camera functionality
- **MediaRecorder**: Audio recording
- **Location Services**: GPS integration
- **ML Kit**: Speech recognition

## Data Flow

1. **User Input**: User provides natural language request
2. **Intent Classification**: AI determines user intent
3. **Template Selection**: System selects appropriate template
4. **Code Generation**: AI generates UI and logic code
5. **Dynamic Rendering**: UI components are created and displayed
6. **Persistence**: Generated mini-app is saved locally
7. **Execution**: User can run and interact with created mini-app

## AI Integration Architecture

### Model Management:
- Local Gemma model stored in `models/` directory
- GGUF format for optimized inference
- C++ inference engine for performance
- Model loading and memory management

### Prompt Engineering:
- Structured prompt templates in `ai/prompts/`
- Context-aware prompt generation
- Response validation and parsing
- Error handling and fallback mechanisms

### Agent System:
- `SystemAgent`: Main AI coordination
- `IntentClassifier`: Natural language understanding
- `ActionExecutor`: Generated code execution

## Security Considerations

- Local AI processing (no data sent to external servers)
- Sandboxed mini-app execution
- Permission-based hardware access
- Secure file storage and access
- Input validation and sanitization

## Performance Optimizations

- Lazy loading of AI models
- Efficient UI composition with Compose
- Database indexing for fast queries
- Image and asset optimization
- Memory management for large models
- Background processing for AI operations

## Testing Strategy

- Unit tests for domain layer logic
- Integration tests for repository implementations
- UI tests with Compose testing framework
- AI model inference testing
- End-to-end workflow testing