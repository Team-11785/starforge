import math
import unittest

from starforge_tools.analysis.simcheck.auto_window import auto_stretches, longest_auto_window
from starforge_tools.analysis.simcheck.step_test_grading import grade_step_tests
from starforge_tools.cli.simcheck.config_loading import parse_config
from starforge_tools.cli.simcheck.criterion_parsing import parse_criterion
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.sim_logs import AUTONOMOUS, TELEOPERATED, append_auto_flags, append_booleans, append_poses, read_back

MICROS = 1_000_000
SCORE_POSE = (3.5, 2.5, math.pi / 2)


def auto_log(enabled_changes, mode_changes=((0.0, AUTONOMOUS),)):
    """A log whose auto drives to the scoring pose, raises the elevator and ejects at 4 s."""
    writer = WpilogWriter()
    append_auto_flags(writer, enabled_changes, mode_changes)
    append_poses(writer, "RealOutputs/Auto/ScoringPose", [1.0], [SCORE_POSE])
    append_poses(writer, "RealOutputs/FieldSimulation/RobotPosition", [1.0, 3.0, 5.0, 9.0],
                 [(2.0, 2.0, 0.0), (3.47, 2.5, math.pi / 2 - 0.01), (3.5, 2.5, math.pi / 2), (3.5, 2.5, math.pi / 2)])
    writer.append_doubles("Elevator/PositionMeters", [1.0, 3.0, 6.0], [0.0, 0.9, 0.0])
    writer.append_doubles("Pivot/PositionRadians", [1.0, 3.0, 6.0], [math.radians(-30), math.radians(45), math.radians(-30)])
    append_booleans(writer, "RealOutputs/Roller/Running", [1.0, 4.0, 4.5], [False, True, False])
    writer.append_doubles("Roller/AppliedVolts", [1.0, 4.0, 4.5], [0.0, -8.0, 0.0])
    writer.append_doubles("RealOutputs/FieldSimulation/Launched", [1.0, 4.1], [0.0, 1.0])
    writer.append_doubles("Clock", [12.0], [0.0])
    return read_back(writer)


def criterion(**table):
    return parse_criterion(table)


class AutoWindowTest(unittest.TestCase):
    def test_one_clean_run(self):
        window = longest_auto_window(auto_log([(0.0, False), (1.0, True), (11.0, False)]))
        self.assertEqual((window.start_us, window.end_us, window.restarts), (1 * MICROS, 11 * MICROS, 0))

    def test_a_disabled_loop_restart_grades_the_longest_run(self):
        log = auto_log([(0.0, False), (1.0, True), (1.5, False), (1.52, True), (11.0, False)])
        self.assertEqual(len(auto_stretches(log)), 2)
        window = longest_auto_window(log)
        self.assertEqual((window.start_us, window.restarts), (1.52 * MICROS, 1))

    def test_a_run_still_going_ends_with_the_log(self):
        window = longest_auto_window(auto_log([(0.0, False), (1.0, True)]))
        self.assertEqual(window.end_us, 12 * MICROS)

    def test_teleop_is_not_autonomous(self):
        log = auto_log([(0.0, False), (1.0, True)], [(0.0, TELEOPERATED)])
        with self.assertRaises(ValueError):
            longest_auto_window(log)


