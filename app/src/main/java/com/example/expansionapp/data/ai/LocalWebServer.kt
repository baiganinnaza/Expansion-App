package com.example.expansionapp.data.ai

import android.content.Context
import android.util.Log
import com.example.expansionapp.domain.models.WebApp
import com.example.expansionapp.domain.models.WebAppLaunchResult
import com.example.expansionapp.domain.models.WebServerConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Локальный веб-сервер для Android
 * Запускает HTML/CSS/JS приложения без внешних зависимостей
 * Альтернатива сложной Kotlin компиляции
 */
@Singleton
class LocalWebServer @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "LocalWebServer"
        private const val DEFAULT_PORT = 8000
        private const val SERVER_THREAD_NAME = "WebServer"
    }
    
    private val runningServers = ConcurrentHashMap<String, ServerInstance>()
    private val webAppFiles = ConcurrentHashMap<String, File>()
    
    /**
     * Запускает веб-приложение на локальном сервере
     */
    suspend fun launchWebApp(
        webApp: WebApp,
        config: WebServerConfig = WebServerConfig()
    ): WebAppLaunchResult = withContext(Dispatchers.IO) {
        
        Log.i(TAG, "🌐 Launching web app: ${webApp.name} on port ${config.port}")
        
        try {
            // 1. Сохраняем HTML файл
            val htmlFile = saveWebAppToFile(webApp)
            webAppFiles[webApp.id] = htmlFile
            
            // 2. Находим свободный порт
            val availablePort = findAvailablePort(config.port)
            
            // 3. Запускаем сервер
            val serverInstance = startServer(webApp, htmlFile, availablePort, config)
            runningServers[webApp.id] = serverInstance
            
            val actualFileName = htmlFile.name
            val url = "http://localhost:$availablePort/$actualFileName"
            Log.i(TAG, "✅ Web app launched at: $url")
            
            WebAppLaunchResult.Success(
                url = url,
                port = availablePort,
                serverPid = serverInstance.thread.id.toInt()
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to launch web app", e)
            WebAppLaunchResult.Error(
                error = "Launch failed: ${e.message}",
                details = e.stackTraceToString()
            )
        }
    }
    
    /**
     * Сохраняет веб-приложение в файл
     */
    private suspend fun saveWebAppToFile(webApp: WebApp): File = withContext(Dispatchers.IO) {
        
        val webAppsDir = File(context.filesDir, "webapps")
        if (!webAppsDir.exists()) {
            webAppsDir.mkdirs()
        }
        
        val htmlFile = File(webAppsDir, "${webApp.id}_${webApp.fileName}")
        
        htmlFile.writeText(webApp.htmlCode, Charsets.UTF_8)
        
        Log.d(TAG, "💾 Saved web app to: ${htmlFile.absolutePath} (${htmlFile.length()} bytes)")
        
        return@withContext htmlFile
    }
    
    /**
     * Находит доступный порт
     */
    private fun findAvailablePort(preferredPort: Int): Int {
        for (port in preferredPort..(preferredPort + 100)) {
            try {
                ServerSocket(port).use { return port }
            } catch (e: IOException) {
                // Port is in use, try next
            }
        }
        throw IOException("No available ports found in range ${preferredPort}-${preferredPort + 100}")
    }
    
    /**
     * Запускает HTTP сервер
     */
    private fun startServer(
        webApp: WebApp,
        htmlFile: File,
        port: Int,
        config: WebServerConfig
    ): ServerInstance {
        
        val serverSocket = ServerSocket(port)
        val serverThread = Thread({
            runServer(serverSocket, htmlFile, config, webApp)
        }, "$SERVER_THREAD_NAME-${webApp.id}")
        
        serverThread.start()
        
        Log.i(TAG, "🚀 Started HTTP server for ${webApp.name} on port $port")
        
        return ServerInstance(
            thread = serverThread,
            socket = serverSocket,
            port = port,
            webAppId = webApp.id
        )
    }
    
    /**
     * Главный цикл HTTP сервера
     */
    private fun runServer(
        serverSocket: ServerSocket,
        htmlFile: File,
        config: WebServerConfig,
        webApp: WebApp
    ) {
        try {
            while (!Thread.currentThread().isInterrupted && !serverSocket.isClosed) {
                try {
                    val clientSocket = serverSocket.accept()
                    Thread {
                        handleRequest(clientSocket, htmlFile, config, webApp)
                    }.start()
                } catch (e: IOException) {
                    if (!serverSocket.isClosed) {
                        Log.w(TAG, "Server accept error", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Server error", e)
        } finally {
            try {
                serverSocket.close()
            } catch (e: IOException) {
                Log.w(TAG, "Error closing server socket", e)
            }
        }
    }
    
    /**
     * Обрабатывает HTTP запрос
     */
    private fun handleRequest(
        clientSocket: Socket,
        htmlFile: File,
        config: WebServerConfig,
        webApp: WebApp
    ) {
        try {
            clientSocket.use { socket ->
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                val writer = OutputStreamWriter(socket.getOutputStream())
                
                val requestLine = reader.readLine()
                if (requestLine == null) return
                
                val parts = requestLine.split(" ")
                if (parts.size < 3) return
                
                val method = parts[0]
                val path = parts[1]
                
                // Skip headers
                while (true) {
                    val line = reader.readLine()
                    if (line.isNullOrEmpty()) break
                }
                
                when (method) {
                    "GET" -> handleGetRequest(writer, path, htmlFile, config, webApp)
                    "OPTIONS" -> handleOptionsRequest(writer, config)
                    else -> handleNotFound(writer)
                }
                
                writer.flush()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error handling request", e)
        }
    }
    
    /**
     * Обрабатывает GET запрос
     */
    private fun handleGetRequest(
        writer: OutputStreamWriter,
        path: String,
        htmlFile: File,
        config: WebServerConfig,
        webApp: WebApp
    ) {
        when {
            path == "/" || path == "/${webApp.fileName}" || path == "/${htmlFile.name}" -> {
                // Возвращаем HTML файл - проверяем все возможные пути
                val content = htmlFile.readText(Charsets.UTF_8)
                sendResponse(writer, 200, "text/html", content, config)
            }
            path == "/api/status" -> {
                // API для проверки статуса
                val status = """{"status":"running","app":"${webApp.name}","id":"${webApp.id}"}"""
                sendResponse(writer, 200, "application/json", status, config)
            }
            else -> {
                handleNotFound(writer)
            }
        }
    }
    
    /**
     * Обрабатывает OPTIONS запрос (CORS)
     */
    private fun handleOptionsRequest(writer: OutputStreamWriter, config: WebServerConfig) {
        writer.write("HTTP/1.1 200 OK\r\n")
        if (config.enableCORS) {
            writer.write("Access-Control-Allow-Origin: *\r\n")
            writer.write("Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n")
            writer.write("Access-Control-Allow-Headers: Content-Type\r\n")
        }
        writer.write("Content-Length: 0\r\n")
        writer.write("\r\n")
    }
    
    /**
     * Обрабатывает 404 ошибки
     */
    private fun handleNotFound(writer: OutputStreamWriter) {
        val content = """
            <!DOCTYPE html>
            <html>
            <head><title>404 Not Found</title></head>
            <body>
                <h1>404 - Page Not Found</h1>
                <p>The requested resource was not found on this server.</p>
            </body>
            </html>
        """.trimIndent()
        
        sendResponse(writer, 404, "text/html", content, WebServerConfig())
    }
    
    /**
     * Отправляет HTTP ответ
     */
    private fun sendResponse(
        writer: OutputStreamWriter,
        statusCode: Int,
        contentType: String,
        content: String,
        config: WebServerConfig
    ) {
        val statusText = when (statusCode) {
            200 -> "OK"
            404 -> "Not Found"
            500 -> "Internal Server Error"
            else -> "Unknown"
        }
        
        writer.write("HTTP/1.1 $statusCode $statusText\r\n")
        writer.write("Content-Type: $contentType; charset=utf-8\r\n")
        writer.write("Content-Length: ${content.toByteArray(Charsets.UTF_8).size}\r\n")
        
        if (config.enableCORS) {
            writer.write("Access-Control-Allow-Origin: *\r\n")
        }
        
        config.customHeaders.forEach { (key, value) ->
            writer.write("$key: $value\r\n")
        }
        
        writer.write("\r\n")
        writer.write(content)
    }
    
    /**
     * Останавливает веб-приложение
     */
    suspend fun stopWebApp(webAppId: String): Boolean = withContext(Dispatchers.IO) {
        
        val serverInstance = runningServers.remove(webAppId)
        
        if (serverInstance != null) {
            try {
                serverInstance.socket.close()
                serverInstance.thread.interrupt()
                
                // Удаляем файл приложения
                webAppFiles.remove(webAppId)?.delete()
                
                Log.i(TAG, "🛑 Stopped web app: $webAppId")
                return@withContext true
                
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping web app", e)
            }
        }
        
        return@withContext false
    }
    
    /**
     * Останавливает все запущенные приложения
     */
    suspend fun stopAllWebApps() = withContext(Dispatchers.IO) {
        
        val webAppIds = runningServers.keys.toList()
        var stopped = 0
        
        webAppIds.forEach { webAppId ->
            if (stopWebApp(webAppId)) {
                stopped++
            }
        }
        
        Log.i(TAG, "🛑 Stopped $stopped web apps")
    }
    
    /**
     * Проверяет, запущено ли приложение
     */
    fun isWebAppRunning(webAppId: String): Boolean {
        return runningServers.containsKey(webAppId)
    }
    
    /**
     * Получает URL запущенного приложения
     */
    fun getWebAppUrl(webAppId: String): String? {
        val serverInstance = runningServers[webAppId]
        val webAppFile = webAppFiles[webAppId]
        return if (serverInstance != null && webAppFile != null) {
            "http://localhost:${serverInstance.port}/${webAppFile.name}"
        } else null
    }
    
    /**
     * Получает список запущенных приложений
     */
    fun getRunningWebApps(): List<String> {
        return runningServers.keys.toList()
    }
}

/**
 * Экземпляр запущенного сервера
 */
private data class ServerInstance(
    val thread: Thread,
    val socket: ServerSocket,
    val port: Int,
    val webAppId: String
)

// WebAppLaunchResult moved to domain.models package