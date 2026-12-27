#include <jni.h>
#include <string>
#include <yuby.h>
#include "yubyaudioio.h"

static void *player = nullptr;

static bool AudioProcessingCallback(void *, float **, float **outputBuffers, unsigned int numberOfFrames, unsigned int sampleRate, unsigned long long) {
    if (!player || !outputBuffers || !outputBuffers[0]) return false;
    return yuby::Process(player, nullptr, nullptr, outputBuffers[0], sampleRate, numberOfFrames);
}

extern "C" JNIEXPORT void JNICALL Java_com_example_pedalbeat_MainActivity_nativeStart(JNIEnv *env, jobject, jstring audioPath) {
    if (player != nullptr) return;
    const char *chars = env->GetStringUTFChars(audioPath, nullptr);
    std::string path(chars);
    env->ReleaseStringUTFChars(audioPath, chars);

    yuby::YubyInit(0, 0, 0);
    YubyAudioIO::initialize(nullptr, nullptr);
    player = yuby::Create(yuby::ObjectType::Player);
    yuby::Set(player, yuby::TimeStretching, 0); // no pitch correction: rate changes resample and pitch follows speed
    YubyAudioIO::start(AudioProcessingCallback, nullptr, 2, true, false, true);
    // shortcut: Open blocks the UI thread; move it to a worker thread if files are large or remote.
    yuby::Open(player, path.c_str());
    yuby::Set(player, yuby::Play, 1.0);
}

extern "C" JNIEXPORT void JNICALL Java_com_example_pedalbeat_MainActivity_nativeSetPlaybackRate(JNIEnv *, jobject, jdouble rate) {
    if (player != nullptr) yuby::Set(player, yuby::PlaybackRate, rate);
}

extern "C" JNIEXPORT void JNICALL Java_com_example_pedalbeat_MainActivity_nativeStop(JNIEnv *, jobject) {
    if (player == nullptr) return;
    YubyAudioIO::shutdown();
    yuby::Delete(player);
    player = nullptr;
}
