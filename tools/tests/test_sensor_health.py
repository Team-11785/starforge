import os
import subprocess
import sys
import tempfile
import unittest

from starforge_tools.io.wpilog_writer import WpilogWriter

TOOLS_DIRECTORY = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HEALTH_COMMAND = (sys.executable, "-m", "starforge_tools.cli.main", "health")
LOOP_SECONDS = 0.02
SAMPLE_COUNT = 500
SAMPLE_TIMES_S = [index * LOOP_SECONDS for index in range(SAMPLE_COUNT)]
ENABLED_FROM_S = 2.0
QUIET_CYCLE_MS = 5.0
CONNECTED_KEY = "Intake/Distance/Connected"
DISAGREEMENT_KEY = "RealOutputs/Wrist/ExternalEncoder/DisagreementRadians"
SKIP_KEY = "RealOutputs/Wrist/ExternalEncoder/SkipDetected"
REVERSE_LIMIT_KEY = "Elevator/ReverseLimit"
POSITION_KEY = "Elevator/PositionMeters"
TRAVEL_MINIMUM_KEY = "RealOutputs/Elevator/TravelMinimum"
TRAVEL_MAXIMUM_KEY = "RealOutputs/Elevator/TravelMaximum"
BOTTOM_METERS = 0.0
TOP_METERS = 1.8


def times_from(start_s, end_s):
    return [time_s for time_s in SAMPLE_TIMES_S if start_s <= time_s < end_s]


def base_writer():
    writer = WpilogWriter()
    writer.append_doubles("RealOutputs/LoggedRobot/FullCycleMS", SAMPLE_TIMES_S, [QUIET_CYCLE_MS] * SAMPLE_COUNT)
    writer.append_doubles("DriverStation/Enabled", SAMPLE_TIMES_S,
                          [float(time_s >= ENABLED_FROM_S) for time_s in SAMPLE_TIMES_S])
    return writer


def changes_only(writer, key, changes):
    """Writes (time_s, value) changes, the way AdvantageKit logs only when a value changes."""
    writer.append_doubles(key, [time_s for time_s, _ in changes], [value for _, value in changes])


def elevator_going_down_to(writer, lowest_meters, switch_closes):
    heights = [max(lowest_meters, 1.0 - time_s / 5.0) for time_s in SAMPLE_TIMES_S]
    writer.append_doubles(POSITION_KEY, SAMPLE_TIMES_S, heights)
    closed_at_s = next((time_s for time_s, height in zip(SAMPLE_TIMES_S, heights) if height <= lowest_meters), None)
    changes = [(0.0, 0.0)]
    if switch_closes and closed_at_s is not None:
        changes.append((closed_at_s, 1.0))
    changes_only(writer, REVERSE_LIMIT_KEY, changes)


class SensorHealthTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.log_path = os.path.join(directory.name, "match.wpilog")

    def run_health(self, writer, *options):
        writer.save(self.log_path)
        return subprocess.run([*HEALTH_COMMAND, self.log_path, *options],
                              capture_output=True, text=True, cwd=TOOLS_DIRECTORY)

    def test_dropout_fraction_counts_enabled_time_only(self):
        writer = base_writer()
        changes_only(writer, CONNECTED_KEY, [(0.0, 0.0), (1.0, 1.0), (4.0, 0.0), (4.8, 1.0)])
        result = self.run_health(writer)
        self.assertEqual(result.returncode, 1, result.stdout)
        self.assertRegex(result.stdout, r"Intake/Distance/Connected\s+10\.0%")
        self.assertIn("BREACH: Intake/Distance/Connected disconnected 10.0% of enabled time", result.stdout)

    def test_sensor_that_never_dropped_passes(self):
        writer = base_writer()
        changes_only(writer, CONNECTED_KEY, [(0.0, 1.0)])
        result = self.run_health(writer)
        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("none of 1 Connected keys dropped", result.stdout)

    def test_disagreement_maximum_and_skip_are_reported(self):
        writer = base_writer()
        changes_only(writer, DISAGREEMENT_KEY, [(2.0, 0.01), (3.0, -0.42), (3.5, 0.02)])
        changes_only(writer, SKIP_KEY, [(0.0, 0.0), (3.0, 1.0)])
        result = self.run_health(writer)
        self.assertEqual(result.returncode, 1, result.stdout)
        self.assertRegex(result.stdout, r"Wrist/ExternalEncoder/DisagreementRadians\s+0\.4200")
        self.assertIn("belt or chain skip detected", result.stdout)

    def test_switch_that_never_closed_at_the_bottom_is_flagged(self):
        writer = base_writer()
        changes_only(writer, TRAVEL_MINIMUM_KEY, [(0.0, BOTTOM_METERS)])
        changes_only(writer, TRAVEL_MAXIMUM_KEY, [(0.0, TOP_METERS)])
        elevator_going_down_to(writer, BOTTOM_METERS, switch_closes=False)
        result = self.run_health(writer)
        self.assertEqual(result.returncode, 1, result.stdout)
        self.assertIn("BREACH: Elevator/ReverseLimit never triggered while Elevator reached its reverse end",
                      result.stdout)

    def test_switch_that_was_never_fitted_is_not_flagged(self):
        writer = base_writer()
        changes_only(writer, TRAVEL_MINIMUM_KEY, [(0.0, BOTTOM_METERS)])
        changes_only(writer, "RealOutputs/Elevator/HasReverseLimit", [(0.0, 0.0)])
        elevator_going_down_to(writer, BOTTOM_METERS, switch_closes=False)
        result = self.run_health(writer)
        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertNotIn("ReverseLimit", result.stdout)

    def test_a_radio_that_was_never_there_is_not_a_dropout(self):
        writer = base_writer()
        changes_only(writer, "RadioStatus/Connected", [(0.0, 0.0)])
        self.assertEqual(self.run_health(writer).returncode, 0)

    def test_switch_that_closed_passes(self):
        writer = base_writer()
        changes_only(writer, TRAVEL_MINIMUM_KEY, [(0.0, BOTTOM_METERS)])
        elevator_going_down_to(writer, BOTTOM_METERS, switch_closes=True)
        result = self.run_health(writer)
        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertRegex(result.stdout, r"Elevator/ReverseLimit\s+triggered")

    def test_mechanism_that_stayed_high_is_not_flagged(self):
        writer = base_writer()
        changes_only(writer, TRAVEL_MINIMUM_KEY, [(0.0, BOTTOM_METERS)])
        elevator_going_down_to(writer, 0.5, switch_closes=False)
        result = self.run_health(writer)
        self.assertEqual(result.returncode, 0, result.stdout)
        self.assertIn("never came within", result.stdout)

    def test_travel_option_stands_in_for_unlogged_ends(self):
        writer = base_writer()
        elevator_going_down_to(writer, BOTTOM_METERS, switch_closes=False)
        hint = self.run_health(writer)
        self.assertEqual(hint.returncode, 0, hint.stdout)
        self.assertIn("pass --travel Elevator=MIN:MAX", hint.stdout)
        flagged = self.run_health(writer, "--travel", f"Elevator={BOTTOM_METERS}:{TOP_METERS}")
        self.assertEqual(flagged.returncode, 1, flagged.stdout)


if __name__ == "__main__":
    unittest.main()
