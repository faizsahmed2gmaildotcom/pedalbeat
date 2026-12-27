# pedalbeat plan

## Spec
- Android Kotlin app that auto-loads `app/src/main/assets/tropical-breeze.mp3` on launch.
- Auto-plays it through Yuby `Player` over AAudio output.
- Playback rate oscillates 0.1–2.0 with a sine curve over a 10s period:
  `rate(t) = 1.05 + 0.95 * sin(2π t / 10)`.
- No pitch correction: `TimeStretching = 0`, so rate changes resample and pitch follows speed.

## Design
- UI: Kotlin `MainActivity` (plain Activity, TextView status). Handler tick every 50ms computes the rate from monotonic elapsed time and calls JNI `nativeSetPlaybackRate`.
- Native: C++ JNI bridge `native-lib.cpp`. `YubyInit(0,0,0)`, `YubyAudioIO::initialize(nullptr,nullptr)`, create `Player`, set `TimeStretching=0`, start AAudio output-only (2 interleaved channels), `Open(path)`, `Play=1`. Audio callback calls `yuby::Process(player, nullptr, nullptr, outputBuffers[0], sampleRate, numberOfFrames)`.
- Build: AGP 9.4.1, Gradle 9.6.0 wrapper, compileSdk 37 (platform `android-37.0` + `android-37` alias), build-tools 36.0.0, CMake 3.22.1, NDK 28.2.13676358, abiFilters `arm64-v8a`/`x86_64`, minSdk 27.
- Audio file copied from `yubysdk/examples/tropical-breeze.mp3` into `app/src/main/assets`.

## Test cases
- `RateCurveTest`: t=0 -> 1.05; t=2.5 -> 2.0; t=7.5 -> 0.1; t=10 -> 1.05; t=12.5 -> 2.0; sampled range within [0.1, 2.0].
- Build checks: `assembleDebug` produces APK; `testDebugUnitTest` passes.
- Device runtime not verified here (no device/display); Faiz must install the APK and verify audio/rate.

## Decisions/risks
- `Open()` blocks the UI thread in `nativeStart`; shortcut comment in code; move to worker thread if files are large or remote.
- Evaluation keys `0,0,0` are time-limited; MP3/time-stretch are Pro-tier; production needs a license.
- Only `arm64-v8a` and `x86_64` ABIs are supported.
- IPv6 to `dl.google.com` 404s locally; Gradle jvmargs set `preferIPv4Stack=true`.