class CriteriaTest(unittest.TestCase):
    def setUp(self):
        self.log = auto_log([(0.0, False), (1.0, True), (11.0, False)])

    def test_pose_reached_within_tolerance(self):
        result = criterion(kind="pose", name="pose", key="RealOutputs/FieldSimulation/RobotPosition",
                           target_key="RealOutputs/Auto/ScoringPose", tolerance_m=0.05,
                           heading_tolerance_deg=1.0).evaluate(self.log)
        self.assertTrue(result.passed, result.line)

    def test_pose_with_a_fixed_target_out_of_reach_fails(self):
        result = criterion(kind="pose", name="pose", key="RealOutputs/FieldSimulation/RobotPosition",
                           target=[5.0, 2.5, 90.0], tolerance_m=0.05, heading_tolerance_deg=1.0).evaluate(self.log)
        self.assertFalse(result.passed)
        self.assertIn("within 150.0 cm", result.detail)

    def test_value_at_an_event(self):
        result = criterion(name="height", key="Elevator/PositionMeters", sample="event",
                           event_key="RealOutputs/Roller/Running", expected=0.9, tolerance=0.01).evaluate(self.log)
        self.assertTrue(result.passed, result.line)

    def test_degrees_unit_grades_radians_in_degrees(self):
        result = criterion(name="angle", key="Pivot/PositionRadians", unit="deg", sample="event",
                           event_key="RealOutputs/Roller/Running", expected=45.0, tolerance=1.0).evaluate(self.log)
        self.assertTrue(result.passed, result.line)
        self.assertIn("45 deg", result.detail)

    def test_minimum_in_window(self):
        result = criterion(name="eject", key="Roller/AppliedVolts", sample="min", at_most=-7.5).evaluate(self.log)
        self.assertTrue(result.passed, result.line)

    def test_value_at_the_window_end(self):
        result = criterion(name="stowed", key="Elevator/PositionMeters", expected=0.0, tolerance=0.02).evaluate(self.log)
        self.assertTrue(result.passed, result.line)

    def test_maximum_over_the_whole_log(self):
        result = criterion(name="max", key="Elevator/PositionMeters", sample="max", window="log",
                           at_least=0.85).evaluate(self.log)
        self.assertTrue(result.passed, result.line)

    def test_value_when_another_key_first_changed(self):
        result = criterion(name="height at launch", key="Elevator/PositionMeters", sample="event",
                           event_key="RealOutputs/FieldSimulation/Launched", event="first_change",
                           expected=0.9, tolerance=0.01).evaluate(self.log)
        self.assertTrue(result.passed, result.line)

    def test_an_event_that_never_happens_fails(self):
        result = criterion(name="never", key="Elevator/PositionMeters", sample="event",
                           event_key="Clock", event="first_change", expected=0.0).evaluate(self.log)
        self.assertFalse(result.passed)
        self.assertIn("had no first change", result.detail)

    def test_missing_key_fails_with_its_name(self):
        result = criterion(name="gone", key="Nope/Missing", expected=1.0).evaluate(self.log)
        self.assertFalse(result.passed)
        self.assertIn("Nope/Missing is not in the log", result.detail)

    def test_value_criterion_needs_a_bound(self):
        with self.assertRaises(ValueError):
            criterion(name="nothing", key="Elevator/PositionMeters")


class StepTestGradingTest(unittest.TestCase):
    def test_reads_pass_and_timing_and_flags_a_missing_mechanism(self):
        writer = WpilogWriter()
        append_booleans(writer, "RealOutputs/Elevator/StepTest/Pass", [5.0], [True])
        writer.append_doubles("RealOutputs/Elevator/StepTest/ReachSeconds", [5.0], [0.8])
        writer.append_doubles("RealOutputs/Elevator/StepTest/SettleSeconds", [5.0], [0.9])
        writer.append_doubles("RealOutputs/Elevator/StepTest/Overshoot", [5.0], [0.001])
        elevator, pivot = grade_step_tests(read_back(writer), ("Elevator", "Pivot"))
        self.assertTrue(elevator.passed)
        self.assertEqual(elevator.line, "PASS Elevator: reach 0.800 s, settle 0.900 s, overshoot 0.00100")
        self.assertFalse(pivot.passed)
        self.assertEqual(pivot.line, "FAIL Pivot: no step test in the log")


class ConfigTest(unittest.TestCase):
    def test_stage_must_name_a_known_plan(self):
        with self.assertRaises(ValueError):
            parse_config({"plans": {}, "stages": [{"name": "auto", "plan": "auto"}]})

    def test_unknown_sim_setting_is_an_error(self):
        with self.assertRaises(ValueError):
            parse_config({"sim": {"startup_timeout": 5}})

    def test_full_config(self):
        config = parse_config({
            "sim": {"startup_timeout_s": 60},
            "replay": {"plan": "auto"},
            "plans": {"auto": {"steps": [{"seconds": 10, "mode": "auto"}]}},
            "stages": [{"name": "Auto", "plan": "auto", "replay": True,
                        "criteria": [{"name": "stowed", "key": "Elevator/PositionMeters", "expected": 0.0}]}],
        })
        self.assertEqual(config.settings.startup_timeout_s, 60)
        self.assertEqual(config.replay_plan, "auto")
        self.assertTrue(config.stages[0].replay)
        self.assertEqual(len(config.stages[0].criteria), 1)
