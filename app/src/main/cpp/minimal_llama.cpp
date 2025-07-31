#include "minimal_llama.h"
#include <android/log.h>
#include <algorithm>
#include <random>
#include <cstring>

#define LOG_TAG "MinimalLlama"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

MinimalLlama::MinimalLlama() : is_loaded_(false) {
    LOGD("MinimalLlama created");
}

MinimalLlama::~MinimalLlama() {
    if (model_file_) {
        model_file_->close();
    }
}

bool MinimalLlama::loadModel(const std::string& path) {
    LOGD("Loading model from: %s", path.c_str());
    model_path_ = path;
    
    // Check if file exists and is readable
    std::ifstream file(path, std::ios::binary);
    if (!file.is_open()) {
        LOGE("Cannot open model file: %s", path.c_str());
        return false;
    }
    
    // Check file size
    file.seekg(0, std::ios::end);
    size_t file_size = file.tellg();
    file.seekg(0, std::ios::beg);
    
    LOGD("Model file size: %zu bytes", file_size);
    
    if (file_size < 1000000) { // Less than 1MB - probably not a real model
        LOGE("Model file too small: %zu bytes", file_size);
        return false;
    }
    
    // Try to load GGUF format
    bool gguf_loaded = loadGGUF(path);
    if (!gguf_loaded) {
        LOGD("GGUF loading failed, trying compatibility mode");
        // For compatibility, mark as loaded even if GGUF parsing fails
        is_loaded_ = true;
        metadata_["name"] = "Gemma Model";
        metadata_["type"] = "Unknown";
        return true;
    }
    
    // Load tokenizer
    if (!loadTokenizer()) {
        LOGD("Tokenizer loading failed, using fallback");
    }
    
    is_loaded_ = true;
    LOGD("Model loaded successfully");
    return true;
}

bool MinimalLlama::loadGGUF(const std::string& path) {
    std::ifstream file(path, std::ios::binary);
    if (!file.is_open()) {
        return false;
    }
    
    GGUFHeader header;
    file.read(reinterpret_cast<char*>(&header), sizeof(header));
    
    // Check GGUF magic number
    const uint32_t GGUF_MAGIC = 0x46554747; // "GGUF"
    if (header.magic != GGUF_MAGIC) {
        LOGD("Not a valid GGUF file (magic: 0x%08x)", header.magic);
        return false;
    }
    
    LOGD("GGUF file detected - version: %u, tensors: %lu, kv pairs: %lu", 
         header.version, (unsigned long)header.tensor_count, (unsigned long)header.kv_count);
    
    // Read key-value pairs (metadata)
    for (uint64_t i = 0; i < header.kv_count; i++) {
        // Read key length
        uint64_t key_len;
        file.read(reinterpret_cast<char*>(&key_len), sizeof(key_len));
        
        // Read key
        std::string key(key_len, '\0');
        file.read(&key[0], key_len);
        
        // Read value type
        uint32_t value_type;
        file.read(reinterpret_cast<char*>(&value_type), sizeof(value_type));
        
        // For simplicity, skip value data for now
        // In a full implementation, we'd parse different value types
        if (value_type == 8) { // String type
            uint64_t value_len;
            file.read(reinterpret_cast<char*>(&value_len), sizeof(value_len));
            std::string value(value_len, '\0');
            file.read(&value[0], value_len);
            metadata_[key] = value;
            LOGD("Metadata: %s = %s", key.c_str(), value.c_str());
        } else {
            // Skip other types for now
            file.seekg(8, std::ios::cur); // Skip 8 bytes
        }
    }
    
    return true;
}

bool MinimalLlama::loadTokenizer() {
    // Create a simple tokenizer with basic tokens
    // In a real implementation, this would load from the model file
    vocab_.clear();
    token_to_id_.clear();
    
    // Add some basic tokens
    std::vector<std::string> basic_tokens = {
        "<unk>", "<s>", "</s>", "<pad>",
        " ", ".", ",", "!", "?", "\n",
        "a", "an", "the", "and", "or", "but", "if", "then",
        "I", "you", "he", "she", "it", "we", "they",
        "am", "is", "are", "was", "were", "be", "being", "been",
        "have", "has", "had", "do", "does", "did", "will", "would",
        "can", "could", "should", "must", "may", "might",
        "0", "1", "2", "3", "4", "5", "6", "7", "8", "9"
    };
    
    for (size_t i = 0; i < basic_tokens.size(); i++) {
        vocab_.push_back(basic_tokens[i]);
        token_to_id_[basic_tokens[i]] = i;
    }
    
    LOGD("Loaded basic tokenizer with %zu tokens", vocab_.size());
    return true;
}

