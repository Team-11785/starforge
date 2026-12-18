import os
import subprocess
import sys
import tempfile
import unittest

from starforge_tools.io.wpilog_writer import WpilogWriter

TOOLS_DIRECTORY = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HEALTH_SCRIPT = os.path.join(TOOLS_DIRECTORY, "logcheck", "check_health.py")
SAMPLE_TIMES_S = [index * 0.02 for index in range(200)]
ENABLED_FROM_S = 2.0
FULL_CYCLE_KEY = "RealOutputs/LoggedRobot/FullCycleMS"
HOT_CELSIUS = 95.0
WARM_CELSIUS = 45.0


def write_health_log(path, cycle_ms_of_time, temperatures=None):
    writer = WpilogWriter()
    writer.append_doubles(FULL_CYCLE_KEY, SAMPLE_TIMES_S, [cycle_ms_of_time(time_s) for time_s in SAMPLE_TIMES_S])
    writer.append_doubles("DriverStation/Enabled", SAMPLE_TIMES_S,
                          [float(time_s >= ENABLED_FROM_S) for time_s in SAMPLE_TIMES_S])
    for key, celsius in (temperatures or {}).items():
        writer.append_doubles(key, SAMPLE_TIMES_S, [celsius] * len(SAMPLE_TIMES_S))
    writer.save(path)


def run_health(path):
    return subprocess.run([sys.executable, "-I", HEALTH_SCRIPT, path], capture_output=True, text=True)


def overrun_while_disabled_only(time_s):
    return 5.0 if time_s >= ENABLED_FROM_S else 40.0


def overrun_while_enabled(time_s):
    return 40.0 if time_s >= ENABLED_FROM_S else 5.0


class HealthCheckTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.log_path = os.path.join(directory.name, "match.wpilog")

    def test_overruns_while_disabled_are_reported_but_pass(self):
        write_health_log(self.log_path, overrun_while_disabled_only)
        result = run_health(self.log_path)
        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("loop overruns (all): 100 of 200", result.stdout)
        self.assertIn("loop overruns (enabled): 0 of 100", result.stdout)
        self.assertIn("PASS", result.stdout)

    def test_overruns_while_enabled_exit_non_zero(self):
        write_health_log(self.log_path, overrun_while_enabled)
        result = run_health(self.log_path)
        self.assertEqual(result.returncode, 1, result.stdout)
        self.assertIn("BREACH: more than 2% of loops overran (enabled)", result.stdout)
        self.assertIn("FAIL", result.stdout)

    def test_mechanism_temperature_over_limit_exits_non_zero(self):
        write_health_log(self.log_path, overrun_while_disabled_only, {
            "Elevator/TemperatureCelsius": HOT_CELSIUS,
            "Shooter/FollowerTemperatureCelsius": WARM_CELSIUS,
            "Drive/Module2/TurnTempCelsius": WARM_CELSIUS,
            "Arm/TemperatureCelsius": 0.0,
        })
        result = run_health(self.log_path)
        self.assertEqual(result.returncode, 1, result.stdout)
        self.assertIn("BREACH: Elevator/TemperatureCelsius above 80 C (95.0 C)", result.stdout)
        self.assertRegex(result.stdout, r"Shooter/FollowerTemperatureCelsius\s+45\.0")
        self.assertRegex(result.stdout, r"Drive/Module2/TurnTempCelsius\s+45\.0")
        self.assertNotIn("Arm/TemperatureCelsius", result.stdout)

    def test_cool_motors_pass(self):
        write_health_log(self.log_path, overrun_while_disabled_only, {"Elevator/TemperatureCelsius": WARM_CELSIUS})
        result = run_health(self.log_path)
        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertRegex(result.stdout, r"Elevator/TemperatureCelsius\s+45\.0")


if __name__ == "__main__":
    unittest.main()
