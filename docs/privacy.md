# Privacy

Studio requests camera permission only when the user starts Practice camera mode. Frames are processed locally in memory. Reference landmark coordinates and up to 40 comparison records are stored in private app preferences; erase them through Settings. Attempts and camera images are not intentionally saved. The independent browser demo uses synthetic coordinates and does not request camera, microphone, storage or account access.

The source manifest disables backup and cleartext traffic and removes INTERNET and common shared-storage/media permissions. The Studio release reported passing its merged-permission and exported-component checks; the audit permits network-state access but not INTERNET. This is source/build evidence, not an independent device privacy certification. External Android components and operating-system services are outside the app's control.
