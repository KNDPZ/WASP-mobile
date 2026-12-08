# WASP v0.4.18 source update

Use `DEPLOY_POWERSHELL.md`. Apply the entire source ZIP to the `WASP-mobile` repository, preserving existing Git history and signing secrets. Do not upload ZIP files as GitHub source files. Verify the signed release publishes `WASP-Mobile-Slate.apk` before checking updates in WASP.

The update does not erase downloaded music or modify WASP servers. Existing playlists without cached original artwork use the mosaic fallback until their artwork is refreshed by downloading the playlist again.
