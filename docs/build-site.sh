#!/usr/bin/env bash
# Builds the Book of Starforge site into site/, with the Java API reference in site/api/.
# site/repo/ is left free for the Maven repository that will share the GitHub Pages site.
# Usage, from anywhere: docs/build-site.sh
# Needs: a JDK 25 (the WPILib one at ~/wpilib/2027/jdk when it exists, else JAVA_HOME) and mkdocs
# (MKDOCS, default .docs-venv/bin/mkdocs).
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root"

wpilib_jdk="$HOME/wpilib/2027/jdk"
if [ -d "$wpilib_jdk" ]; then
  export JAVA_HOME="$wpilib_jdk"
fi
mkdocs_command="${MKDOCS:-.docs-venv/bin/mkdocs}"
javadoc_dir="starforge-lib/build/docs/javadoc"

./gradlew :starforge-lib:javadoc
"$mkdocs_command" build --strict
rm -rf site/api
cp -r "$javadoc_dir" site/api

if [ -e site/repo ]; then
  echo "site/repo exists, but it is reserved for the Maven repository" >&2
  exit 1
fi

echo "Built site/index.html with the Java API in site/api/index.html"
