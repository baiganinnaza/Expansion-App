// Тест для проверки пути модели
fun main() {
    val modelFileName = "google_gemma-3n-E2B-it-Q2_K.gguf"
    val appDataPath = "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\app\\data"
    val modelPath = "$appDataPath\\models\\$modelFileName"
    
    println("Ожидаемый путь модели: $modelPath")
    
    val file = java.io.File(modelPath)
    println("Файл существует: ${file.exists()}")
    if (file.exists()) {
        println("Размер файла: ${file.length() / (1024*1024)} MB")
    }
    
    // Проверим возможные пути
    val possiblePaths = listOf(
        "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\models\\$modelFileName",
        "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\app\\models\\$modelFileName",
        "D:\\Users\\azaik\\AndroidStudioProjects\\ExpansionApp\\app\\src\\main\\assets\\models\\$modelFileName",
        modelPath
    )
    
    println("\nПроверка возможных путей:")
    possiblePaths.forEach { path ->
        val testFile = java.io.File(path)
        println("$path: ${if (testFile.exists()) "НАЙДЕН (${testFile.length()/(1024*1024)}MB)" else "НЕ НАЙДЕН"}")
    }
}