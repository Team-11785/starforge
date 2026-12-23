"""Generates page 9 of the Book, the code map, from the source tree.

Run from anywhere: python3 -I tools/codemap.py          (writes docs/09-code-map.md)
                   python3 -I tools/codemap.py --check  (exit 1 when the page is stale)
Needs nothing but Python 3. tools/tests/test_codemap.py fails when the committed page is stale.
"""
import os
import re
import sys

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA_ROOT = os.path.join("starforge-lib", "src", "main", "java")
TEST_ROOT = os.path.join("starforge-lib", "src", "test", "java")
LIBRARY_PACKAGE_DIRECTORY = os.path.join(JAVA_ROOT, "org", "team11785", "starforge")
TOOLS_PACKAGE_DIRECTORY = os.path.join("tools", "starforge_tools")
PAGE_PATH = os.path.join("docs", "09-code-map.md")
PACKAGE_INFO = "package-info.java"
MAX_LISTED_TYPES = 10
STALE_EXIT = 1

TOOLS_PURPOSES = {
    "starforge_tools": "Package root; `__main__` runs the CLI.",
    "starforge_tools/cli": "argparse and printing: one `Command` per subcommand (fit, track, saveback, keys, graph, ds, sim-run, replay-check, sim-check, shotmap, operator-relay, health, trend), table renderers.",
    "starforge_tools/cli/simcheck": "`starforge-sim.toml` loading, `SimSession` (record a DS plan, replay a log) and the sim-check stage runner.",
    "starforge_tools/analysis": "Pure math on numpy arrays: resampling, time windows, statistics.",
    "starforge_tools/analysis/derivatives": "Strategy `DerivativeEstimator`: Savitzky-Golay, central difference.",
    "starforge_tools/analysis/fit": "Feedforward least-squares fit: sample preparation, then the fitter.",
    "starforge_tools/analysis/gravity": "Strategy `GravityModel`: none, elevator, arm.",
    "starforge_tools/analysis/motors": "DC motor catalog and kA-to-inertia plant estimation.",
    "starforge_tools/analysis/replay": "Replay comparison: every `ReplayOutputs/` key against `RealOutputs/` at the same timestamps.",
    "starforge_tools/analysis/shotmap": "Shot map fitting from logged shots: distance bins, strategy `RowFit` (landing regression, hit window), time of flight.",
    "starforge_tools/analysis/simcheck": "Sim-check grading: longest auto window, step tests, strategy `Criterion` (pose, value) with `ValueSampler`.",
    "starforge_tools/analysis/superstructure": "Superstructure edge timeline from logged strings: visited path, time per edge.",
    "starforge_tools/analysis/trend": "Numbers per match log and what the newest match does worse than the ones before it.",
    "starforge_tools/analysis/tracking": "Step detection, step metrics, per-mechanism summaries, regression detection.",
    "starforge_tools/analysis/tracking/differences": "Strategy `DifferenceRule`: linear or wrapped angle.",
    "starforge_tools/io": "Files in and out, no math: .wpilog reader and writer, log keys, baselines.",
    "starforge_tools/io/driverstation": "Scripted Driver Station: plans, OpMode picks and joysticks on a fixed 10 ms schedule, over WPILib's HAL WebSocket.",
    "starforge_tools/io/relay": "The operator relay: forward the operator app's NT4 connection to the robot, `adb reverse`, the 10.TE.AM.2 address.",
    "starforge_tools/io/robotsim": "Build the robot jar, run it headless or in replay, find its logs.",
    "starforge_tools/io/tuned_values": "Strategy `TunedValueSource`: fit JSON, log tunables, NAME=VALUE.",
    "starforge_tools/source": "Pure text patching of Java for saveback: patchers, planning, diffs.",
}

