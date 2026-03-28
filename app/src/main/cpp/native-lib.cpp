#include <jni.h>
#include <android/log.h>

#define LOG_TAG "BacktraceCrashApp"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_backtracecrashapp_MainActivity_stringFromJNI(
        JNIEnv* env,
        jobject /* this */) {
    return env->NewStringUTF("Press the button to trigger a native crash!");
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_backtracecrashapp_MainActivity_triggerNativeCrash(
        JNIEnv* env,
        jobject /* this */) {
    LOGI("Triggering intentional null pointer dereference...");
    volatile int* ptr = nullptr;
    *ptr = 1; // intentional crash — null pointer dereference
}