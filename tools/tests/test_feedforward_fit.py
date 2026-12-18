import unittest

import numpy as np

from starforge_tools.analysis.fit.feedforward_fitter import fit_feedforward
from starforge_tools.analysis.fit.fit_error import FitError
from starforge_tools.analysis.fit.fit_settings import VOLTAGE_AT_INTERVAL_START, FitSettings
from starforge_tools.analysis.fit.fit_signals import FitSignals
from starforge_tools.analysis.fit.sample_preparation import REJECTED_SLOW, prepare_fit_samples
from starforge_tools.analysis.gravity.arm_gravity import ArmGravity
from starforge_tools.analysis.gravity.elevator_gravity import ElevatorGravity
from starforge_tools.analysis.time_window import TimeWindow
from tests.synthetic_signals import series, simulate_mechanism

FLYWHEEL_GAINS = {"kS": 0.25, "kV": 0.12, "kA": 0.02}
ELEVATOR_GAINS = {"kS": 0.15, "kV": 2.5, "kA": 0.3, "kG": 0.6}
ARM_GAINS = {"kS": 0.1, "kV": 1.8, "kA": 0.12, "kG": 0.9}
RELATIVE_TOLERANCE = 0.05
DURATION_S = 20.0


def no_gravity(position):
    return 0.0


def signals_of(times_s, volts, position, velocity, with_velocity=True):
    return FitSignals(
        voltage=series(times_s, volts),
        velocity=series(times_s, velocity) if with_velocity else None,
        position=series(times_s, position),
    )


def fitted(gains, gravity_of_angle, settings, with_velocity=True, duration_s=DURATION_S):
    times_s, volts, position, velocity = simulate_mechanism(gains, gravity_of_angle, duration_s)
    samples = prepare_fit_samples(signals_of(times_s, volts, position, velocity, with_velocity), settings)
    return fit_feedforward(samples, settings)


class FeedforwardFitTest(unittest.TestCase):
    def assert_gains_recovered(self, expected, result):
        self.assertEqual(set(result.gains), set(expected))
        for name, value in expected.items():
            self.assertAlmostEqual(result.gains[name], value, delta=RELATIVE_TOLERANCE * value, msg=name)

    def test_flywheel_gains_are_recovered(self):
        result = fitted(FLYWHEEL_GAINS, no_gravity, FitSettings())
        self.assert_gains_recovered(FLYWHEEL_GAINS, result)
        self.assertGreater(result.r_squared, 0.99)

    def test_velocity_can_come_from_position(self):
        result = fitted(FLYWHEEL_GAINS, no_gravity, FitSettings(), with_velocity=False)
        self.assert_gains_recovered(FLYWHEEL_GAINS, result)

    def test_elevator_gravity_is_recovered(self):
        result = fitted(ELEVATOR_GAINS, lambda position: 1.0, FitSettings(gravity=ElevatorGravity()))
        self.assert_gains_recovered(ELEVATOR_GAINS, result)

    def test_arm_cosine_gravity_is_recovered(self):
        result = fitted(ARM_GAINS, np.cos, FitSettings(gravity=ArmGravity()))
        self.assert_gains_recovered(ARM_GAINS, result)

    def test_slow_samples_are_rejected(self):
        result = fitted(FLYWHEEL_GAINS, no_gravity, FitSettings(min_velocity=10.0))
        self.assertGreater(result.rejections[REJECTED_SLOW], 0)
        self.assertEqual(result.min_velocity, 10.0)

    def test_windows_limit_the_samples(self):
        settings = FitSettings(windows=(TimeWindow(2.0, 4.0),), min_velocity=0.0)
        result = fitted(FLYWHEEL_GAINS, no_gravity, settings)
        self.assertLessEqual(result.sample_count, 101)

    def test_commanded_voltage_is_paired_with_the_interval_after_it(self):
        times_s, read_back_volts, position, velocity = simulate_mechanism(FLYWHEEL_GAINS, no_gravity, DURATION_S)
        commanded_volts = np.concatenate([read_back_volts[1:], [0.0]])
        settings = FitSettings(voltage_sample=VOLTAGE_AT_INTERVAL_START)
        samples = prepare_fit_samples(signals_of(times_s, commanded_volts, position, velocity), settings)
        self.assert_gains_recovered(FLYWHEEL_GAINS, fit_feedforward(samples, settings))

    def test_too_few_samples_is_an_error(self):
        settings = FitSettings(windows=(TimeWindow(1.0, 1.03),), min_velocity=0.0)
        with self.assertRaises(FitError):
            fitted(FLYWHEEL_GAINS, no_gravity, settings)


class TimeWindowTest(unittest.TestCase):
    def test_open_ended_window(self):
        window = TimeWindow.parse("3:")
        self.assertEqual(window.contains(np.array([2.0, 3.0, 100.0])).tolist(), [False, True, True])


if __name__ == "__main__":
    unittest.main()
