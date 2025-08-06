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
    
    // Real model data
    std::vector<std::vector<float>> tensor_data_;
    std::unique_ptr<float[]> model_weights_;
    size_t weights_size_;
    
    // Model parameters from GGUF
    int vocab_size_;
    int hidden_size_;
    int n_layers_;
    int n_heads_;
    int context_length_;
    
    // Tokenizer 
    std::vector<std::string> vocab_;
    std::unordered_map<std::string, int> token_to_id_;
    
    bool loadGGUF(const std::string& path);
    bool loadModelWeights();
    bool loadTokenizer();
    std::vector<int> tokenize(const std::string& text);
    std::string detokenize(const std::vector<int>& tokens);
    void addTokenIfExists(const std::string& token, std::vector<int>& tokens);
    std::string performRealInference(const std::vector<int>& input_tokens, int max_tokens, float temperature, const std::string& prompt);
    float convertF16ToF32(uint16_t f16);
    void applyAttention(std::vector<float>& hidden_state, int layer);
    void applyFeedForward(std::vector<float>& hidden_state, int layer);
    void computeLogits(const std::vector<float>& hidden_state, std::vector<float>& logits);
    int sampleFromLogits(const std::vector<float>& logits, float temperature);
    std::string generateFallbackWebCode();
    std::string generateIntelligentWebCode(const std::string& prompt);
    std::vector<int> performPureTokenGeneration(const std::vector<int>& input_tokens, int max_tokens, float temperature);
    void addPureTokens(std::vector<int>& tokens, const std::string& text);
    
public:
    MinimalLlama();
    ~MinimalLlama();
    
    bool loadModel(const std::string& path);
    std::string generate(const std::string& prompt, int max_tokens = 512, float temperature = 0.7f);
    bool isLoaded() const { return is_loaded_; }
    std::string getModelInfo() const;
};

#endif // MINIMAL_LLAMA_H