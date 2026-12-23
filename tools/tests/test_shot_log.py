import os
import struct
import tempfile
import unittest

from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.shot_csv_reader import read_logged_shots
from starforge_tools.io.shot_log_reader import read_shots_from_log
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.test_cli import run_cli

PREFIX = "RealOutputs/Aiming/Shot/"


class LoggedRobot:
    """Writes a value only when it changes, the way AdvantageKit does."""

    def __init__(self):
        self.writer = WpilogWriter()
        self.last = {}

    def output(self, time_s, name, kind, value, payload):
        if self.last.get(name) != value:
            self.last[name] = value
            self.writer.append_payloads(PREFIX + name, kind, [time_s], [payload])

    def fire(self, time_s, number, distance, speed, angle=1.0, robot_speed=0.0):
        self.output(time_s, "Number", "int64", number, struct.pack("<q", number))
        for name, value in (("DistanceMeters", distance), ("FlywheelRadPerSec", speed), ("HoodRadians", angle),
                            ("RobotSpeedMetersPerSec", robot_speed)):
            self.output(time_s, name, "double", value, struct.pack("<d", value))

    def mark(self, time_s, number, outcome):
        self.output(time_s, "OutcomeNumber", "int64", number, struct.pack("<q", number))
        self.output(time_s, "Outcome", "string", outcome, outcome.encode())


def practice_session():
    robot = LoggedRobot()
    robot.fire(1.0, 1, 3.0, 300.0)
    robot.mark(2.0, 1, "MISS")
    robot.fire(3.0, 2, 3.0, 310.0)
    robot.mark(4.0, 2, "MISS")
    robot.mark(4.5, 2, "HIT")
    robot.fire(5.0, 3, 3.0, 330.0)
    robot.mark(6.0, 3, "HIT")
    robot.fire(7.0, 4, 3.0, 330.0)
    robot.fire(8.0, 5, 3.0, 390.0, robot_speed=2.0)
    robot.mark(9.0, 5, "HIT")
    return robot.writer


class ShotLogTest(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.log = self.path("practice.wpilog")
        practice_session().save(self.log)

    def path(self, name):
        return os.path.join(self.directory.name, name)

    def test_repeated_values_and_corrected_marks_are_read(self):
        shots = read_shots_from_log(self.log)
        self.assertEqual([300.0, 310.0, 330.0, 330.0, 390.0], [shot.speed for shot in shots])
        self.assertEqual([False, True, True, None, True], [shot.hit for shot in shots])
        self.assertEqual([3.0] * 5, [shot.distance for shot in shots])

    def test_a_log_without_shots_says_so(self):
        path = self.path("empty.wpilog")
        WpilogWriter().save(path)
        with self.assertRaises(MissingKeyError):
            read_shots_from_log(path)

    def test_the_map_comes_straight_from_the_log_without_moving_shots(self):
        exit_code, output = run_cli("shotmap", self.log)
        self.assertEqual(0, exit_code)
        self.assertIn("320.0", output)
        self.assertIn("left out 1 shot(s)", output)

    def test_the_csv_reads_back_as_the_same_shots(self):
        csv_path = self.path("shots.csv")
        exit_code, _ = run_cli("shotmap", self.log, "--csv", csv_path)
        self.assertEqual(0, exit_code)
        self.assertEqual(read_shots_from_log(self.log), read_logged_shots(csv_path))

    def test_logs_and_csv_files_are_pooled(self):
        csv_path = self.path("shots.csv")
        run_cli("shotmap", self.log, "--csv", csv_path)
        _, output = run_cli("shotmap", self.log, csv_path)
        self.assertIn("left out 2 shot(s)", output)


if __name__ == "__main__":
    unittest.main()
