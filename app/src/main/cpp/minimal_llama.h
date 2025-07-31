#ifndef MINIMAL_LLAMA_H
#define MINIMAL_LLAMA_H

#include <string>
#include <vector>
#include <memory>
#include <fstream>
#include <unordered_map>

// Minimal GGUF file format support for Gemma models
struct GGUFHeader {
    uint32_t magic;
    uint32_t version;
    uint64_t tensor_count;
    uint64_t kv_count;
};

struct GGUFTensorInfo {
    std::string name;
    uint32_t n_dims;
    std::vector<uint64_t> dimensions;
    uint32_t type;
    uint64_t offset;
};

struct GGUFKeyValue {
    std::string key;
    uint32_t value_type;
    std::vector<uint8_t> value_data;
};

class MinimalLlama {
private:
    std::string model_path_;
    bool is_loaded_;
    std::unordered_map<std::string, std::string> metadata_;
    std::vector<GGUFTensorInfo> tensors_;
    std::unique_ptr<std::ifstream> model_file_;
    
    // Tokenizer (simplified)
    std::vector<std::string> vocab_;
    std::unordered_map<std::string, int> token_to_id_;
    
    bool loadGGUF(const std::string& path);
    bool loadTokenizer();
    std::vector<int> tokenize(const std::string& text);
    std::string detokenize(const std::vector<int>& tokens);
    
public:
    MinimalLlama();
    ~MinimalLlama();
    
    bool loadModel(const std::string& path);
    std::string generate(const std::string& prompt, int max_tokens = 512, float temperature = 0.7f);
    bool isLoaded() const { return is_loaded_; }
    std::string getModelInfo() const;
};

#endif // MINIMAL_LLAMA_H