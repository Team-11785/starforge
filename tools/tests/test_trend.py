import os
import tempfile
import unittest
from contextlib import redirect_stdout
from io import StringIO

from starforge_tools.analysis.trend.drift_detection import find_drifts
from starforge_tools.analysis.trend.match_health import MatchHealth
from starforge_tools.analysis.trend.metric_kind import HOTTEST, LOWEST_BATTERY, MEAN_CURRENT
from starforge_tools.cli.main import main
from starforge_tools.cli.match_health_reader import read_match_health
from starforge_tools.io.wpilog_writer import WpilogWriter

ELEVATOR = "Elevator/CurrentAmps"
ELEVATOR_TEMPERATURE = "Elevator/TemperatureCelsius"
TIMES_S = [0.0, 1.0, 3.0, 4.0]


def match(battery=9.0, celsius=50.0, amps=20.0):
    return MatchHealth("Q1", {(LOWEST_BATTERY, "robot"): battery, (HOTTEST, "arm"): celsius,
                              (MEAN_CURRENT, "arm"): amps})


def drifted_kinds(*matches):
    return [drift.kind for drift in find_drifts(matches)]


def write_match(path, number, celsius):
    writer = WpilogWriter()
    writer.append_strings("DriverStation/EventName", [0.0], ["ISDE1"])
    writer.append_doubles("DriverStation/MatchType", [0.0], [2.0])
    writer.append_doubles("DriverStation/MatchNumber", [0.0], [float(number)])
    writer.append_doubles("DriverStation/Enabled", [0.0, 1.0], [0.0, 1.0])
    writer.append_doubles("SystemStats/BatteryVoltage", TIMES_S, [6.0, 12.0, 9.5, 11.0])
    writer.append_doubles(ELEVATOR, TIMES_S, [90.0, -30.0, 0.0, 0.0])
    writer.append_doubles(ELEVATOR_TEMPERATURE, TIMES_S, [celsius] * len(TIMES_S))
    writer.save(path)


class TrendTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.directory = directory.name

    def log(self, number, celsius=40.0):
        path = os.path.join(self.directory, f"{number}.wpilog")
        write_match(path, number, celsius)
        return path

    def test_small_changes_are_not_drift(self):
        self.assertEqual(drifted_kinds(match(), match(), match(battery=8.8, celsius=55.0, amps=24.0)), [])

    def test_each_kind_drifts_in_its_own_bad_direction(self):
        self.assertEqual(drifted_kinds(match(), match(), match(battery=8.0, celsius=70.0, amps=30.0)),
                         [LOWEST_BATTERY, HOTTEST, MEAN_CURRENT])
        self.assertEqual(drifted_kinds(match(), match(), match(battery=12.0, celsius=20.0, amps=5.0)), [])

    def test_one_odd_match_does_not_move_what_is_usual(self):
        self.assertEqual(drifted_kinds(match(), match(celsius=90.0), match(), match(celsius=65.0)), [HOTTEST])

    def test_two_matches_are_too_few_to_judge(self):
        self.assertEqual(drifted_kinds(match(), match(celsius=90.0)), [])

    def test_only_enabled_time_counts_and_current_is_weighted_by_time(self):
        health = read_match_health(self.log(7))
        self.assertEqual(health.label, "ISDE1 Q7")
        self.assertEqual(health.values[(LOWEST_BATTERY, "robot")], 9.5)
        self.assertAlmostEqual(health.values[(MEAN_CURRENT, ELEVATOR)], 20.0)

    def test_the_command_names_the_part_and_fails(self):
        output = StringIO()
        with redirect_stdout(output):
            exit_code = main(["trend", self.log(1), self.log(2), self.log(3, celsius=75.0)])
        self.assertEqual(exit_code, 1)
        self.assertRegex(output.getvalue(), rf"hottest +{ELEVATOR_TEMPERATURE} +40 C +75 C")

    def test_steady_matches_pass(self):
        output = StringIO()
        with redirect_stdout(output):
            self.assertEqual(main(["trend", self.log(1), self.log(2), self.log(3)]), 0)
        self.assertIn("Nothing in ISDE1 Q3 is worse than usual.", output.getvalue())


if __name__ == "__main__":
    unittest.main()
