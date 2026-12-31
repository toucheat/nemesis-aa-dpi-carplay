#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
umask 077
mkdir -p tools build/{tool,app} dist pkg/{app,files} usb/packages
fetch() {
  if [[ ! -f tools/$1 ]]; then
    curl --fail --location --retry 2 "$2" -o "tools/$1.tmp"
    mv "tools/$1.tmp" "tools/$1"
  fi
}
m=https://repo.maven.apache.org/maven2
g=https://dl.google.com/dl/android/maven2/com/android/tools/build
fetch android-4.1.1.4.jar "$m/com/google/android/android/4.1.1.4/android-4.1.1.4.jar"
fetch dx-1.7.jar "$m/com/google/android/tools/dx/1.7/dx-1.7.jar"
fetch ecj-3.36.0.jar "$m/org/eclipse/jdt/ecj/3.36.0/ecj-3.36.0.jar"
fetch sign.jar "$g/apksig/8.2.2/apksig-8.2.2.jar"
fetch aapt.zip "$g/aapt2/8.2.2-10154469/aapt2-8.2.2-10154469-linux.jar"
sha256sum -c SHA256SUMS
unzip -oq tools/aapt.zip aapt2 -d tools
chmod +x tools/aapt2
ecj() { java -jar tools/ecj-3.36.0.jar -encoding UTF-8 "$@"; }
android=tools/android-4.1.1.4.jar
ecj -1.6 -d build/tool Tool.java
ecj -1.6 -cp "$android" -d build/app Main.java
ecj -1.8 -cp "build/app:$android:tools/sign.jar" -d build Sign.java Steps.java
java -cp "build:build/app:$android" kr.aa.d.Steps
java -cp tools/dx-1.7.jar com.android.dx.command.Main --dex --output=pkg/files/tool.jar build/tool
java -cp tools/dx-1.7.jar com.android.dx.command.Main --dex --output=build/classes.dex build/app
mkdir -p build/res/drawable-nodpi
cp pkg/files/icon.png build/res/drawable-nodpi/icon.png
tools/aapt2 compile --dir build/res -o build/resources.zip
tools/aapt2 link -I "$android" --manifest AndroidManifest.xml -o unsigned.apk build/resources.zip
zip -qj unsigned.apk build/classes.dex
if [[ ! -e build/key.p12 && ! -e build/pass ]]; then
  openssl rand -hex 24 > build/pass
  keytool -genkeypair -storetype PKCS12 -keystore build/key.p12 -storepass:file build/pass \
    -alias dpi -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Local AA DPI build'
fi
java -cp build:tools/sign.jar Sign
version=$(sed -n 's/^package-version=//p' pkg/NEMESIS.data)
out="AA-DPI-CarPlay-$version-USB.zip"
rm -f usb/packages/toucheat.aa.dpi.zip "dist/$out"
chmod 755 pkg/bin/lp-dpi pkg/scripts/post.sh pkg/scripts/preun.sh
chmod 644 pkg/app/Dpi.apk pkg/files/tool.jar
(cd pkg && zip -Xq ../usb/packages/toucheat.aa.dpi.zip NEMESIS.data bin/lp-dpi scripts/post.sh scripts/preun.sh files/tool.jar files/icon.png app/Dpi.apk)
(cd usb && zip -Xq "../dist/$out" NEMESIS.data packages/toucheat.aa.dpi.zip)
unzip -t "dist/$out"
cp usb/packages/toucheat.aa.dpi.zip "dist/toucheat.aa.dpi-$version.zip"
unzip -t "dist/toucheat.aa.dpi-$version.zip"
sha256sum "dist/$out" "dist/toucheat.aa.dpi-$version.zip"
