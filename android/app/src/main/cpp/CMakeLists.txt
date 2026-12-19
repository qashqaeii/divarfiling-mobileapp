cmake_minimum_required(VERSION 3.22.1)
project(df_tinyasr LANGUAGES C)

# Build the upstream Rust staticlib for aarch64-linux-android first.
# Do not substitute a desktop Linux archive: Android uses a different ABI.
set(TINYASR_STATICLIB "" CACHE FILEPATH "Android-targeted upstream libtinyasr.a")
set(TINYASR_INCLUDE "${CMAKE_CURRENT_SOURCE_DIR}/vendor/tinyasr/include" CACHE PATH "Path to upstream tinyasr.h")

if(NOT EXISTS "${TINYASR_STATICLIB}")
    message(FATAL_ERROR "TINYASR_STATICLIB must point to a verified Android Rust staticlib")
endif()
if(NOT EXISTS "${TINYASR_INCLUDE}/tinyasr.h")
    message(FATAL_ERROR "TINYASR_INCLUDE must contain the pinned tinyasr.h")
endif()

add_library(tinyasr_static STATIC IMPORTED)
set_target_properties(tinyasr_static PROPERTIES IMPORTED_LOCATION "${TINYASR_STATICLIB}")

add_library(df_tinyasr SHARED tinyasr_jni.c)
target_include_directories(df_tinyasr PRIVATE "${TINYASR_INCLUDE}")
target_link_libraries(df_tinyasr PRIVATE tinyasr_static log m dl)
set_target_properties(df_tinyasr PROPERTIES C_STANDARD 11)
