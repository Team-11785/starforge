import json
import math
import os
import tempfile
import unittest

from starforge_tools.analysis.shotmap.flight_time import vacuum_flight_time
from starforge_tools.analysis.shotmap.hit_window_fit import HitWindowFit
from starforge_tools.analysis.shotmap.landing_fit import LandingFit
from starforge_tools.analysis.shotmap.shot_binning import bin_shots
from starforge_tools.analysis.shotmap.shot_map_fitter import fit_shot_map, row_fit_for
from starforge_tools.analysis.shotmap.shot_map_settings import ShotMapSettings
from starforge_tools.io.logged_shot import LoggedShot
from starforge_tools.io.shot_csv_reader import read_logged_shots
from tests.test_cli import run_cli

ANGLE = 1.0
LANDING_INTERCEPT = -2.0
LANDING_PER_SPEED = 0.015
EXIT_SPEED_PER_FLYWHEEL = 0.0254


def landing_of(speed):
    return LANDING_INTERCEPT + LANDING_PER_SPEED * speed


def speed_landing_at(distance):
    return (distance - LANDING_INTERCEPT) / LANDING_PER_SPEED


def landing_shots():
    shots = []
    for distance in (2.0, 3.0, 4.0):
        aimed = speed_landing_at(distance)
        for offset in (-15.0, 0.0, 10.0):
            shots.append(LoggedShot(distance, aimed + offset, ANGLE, landing=landing_of(aimed + offset)))
    return shots


def hit_shots():
    return [
        LoggedShot(3.0, 300.0, 1.0, hit=False),
        LoggedShot(3.02, 310.0, 1.0, hit=True),
        LoggedShot(2.98, 320.0, 1.1, hit=True),
        LoggedShot(3.0, 330.0, 1.1, hit=True),
        LoggedShot(3.01, 340.0, 1.1, hit=False),
        LoggedShot(5.0, 400.0, 0.9, hit=False),
        LoggedShot(5.0, 410.0, 0.9, hit=False),
    ]


def write_csv(directory, lines):
    path = os.path.join(directory, "shots.csv")
    with open(path, "w") as csv_file:
        csv_file.write("\n".join(lines) + "\n")
    return path


class ShotBinningTest(unittest.TestCase):
    def test_groups_by_nearest_bin_in_distance_order(self):
        bins = bin_shots([LoggedShot(3.1, 1, 1), LoggedShot(1.95, 1, 1), LoggedShot(2.9, 1, 1)], 0.25)
        self.assertEqual([2.0, 3.0], list(bins))
        self.assertEqual(2, len(bins[3.0]))


class LandingFitTest(unittest.TestCase):
    def test_recovers_the_speed_that_lands_at_the_bin_distance(self):
        rows, skipped = fit_shot_map(landing_shots(), ShotMapSettings())
        self.assertEqual([], skipped)
        for row in rows:
            self.assertAlmostEqual(speed_landing_at(row.distance), row.speed, places=6)
            self.assertEqual("landing", row.method)

    def test_a_single_speed_is_scaled_by_the_square_root_of_the_range(self):
        shot = LoggedShot(4.0, 400.0, ANGLE, landing=3.6)
        speed, _ = LandingFit().speed_and_angle(4.0, [shot, shot])
        self.assertAlmostEqual(400.0 * math.sqrt(4.0 / 3.6), speed)

    def test_landings_win_over_hits_when_both_exist(self):
        shots = [LoggedShot(3.0, 300.0, 1.0, hit=True, landing=3.1)]
        self.assertIsInstance(row_fit_for(shots), LandingFit)


class HitWindowFitTest(unittest.TestCase):
    def test_takes_the_middle_of_the_scoring_speeds(self):
        rows, _ = fit_shot_map(hit_shots(), ShotMapSettings())
        self.assertEqual(1, len(rows))
        self.assertAlmostEqual(320.0, rows[0].speed)
        self.assertAlmostEqual((1.0 + 1.1 + 1.1) / 3, rows[0].angle)
        self.assertEqual(3, rows[0].hits)
        self.assertIsInstance(row_fit_for(hit_shots()), HitWindowFit)

    def test_a_bin_without_hits_is_skipped_with_a_reason(self):
        _, skipped = fit_shot_map(hit_shots(), ShotMapSettings())
        self.assertEqual([(5.0, "no usable hits data")], skipped)

    def test_too_few_shots_are_skipped(self):
        _, skipped = fit_shot_map(hit_shots(), ShotMapSettings(min_shots=3))
        self.assertEqual(5.0, skipped[0][0])
        self.assertIn("need 3", skipped[0][1])


