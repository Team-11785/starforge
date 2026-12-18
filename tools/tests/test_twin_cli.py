import json
import os
import tempfile
import unittest

from starforge_tools.io.twin.mechanism_spec import MechanismSpec
from starforge_tools.io.twin.model_params_reader import model_params_from
from starforge_tools.io.twin.params_assignment import ParamsAssignment
from starforge_tools.io.twin.swerve_preset import swerve_specs
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.synthetic_signals import simulate_mechanism
from tests.test_cli import run_cli
from tests.twin_scenarios import DURATION_S, ROLLER_GAINS

INTAKE_KEYS = "Intake/AppliedVolts,Intake/PositionRad,Intake/VelocityRadPerSec"


def write_intake_log(path, real_gains):
    times_s, volts, position, velocity = simulate_mechanism(real_gains, lambda angle: 0.0, DURATION_S)
    writer = WpilogWriter()
    writer.append_doubles("Intake/AppliedVolts", times_s, volts)
    writer.append_doubles("Intake/PositionRad", times_s, position)
    writer.append_doubles("Intake/VelocityRadPerSec", times_s, velocity)
    writer.save(path)


class TwinCliTest(unittest.TestCase):
    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)

    def path(self, name):
        return os.path.join(self.directory.name, name)

    def test_twin_reports_and_writes_json_and_markdown(self):
        write_intake_log(self.path("intake.wpilog"), {**ROLLER_GAINS, "kV": 1.44})
        with open(self.path("intake.json"), "w") as params_file:
            json.dump(ROLLER_GAINS, params_file)
        exit_code, output = run_cli("twin", self.path("intake.wpilog"), "--mechanism", f"intake={INTAKE_KEYS}",
                                    "--params", self.path("intake.json"), "--json", self.path("twin.json"),
                                    "--markdown", self.path("twin.md"))
        self.assertEqual(exit_code, 0)
        self.assertIn("speed: high speed", output)
        with open(self.path("twin.json")) as report_file:
            mechanism = json.load(report_file)["mechanisms"][0]
        self.assertEqual(mechanism["name"], "intake")
        self.assertAlmostEqual(mechanism["correction"]["gain_deltas"]["kV"]["fitted"], 1.44, delta=0.02)
        with open(self.path("twin.md")) as markdown_file:
            self.assertIn("### intake", markdown_file.read())

    def test_fit_json_can_be_the_model(self):
        params = model_params_from({"log": "x.wpilog", "gains": {"kS": 0.1, "kV": 0.2, "kA": 0.03}, "gravity": "arm"})
        self.assertEqual((params.ks, params.kv, params.ka, params.gravity), (0.1, 0.2, 0.03, "arm"))

    def test_missing_mechanism_is_a_usage_error(self):
        write_intake_log(self.path("intake.wpilog"), ROLLER_GAINS)
        exit_code, _ = run_cli("twin", self.path("intake.wpilog"))
        self.assertEqual(exit_code, 2)


class TwinSpecTest(unittest.TestCase):
    def test_spec_with_empty_position(self):
        spec = MechanismSpec.parse("shooter=Shooter/Volts,,Shooter/Velocity")
        self.assertEqual((spec.name, spec.position_key, spec.velocity_key), ("shooter", None, "Shooter/Velocity"))

    def test_bad_spec_is_rejected(self):
        with self.assertRaises(ValueError):
            MechanismSpec.parse("shooter=Shooter/Volts")

    def test_swerve_preset_uses_advantagekit_module_keys(self):
        steer, drive = swerve_specs([2])
        self.assertEqual(steer.voltage_key, "Drive/Module2/TurnAppliedVolts")
        self.assertEqual(steer.position_key, "Drive/Module2/TurnPosition")
        self.assertEqual(steer.velocity_key, "Drive/Module2/TurnVelocityRadPerSec")
        self.assertTrue(steer.wrapped)
        self.assertEqual(drive.velocity_key, "Drive/Module2/DriveVelocityRadPerSec")

    def test_params_family_and_default(self):
        assignment = ParamsAssignment.parse(["steer=s.toml", "drive1=d1.json", "all.json"])
        self.assertEqual(assignment.path_for("steer3"), "s.toml")
        self.assertEqual(assignment.path_for("drive1"), "d1.json")
        self.assertEqual(assignment.path_for("drive0"), "all.json")