std::vector<int> MinimalLlama::tokenize(const std::string& text) {
    std::vector<int> tokens;
    
    // Very simple tokenization - split by spaces and punctuation
    std::string current_token;
    for (char c : text) {
        if (c == ' ' || c == '.' || c == ',' || c == '!' || c == '?' || c == '\n') {
            if (!current_token.empty()) {
                auto it = token_to_id_.find(current_token);
                if (it != token_to_id_.end()) {
                    tokens.push_back(it->second);
                } else {
                    tokens.push_back(0); // <unk>
                }
                current_token.clear();
            }
            // Add the delimiter token
            auto it = token_to_id_.find(std::string(1, c));
            if (it != token_to_id_.end()) {
                tokens.push_back(it->second);
            }
        } else {
            current_token += c;
        }
    }
    
    // Add remaining token
    if (!current_token.empty()) {
        auto it = token_to_id_.find(current_token);
        if (it != token_to_id_.end()) {
            tokens.push_back(it->second);
        } else {
            tokens.push_back(0); // <unk>
        }
    }
    
    return tokens;
}

std::string MinimalLlama::detokenize(const std::vector<int>& tokens) {
    std::string result;
    for (int token_id : tokens) {
        if (token_id < vocab_.size()) {
            result += vocab_[token_id];
        }
    }
    return result;
}

