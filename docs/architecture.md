# Architecture

SignCore Studio is a foundational sign-language learning research and practice edition. Landmark detection supports movement feedback; it is not the ultimate product objective. Current geometric exercises do not establish ISL or ASL correctness. Sign-specific learning and translation require separate linguistic validation.

The Android Studio camera and the separate synthetic browser example exercise a bounded generic practice core:

```
Synthetic coordinate generator ──┐
                               ├── timestamped hand points ── Capture
CameraX → MediaPipe hand task ──┘                               │
                                                               ▼
                                                      Motion.compare
                                                               │
                                                  shape / trajectory error
```

`Motion.Sample` copies 21 two-dimensional points; `Capture` limits a clip to 120 frames and rejects non-monotonic timestamps. The comparison interpolates 24 relative-time samples, measures wrist-relative hand shape normalized by mean palm distance, and independently measures wrist displacement normalized by initial palm distance. The measure intentionally has no sign vocabulary, learned model, rejection classifier, or linguistic correctness interpretation. Translation, rotation, finger occlusion and hand switching can change the measurements. The camera adapter uses a separate landmark diagram, not a purported pixel-aligned overlay.

Android uses CameraX with keep-only-latest backpressure; the MediaPipe worker is confined to a single executor. On stop, camera use and in-memory captures are cleared. Saved references and the latest 40 comparison records persist in private app preferences until the user erases them. The browser example independently implements the documented metric on synthetic landmarks. Its screenshot is from that running example, not a native Android screenshot.

Future contributions: handedness handling, accessibility testing, capture guidance, timestamp robustness, optional backend adapters, geometric metric validation, and opt-in offline calibration. Sign-language claims require real independent linguistic evaluation and appropriate consent.
