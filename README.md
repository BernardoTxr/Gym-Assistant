# Gym Assistant

A quiet, offline-first Android journal for gym, running, cycling, volleyball and body weight. Data stays on the device; export a JSON backup before changing phones or uninstalling.

## Features

- Monthly calendar, multiple completed sessions per day, and one optional weight per day.
- Gym sessions with a fixed illustrated exercise catalogue and set counts.
- Running and cycling with duration, distance and automatically calculated pace.
- Weight trends, cardio trends and muscle-group set totals.
- Offline operation, editable history, and local backup/restore.

Each exercise contributes its sets to its primary muscle group only. Cardio period pace is total duration divided by total distance. Volleyball records only the date and activity type.

## Build

Android Studio with Android SDK 35 and JDK 17, or Gradle 8.9:

```sh
gradle :app:testDebugUnitTest :app:lintDebug :app:assembleRelease
```

A release APK must be signed with a retained private key before installation. The same key is required for subsequent app updates. Never commit signing keys or private data. GitHub Actions builds an aligned unsigned APK; sign and verify it locally using the Android SDK's `apksigner`.

## Illustration credits

Artwork by [Bryl Lim](https://bryllim.com), based in part on [Everkinetic](https://github.com/everkinetic/data), from [Workout Guide](https://github.com/bryllim/workout-guide). Assets are licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). The selected frames are bundled without changes. The sliding hamstring curl and single-cable crossover, curl and overhead triceps diagrams are original MIT-licensed artwork. See [ASSET_ATTRIBUTION.json](ASSET_ATTRIBUTION.json) for per-exercise provenance. Application source code is MIT licensed; artwork is separately licensed.
