import unittest

from starforge_tools.analysis.motors.motor_catalog import KRAKEN_X60, NEO
from starforge_tools.analysis.motors.motor_drive import MotorDrive
from starforge_tools.analysis.motors.plant_estimation import estimate_plant, inertia_from_ka, theoretical_kv

GEAR_RATIO = 6.75
INERTIA_KG_M2 = 0.025
WHEEL_RADIUS_M = 0.0508
MASS_KG = 12.0


def ka_for_inertia(drive, inertia):
    return drive.motor.resistance_ohm * inertia / drive.total_torque_constant


class PlantEstimationTest(unittest.TestCase):
    def test_kraken_constants_match_wpilib(self):
        self.assertAlmostEqual(KRAKEN_X60.resistance_ohm, 12 / 366)
        self.assertAlmostEqual(KRAKEN_X60.velocity_constant_rad_per_s_per_volt, 52.6, delta=0.1)

    def test_inertia_round_trips_through_ka(self):
        drive = MotorDrive(KRAKEN_X60, GEAR_RATIO, motor_count=2)
        ka = ka_for_inertia(drive, INERTIA_KG_M2)
        self.assertAlmostEqual(inertia_from_ka(ka, drive), INERTIA_KG_M2)

    def test_linear_fit_gives_mass(self):
        drive = MotorDrive(NEO, GEAR_RATIO, radius_m=WHEEL_RADIUS_M)
        ka_linear = ka_for_inertia(drive, MASS_KG * WHEEL_RADIUS_M**2) / WHEEL_RADIUS_M
        plant = estimate_plant(ka_linear, theoretical_kv(drive), drive)
        self.assertAlmostEqual(plant.inertia, MASS_KG)
        self.assertEqual(plant.inertia_unit, "kg")
        self.assertAlmostEqual(plant.fitted_to_theoretical_kv, 1.0)

    def test_theoretical_kv_is_gear_ratio_over_motor_kv(self):
        drive = MotorDrive(KRAKEN_X60, GEAR_RATIO)
        self.assertAlmostEqual(theoretical_kv(drive), GEAR_RATIO / KRAKEN_X60.velocity_constant_rad_per_s_per_volt)


if __name__ == "__main__":
    unittest.main()
