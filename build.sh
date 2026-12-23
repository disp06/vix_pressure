set -eu
export PATH="$ANDROID_HOME/build-tools/34.0.0:$PATH"
lib="$ANDROID_HOME/platforms/android-28/android.jar"
mkdir -p out
javac --release 8 -classpath "$lib" -d out Main.java
d8 --min-api 25 --lib "$lib" out/dev/vix/pressure/*.class
aapt package -f -M AndroidManifest.xml -I "$lib" -F base.apk
aapt add base.apk classes.dex
zipalign -f 4 base.apk aligned.apk
apksigner sign --ks "${KEYSTORE:?Set KEYSTORE to your keystore path}" --out VixPressure-local.apk aligned.apk
apksigner verify VixPressure-local.apk
