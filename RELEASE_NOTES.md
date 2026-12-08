# WASP v0.4.18 — Personal Offline Playlists

**New:** Create and manage personal playlists entirely on the phone in Offline mode. Start with a downloaded track using **+ Add to playlist**, then add more downloaded songs, including music downloaded from different WASP servers. No WASP account or network connection is required.

- **My playlists** in the Offline mode menu shows personal playlists instead of server-owned Private/Public playlists.
- Edit local playlists: rename, rearrange song order, remove songs from a playlist, or delete the playlist while retaining encrypted tracks.
- Personal playlists also appear under **Playlists → Downloaded playlists**, alongside previously downloaded server playlists, with the familiar cover and Play control.
- Spotify/Deezer import, sign-in prompts, and server-side editing are not shown for offline playlists. Online playlist and account features are unchanged.
- Safeguard: removing a downloaded server playlist cannot delete a locally saved track that is referenced by a personal offline playlist.
- Existing encrypted files and local catalogue migrate additively. No re-download, re-signing, or server update required.

**Version:** Android `0.4.18` · `versionCode 23` · package `online.playy.waspslate` · signed asset `WASP-Mobile-Slate.apk`.

**Compatibility:** Signed in-place upgrade from 0.4.17; Android 8.0+. No cloud sync of personal offline playlists. Deleting app data or uninstalling can remove local playlist metadata and downloaded files.

**Verification:** Local source tests and browser simulation. GitHub Actions APK compilation and device testing (including offline storage) remain necessary.

**GitHub Release title:** `WASP v0.4.18 — Personal Offline Playlists`
