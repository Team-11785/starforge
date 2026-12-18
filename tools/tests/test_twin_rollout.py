import math
import unittest

import numpy as np

from starforge_tools.analysis.gravity.arm_gravity import ArmGravity
from starforge_tools.analysis.motors.motor_catalog import KRAKEN_X60
from starforge_tools.analysis.motors.motor_drive import MotorDrive
from starforge_tools.analysis.twin.clamps.battery_clamp import BatteryClamp
from starforge_tools.analysis.twin.clamps.stator_current_clamp import StatorCurrentClamp
from starforge_tools.analysis.twin.gain_units import log_unit_scale
from starforge_tools.analysis.twin.integrators.explicit_euler import ExplicitEuler
from starforge_tools.analysis.twin.mechanism_model import MechanismModel
from starforge_tools.analysis.twin.model_building import build_model
from starforge_tools.analysis.twin.model_params import ModelParams
from starforge_tools.analysis.twin.rollout import horizon_spans, roll_out, substeps_per_interval
from starforge_tools.analysis.twin.trace_building import build_trace
from starforge_tools.analysis.twin.twin_settings import TwinSettings
from starforge_tools.analysis.twin.twin_signals import TwinSignals
from starforge_tools.analysis.tracking.differences.wrapped_angle_difference import WrappedAngleDifference
from tests.synthetic_signals import LOG_PERIOD_S, series
from tests.twin_scenarios import ARM_GAINS, ROLLER_GAINS, arm_log, model_from, roller_log, twin_of

KRAKEN_STEER_RATIO = 15.42857142857143
STEER_INERTIA = 0.004


class ExactModelTest(unittest.TestCase):
    def test_model_that_made_the_data_predicts_it(self):
        twin, _ = twin_of(roller_log(ROLLER_GAINS), model_from(ROLLER_GAINS))
        top_speed = float(np.max(np.abs(roller_log(ROLLER_GAINS).velocity.values)))
        self.assertLess(twin.metrics.velocity_rms, 0.005 * top_speed)
        self.assertLess(abs(twin.metrics.speed_bias_fraction), 0.002)
        self.assertEqual(twin.flagged_regions(), [])
        self.assertFalse(twin.overall.significant)

    def test_arm_cosine_gravity_matches_its_own_data(self):
        twin, _ = twin_of(arm_log(ARM_GAINS["kG"]), model_from(ARM_GAINS, "arm"))
        self.assertLess(twin.metrics.velocity_rms, 0.01)
        self.assertLess(twin.metrics.position_rms, 0.002)
        self.assertEqual(twin.flagged_regions(), [])

    def test_euler_with_fine_steps_agrees_with_rk4(self):
        signals = roller_log(ROLLER_GAINS)
        rk4, _ = twin_of(signals, model_from(ROLLER_GAINS))
        euler, _ = twin_of(signals, model_from(ROLLER_GAINS), TwinSettings(integrator=ExplicitEuler(), min_substeps=40))
        self.assertLess(abs(euler.metrics.velocity_rms - rk4.metrics.velocity_rms), 0.01)


class RolloutWindowTest(unittest.TestCase):
    def test_every_window_restarts_from_the_measurement(self):
        signals = roller_log({**ROLLER_GAINS, "kV": 1.5})
        settings = TwinSettings(horizon_s=0.5)
        trace = build_trace(signals, settings)
        windows = roll_out(model_from(ROLLER_GAINS), trace, settings)
        self.assertEqual(len(windows), math.ceil((trace.times_s.size - 1) * LOG_PERIOD_S / 0.5))
        for window in windows:
            self.assertEqual(window.velocities[0], trace.velocities[window.start])
            self.assertLessEqual(window.end - window.start, round(0.5 / LOG_PERIOD_S))

    def test_disabled_stretch_is_never_rolled_through(self):
        signals = roller_log(ROLLER_GAINS)
        times_s = signals.voltage.times_s
        enabled = series(times_s, ((times_s < 10.0) | (times_s > 20.0)).astype(float))
        trace = build_trace(TwinSignals(signals.voltage, signals.velocity, signals.position, enabled), TwinSettings())
        for start, end in horizon_spans(trace, 0.5):
            self.assertTrue(trace.times_s[end] <= 10.0 or trace.times_s[start] >= 20.0)

    def test_short_time_constant_gets_enough_substeps(self):
        steer = MechanismModel(ks=0.1, kv=0.3, ka=0.0004)
        self.assertGreaterEqual(substeps_per_interval(steer, LOG_PERIOD_S, 4), 0.02 / (0.5 * 0.0004 / 0.3))

    def test_wrapped_steer_crossing_pi_has_no_jump_error(self):
        times_s = np.arange(0.0, 4.0, LOG_PERIOD_S)
        velocity = np.full(times_s.size, 2.0)
        angle = WrappedAngleDifference().difference(3.0 + 2.0 * times_s, 0.0)
        volts = np.full(times_s.size, 2.0 * ROLLER_GAINS["kV"] + ROLLER_GAINS["kS"])
        signals = TwinSignals(series(times_s, volts), series(times_s, velocity), series(times_s, angle))
        twin, _ = twin_of(signals, model_from(ROLLER_GAINS), TwinSettings(difference=WrappedAngleDifference()))
        self.assertLess(twin.metrics.position_max, 1e-6)


