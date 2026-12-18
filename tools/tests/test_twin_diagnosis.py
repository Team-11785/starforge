import unittest

from starforge_tools.analysis.twin.hints.acceleration_rule import TOO_EAGER
from starforge_tools.analysis.twin.hints.angle_rule import ANGLE_HINT
from starforge_tools.analysis.twin.hints.high_speed_rule import TOO_FAST
from starforge_tools.analysis.twin.hints.overall_rule import DRIFTS_UP, RUNS_FAST
from starforge_tools.analysis.twin.hints.position_rule import HEIGHT_HINT
from tests.twin_scenarios import (
    ARM_GAINS,
    ELEVATOR_GAINS,
    ROLLER_GAINS,
    arm_log,
    elevator_log,
    model_from,
    roller_log,
    twin_of,
)

STAGE_PICKUP_HEIGHT = 0.7
HEAVIER_TOP_STAGE_KG = 1.4
REAL_ARM_KG = 1.0


def regions_by_name(twin):
    return {region.region: region for region in twin.flagged_regions()}


class VelocityGainMismatchTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.real_kv = ROLLER_GAINS["kV"] * 1.2
        cls.twin, cls.correction = twin_of(roller_log({**ROLLER_GAINS, "kV": cls.real_kv}), model_from(ROLLER_GAINS))

    def test_sim_runs_fast(self):
        self.assertGreater(self.twin.metrics.speed_bias_fraction, 0.1)
        self.assertEqual(self.twin.overall.hint, RUNS_FAST)

    def test_high_speed_is_the_worst_region(self):
        worst = self.twin.flagged_regions()[0]
        self.assertEqual(worst.region, "speed: high speed")
        self.assertEqual(worst.hint, TOO_FAST)

    def test_fit_recovers_kv_and_fixes_the_twin(self):
        self.assertAlmostEqual(self.correction.gain_deltas["kV"]["fitted"], self.real_kv, delta=0.01 * self.real_kv)
        self.assertGreater(self.correction.velocity_rms_improvement(self.twin), 0.9)


class AccelerationGainMismatchTest(unittest.TestCase):
    def test_heavier_robot_points_at_ka(self):
        twin, correction = twin_of(roller_log({**ROLLER_GAINS, "kA": 0.225}), model_from(ROLLER_GAINS))
        worst = twin.flagged_regions()[0]
        self.assertEqual(worst.binning, "phase")
        self.assertEqual(worst.hint, TOO_EAGER)
        self.assertAlmostEqual(correction.gain_deltas["kA"]["fitted"], 0.225, delta=0.01)


class GravityMismatchTest(unittest.TestCase):
    def test_stage_picked_up_high_is_height_dependent(self):
        heavier_on_top = lambda height: ELEVATOR_GAINS["kG"] if height < STAGE_PICKUP_HEIGHT else HEAVIER_TOP_STAGE_KG
        twin, _ = twin_of(elevator_log(heavier_on_top), model_from(ELEVATOR_GAINS, "elevator"))
        worst = twin.flagged_regions()[0]
        self.assertEqual(worst.region, "position: top third")
        self.assertEqual(worst.hint, HEIGHT_HINT)

    def test_matching_elevator_is_clean(self):
        twin, _ = twin_of(elevator_log(lambda height: ELEVATOR_GAINS["kG"]), model_from(ELEVATOR_GAINS, "elevator"))
        self.assertEqual(twin.flagged_regions(), [])

    def test_arm_kg_mismatch_is_angle_dependent(self):
        twin, correction = twin_of(arm_log(REAL_ARM_KG), model_from(ARM_GAINS, "arm"))
        regions = regions_by_name(twin)
        self.assertIn("angle: near horizontal", regions)
        self.assertEqual(regions["angle: near horizontal"].hint, ANGLE_HINT)
        self.assertEqual(twin.overall.hint, DRIFTS_UP)
        self.assertAlmostEqual(correction.gain_deltas["kG"]["fitted"], REAL_ARM_KG, delta=0.03)
