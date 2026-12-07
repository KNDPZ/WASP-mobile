# WASP v0.4.8 — Unified Offline & Online Player

This release fixes the inconsistent downloaded-music experience introduced in v0.4.7. **Offline mode now uses the original WASP UI**, not a separate miniature player.

## Changes

- Use bundled `index.html`, WASP navigation, Now Playing, library browsing, search, artist and playlist layouts for offline mode as well as server mode.
- Replace the separate downloaded-music page with a locally served, read-only track/playlist/biography catalogue that the existing WASP player can consume.
- Play downloaded songs through the same underlying WASP audio element using on-device encrypted audio and artwork endpoints. Offline browsing cannot contact a registered server or unregistered external domain.
- Rename the source selector option to **Offline mode** and display it as a selectable entry with the same style as normal servers, including its selected-state marker. Allow immediate switching back to any saved server.
- Persist Offline mode selection across launches, and skip automatic GitHub update checks while this source is selected. Manual **Check for updates** remains available.
- Change **General settings → Downloaded songs** from a source switch into a native management page listing saved tracks, artist/album, size and an individual remove action. The existing Local storage page links to the same list.
- Keep downloaded playlists available through `/#playlists/downloaded` in the original WASP playlist-card design. Android's six-button Playlists tab opens this route when using Offline mode. Playlist detail pages reuse WASP's own layout.
- Reuse stored album/artist artwork and cached biography when available; no remote metadata fetch is performed in Offline mode.
- Preserve v0.4.7's encrypted downloads, repeat badge, micro-SD icon, WASP colors, Android media controls and post-install APK cleanup.

## Compatibility

- Version `0.4.8`, Android versionCode `13`.
- Android package `online.playy.waspslate` and signing key unchanged.
- GitHub release asset stays `WASP-Mobile-Slate.apk` for compatibility with the installed updater.
- Stored `.wasp` audio and native downloaded-track/playlist index are retained; no migration or server/database change is required.
- Existing online WASP music servers are unchanged.

## Testing limitations

Standalone tests and JavaScript syntax checks pass locally. The native offline catalogue and audio bridge compile against Android API stubs. **A full Android Gradle build and playback on an actual offline phone still require GitHub Actions and device verification.** Test artwork, seek, bio and switching with Airplane mode before relying on an entire downloaded collection.

**GitHub Release title:** `WASP v0.4.8 — Unified Offline & Online Player`
