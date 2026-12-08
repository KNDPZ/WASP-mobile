# WASP v0.4.13 — Validation

- All standalone Java and existing static regression tests should be run using `bash tests/run-tests.sh` and the Python checks in GitHub Actions.
- New download-queue contract test covers native progress callback, queued/active/finished/canceled states, JSON bridge, activity queue/management controls, JavaScript floating status, rings, and playlist/artist hooks.
- JavaScript syntax is checked with Node.js locally.
- A full Android APK build/sign and hardware phone test are still required; JVM/static checks cannot prove the real UI or OS lifecycle behavior.
