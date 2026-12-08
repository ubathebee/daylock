# Ebb

Ebb (formerly Daylock) is an Android app that locks your social media apps once you have used up one shared daily time allowance. It works fully offline: no internet permission, no account, and all data stays on the phone.

Status: first build (0.1.0), not yet tested on a phone.

## Getting the app

1. On the phone, open the latest release on the Releases page of this repository and download the `.apk`.
2. Open it and allow installing from that source when asked. If Play Protect blocks it, the release notes say how to get past that.
3. Open Ebb and follow the setup steps.

Every release from v0.1.1 on is signed with the same key, so a new version installs over the old one and keeps your settings. v0.1.0 used a temporary key: uninstall it before installing a later version.

## Publishing a release

Push a tag such as `v0.1.2`. GitHub builds the APK, signs it with Ebb's release key from the repository secrets (`DAYLOCK_KEYSTORE_BASE64` and `DAYLOCK_KEYSTORE_PASSWORD`), checks the signature and publishes it as a release. The key itself is never in this repository.

## What is here

1. 01 Brief: what Ebb does, its rules, the offline requirement, permissions and the proposed build.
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
