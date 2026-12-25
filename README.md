# My A/L 2027

An Android study planner with a Sinhala interface and the existing lavender-and-white design.

## Build

The project uses Android Gradle Plugin 8.6.1 and Gradle 8.7. With Java 17 and the Android SDK installed, run:

```sh
gradle --no-daemon assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

Push to `main` or manually run **Build My A-L 2027 APK** from the Actions tab. Download the generated **MyAL2027-APK** artifact from the completed workflow run.