TOPICS = (
    ("Wire a mechanism into a robot",
     (("mechanism/elevator/ElevatorConfig.java", "what to fill in"),
      ("mechanism/elevator/Elevator.java", "the subsystem"),
      ("mechanism/elevator/io/ElevatorIO.java", "the IO contract"),
      ("mechanism/elevator/io/ElevatorIOTalonFX.java", "real hardware"),
      ("mechanism/command/MoveToHeight.java", "a command")),
     "3"),
    ("Units and gains",
     (("mechanism/config/MechanismGains.java", "gain units"),
      ("mechanism/config/MechanismUnits.java", "meters/radians to Talon rotations"),
      ("hardware/phoenix/TalonFXConfigFactory.java", "where the conversion is applied"),
      ("mechanism/model/FeedforwardFromModel.java", "gains from physics")),
     "2, 17"),
    ("Simulation",
     (("mechanism/sim/SimEnvironment.java", "battery and stepping"),
      ("mechanism/sim/SimMotorDriver.java", "the 1 kHz loop and limits"),
      ("mechanism/sim/ProfiledPositionControl.java", "Motion Magic math"),
      ("mechanism/sim/ElevatorPlant.java", "physics and gravity"),
      ("mechanism/elevator/io/ElevatorIOSim.java", "how an IO uses it")),
     "11"),
    ("Talon FX plumbing",
     (("hardware/phoenix/PhoenixSignals.java", "once-per-loop refresh"),
      ("hardware/phoenix/TalonFXMotorGroup.java", "leader, follower, requests"),
      ("hardware/phoenix/TalonFXConfigFactory.java", "configuration"),
      ("hardware/phoenix/MotionMagicRequests.java", "trapezoid or Expo")),
     "11"),
    ("Step tests and tuning math",
     (("mechanism/steptest/MechanismStepTest.java", "the command"),
      ("mechanism/steptest/StepTestCriteria.java", "pass limits"),
      ("tuning/StepResponseTracker.java", "the grading"),
      ("tuning/StepResponse.java", "the result")),
     "4"),
    ("Superstructure",
     (("superstructure/SuperstructureState.java", "a named pose"),
      ("superstructure/StateGraphBuilder.java", "states and allowed edges"),
      ("superstructure/EdgePlan.java", "joint order inside an edge"),
      ("superstructure/GraphFollower.java", "the logic: path, re-plan, homing, hold"),
      ("superstructure/EdgeRun.java", "one edge: constraints, settle, timeout"),
      ("superstructure/Superstructure.java", "the subsystem and its log keys")),
     "24"),
    ("Heading and vision",
     (("heading/HeadingSource.java", "the strategy"),
      ("heading/FallbackHeading.java", "jump-free fallback"),
      ("heading/T265Trust.java", "T265 freshness"),
      ("vision/trust/VisionTrust.java", "accept and std devs"),
      ("vision/limelight/LimelightObservations.java", "Limelight parsing")),
     "8"),
    ("Loop timing",
     (("diagnostics/TimedStage.java", "stage names"),
      ("diagnostics/LoopStageTimer.java", "the timer"),
      ("diagnostics/AdvantageKitStageRecorder.java", "where durations go")),
     "8"),
    ("LEDs and driver feedback",
     (("feedback/FeedbackRequest.java", "what a subsystem holds"),
      ("feedback/led/LedStatus.java", "the arbiter"),
      ("feedback/led/SegmentRequests.java", "the per-segment pick"),
      ("feedback/led/status/DefaultLedStates.java", "the built-in states"),
      ("feedback/led/io/LedIOCandle.java", "a device IO"),
      ("feedback/rumble/RumbleStatus.java", "rumble")),
     "23"),
    ("Log tools",
     (("tools/starforge_tools/cli/main.py", "entry point"),
      ("tools/starforge_tools/cli/fit_command.py", "fit flags"),
      ("tools/starforge_tools/analysis/fit/feedforward_fitter.py", "the least squares"),
      ("tools/starforge_tools/cli/track_command.py", "track flags"),
      ("tools/starforge_tools/cli/saveback_command.py", "saveback flags"),
      ("tools/starforge_tools/cli/keys_command.py", "keys: find what to pass to --pair and --voltage"),
      ("tools/starforge_tools/source/patch_planning.py", "exactly-one-match rule")),
     "5, 19"),
)


def repo_path(relative):
    return os.path.join(REPO_ROOT, relative)


def library_file(relative):
    return relative if relative.startswith("tools/") else os.path.join(LIBRARY_PACKAGE_DIRECTORY, relative)


def shown_path(path):
    require_existing(library_file(path))
    return path


def require_existing(relative):
    if not os.path.exists(repo_path(relative)):
        raise FileNotFoundError(f"code map topic names a missing file: {relative}")
    return relative


def javadoc_text(path):
    with open(path) as source:
        text = source.read()
    match = re.search(r"/\*\*(.*?)\*/", text, re.S)
    if match is None:
        return ""
    lines = (line.strip().lstrip("*").strip() for line in match.group(1).splitlines())
    return " ".join(line for line in lines if line)


def first_sentence(text):
    plain = re.sub(r"\{@(?:link|code)\s+([^}]*)\}", r"`\1`", text)
    match = re.match(r"(.+?\.)(\s|$)", plain)
    return match.group(1) if match else plain


def java_types(directory):
    names = sorted(name for name in os.listdir(directory) if name.endswith(".java") and name != PACKAGE_INFO)
    return [name[:-len(".java")] for name in names]


