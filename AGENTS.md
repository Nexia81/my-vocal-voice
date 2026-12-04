# My vocal voice

## Reference and scope

Android 0.12 is the working reference confirmed on the user's Samsung A55 on 4 December 2026, including the selected five-second send pause. Keep that behavior, Bluetooth routing, accessibility, both ChatGPT layouts, automatic Read Aloud, settings and avatar customization intact unless the task specifically changes them.

This repository is the shareable source copy. Do not copy personal screenshots, conversation dumps, diagnostics, portraits, APKs or signing keys into Git. The public launcher icon is intentionally neutral.

## Build and verification

Use Python 3, JDK 17, Android Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME and JAVA_HOME. There is no Gradle build or paid API requirement. See docs/COMPILAZIONE_IT.md and android/tests/README.md.

`python android/build_local.py` generates a development key if none exists. It is suitable for a separate development installation; a new key cannot update the user's existing APK. Never silently replace a signing key or suggest uninstalling the working app to fix a signature mismatch. Preserve the stable APK separately.

For personal updates, use the existing private key only after it has been deliberately provisioned outside Git in the private build environment. Do not log its contents, commit it, place it in public artifacts or publish personal APKs to this public repository.

Run checks appropriate to each change. Translation checks: `python android/tests/check_translations.py`. Fixture and simulated-recognizer tests do not establish physical microphone, Bluetooth, or ChatGPT compatibility. Real audio acceptance testing remains on the A55.

## Cloud

Read docs/CLOUD_SETUP_IT.md. Environment preparation is separate from changing the application. Do not edit production Java or the UI just to configure a build machine. Keep service keys and signing material out of repository instructions and chat messages.
