# Daylock

An Android app that locks your social media apps once you have used up one shared daily time allowance. It works fully offline: no internet permission, no account, and all data stays on the phone.

Status: first build (0.1.0), not yet tested on a phone.

## Getting the app

1. Open the Actions tab of this repository and pick the latest "Build APK" run.
2. Download the daylock-debug-apk artifact and unzip it.
3. Copy app-debug.apk to the phone and open it. Allow installing from that source when asked.
4. Open Daylock and follow the four setup steps.

## What is here

1. 01 Brief: what Daylock does, its rules, the offline requirement, permissions and the proposed build.
2. 02 Design: the six screen mockups (Mockup source) and the steps to rebuild them in Figma.
3. 03 Build: the Android app (Kotlin, Jetpack Compose).

## How it works

1. Pick the apps to watch, such as Instagram, TikTok, X and YouTube.
2. Set one daily allowance, for example 60 minutes.
3. When the total time across those apps reaches the allowance, all of them lock until midnight.
4. One emergency unlock a day: wait 10 minutes, type a sentence, get 5 more minutes.

## Viewing the mockups

The files in 02 Design/Mockup source are Claude design canvas components (.dc.html). They describe each screen's layout, colours and text. Open them in a text editor, or follow 02 Design/Figma_Design_Steps.md to rebuild them in Figma.

## Credit

Visual direction from the EasyPay E-Wallet Digital Payment App community file on Figma, by Nickelfox. No artwork from that file is used.
