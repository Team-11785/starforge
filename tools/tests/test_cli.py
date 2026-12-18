import contextlib
import io
import json
import os
import subprocess
import sys
import tempfile
import unittest

from starforge_tools.cli.main import main
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.sample_java import OTHER_JAVA, SAMPLE_JAVA
from tests.synthetic_signals import first_order_step, simulate_mechanism

TOOLS_DIRECTORY = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FLYWHEEL_GAINS = {"kS": 0.25, "kV": 0.12, "kA": 0.02}


def run_cli(*argv):
    output = io.StringIO()
    with contextlib.redirect_stdout(output):
        exit_code = main(list(argv))
    return exit_code, output.getvalue()


def write_flywheel_log(path):
    times_s, volts, position, velocity = simulate_mechanism(FLYWHEEL_GAINS, lambda angle: 0.0, 20.0)
    writer = WpilogWriter()
    writer.append_doubles("Shooter/AppliedVolts", times_s, volts)
    writer.append_doubles("Shooter/VelocityRadPerSec", times_s, velocity)
    writer.save(path)


def write_step_log(path, time_constant_s):
    times_s, setpoint, measurement = first_order_step(time_constant_s, 0.0, 2.0, 3.0)
    writer = WpilogWriter()
    writer.append_doubles("Arm/Setpoint", times_s, setpoint)
    writer.append_doubles("Arm/Position", times_s, measurement)
    writer.save(path)


class CliTest(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)

    def path(self, name):
        return os.path.join(self.directory.name, name)

    def test_fit_then_saveback_round_trip(self):
        write_flywheel_log(self.path("shooter.wpilog"))
        exit_code, output = run_cli("fit", self.path("shooter.wpilog"), "--voltage", "Shooter/AppliedVolts",
                                    "--velocity", "Shooter/VelocityRadPerSec", "--json", self.path("fit.json"))
        self.assertEqual(exit_code, 0)
        self.assertIn("kV", output)
        with open(self.path("fit.json")) as fit_file:
            self.assertAlmostEqual(json.load(fit_file)["gains"]["kV"], 0.12, delta=0.006)

        java_path = self.path("DriveConstants.java")
        with open(java_path, "w") as java_file:
            java_file.write(SAMPLE_JAVA)
        saveback = ("saveback", java_path, "--from-fit", self.path("fit.json"), "--name-prefix", "DRIVE_",
                    "--rename", "kA=steerGains.withKD")
        exit_code, output = run_cli(*saveback)
        self.assertEqual(exit_code, 0)
        self.assertRegex(output, r"\+  public static final double DRIVE_KV = 0\.12\d*d;")
        with open(java_path) as java_file:
            self.assertEqual(java_file.read(), SAMPLE_JAVA)

        exit_code, _ = run_cli(*saveback, "--write")
        with open(java_path) as java_file:
            written = java_file.read()
        self.assertNotEqual(written, SAMPLE_JAVA)
        self.assertNotIn("withKD(0.5)", written)

    def test_saveback_reports_unmatched_with_exit_code(self):
        java_path = self.path("DriveConstants.java")
        with open(java_path, "w") as java_file:
            java_file.write(SAMPLE_JAVA)
        exit_code, output = run_cli("saveback", java_path, "--set", "MISSING_KP=3")
        self.assertEqual(exit_code, 1)
        self.assertIn("unmatched (not changed): MISSING_KP", output)

    def write_sample_java(self):
        java_path = self.path("DriveConstants.java")
        with open(java_path, "w") as java_file:
            java_file.write(SAMPLE_JAVA)
        return java_path

    def test_saveback_write_is_all_or_nothing_by_default(self):
        java_path = self.write_sample_java()
        exit_code, output = run_cli("saveback", java_path, "--set", "DRIVE_KS=0.5", "--set", "MISSING_KP=3",
                                    "--write")
        self.assertEqual(exit_code, 1)
        self.assertIn("unmatched (not changed): MISSING_KP", output)
        self.assertIn("nothing written", output)
        with open(java_path) as java_file:
            self.assertEqual(java_file.read(), SAMPLE_JAVA)

    def test_saveback_ambiguous_name_blocks_write(self):
        java_path = self.write_sample_java()
        other_path = self.path("Other.java")
        with open(other_path, "w") as other_file:
            other_file.write(OTHER_JAVA)
        exit_code, output = run_cli("saveback", java_path, other_path, "--set", "DRIVE_KS=0.5",
                                    "--set", "DUPLICATED=9", "--write")
        self.assertEqual(exit_code, 1)
        self.assertIn("ambiguous (not changed): DUPLICATED", output)
        with open(java_path) as java_file:
            self.assertEqual(java_file.read(), SAMPLE_JAVA)

    def test_saveback_allow_partial_writes_the_matched_values(self):
        java_path = self.write_sample_java()
        exit_code, output = run_cli("saveback", java_path, "--set", "DRIVE_KS=0.5", "--set", "MISSING_KP=3",
                                    "--write", "--allow-partial")
        self.assertEqual(exit_code, 1)
        self.assertIn("files written", output)
        with open(java_path) as java_file:
            self.assertIn("DRIVE_KS = 0.5;", java_file.read())

    def test_track_flags_a_slower_latest_log(self):
        for name, time_constant_s in (("a.wpilog", 0.2), ("b.wpilog", 0.2), ("c.wpilog", 0.5)):
            write_step_log(self.path(name), time_constant_s)
        logs = [self.path(name) for name in ("a.wpilog", "b.wpilog", "c.wpilog")]
        exit_code, output = run_cli("track", *logs, "--pair", "arm=Arm/Setpoint,Arm/Position",
                                    "--markdown", self.path("report.md"), "--json", self.path("track.json"))
        self.assertEqual(exit_code, 1)
        self.assertIn("Regressions", output)
        with open(self.path("report.md")) as markdown_file:
            self.assertIn("| arm |", markdown_file.read())

        exit_code, _ = run_cli("track", logs[0], "--pair", "arm=Arm/Setpoint,Arm/Position",
                               "--baseline", self.path("track.json"))
        self.assertEqual(exit_code, 0)

    def test_missing_key_is_a_usage_error(self):
        write_flywheel_log(self.path("shooter.wpilog"))
        error = io.StringIO()
        with contextlib.redirect_stderr(error):
            exit_code, _ = run_cli("fit", self.path("shooter.wpilog"), "--voltage", "Shooter/Volts",
                                   "--velocity", "Shooter/VelocityRadPerSec")
        self.assertEqual(exit_code, 2)
        self.assertIn("Shooter/AppliedVolts", error.getvalue())

    def test_old_health_script_still_runs_through_the_shim(self):
        write_flywheel_log(self.path("shooter.wpilog"))
        script = os.path.join(TOOLS_DIRECTORY, "logcheck", "check_health.py")
        result = subprocess.run([sys.executable, "-I", script, self.path("shooter.wpilog")],
                                capture_output=True, text=True)
        self.assertNotIn("Traceback", result.stderr)
        self.assertIn(self.path("shooter.wpilog"), result.stdout)


if __name__ == "__main__":
    unittest.main()
