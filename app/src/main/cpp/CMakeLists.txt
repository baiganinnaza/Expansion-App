cmake_minimum_required(VERSION 3.22.1)
project("expansion")

# Set C++ standard
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Add compiler flags
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -DNDEBUG")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -fPIC -pthread")

# 16KB alignment for Android compatibility
set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} -Wl,-z,max-page-size=16384")
set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} -Wl,-z,common-page-size=16384")

# ARM NEON optimizations
if(${ANDROID_ABI} STREQUAL "arm64-v8a")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -march=armv8-a+fp16")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -DGGML_USE_ARM_NEON")
elseif(${ANDROID_ABI} STREQUAL "armeabi-v7a")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -mfpu=neon -mfloat-abi=softfp")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -DGGML_USE_ARM_NEON")
endif()

# Define GGML flags for minimal implementation
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -DGGML_MINIMIZE_CODE_SIZE")

# Include directories
include_directories(
        ${CMAKE_CURRENT_SOURCE_DIR}
)

# JNI sources
set(JNI_SOURCES
        jni_bridge.cpp
        llama_wrapper.cpp
        minimal_llama.cpp
)

# Create shared library
add_library(
        llama_wrapper
        SHARED
        ${JNI_SOURCES}
)

# Find and link Android libraries
find_library(log-lib log)
find_library(android-lib android)

# Link libraries
target_link_libraries(
        llama_wrapper
        ${log-lib}
        ${android-lib}
)