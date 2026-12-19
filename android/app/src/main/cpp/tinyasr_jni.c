#include <jni.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include <stdio.h>

static uint8_t *read_model(const char *path, size_t *length) {
    FILE *file = fopen(path, "rb");
    if (!file) return NULL;
    if (fseek(file, 0, SEEK_END) != 0) { fclose(file); return NULL; }
    long bytes = ftell(file);
    if (bytes <= 0 || bytes > 250000000 || fseek(file, 0, SEEK_SET) != 0) {
        fclose(file); return NULL;
    }
    uint8_t *buffer = malloc((size_t)bytes);
    if (!buffer) { fclose(file); return NULL; }
    size_t count = fread(buffer, 1, (size_t)bytes, file);
    fclose(file);
    if (count != (size_t)bytes) { free(buffer); return NULL; }
    *length = count;
    return buffer;
}
#include "tinyasr.h"

typedef struct {
    tinyasr_models *models;
    tinyasr_session *session;
} voice_handle;

static voice_handle *get_handle(jlong pointer) {
    return (voice_handle *)(intptr_t)pointer;
}

JNIEXPORT jlong JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_TinyAsrJni_open(
    JNIEnv *env, jobject self, jstring asr_path, jstring vad_path) {
    (void)self;
    if (!asr_path || !vad_path) return 0;
    const char *asr = (*env)->GetStringUTFChars(env, asr_path, NULL);
    if (!asr) return 0;
    const char *vad = (*env)->GetStringUTFChars(env, vad_path, NULL);
    if (!vad) {
        (*env)->ReleaseStringUTFChars(env, asr_path, asr);
        return 0;
    }
    char error[512] = {0};
    size_t asr_length = 0, vad_length = 0;
    uint8_t *asr_data = read_model(asr, &asr_length);
    uint8_t *vad_data = read_model(vad, &vad_length);
    tinyasr_models *models = NULL;
    if (asr_data && vad_data) {
        models = tinyasr_load(asr_data, asr_length, vad_data, vad_length, error, sizeof(error));
    } else {
        snprintf(error, sizeof(error), "Unable to read verified ASR/VAD model files");
    }
    free(asr_data);
    free(vad_data);
    (*env)->ReleaseStringUTFChars(env, asr_path, asr);
    (*env)->ReleaseStringUTFChars(env, vad_path, vad);
    if (!models) {
        jclass ex = (*env)->FindClass(env, "java/lang/IllegalStateException");
        if (ex) (*env)->ThrowNew(env, ex, error[0] ? error : "TinyASR model load failed");
        return 0;
    }
    voice_handle *handle = calloc(1, sizeof(*handle));
    if (!handle) {
        tinyasr_free(models);
        return 0;
    }
    handle->models = models;
    tinyasr_set_threads(models, 2);
    return (jlong)(intptr_t)handle;
}

JNIEXPORT void JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_TinyAsrJni_begin(
    JNIEnv *env, jobject self, jlong pointer) {
    (void)self;
    voice_handle *h = get_handle(pointer);
    if (!h || !h->models) return;
    if (h->session) {
        tinyasr_session_free(h->session);
        h->session = NULL;
    }
    h->session = tinyasr_session_new(h->models, "fa", "fa", NULL, 4, 0);
    if (!h->session) {
        jclass ex = (*env)->FindClass(env, "java/lang/IllegalStateException");
        if (ex) (*env)->ThrowNew(env, ex, "TinyASR session creation failed");
    }
}

JNIEXPORT jstring JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_TinyAsrJni_push(
    JNIEnv *env, jobject self, jlong pointer, jfloatArray samples) {
    (void)self;
    voice_handle *h = get_handle(pointer);
    if (!h || !h->session || !samples) return NULL;
    jsize count = (*env)->GetArrayLength(env, samples);
    jfloat *pcm = (*env)->GetFloatArrayElements(env, samples, NULL);
    if (!pcm) return NULL;
    const char *events = tinyasr_session_push(h->session, pcm, (size_t)count);
    jstring result = events ? (*env)->NewStringUTF(env, events) : NULL;
    (*env)->ReleaseFloatArrayElements(env, samples, pcm, JNI_ABORT);
    return result;
}

JNIEXPORT jstring JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_TinyAsrJni_finish(
    JNIEnv *env, jobject self, jlong pointer) {
    (void)self;
    voice_handle *h = get_handle(pointer);
    if (!h || !h->session) return NULL;
    const char *events = tinyasr_session_finish(h->session);
    jstring result = events ? (*env)->NewStringUTF(env, events) : NULL;
    tinyasr_session_free(h->session);
    h->session = NULL;
    return result;
}

JNIEXPORT void JNICALL
Java_ir_divarfiling_mobile_feature_ai_voice_TinyAsrJni_release(
    JNIEnv *env, jobject self, jlong pointer) {
    (void)env; (void)self;
    voice_handle *h = get_handle(pointer);
    if (!h) return;
    if (h->session) tinyasr_session_free(h->session);
    if (h->models) tinyasr_free(h->models);
    free(h);
}
