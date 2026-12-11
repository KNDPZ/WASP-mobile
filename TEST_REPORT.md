# WASP v0.4.28 — Downloaded playlist accordion validation

## Implemented
- Downloaded songs / Playlists begins collapsed for all playlist headers.
- Tapping a header reveals its local track rows; tapping it again closes it.
- Tapping a different header closes the previous open playlist, so at most one is open.
- Playlist header has no new/different background or color on expansion.
- Song thumbnails/rows are built lazily when opened, not for every collapsed playlist.
- Playlist delete button retains its own listener and existing confirmation logic.
- Hidden playlist songs remain counted as playlist members and do not appear in the independent-song section.
- No changes to the stored downloaded songs, playlist records, encryption, or Cloudflare.

## Tests executed locally
- 28 Python source/behavior contract checks: passed.
- Standalone Java server, version-order, and encrypted GCM tests: passed.
- Real Java download-queue JVM test (including pause/recovery): passed.
- Offline store stub compilation and shared-reference/deletion tests: passed.
- Android UI interaction verified structurally against MainActivity.java, but **not** on a physical phone or emulator.

## Outstanding verification
- Run GitHub Actions Android debug and signed-release builds against the actual Android SDK.
- On phone: open Downloaded songs > Playlists, verify all collapsed and one-at-a-time expansion; verify artworks, safe deletion and scrolling.
