# Video Downloader

A minimal Android app for downloading videos from direct HTTP(S) file URLs. Paste a direct video URL and tap **Download**; Android's Download Manager saves the file in the device's Downloads folder.

Use only URLs for videos you own or are authorized to download. This app does not extract video streams from YouTube, Facebook, or other webpage links, and does not bypass platform protections or access controls. A webpage URL is not a direct video-file URL.

## Build the APK

The GitHub Actions workflow builds a debug APK on pushes to `main` and can also be started manually from the repository's **Actions** tab. Download the `video-downloader-debug-apk` artifact from the completed workflow run. The APK is at `app/build/outputs/apk/debug/app-debug.apk` inside the artifact.

The project uses Android SDK 35, Java 17, and Gradle 8.9. Minimum Android version is 6.0 (API 23).
