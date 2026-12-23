# 1. Getting started

## Prerequisites

- **WPILib 2027.** Install it with the WPILib installer. It puts a JDK 25 at `~/wpilib/2027/jdk` and
  a local Maven repository at `~/wpilib/2027/maven`. The build uses both.
- **Git.**
- **Python 3.10 or newer** for the tools. Only `numpy` is needed (plus `pytest` for the tests).

You do not need a robot. Every test runs on a laptop.

## Build the library

From the repo root:

```bash
JAVA_HOME=~/wpilib/2027/jdk ./gradlew spotlessApply build test
```

- `spotlessApply` formats the code (Google Java Format).
- `build` compiles and runs the checks. `test` runs the JUnit 5 tests.
- You should see `BUILD SUCCESSFUL`. Test reports land in `starforge-lib/build/reports/tests/test/`.

!!! warning "Run spotlessApply first"
    `build` runs `spotlessCheck`. If any Java, Gradle, JSON or Markdown file is not formatted, the
    build fails. `spotlessApply` fixes it.

!!! tip "Windows"
    Use `gradlew.bat` and set `JAVA_HOME` to `C:\Users\Public\wpilib\2027\jdk`.

The versions the library is built against are in `gradle.properties`: WPILib
2027.1-1.0-beta, Phoenix 6 27.0.0-beta-1 and an AdvantageKit built from its `main` branch
([page 31](31-wpilib-2027.md) says which vendors are switched off). Build that AdvantageKit once, before
the first Gradle build, with `tools/build_advantagekit.sh`.

## Run the tool tests

```bash
cd tools
python3 -m venv .venv
.venv/bin/pip install -e '.[test]'
.venv/bin/python -m pytest -q tests
```

The `.venv` folder is ignored by git. After installing, the command is `tools/.venv/bin/starforge`
(or run `source .venv/bin/activate` and type `starforge`). See [Use the tools](05-use-the-tools.md).

## Use it from a robot project

The library is not on a public Maven site yet, so publish it to your computer's local Maven
repository:

```bash
JAVA_HOME=~/wpilib/2027/jdk ./gradlew publishToMavenLocal
```

Then in the robot's `build.gradle`:

```groovy
repositories {
    mavenLocal()
}

dependencies {
    implementation "org.team11785.starforge:starforge-lib:0.1.0-SNAPSHOT"
}
```

The robot must also have these vendordeps installed:

- WPILibNewCommands
- AdvantageKit
- Phoenix 6

!!! warning "Starforge does not ship WPILib, AdvantageKit or Phoenix"
    They are `compileOnly` in the library, so the robot's own versions are the ones that run. If a
    vendordep is missing, the robot fails to compile or crashes at startup.

After you change Starforge, run `publishToMavenLocal` again and rebuild the robot.

### Later: the vendordep

When the Maven site is live, copy `vendordeps/Starforge.json` into the robot's `vendordeps/` folder
instead of using `mavenLocal()`. Its Maven URL (`https://team-11785.github.io/starforge/repo`) does
not exist yet, so this does not work today.

## Build this Book

The Book is Markdown in `docs/`, built with MkDocs and the Material theme.

```bash
python3 -m venv .docs-venv
.docs-venv/bin/pip install -r docs/requirements.txt
.docs-venv/bin/mkdocs serve                       # live preview at http://127.0.0.1:8000
./docs/build-site.sh                              # full site + Javadoc in site/ (open site/index.html)
python3 -I tools/book_markdown.py                 # build/Book_of_Starforge.md, one file
.docs-venv/bin/python tools/book_html.py          # build/Book_of_Starforge.html, one self-contained file
```

| Output | Where | Use |
| --- | --- | --- |
| Site | `site/` (Javadoc in `site/api/`) | Browse locally (works from `file://`), or GitHub Pages |
| One Markdown file | `build/Book_of_Starforge.md` | Read in any editor, feed to an AI tool |
| One HTML file | `build/Book_of_Starforge.html` | Email or attach; sidebar, dark mode and diagrams work offline |

`site/`, `build/` and `.docs-venv/` are ignored by git. After changing a file or package, run
`python3 -I tools/codemap.py` to refresh [page 9](09-code-map.md).

## Next

Read [Concepts](02-concepts.md), then [Add a mechanism](03-add-a-mechanism.md) or [Add a swerve
drive](21-add-a-swerve-drive.md).
