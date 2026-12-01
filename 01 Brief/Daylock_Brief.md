# Daylock brief

Started: 1 December 2026
Status: design done, build not started
Platform: Android only (first target: Honor 200 Lite, MagicOS)

## What Daylock does

You pick the apps that waste your time, such as Instagram, TikTok, X and YouTube. You set one daily allowance, for example 60 minutes. Daylock adds up the time across all the watched apps. When the total reaches the allowance, every watched app locks until midnight.

It is a personal tool for one person on one phone. There are no accounts and no subscriptions.

## Rules

1. One shared budget for all watched apps, not a limit per app.
2. The budget resets at midnight, 00:00, on the phone's clock.
3. Warnings appear at 10 minutes and 2 minutes left.
4. When the budget runs out, opening a watched app shows the Daylock lock screen instead.
5. Emergency unlock: one per day. You wait 10 minutes on the unlock screen (leaving it restarts the wait), then type a fixed sentence exactly. That adds 5 minutes for all watched apps.
6. Lowering the daily limit applies straight away. Raising it applies from tomorrow.
7. Adding a watched app applies straight away. Removing one applies from tomorrow.

Rules 6 and 7 stop you from editing your way out of a lock on a bad day.

## Works fully offline

Daylock never needs the internet. This is a hard requirement, not a setting.

1. The app does not request the INTERNET permission. Android will not let it open a network connection at all.
2. Usage time comes from Android's own UsageStatsManager on the phone.
3. Settings, the watched list and daily totals are stored on the phone only (Room database and DataStore).
4. Fonts (IBM Plex Sans and Roboto) and icons are bundled inside the app. Nothing is downloaded at run time.
5. No sign-in, no analytics, no ads, no crash reporting to a server.
6. The app is installed from an APK file (sideloading). It does not need the Play Store, and updates are a new APK.

### The clock problem

Without the internet, Daylock cannot check the real time. Changing the phone's clock forward could fake a midnight reset. To block that:

1. Daylock listens for clock and time zone changes.
2. It also tracks time with the phone's uptime clock, which the user cannot change.
3. If the clock jumps forward, the lock stays on until the uptime clock says midnight has really passed.
4. A restart is handled by saving the last known times and checking them again at boot.

## Screens

1. Setup. Four steps: usage access, display over other apps, accessibility service, and keeping Daylock running on Honor phones.
2. Today. Minutes used against the allowance, as a ring, with time per app.
3. Watched apps. Search installed apps and tick the ones to watch.
4. Daily allowance. Minutes per day, quick picks (30, 45, 60, 90), reset time, warnings and the unlock rule.
5. Lock screen. Shown over a watched app once the budget is gone, with a countdown to midnight.
6. Emergency unlock. The 10-minute wait, then the sentence to type.

## Android permissions

1. Usage access (PACKAGE_USAGE_STATS), to count minutes per app.
2. Display over other apps (SYSTEM_ALERT_WINDOW), to show the lock screen.
3. Accessibility service, to notice the moment a watched app comes to the front.
4. Notifications, for the 10 and 2 minute warnings (optional).
5. No INTERNET permission. The manifest actively strips it, even if a library asks for it.

Android restarts an accessibility service by itself after a reboot, so no startup permission is needed.

On Android 13 and later, an app installed from an APK may have its accessibility switch greyed out. The fix is App info, the menu in the top corner, Allow restricted settings. The setup screen explains this.

## Honor 200 Lite notes

MagicOS closes background apps to save battery, which can stop Daylock without warning. Setup sends the user to Settings, Battery, App launch, Daylock, Manage manually, and asks them to turn on auto-launch, secondary launch and run in background.

## Logo

Crossed swords on a black rounded square (02 Design/Logo/Daylock_Logo.webp). It is the launcher icon, shrunk into the adaptive icon's safe zone on a black background so round and squircle launchers do not clip it, and it appears in the Today screen header.

## Look

Dark grey and minimal. Visual direction taken from the EasyPay E-Wallet Digital Payment App community file on Figma, by Nickelfox. No artwork from that file is used.

1. Fonts: IBM Plex Sans for headings and numbers, Roboto for body text.
2. Background #1E1F22, cards #2A2B2F, raised controls #34353A, lines #2E2F34.
3. Text #F8F8F8, secondary text #A3A6B4.
4. Accent: cream #F9EFE5, used for main buttons, the progress ring and ticks. Text on cream is #000000.
5. Lock and unlock screens use a darker ground, #121315, so a lock is clear at a glance.
6. Bottom bar: a floating pill with a round Today button in the middle, Apps on the left and Limit on the right.

## Build (version 0.1.0, started 1 December 2026)

1. Kotlin with Jetpack Compose, in 03 Build. Minimum Android 10, target Android 14.
2. The accessibility service (LockService) sees which app is in front. While a watched app is open it rechecks every 15 seconds, or exactly when time runs out.
3. Usage comes from UsageStatsManager events since the trusted midnight.
4. The lock screen (LockActivity) is a full-screen activity launched over the watched app. Back goes to the home screen, not the app.
5. The midnight reset happens the first time Daylock looks after midnight, so no alarm is needed. The uptime clock check in DayClock blocks a forward clock change. The highest minutes counted today are kept, so winding the clock back does not reset the count.
6. GitHub Actions builds a debug APK on every push to main. Download it from the Actions tab and install it on the phone.
7. Fonts: the phone's own font for now. IBM Plex Sans and Roboto get bundled in res/font later.
8. Local builds on Windows write to %LOCALAPPDATA%\DaylockTools\build, not into this Drive folder, so Drive does not sync or lock build files.

## Emulator test, 1 December 2026 (Android 14, Pixel 6 emulator)

Passed: setup screen ticks each permission and opens Today; Apps list and ticking; raising the limit waits until tomorrow; usage counting across an app's screens (after the fix below); lock screen appears over a watched app once time is used; new launcher icon.

Fixed: usage stopped counting when an app moved between its own screens (Chrome does this at launch), so the lock never fired.

Not yet tested: emergency unlock (10-minute wait and sentence), the 10 and 2 minute warnings, anything on the real Honor 200 Lite.

## Open items

1. Figma file in the Neunorth team (see 02 Design, Figma_Design_Steps.md).
2. Test that the lock holds on the Honor 200 Lite after a restart and after a clock change.
3. Decide on the app icon.