class ModelTest(unittest.TestCase):
    def test_friction_holds_a_mechanism_pushed_below_ks(self):
        model = MechanismModel(ks=0.5, kv=1.0, ka=0.1)
        self.assertEqual(model.acceleration(0.4, 0.0, 0.0), 0.0)
        self.assertAlmostEqual(model.acceleration(1.5, 0.0, 0.0), 10.0)

    def test_arm_gravity_is_strongest_at_horizontal(self):
        model = MechanismModel(ks=0.0, kv=1.0, ka=0.1, kg=1.0, gravity=ArmGravity())
        self.assertAlmostEqual(model.acceleration(0.0, 0.0, 0.0), -10.0)
        self.assertAlmostEqual(model.acceleration(0.0, math.pi / 2, 0.0), 0.0, places=9)

    def test_stator_clamp_bounds_volts_around_back_emf(self):
        clamp = StatorCurrentClamp(max_winding_volts=2.0)
        self.assertEqual(clamp.clamp(12.0, 3.0, 0), 5.0)
        self.assertEqual(clamp.clamp(-12.0, 3.0, 0), 1.0)
        self.assertEqual(clamp.clamp(4.0, 3.0, 0), 4.0)

    def test_stator_clamp_matches_the_java_winding_limit(self):
        drive = MotorDrive(KRAKEN_X60, KRAKEN_STEER_RATIO, motor_count=2)
        clamp = StatorCurrentClamp.for_drive(drive, 60.0)
        self.assertAlmostEqual(clamp.max_winding_volts, 60.0 * 2 * KRAKEN_X60.resistance_ohm / 2)

    def test_battery_clamp_uses_the_logged_battery(self):
        clamp = BatteryClamp(np.array([11.0, 9.5]))
        self.assertEqual(clamp.clamp(12.0, 0.0, 1), 9.5)


class ModelBuildingTest(unittest.TestCase):
    def test_phoenix_rotation_units_become_radians(self):
        self.assertAlmostEqual(log_unit_scale("rotation", None), 1 / (2 * math.pi))
        self.assertAlmostEqual(log_unit_scale("motor_rotation", 6.0), 6.0 / (2 * math.pi))

    def test_steer_from_tuner_constants(self):
        params = ModelParams(ks=0.1, kv=1.91, ka=0.0, units="rotation", motor="krakenx60",
                             gear_ratio=KRAKEN_STEER_RATIO, inertia=STEER_INERTIA, stator_limit_amps=60.0)
        model = build_model(params)
        self.assertAlmostEqual(model.kv, 1.91 / (2 * math.pi))
        volts_per_output_torque = KRAKEN_X60.resistance_ohm / (KRAKEN_X60.torque_constant_nm_per_a * KRAKEN_STEER_RATIO)
        self.assertAlmostEqual(model.ka, STEER_INERTIA * volts_per_output_torque)
        self.assertEqual(len(model.clamps), 1)

    def test_kv_from_the_motor_curve_when_missing(self):
        model = build_model(ModelParams(ka=0.01, motor="krakenx60", gear_ratio=KRAKEN_STEER_RATIO))
        self.assertAlmostEqual(model.kv, KRAKEN_STEER_RATIO / KRAKEN_X60.velocity_constant_rad_per_s_per_volt)

    def test_zero_ka_without_inertia_is_rejected(self):
        with self.assertRaises(ValueError):
            build_model(ModelParams(kv=1.0, ka=0.0))
