# Model and asset provenance

The source repository does not track model binaries, signer recordings, datasets, or generated APKs. The independent browser example uses original synthetic coordinates.

## Studio 0.2.0 model

| Field | Value |
| --- | --- |
| Model | Google MediaPipe Hand Landmarker Full, float16, version 1 |
| Artifact | hand_landmarker.task |
| Size | 7,819,105 bytes |
| SHA-256 | `fbc2a30080c3c557093b5ddfc334698132eb341044ccee322ccf8bcf3607cde1` |
| License | Apache License, Version 2.0 |
| Upstream | [Pinned Google model](https://storage.googleapis.com/mediapipe-models/hand_landmarker/hand_landmarker/float16/1/hand_landmarker.task) |
| License evidence | [Google's model card, page 2](https://storage.googleapis.com/mediapipe-assets/Model%20Card%20Hand%20Tracking%20%28Lite_Full%29%20with%20Fairness%20Oct%202021.pdf#page=2) |
| Artifact identity | [LiteRT community model card and SHA-256](https://huggingface.co/litert-community/MediaPipe-HandLandmarker-Full) |
| License text | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |

Reviewed December 15, 2026. Google's model card expressly identifies the model license as Apache 2.0. The independent artifact listing identifies the same pinned upstream file and digest. The Studio build checks that digest, includes an unmodified model, embeds the Apache license text and model attribution in NOTICE.txt, and verifies both in the generated APK. The reported Studio 0.2.0 build passed those checks.

Apache 2.0 permits redistribution provided its conditions are met, including retaining applicable notices and supplying the license. This model-specific assessment does not establish that every native library or transitive dependency in the combined APK has satisfied its own distribution conditions.

Run the Studio build script for authorized provisioning. Never commit generated model assets or recordings. See [third-party notices](../THIRD_PARTY_NOTICES.md) for whole-APK compliance and [official Hand Landmarker documentation](https://ai.google.dev/edge/mediapipe/solutions/vision/hand_landmarker) for intended use and limitations.
