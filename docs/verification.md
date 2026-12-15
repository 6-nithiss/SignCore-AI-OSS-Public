# Verification and release status

Reviewed 2026-12-15. Historical results refer to the Studio 0.2.0 development build; this publication is an independent source-only preview.

| Check | Evidence/status |
| --- | --- |
| Development release identity | Build-reported APK digest matched its uploaded test artifact; no APK distributed here |
| Java comparison core | 10 assertions passed in the development build |
| Browser core | 5 assertions reported passed by build |
| Android | Debug compilation, lint and APK signature reported passed |
| Dependencies | 70 Maven components; no missing license metadata and no OSV matches reported by build |
| Model license | Google's model card identifies Apache 2.0; artifact digest matched published listing |
| Model and permissions | Build reported model hash, notices, exported components and permissions passed |
| Real-device launch and navigation | Maintainer screenshots show Learn, Practice, History and Settings rendered on Android |
| Live camera and hand landmarks | A device screenshot shows an open-palm camera preview and corresponding landmark diagram; temporal tracking performance is not measured |
| Camera-based gesture comparison | Pending; no completed shape/path error result is visible, and the supplied History page is empty |
| Lifecycle correction | Guard against uninitialized Practice controls added after test release; source publication requires a successful new Android build |
| Distribution | Source only; no APK or model binary is distributed. Full native/third-party binary notices require separate review |

Core tests exercise identical trajectories, scale/translation/time normalization, opposite motion, short or discontinuous clips, invalid coordinates, timestamp ordering and defensive copying. They do not measure camera tracking or linguistic accuracy.

## Device test checklist

Use the actual Studio APK, offline (airplane mode with Wi-Fi off), on an Android phone:

1. Launch the Learn page; background and reopen the app before navigating to Practice. Check for crashes.
2. Select Open palm or Wrist glide; start camera and grant permission. Move a visible hand and confirm landmarks follow the movement.
3. Record a valid two-second reference; repeat similar movement and confirm finite shape/path errors are displayed.
4. Repeat a deliberately different movement; confirm the mismatch produces a higher relevant error under similar framing.
5. Verify History records the comparisons, then close and reopen and confirm the reference/history persists.
6. Deny/regrant camera permission; verify understandable recovery. Stop camera and check that preview stops.
7. Test both themes and back navigation; verify erase data removes saved references/history.

Device screenshots showed the Learn page, Practice screen, detected hand landmarks, empty History and Settings. Camera-based comparison results and persistence still need evidence. Use actual screenshots with consent and omit personal camera backgrounds and notification information.
