#!/usr/bin/env bash
# Fetches the binaries that are not kept in git. Usage: prepare.sh <arm64|x86_64>
set -euo pipefail
arch=${1:?architecture required}
assets=app_pojavlauncher/src/main/assets/components

mkdir -p app_pojavlauncher/libs
curl -fL --retry 3 -o app_pojavlauncher/libs/ltw-release.aar \
  https://github.com/PojavLauncherTeam/LTW/releases/latest/download/ltw-release.aar

gh release download -R PojavLauncherTeam/PojavLauncher -p '*.apk' -D "${RUNNER_TEMP:?}/rel"
apk=$(ls -S "$RUNNER_TEMP"/rel/*.apk | head -n 1)
unzip -q "$apk" 'assets/components/jre*' -d "$RUNNER_TEMP/apk"
for d in jre jre-new jre-21; do
  test -f "$RUNNER_TEMP/apk/assets/components/$d/bin-$arch.tar.xz"
  # the git copies only hold version files, so the release files are copied over them
  mkdir -p "$assets/$d"
  cp "$RUNNER_TEMP/apk/assets/components/$d/version" \
     "$RUNNER_TEMP/apk/assets/components/$d/universal.tar.xz" \
     "$RUNNER_TEMP/apk/assets/components/$d/bin-$arch.tar.xz" "$assets/$d/"
done

gh release download v1.2.7 -R yushijinhun/authlib-injector -p 'authlib-injector-*.jar' -D "$RUNNER_TEMP/authlib"
cp "$RUNNER_TEMP"/authlib/authlib-injector-*.jar "$assets/authlib_injector/authlib-injector.jar"
unzip -p "$assets/authlib_injector/authlib-injector.jar" META-INF/MANIFEST.MF | grep -i premain-class
echo "::notice title=authlib-injector::sha256 $(sha256sum "$assets/authlib_injector/authlib-injector.jar" | cut -d' ' -f1)"

bash scripts/languagelist_updater.sh
