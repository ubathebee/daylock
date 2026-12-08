# Ebb brief

Started: 1 December 2026 as Daylock, renamed Ebb on 8 December 2026. The internal app ID stays app.daylock so installed copies keep updating.
Status: version 0.1.0 built and tested on the emulator, not yet on the phone
Platform: Android only (first target: Honor 200 Lite, MagicOS)

## What Ebb does

You pick the apps that waste your time, such as Instagram, TikTok, X and YouTube. You set one daily allowance, for example 60 minutes. Ebb adds up the time across all the watched apps. When the total reaches the allowance, every watched app locks until midnight.

It is a personal tool for one person on one phone. There are no accounts and no subscriptions.

## Rules

1. One shared budget for all watched apps, not a limit per app.
2. The budget resets at midnight, 00:00, on the phone's clock.
3. Warnings appear at 10 minutes and 2 minutes left.
4. When the budget runs out, opening a watched app shows the Ebb lock screen instead.
5. Emergency unlock: one per day. You wait 10 minutes on the unlock screen (leaving it restarts the wait), then type a fixed sentence exactly. That gives 5 more minutes from that moment, shared across all watched apps.
6. Lowering the daily limit applies straight away. Raising it applies from tomorrow.
7. Adding a watched app applies straight away. Removing one applies from tomorrow.

Rules 6 and 7 stop you from editing your way out of a lock on a bad day.

## Works fully offline

Ebb never needs the internet. This is a hard requirement, not a setting.

1. The app does not request the INTERNET permission. Android will not let it open a network connection at all.
2. Usage time comes from Android's own UsageStatsManager on the phone.
3. Settings, the watched list and daily totals are stored on the phone only, in the app's private settings files.
4. Fonts (IBM Plex Sans and Roboto) and icons are bundled inside the app. Nothing is downloaded at run time.
5. No sign-in, no analytics, no ads, no crash reporting to a server.
6. The app is installed from an APK file (sideloading). It does not need the Play Store, and updates are a new APK.

### The clock problem

Without the internet, Ebb cannot check the real time. Changing the phone's clock forward could fake a midnight reset. To block that:

1. Ebb listens for clock and time zone changes.
2. It also tracks time with the phone's uptime clock, which the user cannot change.
3. If the clock jumps forward, the lock stays on until the uptime clock says midnight has really passed.
4. A restart is handled by saving the last known times and checking them again at boot.

## Screens

1. Setup. Four steps: usage access, display over other apps, accessibility service, and keeping Ebb running on Honor phones.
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

MagicOS closes background apps to save battery, which can stop Ebb without warning. Setup sends the user to Settings, Battery, App launch, Ebb, Manage manually, and asks them to turn on auto-launch, secondary launch and run in background.

## Logo

A ring that has partly drained, in cream on the app's dark grey, with a small wave inside (02 Design/Logo/Ebb_Logo.svg). It echoes the progress ring on the Today screen. It is drawn as vector artwork, so it stays sharp at any size, and it has a single-colour version for Android's themed icons. It is the launcher icon, the launch screen and the Today header. The earlier crossed swords logo, chosen for the name Daylock, is in 99 Archive.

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
5. The midnight reset happens the first time Ebb looks after midnight, so no alarm is needed. The uptime clock check in DayClock blocks a forward clock change. The highest minutes counted today are kept, so winding the clock back does not reset the count.
6. GitHub Actions builds a test APK on every push to main. Pushing a version tag (v0.1.1 and up) builds a release APK signed with Ebb's permanent key and publishes it on the Releases page. The key lives in the repository secrets and in %LOCALAPPDATA%\DaylockTools\signing on the build PC, never in the repository. Losing it means no later version can install as an update.
7. Fonts: the phone's own font for now. IBM Plex Sans and Roboto get bundled in res/font later.
8. Local builds on Windows write to %LOCALAPPDATA%\DaylockTools\build, not into this Drive folder, so Drive does not sync or lock build files.

## Emulator test, 1 December 2026 (Android 14, Pixel 6 emulator)

Passed: setup screen ticks each permission and opens Today; Apps list and ticking; raising the limit waits until tomorrow; usage counting across an app's screens (after the fix below); lock screen appears over a watched app once time is used; new launcher icon.

Fixed: usage stopped counting when an app moved between its own screens (Chrome does this at launch), so the lock never fired.

## Emulator test, 2 December 2026

Passed:
1. The 10-minute and 2-minute warnings each arrive once, as notifications.
2. The lock lands mid-session when time runs out, not only when an app is opened.
3. Emergency unlock: the 10-minute wait restarts if you leave the screen, a wrong sentence does nothing, and the exact sentence unlocks. Chrome stayed open for about 6 minutes, then locked again with "Emergency unlock used today".

Fixed:
1. An app left open when the phone shut down kept counting until it was next used, because Android logs no pause at shutdown. Ebb now stops the count at the shutdown or restart.
2. An app that crashed or was killed while open kept counting. Ebb now stops the count when any other app comes to the front.
3. The emergency unlock added 5 minutes to the limit, so it was wasted if more than the limit was already used, for example after lowering the limit mid-day. It now always gives 5 minutes from the moment it is used, rounded up to the next whole minute.
4. The setup screen read the saved accessibility setting, which can still say on after Android has switched the service off. It now asks Android whether the service is actually running, so setup reappears if Ebb stops watching.

Emulator-only, not a phone bug: the emulator's uptime clock stops while the PC sleeps, so Ebb's clock guard fell 12 hours behind. A real phone's uptime clock keeps running in sleep.

Not yet tested: anything on the real Honor 200 Lite.

## Open items

1. Figma file in the Neunorth team (see 02 Design, Figma_Design_Steps.md).
2. Test that the lock holds on the Honor 200 Lite after a restart and after a clock change.
