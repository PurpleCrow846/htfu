# HTFU

HTFU is an offline workout tracker for Android. Pick a program (Stronglifts 5x5, 100 Pushups, Couch to 5K, 5/3/1, military and first-responder fitness tests, and many more) or build your own, log every set, and watch your numbers go up.

- **No internet permission.** The app cannot go online. There are no ads, no analytics, no trackers and no account.
- **Your data stays on your phone.** Workouts, settings and progress photos live in the app's own storage. Android cloud backup and device-to-device transfer are switched off for it; the in-app backup file is the only way data leaves the phone, and only when you save it.
- **No third-party libraries.** Only the Android framework is used.

## Features

- More than 40 built-in programs: bodyweight (100 Pushups, 20 Pullups, 100 Squats, Recommended Routine, Murph), barbell (Stronglifts 5x5, Starting Strength, 5/3/1, nSuns, GZCLP, Greyskull LP, Texas Method, Madcow 5x5, Push Pull Legs, Upper Lower, YOLO), kettlebell (Simple & Sinister), running (Couch to 5K, Bridge to 10K, Half Marathon Novice 1, Beep Test), fitness tests (Army AFT, Marine PFT, Navy PRT, Air Force PFRA, CF EXPRES, Ontario PREP and PIN, firefighter tests) and mobility routines
- Custom plans with any mix of reps, weight, time and distance
- Automatic progression and deloads, a rest timer that keeps running in a notification, and optional voice cues
- Hands-free rep counter using the proximity or motion sensor
- Plate calculator and % of 1RM calculator, exercise how-to guides
- Charts, personal records (heaviest weight, estimated 1RM, best workout volume, reps, distance, pace, time) with trophy badges, streaks, a calendar and achievements
- Body weight, measurements and optional progress photos
- Nutrition: a food log by meal with an offline food list (Canadian products first) and an offline barcode reader, your own foods, calorie and macro targets from your profile and goal, and daily, weekly and macro charts
- Plan Builder: build custom circuit plans mixing mobility, functional fitness, weights, and cardio by goals, duration (15–90 min), equipment, days/week, focus areas, and flexible shift-worker rotation
- Streamlined 4-tab layout (Today, Plans with My Plans / Build / Browse and equipment filters, Log with History & Progress, Nutrition) with a top-right Settings gear, action-first Today with collapsible blocks and an at-a-glance streak/macro strip, and optional external YouTube form-video links (toggleable in Settings) under exercise form guides
- Workout-day reminders (re-armed after a reboot) and two home-screen widgets you add separately: HTFU Workouts (today's workout and streak) and HTFU Nutrition (today's calories, the macro pie, Add food and Scan barcode)
- Backup and restore to a single file; Excel and CSV export; share plans and sessions with friends as files
- Import your workout history from the Strong app (its CSV export), previewed before anything is saved; offline
- Imperial or metric units, ten themes (four soft rose, lavender, coral and teal styles, each in light and dark) and a high-contrast colour scheme

## Permissions

| Permission | Why |
|---|---|
| `VIBRATE` | Rest timer and rep feedback |
| `POST_NOTIFICATIONS` | Workout reminders and the rest-timer notification |
| `RECEIVE_BOOT_COMPLETED` | Re-arm reminders after the phone restarts |
| `SCHEDULE_EXACT_ALARM` | Reminders and the rest timer go off on time |

That is the complete list. There is no `INTERNET` permission.

## How it is built

The app is a single offline web page (`app/src/main/assets/www/index.html`) shown in an Android `WebView`, plus a small Java layer (`app/src/main/java/app/htfu/`) for the things a web page cannot do: notifications, exact alarms, the boot receiver, the home-screen widget, vibration, the motion/proximity rep counter, text-to-speech cues, and saving/opening files through Android's file picker. The page talks to Java through `@JavascriptInterface` bridges (`AndroidExport`, `AndroidReminders`, `AndroidRest`, `AndroidVoice`, `AndroidLinks`). Links to outside sources open in your browser; the app itself never loads anything from the network.

The same page also runs as a web app at <https://htfu.app/>.

## Building

Requirements: JDK 17 and the Android SDK (platform 34, build-tools 34.0.0).

```sh
git clone https://github.com/PurpleCrow846/htfu.git
cd htfu
echo "sdk.dir=/path/to/Android/Sdk" > local.properties   # or set ANDROID_HOME
./gradlew assembleRelease
```

The unsigned APK is written to `app/build/outputs/apk/release/HTFU-1.18.apk`. Sign it with your own key:

```sh
apksigner sign --ks my.jks --out HTFU-1.18-signed.apk app/build/outputs/apk/release/HTFU-1.18.apk
```

`./gradlew assembleDebug` builds a debug-signed `HTFU-1.18-debug.apk` you can install directly.

## Food data

The Nutrition tab works fully offline. Its food list is built into the page and the barcode is read from a photo on the phone (the camera app takes the photo; HTFU has no camera permission). Barcode photos are not saved.

- **Open Food Facts** (<https://world.openfoodfacts.org/>): packaged foods. Contains information from Open Food Facts, made available under the [Open Database License (ODbL) 1.0](https://opendatacommons.org/licenses/odbl/1-0/); individual contents under the [Database Contents License](https://opendatacommons.org/licenses/dbcl/1-0/). Since HTFU 1.15 the app uses the official export of 5 December 2026 (until 1.14: a 1 December 2026 export), with English names for products listed only in French (the French names still find them in search), reduced to name, brand, barcode, calories, protein, fat, carbohydrate, sugars and serving size for products sold in Canada plus US products scanned by at least two people. The reduced list is a derivative database shared under the same ODbL terms (the `foodcat110` block inside `index.html`).
- **Canadian Nutrient File 2026** (Health Canada, <https://open.canada.ca/data/en/dataset/1b6139bd-ed7e-4043-bc28-ff00e10f3109>; CNF 2015 until 1.14): generic and whole foods. Contains information licensed under the [Open Government Licence – Canada](https://open.canada.ca/en/open-government-licence-canada).

Food values are a guide; labels vary and Open Food Facts is filled in by volunteers, so some barcodes are missing.

## License

Copyright (C) 2026 PurpleCrow846

HTFU is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. See [LICENSE](LICENSE).

The page embeds subsets of these fonts, each under the SIL Open Font License 1.1 (texts in [`licenses/fonts/`](licenses/fonts/)): Oswald, Black Ops One, Bebas Neue, Archivo Black, Space Grotesk, Chakra Petch and Roboto Condensed.
