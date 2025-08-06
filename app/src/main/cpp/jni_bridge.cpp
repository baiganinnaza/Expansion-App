#include <jni.h>
#include <string>
#include <memory>
#include <map>
#include <climits>
#include <algorithm>
#include <android/log.h>
#include "llama_wrapper.h"

#define LOG_TAG "JNI_Bridge"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Global map to store model instances
static std::map<jlong, std::unique_ptr<LlamaWrapper>> g_models;
static jlong g_next_handle = 1;

extern "C" {

// Convert Java ModelParams to C++ ModelParams
ModelParams convertModelParams(JNIEnv* env, jobject params) {
    ModelParams result;

    jclass paramsClass = env->GetObjectClass(params);

    jfieldID nThreadsField = env->GetFieldID(paramsClass, "nThreads", "I");
    jfieldID contextSizeField = env->GetFieldID(paramsClass, "contextSize", "I");
    jfieldID batchSizeField = env->GetFieldID(paramsClass, "batchSize", "I");
    jfieldID useGpuField = env->GetFieldID(paramsClass, "useGpu", "Z");
    jfieldID useMmapField = env->GetFieldID(paramsClass, "useMmap", "Z");
    jfieldID useMlockField = env->GetFieldID(paramsClass, "useMlock", "Z");

    result.n_threads = env->GetIntField(params, nThreadsField);
    result.context_size = env->GetIntField(params, contextSizeField);
    result.batch_size = env->GetIntField(params, batchSizeField);
    result.use_gpu = env->GetBooleanField(params, useGpuField);
    result.use_mmap = env->GetBooleanField(params, useMmapField);
    result.use_mlock = env->GetBooleanField(params, useMlockField);

    env->DeleteLocalRef(paramsClass);

    return result;
}

// Convert C++ ModelInfo to Java ModelInfo
jobject convertModelInfo(JNIEnv* env, const ModelInfo& info) {
    jclass infoClass = env->FindClass("com/example/expansionapp/data/ai/ModelInfo");
    jmethodID constructor = env->GetMethodID(infoClass, "<init>",
                                             "(Ljava/lang/String;JIILjava/lang/String;J)V");

    jstring name = env->NewStringUTF(info.name.c_str());
    jstring quantization = env->NewStringUTF(info.quantization.c_str());

    jobject result = env->NewObject(infoClass, constructor,
                                    name, info.parameters, info.context_length, info.vocab_size,
                                    quantization, info.file_size);

    env->DeleteLocalRef(name);
    env->DeleteLocalRef(quantization);
    env->DeleteLocalRef(infoClass);

    return result;
}

// Load model native method
JNIEXPORT jlong JNICALL
Java_com_example_expansionapp_data_ai_GemmaModelManager_loadModelNative(
        JNIEnv* env,
        jobject /* this */,
        jstring modelPath,
        jobject params) {

    try {
        // Validate inputs
        if (!modelPath) {
            LOGE("Null model path provided");
            return 0;
        }

        if (!params) {
            LOGE("Null params provided");
            return 0;
        }

        const char* path = env->GetStringUTFChars(modelPath, nullptr);
        if (!path) {
            LOGE("Failed to get model path string");
            return 0;
        }

        LOGD("Loading model from: %s", path);

        // Validate path length
        size_t pathLen = strlen(path);
        if (pathLen == 0 || pathLen > 4096) {
            LOGE("Invalid path length: %zu", pathLen);
            env->ReleaseStringUTFChars(modelPath, path);
            return 0;
        }

        ModelParams modelParams;
        try {
            modelParams = convertModelParams(env, params);
            LOGD("Model params converted: threads=%d, context=%d, batch=%d", 
                 modelParams.n_threads, modelParams.context_size, modelParams.batch_size);
        } catch (const std::exception& e) {
            LOGE("Failed to convert model params: %s", e.what());
            env->ReleaseStringUTFChars(modelPath, path);
            return 0;
        }

        auto wrapper = std::make_unique<LlamaWrapper>();
        if (!wrapper) {
            LOGE("Failed to create LlamaWrapper");
            env->ReleaseStringUTFChars(modelPath, path);
            return 0;
        }

        bool success = wrapper->loadModel(path, modelParams);
        env->ReleaseStringUTFChars(modelPath, path);

        if (!success) {
            LOGE("Failed to load model");
            return 0;
        }

        // Prevent handle overflow
        if (g_next_handle >= LLONG_MAX - 1) {
            LOGE("Handle overflow prevention");
            return 0;
        }

        jlong handle = g_next_handle++;
        g_models[handle] = std::move(wrapper);

        LOGD("Model loaded with handle: %lld", (long long)handle);
        return handle;

    } catch (const std::exception& e) {
        LOGE("Exception in loadModelNative: %s", e.what());
        return 0;
    } catch (...) {
        LOGE("Unknown exception in loadModelNative");
        return 0;
    }
}

// Generate text native method
JNIEXPORT jstring JNICALL
Java_com_example_expansionapp_data_ai_GemmaModelManager_generateNative(
        JNIEnv* env,
        jobject /* this */,
        jlong handle,
        jstring prompt,
        jint maxTokens,
        jfloat temperature,
        jint topK,
        jfloat topP,
        jfloat repeatPenalty,
        jint seed) {

    try {
        // Validate handle
        auto it = g_models.find(handle);
        if (it == g_models.end()) {
            LOGE("Invalid model handle: %lld", (long long)handle);
            return env->NewStringUTF("Error: Invalid model handle");
        }

        // Validate prompt
        if (!prompt) {
            LOGE("Null prompt provided");
            return env->NewStringUTF("Error: Null prompt");
        }

        const char* promptStr = env->GetStringUTFChars(prompt, nullptr);
        if (!promptStr) {
            LOGE("Failed to get prompt string");
            return env->NewStringUTF("Error: Failed to get prompt");
        }

        // Validate and clamp parameters to safe ranges - МАКСИМАЛЬНО ОТКРЫВАЕМ GEMMA
        if (maxTokens < 1 || maxTokens > 8192) {
            LOGD("Clamping maxTokens from %d to safe range", maxTokens);
            maxTokens = std::max(1, std::min(8192, (int)maxTokens));
        }

        if (temperature < 0.1f || temperature > 2.0f) {
            LOGD("Clamping temperature from %.2f to safe range", temperature);
            temperature = std::max(0.1f, std::min(1.5f, temperature));
        }

        if (topK < 1 || topK > 100) {
            LOGD("Clamping topK from %d to safe range", topK);
            topK = std::max(1, std::min(50, (int)topK));
        }

        if (topP < 0.1f || topP > 1.0f) {
            LOGD("Clamping topP from %.2f to safe range", topP);
            topP = std::max(0.1f, std::min(1.0f, topP));
        }

        GenerationParams params;
        params.max_tokens = maxTokens;
        params.temperature = temperature;
        params.top_k = topK;
        params.top_p = topP;
        params.repeat_penalty = repeatPenalty;
        params.seed = seed;

        LOGD("Generating with safe params: tokens=%d, temp=%.2f, topK=%d, topP=%.2f", 
             maxTokens, temperature, topK, topP);

        std::string result = it->second->generate(promptStr, params);

        env->ReleaseStringUTFChars(prompt, promptStr);

        if (result.empty()) {
            LOGW("Generation returned empty result");
            return env->NewStringUTF("Error: Empty generation result");
        }

        return env->NewStringUTF(result.c_str());

    } catch (const std::exception& e) {
        LOGE("Exception in generateNative: %s", e.what());
        return env->NewStringUTF("Error: Native generation exception");
    } catch (...) {
        LOGE("Unknown exception in generateNative");
        return env->NewStringUTF("Error: Unknown native exception");
    }
}

// Generate stream native method
JNIEXPORT void JNICALL
Java_com_example_expansionapp_data_ai_GemmaModelManager_generateStreamNative(
        JNIEnv* env,
jobject /* this */,
jlong handle,
        jstring prompt,
jint maxTokens,
        jfloat temperature,
jint topK,
        jfloat topP,
jobject callback) {

auto it = g_models.find(handle);
if (it == g_models.end()) {
LOGE("Invalid model handle: %lld", (long long)handle);
return;
}

const char* promptStr = env->GetStringUTFChars(prompt, nullptr);

GenerationParams params;
params.max_tokens = maxTokens;
params.temperature = temperature;
params.top_k = topK;
params.top_p = topP;
params.repeat_penalty = 1.1f;
params.seed = -1;

// Get callback method
jclass callbackClass = env->GetObjectClass(callback);
jmethodID callbackMethod = env->GetMethodID(callbackClass, "invoke", "(Ljava/lang/Object;)Ljava/lang/Object;");

// Create global reference for callback to use in lambda
jobject globalCallback = env->NewGlobalRef(callback);
JavaVM* jvm;
env->GetJavaVM(&jvm);

it->second->generateStream(promptStr, params, [jvm, globalCallback, callbackMethod](const std::string& token) {
JNIEnv* callbackEnv;
bool attached = false;

// Attach thread if necessary
if (jvm->GetEnv((void**)&callbackEnv, JNI_VERSION_1_6) == JNI_EDETACHED) {
jvm->AttachCurrentThread(&callbackEnv, nullptr);
attached = true;
}

jstring tokenStr = callbackEnv->NewStringUTF(token.c_str());
callbackEnv->CallObjectMethod(globalCallback, callbackMethod, tokenStr);
callbackEnv->DeleteLocalRef(tokenStr);

if (attached) {
jvm->DetachCurrentThread();
}
});

env->ReleaseStringUTFChars(prompt, promptStr);
env->DeleteGlobalRef(globalCallback);
env->DeleteLocalRef(callbackClass);
}

// Unload model native method
JNIEXPORT jboolean JNICALL
Java_com_example_expansionapp_data_ai_GemmaModelManager_unloadModelNative(
        JNIEnv* /* env */,
jobject /* this */,
jlong handle) {

auto it = g_models.find(handle);
if (it != g_models.end()) {
g_models.erase(it);
LOGD("Model unloaded with handle: %lld", (long long)handle);
return JNI_TRUE;
} else {
LOGE("Invalid handle for unload: %lld", (long long)handle);
return JNI_FALSE;
}
}

// Get model info native method
JNIEXPORT jobject JNICALL
        Java_com_example_expansionapp_data_ai_GemmaModelManager_getModelInfoNative(
        JNIEnv* env,
        jobject /* this */,
        jlong handle) {

auto it = g_models.find(handle);
if (it == g_models.end()) {
LOGE("Invalid model handle: %lld", (long long)handle);
return nullptr;
}

ModelInfo info = it->second->getModelInfo();
return convertModelInfo(env, info);
}

} // extern "C"