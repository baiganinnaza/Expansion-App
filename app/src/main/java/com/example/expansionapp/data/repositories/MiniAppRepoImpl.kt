package com.example.expansionapp.data.repositories

import com.example.expansionapp.data.local.database.dao.ComponentDao
import com.example.expansionapp.data.local.database.dao.MiniAppDao
import com.example.expansionapp.data.local.database.entities.MiniAppEntity
import com.example.expansionapp.data.local.database.entities.ComponentEntity
import com.example.expansionapp.data.local.filemanager.LocalFileManager
import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.models.UIComponent
import com.example.expansionapp.domain.repositories.MiniAppRepository
// import com.example.expansionapp.core.di.IoDispatcher
import kotlinx.coroutines.Dispatchers
import com.example.expansionapp.domain.models.ComponentType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import com.google.gson.Gson
import android.content.Context

class MiniAppRepositoryImpl @Inject constructor(
    private val miniAppDao: MiniAppDao,
    private val componentDao: ComponentDao,
    private val fileManager: LocalFileManager,
    private val context: Context,
    private val gson: Gson
    // @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : MiniAppRepository {
    
    private val miniAppsDir = File(context.filesDir, "generated_apps").apply {
        if (!exists()) mkdirs()
    }

    override fun getAllMiniApps(): Flow<List<MiniApp>> {
        return miniAppDao.getAllMiniApps().map { entities ->
            entities.map { entity ->
                val components = componentDao.getComponentsForApp(entity.id)
                entity.toDomainModel(components.map { it.toDomainModel() })
            }
        }
    }

    override suspend fun getMiniAppById(id: String): MiniApp? = withContext(Dispatchers.IO) {
        // First try to load from JSON
        try {
            val file = File(miniAppsDir, "$id.json")
            if (file.exists()) {
                val json = file.readText()
                val miniApp = gson.fromJson(json, MiniApp::class.java)
                android.util.Log.d("MiniAppRepository", "Loaded MiniApp $id with ${miniApp.components.size} components from JSON")
                return@withContext miniApp
            }
        } catch (e: Exception) {
            android.util.Log.w("MiniAppRepository", "Failed to load MiniApp $id from JSON, trying database", e)
        }
        
        // Fallback to database
        val entity = miniAppDao.getMiniAppById(id) ?: return@withContext null
        val components = componentDao.getComponentsForApp(id)
        entity.toDomainModel(components.map { it.toDomainModel() })
    }

    override suspend fun saveMiniApp(miniApp: MiniApp): Boolean = withContext(Dispatchers.IO) {
        try {
            // Use JSON storage for generated apps
            val file = File(miniAppsDir, "${miniApp.id}.json")
            val json = gson.toJson(miniApp)
            file.writeText(json)
            android.util.Log.d("MiniAppRepository", "Saved MiniApp ${miniApp.id} with ${miniApp.components.size} components to JSON")
            
            // Also save to Room database for compatibility
            try {
                miniAppDao.insertMiniApp(miniApp.toEntity())

                // Save components
                miniApp.components.forEach { component ->
                    componentDao.insertComponent(component.toEntity(miniApp.id))
                }

                // Save code files
                saveMiniAppFiles(miniApp)
            } catch (e: Exception) {
                android.util.Log.w("MiniAppRepository", "Room database save failed, but JSON save succeeded", e)
            }

            true
        } catch (e: Exception) {
            android.util.Log.e("MiniAppRepository", "Failed to save MiniApp ${miniApp.id}", e)
            false
        }
    }

    override suspend fun updateMiniApp(miniApp: MiniApp): Boolean = withContext(Dispatchers.IO) {
        try {
            // Update database
            miniAppDao.updateMiniApp(miniApp.toEntity())

            // Delete old components and insert new ones
            componentDao.deleteComponentsForApp(miniApp.id)
            miniApp.components.forEach { component ->
                componentDao.insertComponent(component.toEntity(miniApp.id))
            }

            // Update files
            saveMiniAppFiles(miniApp)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun deleteMiniApp(id: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // Delete from database
            miniAppDao.deleteMiniApp(id)
            componentDao.deleteComponentsForApp(id)

            // Delete files
            fileManager.deleteAppDirectory(id)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun exportMiniApp(id: String, outputPath: String): File? = withContext(Dispatchers.IO) {
        val miniApp = getMiniAppById(id) ?: return@withContext null

        try {
            // Create export directory
            val exportDir = File(outputPath, miniApp.name.replace(" ", "_"))
            exportDir.mkdirs()

            // Export main activity
            val mainActivity = generateMainActivity(miniApp)
            File(exportDir, "MainActivity.kt").writeText(mainActivity)

            // Export components
            miniApp.components.forEach { component ->
                val fileName = "${component.name}.kt"
                File(exportDir, fileName).writeText(component.code)
            }

            // Export build.gradle
            val buildGradle = generateBuildGradle(miniApp)
            File(exportDir, "build.gradle.kts").writeText(buildGradle)

            // Export manifest additions
            val manifestAdditions = generateManifestAdditions(miniApp)
            File(exportDir, "manifest_additions.xml").writeText(manifestAdditions)

            // Create zip file
            val zipFile = File(outputPath, "${miniApp.name.replace(" ", "_")}.zip")
            fileManager.createZipFromDirectory(exportDir, zipFile)

            // Clean up temp directory
            exportDir.deleteRecursively()

            zipFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun importMiniApp(file: File): MiniApp? = withContext(Dispatchers.IO) {
        // TODO: Implement import functionality
        null
    }

    override fun searchMiniApps(query: String): Flow<List<MiniApp>> {
        return miniAppDao.searchMiniApps(query).map { entities ->
            entities.map { entity ->
                val components = componentDao.getComponentsForApp(entity.id)
                entity.toDomainModel(components.map { it.toDomainModel() })
            }
        }
    }

    override suspend fun getMiniAppsByType(type: String): List<MiniApp> = withContext(Dispatchers.IO) {
        miniAppDao.getMiniAppsByType(type).map { entity ->
            val components = componentDao.getComponentsForApp(entity.id)
            entity.toDomainModel(components.map { it.toDomainModel() })
        }
    }

    private suspend fun saveMiniAppFiles(miniApp: MiniApp) {
        val appDir = fileManager.getAppDirectory(miniApp.id)

        // Save metadata
        val metadata = mapOf(
            "name" to miniApp.name,
            "description" to miniApp.description,
            "type" to miniApp.type,
            "createdAt" to miniApp.createdAt,
            "lastModified" to miniApp.lastModified
        )
        fileManager.saveJson(File(appDir, "metadata.json"), metadata)

        // Save components
        miniApp.components.forEach { component ->
            val componentFile = File(appDir, "${component.name}.kt")
            componentFile.writeText(component.code)
        }
    }

    private fun generateMainActivity(miniApp: MiniApp): String {
        return """
            package com.example.expansionapp.generated.${miniApp.name.toLowerCase().replace(" ", "")}
            
            import android.os.Bundle
            import androidx.activity.ComponentActivity
            import androidx.activity.compose.setContent
            import androidx.compose.material3.MaterialTheme
            import androidx.compose.material3.Surface
            
            class MainActivity : ComponentActivity() {
                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    setContent {
                        MaterialTheme {
                            Surface {
                                ${miniApp.components.firstOrNull()?.name ?: "MainScreen"}()
                            }
                        }
                    }
                }
            }
        """.trimIndent()
    }

    private fun generateBuildGradle(miniApp: MiniApp): String {
        val dependencies = extractDependencies(miniApp)

        return """
            plugins {
                id("com.android.application")
                id("org.jetbrains.kotlin.android")
            }
            
            android {
                namespace = "com.example.expansionapp.generated.${miniApp.name.toLowerCase().replace(" ", "")}"
                compileSdk = 34
                
                defaultConfig {
                    applicationId = "com.example.expansionapp.generated.${miniApp.name.toLowerCase().replace(" ", "")}"
                    minSdk = 26
                    targetSdk = 34
                    versionCode = 1
                    versionName = "1.0"
                }
                
                buildFeatures {
                    compose = true
                }
                
                composeOptions {
                    kotlinCompilerExtensionVersion = "1.5.8"
                }
            }
            
            dependencies {
                implementation("androidx.core:core-ktx:1.12.0")
                implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
                implementation("androidx.activity:activity-compose:1.8.2")
                implementation("androidx.compose.ui:ui:1.5.4")
                implementation("androidx.compose.material3:material3:1.1.2")
                ${dependencies.joinToString("\n                ") { "implementation(\"$it\")" }}
            }
        """.trimIndent()
    }

    private fun generateManifestAdditions(miniApp: MiniApp): String {
        val permissions = extractPermissions(miniApp)

        return """
            <!-- Add these to your AndroidManifest.xml -->
            ${permissions.joinToString("\n") { "<uses-permission android:name=\"$it\" />" }}
        """.trimIndent()
    }

    private fun extractDependencies(miniApp: MiniApp): List<String> {
        val dependencies = mutableSetOf<String>()

        miniApp.components.forEach { component ->
            when {
                component.code.contains("CameraX") -> {
                    dependencies.add("androidx.camera:camera-camera2:1.3.1")
                    dependencies.add("androidx.camera:camera-lifecycle:1.3.1")
                    dependencies.add("androidx.camera:camera-view:1.3.1")
                }
                component.code.contains("Room") -> {
                    dependencies.add("androidx.room:room-runtime:2.6.1")
                    dependencies.add("androidx.room:room-ktx:2.6.1")
                }
            }
        }

        return dependencies.toList()
    }

    private fun extractPermissions(miniApp: MiniApp): List<String> {
        val permissions = mutableSetOf<String>()

        miniApp.components.forEach { component ->
            when {
                component.code.contains("CAMERA") -> permissions.add("android.permission.CAMERA")
                component.code.contains("LOCATION") -> {
                    permissions.add("android.permission.ACCESS_FINE_LOCATION")
                    permissions.add("android.permission.ACCESS_COARSE_LOCATION")
                }
                component.code.contains("RECORD_AUDIO") -> permissions.add("android.permission.RECORD_AUDIO")
            }
        }

        return permissions.toList()
    }
}

// Extension functions to convert between domain and entity models
private fun MiniApp.toEntity(): MiniAppEntity {
    return MiniAppEntity(
        id = id,
        name = name,
        description = description,
        type = type,
        iconPath = null,
        createdAt = createdAt,
        lastModified = lastModified
    )
}

private fun MiniAppEntity.toDomainModel(components: List<UIComponent>): MiniApp {
    return MiniApp(
        id = id,
        name = name,
        description = description,
        type = type,
        components = components,
        createdAt = createdAt,
        lastModified = lastModified
    )
}

private fun UIComponent.toEntity(appId: String): ComponentEntity {
    return ComponentEntity(
        id = id,
        appId = appId,
        name = name,
        type = type.name,
        code = code,
        properties = properties.toString() // Convert to JSON string in real implementation
    )
}

private fun ComponentEntity.toDomainModel(): UIComponent {
    return UIComponent(
        id = id,
        name = name,
        type = ComponentType.valueOf(type),
        code = code,
        properties = emptyMap() // Parse from JSON in real implementation
    )
}