# Starforge

Starforge is FRC team 11785 Orion's robot-code suite: a pure-Java library of tested,
robot-independent building blocks (`starforge-lib/`), and Python log tools (`tools/`, the
`starforge` command: `fit`, `track`, `twin`, `saveback`, `keys`). Its first user is the Orion swerve robot.

**Read the Book of Starforge** for everything else: start at [`docs/index.md`](docs/index.md), or
build the site (below). AI agents: read [`CLAUDE.md`](CLAUDE.md) first.

| Path | What it is |
| --- | --- |
| `starforge-lib/` | The library, built against WPILib 2026.2.1, AdvantageKit 26.0.2 and Phoenix 6 26.1.2 (`gradle.properties`) |
| `tools/starforge_tools/` | The `starforge` command |
| `tools/logcheck/`, `tools/replay/` | Older dependency-free log scripts |
| `vendordeps/Starforge.json` | Vendordep for robots (Maven site not published yet) |
| `docs/`, `mkdocs.yml` | The Book of Starforge |
| `ARCHITECTURE.md` | Package tree and code rules |

## Tools: which feedforward fit?

`starforge fit` fits a log off the robot (kS, kV, kA, kG with error bars, in the log's units).
`tuning/FeedforwardFit` fits kS and kV on the robot in volts per rotation per second. Use `fit` for
gains you save back into Java; see `docs/05-use-the-tools.md`.

## Build and test

```bash
JAVA_HOME=~/wpilib/2026/jdk ./gradlew spotlessApply build test
JAVA_HOME=~/wpilib/2026/jdk ./gradlew publishToMavenLocal

cd tools
python3 -m venv .venv
.venv/bin/pip install -e '.[test]'
.venv/bin/python -m pytest -q tests
```

The tests need no robot and no WPILib native libraries.

## Use it from a robot

After `publishToMavenLocal`, in the robot's `build.gradle`:

```groovy
repositories {
    mavenLocal()
}

dependencies {
    implementation "org.team11785.starforge:starforge-lib:0.1.0-SNAPSHOT"
}
```

The robot also needs the WPILibNewCommands, AdvantageKit and Phoenix 6 vendordeps: Starforge uses
them as `compileOnly`, so the robot's versions run. Wiring a mechanism:
[page 3 of the Book](docs/03-add-a-mechanism.md).

## Build the Book

```bash
python3 -m venv .docs-venv
.docs-venv/bin/pip install -r docs/requirements.txt
.docs-venv/bin/mkdocs serve                  # preview at http://127.0.0.1:8000
docs/build-site.sh                           # site/ with the Javadoc in site/api/
python3 -I tools/book_markdown.py            # build/Book_of_Starforge.md
.docs-venv/bin/python tools/book_html.py     # build/Book_of_Starforge.html (one file, works offline)
```
