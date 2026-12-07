# 60 Years Life Countdown — Live Wallpaper (Auto-Build Ready)

This project includes GitHub Actions (`.github/workflows/build-apk.yml`) so you can build the real installable Android Live Wallpaper `.apk` directly from your phone without a PC.

## How to Build APK from Your Phone using GitHub
1. Create a free account on [GitHub](https://github.com) and create a new repository (e.g., `life-countdown-wallpaper`).
2. Extract `LifeCountdownLiveWallpaper-v2.zip` and upload all files & folders into the root of your repository.
   *(Tip: If your phone file manager hides the `.github` folder, enable "Show hidden files" or create `.github/workflows/build-apk.yml` manually in GitHub.)*
3. Open the **Actions** tab in your GitHub repository.
4. Click **Build Live Wallpaper APK** -> **Run workflow** (or wait for it to run automatically after upload).
5. After 2-3 minutes, click the completed workflow run and download **LifeCountdownLiveWallpaper-APK** from the **Artifacts** section.
6. Unzip the downloaded artifact, install `app-debug.apk` on your phone, open the app, and tap **Set as Live Wallpaper**.
