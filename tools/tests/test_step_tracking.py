import math
import unittest

import numpy as np

from starforge_tools.analysis.tracking.differences.wrapped_angle_difference import WrappedAngleDifference
from starforge_tools.analysis.tracking.mechanism_aggregation import aggregate_by_mechanism
from starforge_tools.analysis.tracking.pair_tracking import track_pair
from starforge_tools.analysis.tracking.regression_detection import baseline_from_reports, find_regressions
from starforge_tools.analysis.tracking.step_summary import OVERSHOOT, RISE_TIME, SETTLE_TIME
from starforge_tools.analysis.tracking.tracked_pair import TrackedPair
from starforge_tools.analysis.tracking.tracking_settings import TrackingSettings
from tests.synthetic_signals import LOG_PERIOD_S, first_order_step, series, underdamped_step

TIME_CONSTANT_S = 0.2
RISE_10_TO_90 = TIME_CONSTANT_S * math.log(9)
SETTLE_INTO_5_PERCENT = TIME_CONSTANT_S * math.log(20)


def report_of(times_s, setpoint, measurement, settings=TrackingSettings(), name="arm", log="match.wpilog"):
    return track_pair(name, log, series(times_s, setpoint), series(times_s, measurement), settings)


def first_order_report(time_constant_s, log="match.wpilog"):
    return report_of(*first_order_step(time_constant_s, 0.0, 2.0, 3.0), log=log)


class StepMetricsTest(unittest.TestCase):
    def test_first_order_rise_and_settle_times(self):
        report = first_order_report(TIME_CONSTANT_S)
        self.assertEqual(len(report.steps), 1)
        step = report.steps[0]
        self.assertAlmostEqual(step.rise_time_s, RISE_10_TO_90, delta=LOG_PERIOD_S)
        self.assertAlmostEqual(step.settle_time_s, SETTLE_INTO_5_PERCENT, delta=LOG_PERIOD_S)
        self.assertEqual(step.overshoot_fraction, 0.0)
        self.assertAlmostEqual(step.steady_state_error, 0.0, places=3)

    def test_underdamped_overshoot_matches_theory(self):
        damping_ratio = 0.3
        expected = math.exp(-damping_ratio * math.pi / math.sqrt(1 - damping_ratio**2))
        report = report_of(*underdamped_step(damping_ratio, 10.0, 3.0, 0.002), TrackingSettings(period_s=0.002))
        self.assertAlmostEqual(report.steps[0].overshoot_fraction, expected, delta=0.01)

    def test_never_settling_step_has_no_settle_time(self):
        times_s, setpoint, measurement = first_order_step(TIME_CONSTANT_S, 0.0, 2.0, 3.0)
        report = report_of(times_s, setpoint, np.minimum(measurement, 1.0))
        self.assertIsNone(report.steps[0].settle_time_s)
        self.assertAlmostEqual(report.steps[0].steady_state_error, 1.0, places=6)

    def test_steps_are_detected_in_each_direction(self):
        times_s = np.arange(0, 4, LOG_PERIOD_S)
        setpoint = np.select([times_s < 1, times_s < 2, times_s < 3], [0.0, 1.0, -1.0], 0.5)
        report = report_of(times_s, setpoint, setpoint)
        self.assertEqual([round(step.size, 6) for step in report.steps], [1.0, -2.0, 1.5])

    def test_wrapped_angle_step_takes_the_short_way(self):
        times_s = np.arange(0, 2, LOG_PERIOD_S)
        setpoint = np.where(times_s < 1, math.pi - 0.1, -math.pi + 0.1)
        measurement = np.where(times_s < 1.1, math.pi - 0.1, -math.pi + 0.1)
        settings = TrackingSettings(difference=WrappedAngleDifference())
        step = report_of(times_s, setpoint, measurement, settings).steps[0]
        self.assertAlmostEqual(step.size, 0.2, places=6)
        self.assertAlmostEqual(step.settle_time_s, 0.1, delta=LOG_PERIOD_S)


class AggregationTest(unittest.TestCase):
    def test_aggregate_pools_steps_from_every_log(self):
        reports = [first_order_report(TIME_CONSTANT_S, "a"), first_order_report(TIME_CONSTANT_S, "b")]
        summaries = aggregate_by_mechanism(reports)["arm"]
        self.assertEqual(summaries[RISE_TIME].count, 2)
        self.assertAlmostEqual(summaries[SETTLE_TIME].median, SETTLE_INTO_5_PERCENT, delta=LOG_PERIOD_S)

    def test_slower_log_is_flagged_as_regression(self):
        earlier = [first_order_report(TIME_CONSTANT_S, name) for name in ("a", "b")]
        slower = first_order_report(2 * TIME_CONSTANT_S, "c")
        regressions = find_regressions([slower], baseline_from_reports(earlier))
        self.assertEqual({regression.metric for regression in regressions}, {RISE_TIME, SETTLE_TIME})

    def test_same_behaviour_is_not_a_regression(self):
        earlier = [first_order_report(TIME_CONSTANT_S, name) for name in ("a", "b")]
        regressions = find_regressions([first_order_report(TIME_CONSTANT_S, "c")], baseline_from_reports(earlier))
        self.assertEqual(regressions, [])
        self.assertNotIn(OVERSHOOT, [regression.metric for regression in regressions])


class TrackedPairTest(unittest.TestCase):
    def test_parse(self):
        pair = TrackedPair.parse("steer=Setpoints[1],Drive/Turn")
        self.assertEqual(pair, TrackedPair("steer", "Setpoints[1]", "Drive/Turn"))

    def test_parse_rejects_missing_measurement(self):
        with self.assertRaises(ValueError):
            TrackedPair.parse("steer=Setpoints")


if __name__ == "__main__":
    unittest.main()


class ChangeOnlyLoggingTest(unittest.TestCase):
    def test_setpoint_logged_only_at_its_change_still_counts_the_step(self):
        times_s, setpoint, measurement = first_order_step(TIME_CONSTANT_S, 0.0, 2.0, 3.0)
        change_index = int(np.argmax(setpoint > 0.0))
        change_only_times = np.array([times_s[0], times_s[change_index]])
        change_only_setpoint = np.array([setpoint[0], setpoint[change_index]])
        report = track_pair(
            "arm",
            "match.wpilog",
            series(change_only_times, change_only_setpoint),
            series(times_s, measurement),
            TrackingSettings(),
        )
        self.assertEqual(len(report.steps), 1)
        self.assertAlmostEqual(report.steps[0].settle_time_s, SETTLE_INTO_5_PERCENT, delta=LOG_PERIOD_S)


class EnabledOnlyTest(unittest.TestCase):
    def test_samples_after_disable_are_not_graded(self):
        times_s, setpoint, measurement = first_order_step(TIME_CONSTANT_S, 0.0, 2.0, 3.0)
        disable_s = 2.5
        drifted = np.where(times_s >= disable_s, 0.0, measurement)
        enabled = series(np.array([times_s[0], disable_s]), np.array([1.0, 0.0]))
        report = track_pair(
            "arm", "match.wpilog", series(times_s, setpoint), series(times_s, drifted),
            TrackingSettings(), enabled,
        )
        self.assertEqual(len(report.steps), 1)
        self.assertAlmostEqual(report.steps[0].steady_state_error, 0.0, places=2)
        self.assertEqual(report.steps[0].overshoot_fraction, 0.0)
