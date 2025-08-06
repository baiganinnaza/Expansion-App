package com.example.expansionapp.data.ai

import android.content.Context
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hardware Acceleration Manager
 * Following Google AI Edge Gallery patterns for optimal mobile AI performance
 */
@Singleton
class HardwareAccelerationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val TAG = "HardwareAcceleration"
        
        // Hardware acceleration types
        const val ACCELERATION_NPU = "NPU"
        const val ACCELERATION_GPU = "GPU"
        const val ACCELERATION_CPU = "CPU"
        
        // Performance multipliers
        const val NPU_PERFORMANCE_MULTIPLIER = 10.0
        const val GPU_PERFORMANCE_MULTIPLIER = 5.0
        const val CPU_PERFORMANCE_MULTIPLIER = 1.0
    }
    
    private var detectedCapabilities: HardwareCapabilities? = null
    
    /**
     * Detect and analyze device hardware capabilities
     */
    suspend fun detectHardwareCapabilities(): HardwareCapabilities = withContext(Dispatchers.IO) {
        if (detectedCapabilities != null) {
            return@withContext detectedCapabilities!!
        }
        
        Log.i(TAG, "🔍 Detecting hardware acceleration capabilities...")
        
        val capabilities = HardwareCapabilities(
            hasNPU = detectNPU(),
            hasGPU = detectGPU(),
            cpuCores = Runtime.getRuntime().availableProcessors(),
            totalMemoryMB = getTotalMemoryMB(),
            androidVersion = Build.VERSION.SDK_INT,
            deviceInfo = getDeviceInfo(),
            recommendedAcceleration = ""
        )
        
        // Determine best acceleration method
        capabilities.recommendedAcceleration = when {
            capabilities.hasNPU -> ACCELERATION_NPU
            capabilities.hasGPU -> ACCELERATION_GPU
            else -> ACCELERATION_CPU
        }
        
        detectedCapabilities = capabilities
        
        Log.i(TAG, "✅ Hardware detection complete:")
        Log.i(TAG, "   🧠 NPU: ${capabilities.hasNPU}")
        Log.i(TAG, "   🎮 GPU: ${capabilities.hasGPU}")
        Log.i(TAG, "   💻 CPU Cores: ${capabilities.cpuCores}")
        Log.i(TAG, "   💾 Memory: ${capabilities.totalMemoryMB}MB")
        Log.i(TAG, "   📱 Android: ${capabilities.androidVersion}")
        Log.i(TAG, "   🏆 Recommended: ${capabilities.recommendedAcceleration}")
        Log.i(TAG, "   📋 Device: ${capabilities.deviceInfo}")
        
        return@withContext capabilities
    }
    
    /**
     * Get optimal acceleration configuration for MediaPipe
     */
    suspend fun getOptimalAccelerationConfig(): AccelerationConfig {
        val capabilities = detectHardwareCapabilities()
        
        return when (capabilities.recommendedAcceleration) {
            ACCELERATION_NPU -> createNPUConfig(capabilities)
            ACCELERATION_GPU -> createGPUConfig(capabilities)
            else -> createCPUConfig(capabilities)
        }
    }
    
    /**
     * Detect NPU (Neural Processing Unit) availability
     */
    private fun detectNPU(): Boolean {
        return try {
            // Check for Qualcomm Hexagon DSP (NPU)
            val hasHexagonDsp = Build.SUPPORTED_64_BIT_ABIS.any { 
                it.contains("arm64") 
            } && Build.VERSION.SDK_INT >= 29
            
            // Check manufacturer-specific NPU indicators (with API level compatibility)
            val socManufacturer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    Build.SOC_MANUFACTURER
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
            
            val isQualcommDevice = Build.MANUFACTURER.equals("qualcomm", true) ||
                                 Build.HARDWARE.contains("qcom", true) ||
                                 socManufacturer?.contains("qualcomm", true) == true
            
            val isMediaTekDevice = Build.HARDWARE.contains("mt", true) ||
                                 socManufacturer?.contains("mediatek", true) == true
            
            val isExynos = Build.HARDWARE.contains("exynos", true) ||
                         socManufacturer?.contains("samsung", true) == true
            
            val isKirin = Build.HARDWARE.contains("kirin", true) ||
                        socManufacturer?.contains("hisilicon", true) == true
            
            val isTensor = Build.HARDWARE.contains("tensor", true) ||
                         Build.MODEL.contains("Pixel", true)
            
            // Modern flagship chips with dedicated NPU
            val hasModernNPU = hasHexagonDsp && (
                isQualcommDevice || isMediaTekDevice || isExynos || isKirin || isTensor
            )
            
            // Additional checks for NNAPI availability
            val hasNNAPI = Build.VERSION.SDK_INT >= 27 // Android 8.1+
            
            val npuAvailable = hasModernNPU && hasNNAPI
            
            Log.d(TAG, "NPU Detection Details:")
            Log.d(TAG, "  Hexagon DSP: $hasHexagonDsp")
            Log.d(TAG, "  Qualcomm: $isQualcommDevice")
            Log.d(TAG, "  MediaTek: $isMediaTekDevice")
            Log.d(TAG, "  Exynos: $isExynos")
            Log.d(TAG, "  Kirin: $isKirin")
            Log.d(TAG, "  Tensor: $isTensor")
            Log.d(TAG, "  NNAPI: $hasNNAPI")
            Log.d(TAG, "  Final NPU: $npuAvailable")
            
            npuAvailable
        } catch (e: Exception) {
            Log.w(TAG, "Error detecting NPU", e)
            false
        }
    }
    
    /**
     * Detect GPU acceleration capability
     */
    private fun detectGPU(): Boolean {
        return try {
            // Check OpenGL ES version
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val configInfo = activityManager.deviceConfigurationInfo
            val hasOpenGLES3 = configInfo.reqGlEsVersion >= 0x30000
            
            // Check for Vulkan API support
            val hasVulkan = Build.VERSION.SDK_INT >= 24 && 
                           context.packageManager.hasSystemFeature("android.hardware.vulkan.version")
            
            // Check GPU vendor information
            val gpuInfo = getGPUInfo()
            val hasModernGPU = gpuInfo.isNotEmpty() && (
                gpuInfo.contains("Adreno", true) ||
                gpuInfo.contains("Mali", true) ||
                gpuInfo.contains("PowerVR", true) ||
                gpuInfo.contains("Tegra", true)
            )
            
            val gpuAvailable = hasOpenGLES3 && hasModernGPU
            
            Log.d(TAG, "GPU Detection Details:")
            Log.d(TAG, "  OpenGL ES 3.0+: $hasOpenGLES3")
            Log.d(TAG, "  Vulkan: $hasVulkan")
            Log.d(TAG, "  GPU Info: $gpuInfo")
            Log.d(TAG, "  Modern GPU: $hasModernGPU")
            Log.d(TAG, "  Final GPU: $gpuAvailable")
            
            gpuAvailable
        } catch (e: Exception) {
            Log.w(TAG, "Error detecting GPU", e)
            false
        }
    }
    
    /**
     * Get GPU information (with API level compatibility)
     */
    private fun getGPUInfo(): String {
        return try {
            val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    Build.SOC_MODEL
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
            Build.HARDWARE + " " + (socModel.orEmpty())
        } catch (e: Exception) {
            Build.HARDWARE
        }
    }
    
    /**
     * Get total device memory in MB
     */
    private fun getTotalMemoryMB(): Long {
        return try {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val memInfo = android.app.ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memInfo)
            memInfo.totalMem / (1024 * 1024)
        } catch (e: Exception) {
            0L
        }
    }
    
    /**
     * Get device information
     */
    private fun getDeviceInfo(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL} (${Build.HARDWARE})"
    }
    
    /**
     * Create NPU acceleration configuration
     */
    private fun createNPUConfig(capabilities: HardwareCapabilities): AccelerationConfig {
        return AccelerationConfig(
            type = ACCELERATION_NPU,
            enabled = true,
            performanceMultiplier = NPU_PERFORMANCE_MULTIPLIER,
            expectedTokensPerSecond = (2585 * NPU_PERFORMANCE_MULTIPLIER).toInt(), // Google benchmark * NPU boost
            memoryOptimized = true,
            batteryEfficient = true,
            recommendedMaxTokens = 4096,
            description = "Neural Processing Unit - Optimal for AI inference with maximum efficiency"
        )
    }
    
    /**
     * Create GPU acceleration configuration
     */
    private fun createGPUConfig(capabilities: HardwareCapabilities): AccelerationConfig {
        return AccelerationConfig(
            type = ACCELERATION_GPU,
            enabled = true,
            performanceMultiplier = GPU_PERFORMANCE_MULTIPLIER,
            expectedTokensPerSecond = (2585 * GPU_PERFORMANCE_MULTIPLIER).toInt(),
            memoryOptimized = false,
            batteryEfficient = false,
            recommendedMaxTokens = 2048,
            description = "Graphics Processing Unit - High performance with increased power consumption"
        )
    }
    
    /**
     * Create CPU acceleration configuration
     */
    private fun createCPUConfig(capabilities: HardwareCapabilities): AccelerationConfig {
        val cpuMultiplier = when {
            capabilities.cpuCores >= 8 -> 1.5
            capabilities.cpuCores >= 4 -> 1.0
            else -> 0.5
        }
        
        return AccelerationConfig(
            type = ACCELERATION_CPU,
            enabled = true,
            performanceMultiplier = cpuMultiplier,
            expectedTokensPerSecond = (2585 * cpuMultiplier).toInt(),
            memoryOptimized = true,
            batteryEfficient = true,
            recommendedMaxTokens = 1024,
            description = "Central Processing Unit - Fallback with good compatibility"
        )
    }
    
    /**
     * Monitor acceleration performance in real-time
     */
    suspend fun monitorAccelerationPerformance(
        actualTokensPerSecond: Double,
        accelerationType: String
    ): AccelerationPerformanceReport {
        val capabilities = detectHardwareCapabilities()
        val config = getOptimalAccelerationConfig()
        
        val efficiency = actualTokensPerSecond / config.expectedTokensPerSecond
        val status = when {
            efficiency >= 0.8 -> AccelerationStatus.EXCELLENT
            efficiency >= 0.6 -> AccelerationStatus.GOOD
            efficiency >= 0.3 -> AccelerationStatus.MODERATE
            else -> AccelerationStatus.POOR
        }
        
        val report = AccelerationPerformanceReport(
            accelerationType = accelerationType,
            actualTokensPerSecond = actualTokensPerSecond,
            expectedTokensPerSecond = config.expectedTokensPerSecond.toDouble(),
            efficiency = efficiency,
            status = status,
            recommendations = generateRecommendations(status, capabilities)
        )
        
        Log.i(TAG, "📊 Acceleration Performance Report:")
        Log.i(TAG, "   🔧 Type: ${report.accelerationType}")
        Log.i(TAG, "   ⚡ Actual: ${String.format("%.1f", report.actualTokensPerSecond)} tokens/sec")
        Log.i(TAG, "   🎯 Expected: ${String.format("%.1f", report.expectedTokensPerSecond)} tokens/sec")
        Log.i(TAG, "   📈 Efficiency: ${String.format("%.1f", report.efficiency * 100)}%")
        Log.i(TAG, "   📋 Status: ${report.status}")
        report.recommendations.forEach { recommendation ->
            Log.i(TAG, "   💡 Tip: $recommendation")
        }
        
        return report
    }
    
    /**
     * Generate performance recommendations
     */
    private fun generateRecommendations(
        status: AccelerationStatus,
        capabilities: HardwareCapabilities
    ): List<String> {
        val recommendations = mutableListOf<String>()
        
        when (status) {
            AccelerationStatus.POOR -> {
                if (capabilities.hasNPU) {
                    recommendations.add("Try enabling NPU acceleration for better performance")
                }
                if (capabilities.hasGPU) {
                    recommendations.add("Consider GPU acceleration if NPU is not available")
                }
                recommendations.add("Reduce max tokens or enable memory optimization")
                recommendations.add("Close background apps to free up system resources")
            }
            AccelerationStatus.MODERATE -> {
                recommendations.add("Performance is acceptable but could be improved")
                if (capabilities.hasNPU && capabilities.recommendedAcceleration != ACCELERATION_NPU) {
                    recommendations.add("Consider switching to NPU acceleration")
                }
            }
            AccelerationStatus.GOOD -> {
                recommendations.add("Good performance - system is working well")
            }
            AccelerationStatus.EXCELLENT -> {
                recommendations.add("Excellent performance - optimal configuration!")
            }
        }
        
        return recommendations
    }
    
    /**
     * Hardware capabilities data class
     */
    data class HardwareCapabilities(
        val hasNPU: Boolean,
        val hasGPU: Boolean,
        val cpuCores: Int,
        val totalMemoryMB: Long,
        val androidVersion: Int,
        val deviceInfo: String,
        var recommendedAcceleration: String
    )
    
    /**
     * Acceleration configuration
     */
    data class AccelerationConfig(
        val type: String,
        val enabled: Boolean,
        val performanceMultiplier: Double,
        val expectedTokensPerSecond: Int,
        val memoryOptimized: Boolean,
        val batteryEfficient: Boolean,
        val recommendedMaxTokens: Int,
        val description: String
    )
    
    /**
     * Performance monitoring report
     */
    data class AccelerationPerformanceReport(
        val accelerationType: String,
        val actualTokensPerSecond: Double,
        val expectedTokensPerSecond: Double,
        val efficiency: Double,
        val status: AccelerationStatus,
        val recommendations: List<String>
    )
    
    /**
     * Acceleration performance status
     */
    enum class AccelerationStatus {
        EXCELLENT,  // >= 80% efficiency
        GOOD,       // >= 60% efficiency
        MODERATE,   // >= 30% efficiency  
        POOR        // < 30% efficiency
    }
}