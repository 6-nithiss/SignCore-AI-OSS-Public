# Third-party notices and dependency review

Original project source is MIT licensed. Third-party dependencies and the unmodified public MediaPipe model retain their respective licenses.

| Component | Version | License evidence |
| --- | --- | --- |
| Android Gradle Plugin | 8.7.3 | [Android tools source](https://android.googlesource.com/platform/tools/base/) |
| Gradle | 8.9 | [Apache 2.0](https://github.com/gradle/gradle/blob/master/LICENSE) |
| Android SDK | 35 | [SDK terms](https://developer.android.com/studio/terms) |
| AndroidX Activity | 1.9.3 | [Apache 2.0](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/LICENSE.txt) |
| CameraX core, camera2, lifecycle, view | 1.4.2 | [AndroidX Apache 2.0](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/LICENSE.txt) |
| MediaPipe Tasks Vision | 0.10.21 | [Apache 2.0](https://github.com/google-ai-edge/mediapipe/blob/master/LICENSE) |
| Google Guava | 33.7.2-android | [Apache 2.0](https://github.com/google/guava/blob/master/COPYING) |
| Protocol Buffers javalite | 4.27.5 | [BSD-3-Clause](https://github.com/protocolbuffers/protobuf/blob/main/LICENSE) |
| MediaPipe Hand Landmarker Full | float16 v1 | [Apache 2.0 model-specific evidence](docs/assets.md) |

## Studio 0.2.0 verification

The build reported 70 resolved Maven components with license metadata present and no OSV matches. The APK audit verified the pinned model and packaged notices, declared permissions, exported components and signature. The generated NOTICE.txt includes the model attribution, Apache license text, and resolved Maven component/license-name inventory.

A POM license name or no OSV match is not complete redistribution clearance or a guarantee of security. The full required copyright and license texts (including BSD notices), embedded native third-party notices and any artifact-specific distribution terms still require inspection. The APK is a private debug test build, not a fully cleared public binary distribution.

No proprietary recognition weights or project training datasets are part of the Studio source. See [verification](docs/verification.md).
