# VixPressure 0.1

[Download signed APK](https://raw.githubusercontent.com/disp06/vix_pressure/main/VixPressure-0.1.apk) · [Releases](https://github.com/disp06/vix_pressure/releases)

Standalone offline Wear OS cuff diary for TicWatch Pro 3 GPS. Hardware testing pending. This app cannot measure or estimate blood pressure. Enter readings from your own cuff.

Install with `adb install -r VixPressure-0.1.apk`. Open Watch pulse and grant sensor access. Log cuff reading uses the latest watch pulse if under five minutes old at review. Check Sensors for Android sensor names. History exports to app-specific external storage. Retrieve with `adb pull /sdcard/Android/data/dev.vix.pressure/files/pressure.csv`. The CSV contains personal health data. Keep it private.

Build with Android SDK platform 28, build tools 34 and JDK 17 using bash build.sh. Local builds require your own signing key. Different signatures require uninstalling first, which deletes app data. Export and copy your history first.
