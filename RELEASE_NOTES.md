# WASP Mobile Slate v0.4.3 — Local Storage Manager

## Changes
- Add **Local storage** to **General settings**, above **App updates**.
- Add a native **Manage** page for local storage.
- Show a local phone storage report for:
  - **App data**
  - **Cache**
  - **Downloaded tracks**
- Show phone storage context including total capacity, free storage, and tracked WASP Slate storage.
- Add **Clear app data**, **Clear cache**, and **Clear downloaded tracks** actions with confirmations.
- Move app-managed downloaded tracks into a Slate-controlled folder so they can be measured and removed from inside the app.
- Preserve the offline-first Slate shell, multi-server management, account management, and in-app updater.

## Notes
- Clearing **App data** resets saved server entries, local sessions, and Slate-side settings on the phone.
- Clearing **Cache** removes temporary files only.
- Clearing **Downloaded tracks** deletes only the files downloaded and stored locally by WASP Slate.
- No WASP server deployment, Docker container, or D1 database is modified by this Android update.

## Versioning
- Android version name: **0.4.3**
- Android version code: **7**

**GitHub Release title:** `WASP Mobile Slate v0.4.3 — Local Storage Manager`
