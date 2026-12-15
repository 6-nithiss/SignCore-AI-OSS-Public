# SignCore AI — Open Source Edition

**Beyond words. Making sign language learning more accessible.**

SignCore AI is an offline Android project designed to make sign language learning interactive, accessible and feedback-driven. Its wider mission is to support Indian Sign Language (ISL) and American Sign Language (ASL) through guided lessons, camera-based practice, intelligent feedback and eventual sign-language translation.

SignCore Studio is the independent, MIT-licensed open-source edition of that vision. Version 0.2.0 focuses on foundational hand-shape and movement exercises that support future sign-language learning features. CameraX and MediaPipe supply hand landmarks to a local geometric comparison engine. Hand tracking is an enabling technology, not the project's purpose.

The current OSS release does not yet include a validated ISL or ASL vocabulary, sign recognition or translation.

[Build guide](#build-from-source) · [Verification](docs/verification.md) · [Privacy](docs/privacy.md)

## Current learning and practice features

- Learn four guided exercises: open palm, finger fan, wrist glide, and pinch and release.
- Start the camera and view a live diagram of 21 hand landmarks.
- Record a two-second reference, then repeat the movement and compare geometric errors.
- Save references on your device, review up to 40 recent comparisons, and erase your practice data.
- Switch between light and dark themes; manage camera permissions in Settings.

No account, advertisements, runtime internet permission, or cloud inference. The current exercises develop foundational movement skills; they are not presented as verified ISL/ASL lessons or linguistic correctness assessments.

## Source-only development preview

This independent source release does not distribute an APK or model weights. Build the Android app locally using the instructions below. The earlier Studio 0.2.0 development build was tested on a phone: Learn, Practice, History and Settings pages rendered, and a camera preview showed detected hand landmarks. A completed camera-based comparison and persistence test still need evidence. The source includes a lifecycle guard for uninitialized Practice controls.

### Practice workflow

Open Learn → choose an exercise → Start camera → record a reference → Repeat → inspect shape and path errors. Lower errors indicate closer geometric agreement, not linguistic correctness. See [device test checklist](docs/verification.md#device-test-checklist).

## Browser example

The independent browser demo uses synthetic hand coordinates. Open `examples/index.html` in a browser. It requires neither a camera nor a model.

![Actual browser demonstration, not the Android Studio interface](docs/screenshots/motion-lab.png)

Native Android screenshots are not included in this source-only preview. The browser image above is explicitly a separate demonstration.

## Build from source

Requirements: JDK 17, Android SDK platform 35 and compatible build tools, Python 3, Node.js, and internet access during dependency/model acquisition. Gradle 8.9 is provisioned with a pinned checksum by the existing build script.

From a clean checkout:

```sh
python3 scripts/check-export.py
bash scripts/studio-build.sh
```

Set `ANDROID_SDK_ROOT` to your installed Android SDK before building. The Studio script runs core tests, fetches the pinned public model, checks the resolved dependencies against OSV and license metadata, compiles, runs lint, verifies the APK signature and checks packaged assets and permissions.

Output: `app/build/outputs/apk/debug/app-debug.apk`. Generated model files and notices must not be committed. See [asset provenance](docs/assets.md).

## Architecture

| Module | Responsibility |
| --- | --- |
| app | Android exercises, camera UI, history and settings |
| tracking | Single-worker MediaPipe adapter |
| practice | Bounded capture and palm-normalized motion comparison |
| examples | Independent browser demonstration |
| tests | JVM and browser assertions |

See [architecture](docs/architecture.md), [verification](docs/verification.md), [contributing](CONTRIBUTING.md) and [security](SECURITY.md).

## Sign language roadmap

- Add sign-specific lessons and vocabulary with appropriate permissions and fluent-signer review, prioritizing ISL before expanding ASL support.
- Evaluate sign recognition on independent, signer-diverse data.
- Develop meaningful correction feedback, including relevant hand, facial and body movements.
- Research continuous sign-language recognition and translation while maintaining offline accessibility.

These are development goals, not features available in Studio 0.2.0. Sign languages are complete natural languages; matching hand geometry alone cannot establish linguistic correctness.

## Limitations and licensing

Single-hand 2D motion comparison is sensitive to camera framing, hand switching, occlusion and lighting. No sign vocabulary, linguistic grading, device performance benchmark or recognition accuracy is claimed.

Original source: [MIT](LICENSE). Public MediaPipe model: Apache 2.0, with its own attribution and terms. Dependencies retain their original licenses. See [third-party notices](THIRD_PARTY_NOTICES.md) and [asset provenance](docs/assets.md). Public redistribution of the complete APK requires applicable third-party notices and compliance review.
