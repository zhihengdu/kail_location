# Kail Location Free

[中文](README.md) · [Build and test log](docs/maintenance/BUILD_AND_TEST.md) · [Feature matrix](docs/maintenance/FREE_EDITION_MATRIX.md)

An independent Android test tool based on a [pinned upstream Kail Location revision](https://github.com/noellegazelle6/kail_location/tree/7c5116a266c5fb1d81c77e8b25a3aaba97717349), not an official upstream release. **Use only on devices you have permission to test.** Android marks the test locations as `mock`. GPS tests may affect other apps on the device.

Hold a position or play a route with speed, per-point waits, looping and local favorites. **No account, subscription or usage quota is required.** The app has no Internet permission, payments, analytics, cloud sync, online map or navigation services. Root, Xposed, sandbox, step, camera, Wi-Fi, cell and NFC simulation are out of scope. The original projects, guides and screenshots remain for upstream comparison only.

## Run a test

1. Use Android 8.1 (API 27) or later. Build the debug APK locally or download `free-apks-*` from a successful **Actions → Free Android** run in this fork and extract `debug/app-debug.apk`. The unsigned release APK is not installable.
2. In **Editor**, enter WGS84 points, **latitude first**, one `latitude, longitude[, wait seconds]` per line. Use a decimal point. One line holds the position until stopped. Multiple lines play in order:

   ```text
   31.2304, 121.4737, 1
   31.23045, 121.47374, 2
   ```

3. Use up to 500 points, waits of 0–86400 whole seconds and speed of 0.1–100 m/s. After the final wait, a repeat jumps back to the start; otherwise playback ends. Coordinates are linearly interpolated without road matching. Distance and speed are approximate.
4. Editing and saving work without permissions. To play, allow **approximate location** for the location foreground service and enable notifications. Enable device location and Developer options, then choose **Kail Location Free** under **Select mock location app**. If the settings screen immediately closes, check that Developer options are enabled first. Return to the app and tap **Start GPS test**.
5. Tap **Stop** in the app or notification to resume editing. Deselect the mock location app after testing. Forced termination or permission revocation may prevent cleanup. Check the device settings and restart the test device if needed. Playback never starts automatically after a restart.

## Records and upgrades

- Saving or successfully sending the first point adds the entry to private, on-device history. Up to 100 entries are retained, protecting favorites first. Load to edit and save a copy, unfavorite or delete a record. The app does not read real tracks or send records to a server.
- Only data already accessible in the same sandbox is displayed. Older WGS84 locations in `HistoryLocation.db` and BD-09 routes in `saved_routes` are read-only, up to 100 of each. Check the approximate BD-09 conversion before playback. No writes to the old database, online navigation migration or account import.
- Version `1.7.2-free.1` (47). Debug uses `com.kail.location.debug` for side-by-side testing without access to the original app’s private data. Release uses `com.kail.location`. An in-place upgrade requires a matching independent signing certificate and a compatible version code. **Back up your data first. Do not uninstall an old app to resolve a signing mismatch.** CI debug keys can vary between runs. Physical devices and in-place upgrades have not been verified.

## Build from source

Run at the repository root on this fork’s `main` branch. Use JDK 21, Android SDK platform 36, Build Tools 36.0.0, Android command-line tools and Python 3. Set `JAVA_HOME` and `ANDROID_HOME` and put SDK command-line tools on PATH. The first build downloads dependencies. No map key, backend, NDK or release key is needed.

```sh
sdkmanager 'platforms;android-36' 'build-tools;36.0.0'
./gradlew --console=plain :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease
python3 scripts/verify_free.py --apk
```

The root project maps `:app` to `standalone/` and shares only the upstream `geo` and `views/theme` source directories. Outputs:

- `standalone/build/outputs/apk/debug/app-debug.apk`: debug-signed, for testing only.
- `standalone/build/outputs/apk/release/app-release-unsigned.apk`: unsigned. Distributors with their own certificate can use Android Build Tools `zipalign`, `apksigner sign` and `apksigner verify` outside the repository. Never commit keys or passwords. CI neither signs the release APK nor publishes a release.

Free Android checks pushes to `main` and same-repository pull requests targeting `main`. To trigger it manually use `gh workflow run free-android.yml --repo zhihengdu/kail_location --ref main`. See the [maintenance handoff](docs/maintenance/AGENT_HANDOFF.md) and [upstream sync log](docs/maintenance/UPSTREAM_SYNC.md).

## Credits and license

Derived from [noellegazelle6/kail_location](https://github.com/noellegazelle6/kail_location). Thanks to the original author, contributors and [projects credited upstream](https://github.com/noellegazelle6/kail_location/blob/7c5116a266c5fb1d81c77e8b25a3aaba97717349/README_EN.md). See [custom changes](docs/maintenance/CUSTOM_CHANGES.md) and [decisions](docs/maintenance/DECISIONS.md). Licensed under [GNU GPL v3.0](LICENSE.txt).
