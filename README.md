# LEO WALLS

**Motion, with intention.** A free Android live-wallpaper experience built around a carefully edited visual library and your own videos.

## First foundation release
- Native Android live-wallpaper service using Media3.
- Import a video from device storage.
- Silent looping playback while the wallpaper is visible.
- Pause playback when the wallpaper is not visible.
- Android 6.0+ baseline, with Android 10 as a primary test target.
- GitHub Actions debug APK builds.

## Build
The GitHub Actions workflow builds a debug APK on pushes to `main` and manual workflow dispatches. Download the artifact named `leo-walls-debug` from the completed workflow run.

## Device notes
Android live wallpapers use the platform WallpaperService API. Lock-screen support is manufacturer and software dependent. Huawei EMUI behavior must be tested on physical devices; universal lock-screen support is not claimed.

## Roadmap
1. Curated, legally licensed online wallpaper library.
2. Search, collections, favourites and download management.
3. Per-wallpaper preview and apply flow.
4. Battery and thermal testing on real devices.
5. Huawei EMUI compatibility investigation.

## Media licensing
Wallpaper media will be added only when it is original, user-contributed, or licensed for the intended hosting and redistribution. App source and wallpaper media may have separate licences.
