#include "llama_wrapper.h"
#include "minimal_llama.h"
#include <android/log.h>
#include <vector>
#include <thread>
#include <chrono>
#include <sstream>
#include <cstring>

#define LOG_TAG "LlamaWrapper"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

struct LlamaWrapper::Impl {
    std::string last_error;
    std::unique_ptr<MinimalLlama> llama;
    bool is_loaded = false;

    Impl() : llama(std::make_unique<MinimalLlama>()) {}

    ~Impl() {
        cleanup();
    }

    void cleanup() {
        if (llama) {
            llama.reset();
        }
        is_loaded = false;
    }
};

LlamaWrapper::LlamaWrapper() : pImpl(std::make_unique<Impl>()) {
    LOGD("LlamaWrapper created with MinimalLlama");
}

LlamaWrapper::~LlamaWrapper() = default;

LlamaWrapper::LlamaWrapper(LlamaWrapper&&) noexcept = default;
LlamaWrapper& LlamaWrapper::operator=(LlamaWrapper&&) noexcept = default;

bool LlamaWrapper::loadModel(const std::string& model_path, const ModelParams& params) {
    pImpl->cleanup();
    LOGD("Loading model from: %s", model_path.c_str());
    LOGD("Model params - threads: %d, context: %d, batch: %d", params.n_threads, params.context_size, params.batch_size);
    
    if (!pImpl->llama) {
        pImpl->llama = std::make_unique<MinimalLlama>();
    }
    
    bool success = pImpl->llama->loadModel(model_path);
    if (success) {
        pImpl->is_loaded = true;
        LOGD("Model loaded successfully");
    } else {
        pImpl->last_error = "Failed to load model file";
        LOGE("Failed to load model");
    }
    
    return success;
}

std::string LlamaWrapper::generate(const std::string& prompt, const GenerationParams& params) {
    if (!pImpl->is_loaded || !pImpl->llama) {
        pImpl->last_error = "Model not loaded";
        LOGE("Cannot generate - model not loaded");
        return "";
    }
    
    LOGD("Generating response for prompt: %s", prompt.c_str());
    LOGD("Generation params - max_tokens: %d, temperature: %.2f, top_k: %d, top_p: %.2f", 
         params.max_tokens, params.temperature, params.top_k, params.top_p);
    
    std::string result = pImpl->llama->generate(prompt, params.max_tokens, params.temperature);
    LOGD("Generated response length: %zu", result.length());
    
    return result;
}

void LlamaWrapper::generateStream(const std::string& prompt,
                                  const GenerationParams& params,
                                  TokenCallback callback) {
    if (!pImpl->is_loaded || !pImpl->llama) {
        pImpl->last_error = "Model not loaded";
        return;
    }
    
    LOGD("Stream generation for prompt: %s", prompt.c_str());
    
    // Generate full response first, then stream it token by token
    std::string full_response = pImpl->llama->generate(prompt, params.max_tokens, params.temperature);
    
    if (callback) {
        // Simple streaming - split by spaces
        std::string current_token;
        for (char c : full_response) {
            if (c == ' ' || c == '\n' || c == '\t') {
                if (!current_token.empty()) {
                    callback(current_token + " ");
                    current_token.clear();
                    std::this_thread::sleep_for(std::chrono::milliseconds(50));
                }
            } else {
                current_token += c;
            }
        }
        if (!current_token.empty()) {
            callback(current_token);
        }
    }
}

ModelInfo LlamaWrapper::getModelInfo() const {
    ModelInfo info;

    if (pImpl->is_loaded && pImpl->llama) {
        info.vocab_size = 32000;
        info.context_length = 4096;
        info.parameters = 3000000000;
        info.name = "Gemma 3n Model";
        info.quantization = "Q2_K";
        info.file_size = 1800000000; // ~1.8GB typical for Gemma 3n
    } else {
        info.name = "Not loaded";
        info.vocab_size = 0;
        info.context_length = 0;
        info.parameters = 0;
        info.quantization = "";
        info.file_size = 0;
    }

    return info;
}

bool LlamaWrapper::isModelLoaded() const {
    return pImpl->is_loaded;
}

void LlamaWrapper::releaseModel() {
    pImpl->cleanup();
}

std::string LlamaWrapper::getLastError() const {
    return pImpl->last_error;
}