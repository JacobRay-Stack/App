# Memory Match

A polished memory card matching game for Android, ready for the Google Play Store.

## Gameplay

Flip pairs of cards to find all matching emoji pairs. The fewer moves and the faster you finish, the better your score!

- **Easy mode** — 4×4 grid (8 pairs)
- **Hard mode** — 6×6 grid (18 pairs)

## Features

- Two difficulty levels
- Live move counter and timer
- Personal best score saved per difficulty
- Clean dark-themed UI
- Works on Android 7.0+ (API 24+)

## Project Structure

```
app/src/main/
├── java/com/example/memorymatch/
│   ├── MainActivity.kt       — Home screen with difficulty selection
│   ├── GameActivity.kt       — Core game logic and UI
│   ├── CardAdapter.kt        — RecyclerView adapter for the card grid
│   └── Card.kt               — Card data model
└── res/
    ├── layout/               — Screen and item layouts
    ├── values/               — Colors, strings, themes
    └── drawable/             — Card back pattern
```

## Building

Open in Android Studio and run on a device or emulator (API 24+), or build a release APK:

```bash
./gradlew assembleRelease
```

## Play Store Publishing Checklist

1. Generate a signed APK / AAB (`Build > Generate Signed Bundle/APK`)
2. Create a Play Console developer account
3. Upload the AAB, add store listing (description, screenshots, icon)
4. Set content rating and pricing
5. Submit for review