def java_package_directories(root):
    found = []
    for directory, _, files in os.walk(repo_path(root)):
        if any(name.endswith(".java") for name in files):
            found.append(directory)
    return sorted(found)


def package_name(directory):
    relative = os.path.relpath(directory, repo_path(JAVA_ROOT))
    return relative.replace(os.sep, ".")


def test_count(package):
    directory = repo_path(os.path.join(TEST_ROOT, *package.split(".")))
    if not os.path.isdir(directory):
        return 0
    return sum(1 for name in os.listdir(directory) if name.endswith("Test.java"))


def listed_types(types):
    shown = ", ".join(f"`{name}`" for name in types[:MAX_LISTED_TYPES])
    hidden = len(types) - MAX_LISTED_TYPES
    return shown + (f" +{hidden}" if hidden > 0 else "")


def java_row(directory):
    package = package_name(directory)
    short = package.replace("org.team11785.starforge", "") or "(root)"
    info_path = os.path.join(directory, PACKAGE_INFO)
    purpose = first_sentence(javadoc_text(info_path)) if os.path.exists(info_path) else "*(no package-info)*"
    types = java_types(directory)
    return f"| `{short.lstrip('.') or short}` | {purpose} | {len(types)} | {test_count(package)} | {listed_types(types)} |"


def topic_row(topic):
    title, files, pages = topic
    steps = " → ".join(f"`{shown_path(path)}` ({note})" for path, note in files)
    return f"| {title} | {steps} | {pages} |"


def python_modules(directory):
    names = sorted(name for name in os.listdir(directory) if name.endswith(".py") and name != "__init__.py")
    return [name[:-len(".py")] for name in names]


def python_package_directories():
    found = []
    for directory, _, files in os.walk(repo_path(TOOLS_PACKAGE_DIRECTORY)):
        if "__init__.py" in files:
            found.append(directory)
    return sorted(found)


def python_rows():
    rows = []
    tools_root = repo_path("tools")
    for directory in python_package_directories():
        package = os.path.relpath(directory, tools_root).replace(os.sep, "/")
        modules = python_modules(directory)
        purpose = TOOLS_PURPOSES.get(package, "*(no purpose recorded in tools/codemap.py)*")
        rows.append(f"| `{package}` | {purpose} | {len(modules)} | {listed_types(modules)} |")
    return rows


def page_lines():
    library_root = LIBRARY_PACKAGE_DIRECTORY.replace(os.sep, "/")
    return [
        "# 9. Code map (generated)",
        "",
        "Generated by `python3 -I tools/codemap.py`. Do not edit by hand: `tools/tests/test_codemap.py`",
        "fails when this page is stale. Run the script after adding, removing or renaming a file or package.",
        "",
        "**How to use it:** find the topic or package below, read its `package-info.java`, then open only",
        f"the files you need. Library paths are relative to `{library_root}/`. Tests mirror the",
        "packages under `starforge-lib/src/test/java/`. For a task-by-task table see",
        "[page 10](10-where-is-x.md).",
        "",
        "## Start here by topic",
        "",
        "Read the files in order; the last column is the Book page. Paths without `tools/` are library paths.",
        "",
        "| Topic | Files, in reading order | Book page |",
        "| --- | --- | --- |",
        *(topic_row(topic) for topic in TOPICS),
        "",
        "## Java packages",
        "",
        "Purpose is the first sentence of the package's `package-info.java`.",
        "",
        "| Package | Purpose | Files | Tests | Types |",
        "| --- | --- | --- | --- | --- |",
        *(java_row(directory) for directory in java_package_directories(LIBRARY_PACKAGE_DIRECTORY)),
        "",
        "## Python packages (`tools/`)",
        "",
        "| Package | Purpose | Modules | Modules listed |",
        "| --- | --- | --- | --- |",
        *python_rows(),
        "",
        "Standalone scripts: `tools/codemap.py` (this page),",
        "`tools/book_markdown.py` and `tools/book_html.py` (Book exports).",
        "",
    ]


def render():
    return "\n".join(page_lines())


def committed_page():
    with open(repo_path(PAGE_PATH)) as page:
        return page.read()


def main(argv):
    text = render()
    if "--check" in argv:
        if committed_page() != text:
            print(f"{PAGE_PATH} is stale: run python3 -I tools/codemap.py", file=sys.stderr)
            return STALE_EXIT
        return 0
    with open(repo_path(PAGE_PATH), "w") as page:
        page.write(text)
    print(f"wrote {PAGE_PATH}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
