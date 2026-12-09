# WASP v0.4.20 — Validation

- The personal offline playlist now has a dedicated Play button on its image in both offline Playlists and My Playlists, not a hover-only generic control.
- Browser regression test verifies visibility, button position within each personal card, and that a click starts only that playlist's tracks in saved order.
- Server-downloaded playlist control and online UI are deliberately unchanged.
- Existing source/Java/download/navigation tests must continue to pass.
- Android build and signed update verification are performed by GitHub Actions; actual-phone playback still requires testing.
