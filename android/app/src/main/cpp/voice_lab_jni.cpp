#include <jni.h>
#include <fstream>
#include <vector>
#include <memory>
#include <string>
#include <iterator>
#include <exception>
#include "tinyasr.h"

namespace {
struct State {
    tinyasr_models* model = nullptr;
    tinyasr_session* session = nullptr;
    ~State() {
        if (session) tinyasr_session_free(session);
        if (model) tinyasr_free(model);
    }
};
std::vector<uint8_t> readFile(JNIEnv* env, jstring path) {
    if (!path) return {};
    const char* chars = env->GetStringUTFChars(path, nullptr);
    if (!chars) return {};
    std::string file(chars);
    env->ReleaseStringUTFChars(path, chars);
    std::ifstream in(file, std::ios::binary);
    return {std::istreambuf_iterator<char>(in), std::istreambuf_iterator<char>()};
}
void fail(JNIEnv* env, const char* message) {
    if (!env->ExceptionCheck()) env->ThrowNew(env->FindClass("java/lang/IllegalStateException"), message);
}
// Decode standard UTF-8 rather than JNI modified UTF-8, including supplementary code points.
jstring json(JNIEnv* env, const char* value) {
    if (!value) value = "[]";
    std::string s(value);
    jbyteArray bytes = env->NewByteArray(static_cast<jsize>(s.size()));
    if (!bytes) return nullptr;
    env->SetByteArrayRegion(bytes, 0, static_cast<jsize>(s.size()), reinterpret_cast<const jbyte*>(s.data()));
    jclass cls = env->FindClass("java/lang/String");
    if (!cls) return nullptr;
    jmethodID ctor = env->GetMethodID(cls, "<init>", "([BLjava/lang/String;)V");
    if (!ctor) return nullptr;
    return static_cast<jstring>(env->NewObject(cls, ctor, bytes, env->NewStringUTF("UTF-8")));
}
State* state(jlong ptr) { return reinterpret_cast<State*>(ptr); }
}

extern "C" JNIEXPORT jlong JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_experimental_TinyAsrSession_nativeOpen(
    JNIEnv* env, jobject, jstring modelPath, jstring vadPath) {
    try {
        auto model = readFile(env, modelPath);
        auto vad = readFile(env, vadPath);
        if (env->ExceptionCheck()) return 0;
        if (model.empty() || vad.empty()) { fail(env, "ASR or VAD model missing"); return 0; }
        auto s = std::make_unique<State>();
        char error[512] = {};
        s->model = tinyasr_load(model.data(), model.size(), vad.data(), vad.size(), error, sizeof(error));
        if (!s->model) { fail(env, error[0] ? error : "TinyASR model loading failed"); return 0; }
        tinyasr_set_threads(s->model, 1);
        s->session = tinyasr_session_new(s->model, "fa", "fa", nullptr, 0, 0);
        if (!s->session) { fail(env, "TinyASR session creation failed"); return 0; }
        return reinterpret_cast<jlong>(s.release());
    } catch (const std::exception& e) { fail(env, e.what()); return 0; }
}

extern "C" JNIEXPORT jstring JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_experimental_TinyAsrSession_nativePush(
    JNIEnv* env, jobject, jlong ptr, jshortArray input) {
    if (!ptr || !input) { fail(env, "Invalid audio session"); return nullptr; }
    try {
        const jsize n = env->GetArrayLength(input);
        std::vector<jshort> pcm(n);
        env->GetShortArrayRegion(input, 0, n, pcm.data());
        if (env->ExceptionCheck()) return nullptr;
        std::vector<float> audio(n);
        for (jsize i = 0; i < n; ++i) audio[i] = pcm[i] / 32768.0f;
        return json(env, tinyasr_session_push(state(ptr)->session, audio.data(), audio.size()));
    } catch (const std::exception& e) { fail(env, e.what()); return nullptr; }
}

extern "C" JNIEXPORT jstring JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_experimental_TinyAsrSession_nativeFinish(
    JNIEnv* env, jobject, jlong ptr) {
    if (!ptr) { fail(env, "Invalid audio session"); return nullptr; }
    return json(env, tinyasr_session_finish(state(ptr)->session));
}

extern "C" JNIEXPORT void JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_experimental_TinyAsrSession_nativeClose(
    JNIEnv*, jobject, jlong ptr) { delete state(ptr); }
