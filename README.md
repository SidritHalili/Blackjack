# ♠ Blackjack Android App

A fully functional Blackjack card game built with Kotlin for Android.

## Features
- 🃏 6-deck shoe (like a real casino)
- 💰 Betting system with chips ($10, $25, $50, $100)
- 👊 Hit, ✋ Stand, 2X Double Down
- 🎉 Blackjack pays 3:2
- 🔄 Auto-restart when balance runs out (resets to $1000)
- ✨ Card deal animations

## How to Open in Android Studio

1. Open **Android Studio**
2. Click **"Open"** and select the `BlackjackApp` folder
3. Wait for Gradle sync to complete
4. Connect an Android device or start an emulator (API 24+)
5. Click ▶ **Run**

## How to Play
1. Place your bet using the chip buttons ($10–$100)
2. Press **DEAL** to start the hand
3. **HIT** to draw another card
4. **STAND** to end your turn (dealer plays)
5. **DOUBLE** to double your bet and receive exactly one more card

## Game Rules
- Blackjack (Ace + 10-value) pays 3:2
- Dealer stands on soft 17
- Player busts at 22+
- Ties (push) return your bet

## Project Structure
```
BlackjackApp/
├── app/src/main/
│   ├── java/com/example/blackjack/
│   │   ├── MainActivity.kt      ← UI logic & button handlers
│   │   └── BlackjackGame.kt     ← Game engine (deck, cards, scoring)
│   ├── res/
│   │   ├── layout/activity_main.xml   ← UI layout
│   │   ├── values/styles.xml          ← Button styles & theme
│   │   └── drawable/chip_background.xml
│   └── AndroidManifest.xml
├── app/build.gradle
├── build.gradle
└── settings.gradle
```

## Requirements
- Android Studio Hedgehog (2023.1.1) or newer
- Min SDK: Android 7.0 (API 24)
- Target SDK: Android 14 (API 34)