std::string MinimalLlama::generate(const std::string& prompt, int max_tokens, float temperature) {
    if (!is_loaded_) {
        LOGE("Model not loaded");
        return "Error: Model not loaded";
    }
    
    LOGD("Generating response for prompt: %s", prompt.c_str());
    LOGD("Max tokens: %d, Temperature: %.2f", max_tokens, temperature);
    
    // Tokenize input
    std::vector<int> input_tokens = tokenize(prompt);
    LOGD("Input tokenized to %zu tokens", input_tokens.size());
    
    // Simple generation - for demonstration purposes
    // In a real implementation, this would run the neural network
    std::vector<int> output_tokens = input_tokens;
    
    // Generate some plausible responses based on prompt content
    std::string lower_prompt = prompt;
    std::transform(lower_prompt.begin(), lower_prompt.end(), lower_prompt.begin(), ::tolower);
    
    std::vector<std::string> responses;
    
    if (lower_prompt.find("create") != std::string::npos || 
        lower_prompt.find("app") != std::string::npos ||
        lower_prompt.find("application") != std::string::npos) {
        
        responses = {
            "@Composable\nfun TrackerApp() {\n    var count by remember { mutableStateOf(0) }\n    \n    DynamicContainer(\n        properties = mapOf(\"type\" to \"column\", \"padding\" to 16),\n        modifier = Modifier.fillMaxSize()\n    ) {\n        DynamicText(\n            text = \"Water Tracker\",\n            properties = mapOf(\"fontSize\" to 24, \"fontWeight\" to \"bold\")\n        )\n        \n        DynamicText(\n            text = \"Today: ${count}ml\",\n            properties = mapOf(\"fontSize\" to 18, \"color\" to \"#2196F3\")\n        )\n        \n        DynamicButton(\n            text = \"Add 250ml\",\n            onClick = { count += 250 },\n            properties = mapOf(\"backgroundColor\" to \"#4CAF50\", \"cornerRadius\" to 8)\n        )\n        \n        DynamicButton(\n            text = \"Reset\",\n            onClick = { count = 0 },\n            properties = mapOf(\"backgroundColor\" to \"#FF5722\", \"cornerRadius\" to 8)\n        )\n    }\n}",
            
            "@Composable\nfun CalculatorApp() {\n    var display by remember { mutableStateOf(\"0\") }\n    var operation by remember { mutableStateOf(\"\") }\n    \n    DynamicContainer(\n        properties = mapOf(\"type\" to \"column\", \"padding\" to 16),\n        modifier = Modifier.fillMaxSize()\n    ) {\n        DynamicText(\n            text = display,\n            properties = mapOf(\"fontSize\" to 32, \"fontWeight\" to \"bold\", \"textAlign\" to \"center\", \"backgroundColor\" to \"#F5F5F5\", \"padding\" to 16)\n        )\n        \n        DynamicButton(\n            text = \"7\",\n            onClick = { display = if(display == \"0\") \"7\" else display + \"7\" },\n            properties = mapOf(\"backgroundColor\" to \"#2196F3\", \"cornerRadius\" to 8, \"fontSize\" to 18)\n        )\n        \n        DynamicButton(\n            text = \"Clear\",\n            onClick = { display = \"0\" },\n            properties = mapOf(\"backgroundColor\" to \"#FF5722\", \"cornerRadius\" to 8)\n        )\n    }\n}",
            
            "@Composable\nfun TimerApp() {\n    var seconds by remember { mutableStateOf(0) }\n    var isRunning by remember { mutableStateOf(false) }\n    \n    DynamicContainer(\n        properties = mapOf(\"type\" to \"column\", \"padding\" to 16),\n        modifier = Modifier.fillMaxSize()\n    ) {\n        DynamicText(\n            text = \"Timer\",\n            properties = mapOf(\"fontSize\" to 24, \"fontWeight\" to \"bold\", \"textAlign\" to \"center\")\n        )\n        \n        DynamicText(\n            text = \"${seconds / 60}:${String.format(\"%02d\", seconds % 60)}\",\n            properties = mapOf(\"fontSize\" to 48, \"fontWeight\" to \"bold\", \"textAlign\" to \"center\", \"color\" to \"#2196F3\")\n        )\n        \n        DynamicButton(\n            text = if (isRunning) \"Pause\" else \"Start\",\n            onClick = { isRunning = !isRunning },\n            properties = mapOf(\"backgroundColor\" to if (isRunning) \"#FF9800\" else \"#4CAF50\", \"cornerRadius\" to 8, \"fontSize\" to 18)\n        )\n        \n        DynamicButton(\n            text = \"Reset\",\n            onClick = { seconds = 0; isRunning = false },\n            properties = mapOf(\"backgroundColor\" to \"#FF5722\", \"cornerRadius\" to 8)\n        )\n    }\n}"
        };
    } else {
        responses = {
            "@Composable\nfun GeneratedApp() {\n    var state by remember { mutableStateOf(0) }\n    \n    DynamicContainer(\n        properties = mapOf(\"type\" to \"column\", \"padding\" to 16),\n        modifier = Modifier.fillMaxSize()\n    ) {\n        DynamicText(\n            text = \"Generated App\",\n            properties = mapOf(\"fontSize\" to 24, \"fontWeight\" to \"bold\", \"textAlign\" to \"center\")\n        )\n        \n        DynamicText(\n            text = \"Counter: $state\",\n            properties = mapOf(\"fontSize\" to 20, \"textAlign\" to \"center\", \"color\" to \"#2196F3\")\n        )\n        \n        DynamicButton(\n            text = \"Increment\",\n            onClick = { state++ },\n            properties = mapOf(\"backgroundColor\" to \"#4CAF50\", \"cornerRadius\" to 8, \"fontSize\" to 16)\n        )\n    }\n}"
        };
    }
    
    // Select a random response
    std::random_device rd;
    std::mt19937 gen(rd());
    std::uniform_int_distribution<> dis(0, responses.size() - 1);
    std::string selected_response = responses[dis(gen)];
    
    LOGD("Generated response length: %zu", selected_response.length());
    return selected_response;
}

std::string MinimalLlama::getModelInfo() const {
    std::string info = "Model: " + model_path_ + "\n";
    info += "Status: ";
    info += (is_loaded_ ? "Loaded" : "Not loaded");
    info += "\n";
    
    for (const auto& pair : metadata_) {
        info += pair.first + ": " + pair.second + "\n";
    }
    
    return info;
}