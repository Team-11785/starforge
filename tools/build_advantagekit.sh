#!/usr/bin/env bash
# Builds the AdvantageKit commit gradle.properties names and installs it in the local Maven
# repository: the Java library, its annotation processor, and the native library for Linux (sim) and
# Systemcore (robot). Delete this script when AdvantageKit has a 2027 release.
#
#   tools/build_advantagekit.sh            needs Linux x86-64, git, zip, g++ and a Java 25 JDK
#   LOCAL_MAVEN=/some/dir tools/build_advantagekit.sh   installs somewhere else

set -euo pipefail

readonly REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
readonly UPSTREAM="https://github.com/Mechanical-Advantage/AdvantageKit.git"
readonly VERSION="$(sed -n 's/^advantageKitVersion=//p' "$REPO_ROOT/gradle.properties")"
readonly COMMIT="${VERSION##*-}"
readonly GROUP="org.littletonrobotics.akit"
readonly INSTALL_ROOT="${LOCAL_MAVEN:-$HOME/.m2/repository}/${GROUP//.//}"
readonly WORK="$(mktemp -d)"
readonly SOURCE="$WORK/AdvantageKit"
readonly COMPILER_DIR="$WORK/gcc14"
trap 'rm -rf "$WORK"' EXIT

download_source() {
  git clone --quiet --filter=blob:none "$UPSTREAM" "$SOURCE"
  git -C "$SOURCE" checkout --quiet "$COMMIT"
}

# WPILib's build asks for the compiler as g++-14; any newer g++ works for the desktop library.
provide_gcc14_names() {
  mkdir -p "$COMPILER_DIR"
  local tool
  for tool in g++ gcc gcc-ar gcc-nm gcc-ranlib; do
    command -v "$tool-14" >/dev/null || ln -s "$(command -v "$tool")" "$COMPILER_DIR/$tool-14"
  done
}

gradle_build() {
  (cd "$SOURCE" && PATH="$COMPILER_DIR:$PATH" ./gradlew --quiet "-PpublishingVersion=$VERSION" "$@")
}

build() {
  gradle_build :akit:installSystemcoreToolchain
  gradle_build :akit:jar :akit:processor:jar \
    :akit:wpilibioLinuxx86-64ReleaseSharedLibrary \
    :akit:wpilibioLinuxsystemcoreReleaseSharedLibrary
}

artifact_dir() {
  local directory="$INSTALL_ROOT/$1/$VERSION"
  mkdir -p "$directory"
  echo "$directory"
}

write_pom() {
  local artifact="$1" packaging="$2" dependencies="${3:-}"
  cat > "$(artifact_dir "$artifact")/$artifact-$VERSION.pom" <<POM
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"><modelVersion>4.0.0</modelVersion>
<groupId>$GROUP</groupId><artifactId>$artifact</artifactId><version>$VERSION</version>
<packaging>$packaging</packaging>$dependencies</project>
POM
}

install_jar() {
  local artifact="$1" jar="$2" dependencies="${3:-}"
  cp "$jar" "$(artifact_dir "$artifact")/$artifact-$VERSION.jar"
  write_pom "$artifact" jar "$dependencies"
}

# Gradle can end well without building a platform it has no compiler for, so look at the file.
install_native() {
  local platform="$1" folder="$2" machine="$3"
  local library="$SOURCE/akit/build/libs/wpilibio/shared/$platform/release/libwpilibio.so"
  file "$library" | grep -q "$machine" || { echo "no $machine library for $platform" >&2; exit 1; }
  local layout="$WORK/zip-$platform" archive
  archive="$(artifact_dir akit-wpilibio)/akit-wpilibio-$VERSION-$platform.zip"
  mkdir -p "$layout/$folder/shared"
  cp "$library" "$layout/$folder/shared/"
  rm -f "$archive"
  (cd "$layout" && zip --quiet --recurse-paths "$archive" .)
}

install_all() {
  local javapoet="<dependencies><dependency><groupId>com.squareup</groupId><artifactId>javapoet</artifactId><version>1.13.0</version></dependency></dependencies>"
  install_jar akit-java "$SOURCE/akit/build/libs/akit.jar"
  install_jar akit-processor "$SOURCE/akit/processor/build/libs/processor.jar" "$javapoet"
  write_pom akit-wpilibio pom
  install_native linuxx86-64 linux/x86-64 x86-64
  install_native linuxsystemcore linux/systemcore aarch64
}

download_source
provide_gcc14_names
build
install_all
echo "AdvantageKit $VERSION is in $INSTALL_ROOT"
