#ifndef LLAMA_WRAPPER_H
#define LLAMA_WRAPPER_H

#include <string>
#include <memory>
#include <functional>

// Forward declarations
struct llama_context;
struct llama_model;

// Model parameters
struct ModelParams {
    int n_threads;
    int context_size;
    int batch_size;
    bool use_gpu;
    bool use_mmap;
    bool use_mlock;
};

// Model information
struct ModelInfo {
    std::string name;
    int64_t parameters;
    int context_length;
    int vocab_size;
    std::string quantization;
    int64_t file_size;
};

// Generation parameters
struct GenerationParams {
    int max_tokens;
    float temperature;
    int top_k;
    float top_p;
    float repeat_penalty;
    int seed;
};

// Callback for streaming tokens
using TokenCallback = std::function<void(const std::string&)>;

class LlamaWrapper {
private:
    struct Impl;
    std::unique_ptr<Impl> pImpl;

public:
    LlamaWrapper();
    ~LlamaWrapper();

    // Disable copy
    LlamaWrapper(const LlamaWrapper&) = delete;
    LlamaWrapper& operator=(const LlamaWrapper&) = delete;

    // Enable move
    LlamaWrapper(LlamaWrapper&&) noexcept;
    LlamaWrapper& operator=(LlamaWrapper&&) noexcept;

    // Load model from file
    bool loadModel(const std::string& model_path, const ModelParams& params);

    // Generate text
    std::string generate(const std::string& prompt, const GenerationParams& params);

    // Generate text with streaming
    void generateStream(const std::string& prompt,
                        const GenerationParams& params,
                        TokenCallback callback);

    // Get model information
    ModelInfo getModelInfo() const;

    // Check if model is loaded
    bool isModelLoaded() const;

    // Release model from memory
    void releaseModel();

    // Get last error message
    std::string getLastError() const;
};

#endif // LLAMA_WRAPPER_H