class FlightTimeTest(unittest.TestCase):
    def test_vacuum_time_is_distance_over_horizontal_speed(self):
        self.assertAlmostEqual(4.0 / (400.0 * EXIT_SPEED_PER_FLYWHEEL * math.cos(1.0)),
                               vacuum_flight_time(4.0, 400.0, 1.0, EXIT_SPEED_PER_FLYWHEEL))

    def test_measured_times_beat_the_estimate(self):
        shots = [LoggedShot(3.0, 300.0, 1.0, hit=True, tof=0.9), LoggedShot(3.0, 310.0, 1.0, hit=True, tof=1.1)]
        rows, _ = fit_shot_map(shots, ShotMapSettings(exit_speed_per_flywheel=EXIT_SPEED_PER_FLYWHEEL))
        self.assertAlmostEqual(1.0, rows[0].tof)

    def test_no_time_without_a_column_or_a_conversion(self):
        rows, _ = fit_shot_map(hit_shots(), ShotMapSettings())
        self.assertIsNone(rows[0].tof)


class ShotCsvReaderTest(unittest.TestCase):
    def test_reads_optional_columns(self):
        with tempfile.TemporaryDirectory() as directory:
            path = write_csv(directory, ["distance,speed,angle,hit,landing", "3,300,1.0,miss,", "3,310,1.0,1,3.05"])
            shots = read_logged_shots(path)
        self.assertEqual(False, shots[0].hit)
        self.assertIsNone(shots[0].landing)
        self.assertEqual(3.05, shots[1].landing)

    def test_a_missing_required_column_is_an_error(self):
        with tempfile.TemporaryDirectory() as directory:
            path = write_csv(directory, ["distance,speed", "3,300"])
            with self.assertRaises(ValueError):
                read_logged_shots(path)


class ShotmapCommandTest(unittest.TestCase):
    def test_prints_a_table_and_java_rows(self):
        lines = ["distance,speed,angle,landing"]
        lines += [f"{shot.distance},{shot.speed},{shot.angle},{shot.landing}" for shot in landing_shots()]
        with tempfile.TemporaryDirectory() as directory:
            path = write_csv(directory, lines)
            exit_code, output = run_cli("shotmap", path, "--exit-speed-per-flywheel", str(EXIT_SPEED_PER_FLYWHEEL),
                                        "--java")
        self.assertEqual(0, exit_code)
        self.assertIn("distance m", output)
        self.assertIn(f"new ShotSolution(2.00, {speed_landing_at(2.0):.1f}, 1.0000,", output)
        self.assertIn("new InterpolatedShotMap(", output)

    def test_java_without_a_time_of_flight_is_a_usage_error(self):
        lines = ["distance,speed,angle,hit"] + [f"{s.distance},{s.speed},{s.angle},{int(s.hit)}" for s in hit_shots()]
        with tempfile.TemporaryDirectory() as directory:
            path = write_csv(directory, lines)
            exit_code, _ = run_cli("shotmap", path, "--java")
        self.assertEqual(2, exit_code)

    def test_writes_json(self):
        lines = ["distance,speed,angle,hit,tof"] + [f"{s.distance},{s.speed},{s.angle},{int(s.hit)},1.0"
                                                     for s in hit_shots()]
        with tempfile.TemporaryDirectory() as directory:
            path = write_csv(directory, lines)
            json_path = os.path.join(directory, "map.json")
            exit_code, _ = run_cli("shotmap", path, "--json", json_path)
            with open(json_path) as json_file:
                report = json.load(json_file)
        self.assertEqual(0, exit_code)
        self.assertEqual(3.0, report["rows"][0]["distance"])
        self.assertEqual(5.0, report["skipped"][0]["distance"])


if __name__ == "__main__":
    unittest.main()
