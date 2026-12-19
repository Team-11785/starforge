import json
import math
import os
import tempfile
import unittest

import numpy as np

from starforge_tools.analysis.cad.cad_analyzer import CadAnalyzer
from starforge_tools.analysis.cad.inertia_math import combined, moment_about_axis, placed
from starforge_tools.analysis.cad.mechanism_kind import MechanismKind
from starforge_tools.analysis.cad.mount_kind import MountKind
from starforge_tools.cli.cad.advantage_scope_config import advantage_scope_config
from starforge_tools.cli.cad.cad_constants_java_renderer import CadConstantsJavaRenderer, class_name
from starforge_tools.cli.cad.cad_report_text import cad_report_text
from starforge_tools.io.cad.mass_properties import MassProperties
from starforge_tools.io.onshape.cad_fetcher import CadFetcher
from starforge_tools.io.onshape.offline_onshape_api import OfflineOnshapeApi
from starforge_tools.io.onshape.onshape_client import OnshapeClient
from starforge_tools.io.onshape.onshape_url import OnshapeUrl
from tests.onshape_synthetic_robot import FIXTURE_DIRECTORY, URL
from tests.test_cli import run_cli

GOLDEN_DIRECTORY = os.path.join(os.path.dirname(os.path.abspath(__file__)), "golden", "cad")
UPDATE_GOLDEN = os.environ.get("STARFORGE_UPDATE_GOLDEN") == "1"


def synthetic_analysis():
    snapshot = CadFetcher(OnshapeClient(OfflineOnshapeApi(FIXTURE_DIRECTORY))).fetch(OnshapeUrl.parse(URL))
    return CadAnalyzer().analyze(snapshot)


def constants(mechanism):
    return {constant.name: constant.value for constant in mechanism.constants}


def point_mass(mass, center):
    return MassProperties(mass, np.array(center, dtype=float), np.zeros((3, 3)))


class InertiaMathTest(unittest.TestCase):
    def test_parallel_axis_adds_mass_times_distance_squared(self):
        rod = MassProperties(2.0, np.array([0.3, 0.0, 0.0]), np.diag([0.0, 0.015, 0.015]))
        self.assertAlmostEqual(moment_about_axis(rod, np.zeros(3), [0, 0, 1]), 0.015 + 2.0 * 0.09)
        self.assertAlmostEqual(moment_about_axis(rod, np.zeros(3), [1, 0, 0]), 0.0)

    def test_combining_two_point_masses_gives_the_dumbbell_inertia(self):
        dumbbell = combined([point_mass(1.0, [-0.5, 0, 0]), point_mass(3.0, [0.5, 0, 0])])
        self.assertAlmostEqual(dumbbell.mass_kg, 4.0)
        np.testing.assert_allclose(dumbbell.center_of_mass, [0.25, 0, 0])
        self.assertAlmostEqual(dumbbell.inertia[2, 2], 1.0 * 0.75 ** 2 + 3.0 * 0.25 ** 2)
        self.assertAlmostEqual(moment_about_axis(dumbbell, np.zeros(3), [0, 0, 1]), 1.0 * 0.25 + 3.0 * 0.25)

    def test_placing_rotates_the_tensor_and_moves_the_center(self):
        quarter_turn = np.array([[0, -1, 0, 1.0], [1, 0, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]], dtype=float)
        body = MassProperties(1.0, np.array([0.2, 0, 0]), np.diag([0.1, 0.2, 0.3]))
        moved = placed(body, quarter_turn)
        np.testing.assert_allclose(moved.center_of_mass, [1.0, 0.2, 0])
        np.testing.assert_allclose(np.diag(moved.inertia), [0.2, 0.1, 0.3])


class JointTreeTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.analysis = synthetic_analysis()
        cls.by_name = {mechanism.name: mechanism for mechanism in cls.analysis.mechanisms}

    def test_finds_an_elevator_a_wrist_and_a_turret(self):
        kinds = {name: mechanism.kind for name, mechanism in self.by_name.items()}
        self.assertEqual(kinds, {"Elevator": MechanismKind.ELEVATOR, "Wrist": MechanismKind.PIVOT,
                                 "Turret": MechanismKind.TURRET})

    def test_two_sliders_chain_into_one_elevator(self):
        elevator = constants(self.by_name["Elevator"])
        self.assertEqual(elevator["STAGE_COUNT"], 2)
        self.assertAlmostEqual(elevator["STAGE_1_MASS_KG"], 2.0)
        self.assertAlmostEqual(elevator["STAGE_2_MASS_KG"], 3.0)
        self.assertAlmostEqual(elevator["MOVING_MASS_KG"], 2.0 + 3.0 + 1.5)
        self.assertAlmostEqual(elevator["CARRIAGE_MOVING_MASS_KG"], 3.0 + 1.5)
        self.assertAlmostEqual(elevator["STAGE_1_MAXIMUM_METERS"], 0.6)
        self.assertAlmostEqual(elevator["STAGE_2_MAXIMUM_METERS"], 20 * 0.0254)
        self.assertAlmostEqual(elevator["TRAVEL_METERS"], 0.6 + 0.508)
        self.assertAlmostEqual(elevator["MAST_ANGLE_RADIANS"], math.pi / 2)
        self.assertEqual(elevator["GEAR_REDUCTION"], 5.0)

    def test_wrist_rides_the_carriage_with_hand_computed_inertia(self):
        wrist = self.by_name["Wrist"]
        values = constants(wrist)
        self.assertEqual((wrist.mount, wrist.mount_parent), (MountKind.CARRIAGE, "Elevator"))
        self.assertAlmostEqual(values["MASS_KG"], 1.5)
        self.assertAlmostEqual(values["CENTER_OF_MASS_RADIUS_METERS"], 0.2)
        self.assertAlmostEqual(values["MOMENT_OF_INERTIA_KG_METERS_SQUARED"], 0.004 + 1.5 * 0.2 ** 2)
        self.assertAlmostEqual(values["MINIMUM_RADIANS"], -math.pi / 2)
        self.assertAlmostEqual(values["MAXIMUM_RADIANS"], math.radians(120))
        self.assertEqual(values["AXIS_Y"], 1.0)
        self.assertEqual(values["GEAR_REDUCTION"], 30.0)

    def test_turret_sub_assembly_turns_as_one_body(self):
        turret = self.by_name["Turret"]
        values = constants(turret)
        self.assertEqual(turret.mount, MountKind.FIXED)
        self.assertAlmostEqual(values["MASS_KG"], 5.0)
        self.assertAlmostEqual(values["MOMENT_OF_INERTIA_KG_METERS_SQUARED"], 0.08 + 0.002 + 1.0 * 0.1 ** 2)
        self.assertAlmostEqual(values["CENTER_OF_MASS_RADIUS_METERS"], 0.02)
        self.assertTrue(math.isnan(values["TODO_GEAR_REDUCTION"]))
        self.assertNotIn("MINIMUM_RADIANS", values)

    def test_components_follow_the_joints_depth_first(self):
        labels = [component.label for component in self.analysis.components]
        self.assertEqual(labels, ["Elevator stage 1", "Elevator carriage", "Wrist", "Turret"])

    def test_rigid_mates_merge_links_and_problems_are_warned(self):
        base_names = {occurrence.name for occurrence in self.analysis.tree.base.occurrences}
        self.assertEqual(base_names, {"Frame", "Intake", "Shock"})
        warnings = "\n".join(self.analysis.warnings)
        self.assertIn("'Gas shock' is BALL", warnings)
        self.assertIn("'Turret' has no limits", warnings)
        self.assertIn("'Wrist roller' has no mass", warnings)


class CadGeneratorGoldenTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.analysis = synthetic_analysis()

    def assert_golden(self, name, text):
        path = os.path.join(GOLDEN_DIRECTORY, name + ".golden")
        if UPDATE_GOLDEN:
            with open(path, "w", encoding="utf-8") as file:
                file.write(text)
        with open(path, encoding="utf-8") as file:
            self.assertEqual(text, file.read(), f"{name} changed; STARFORGE_UPDATE_GOLDEN=1 rewrites it")

    def test_java_constants_match_golden_files(self):
        renderer = CadConstantsJavaRenderer()
        for mechanism in self.analysis.mechanisms:
            self.assert_golden(class_name(mechanism) + ".java", renderer.render(mechanism, self.analysis.source))

    def test_advantage_scope_config_matches_golden_file(self):
        config = advantage_scope_config("SyntheticRobot", URL, len(self.analysis.components))
        self.assert_golden("config.json", json.dumps(config, indent=2) + "\n")

    def test_report_matches_golden_file(self):
        self.assert_golden("report.md", cad_report_text(self.analysis))


class CadCommandTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.directory = directory.name

    def run_offline(self, out):
        return run_cli("cad", URL, "--offline", FIXTURE_DIRECTORY, "--out", out)

    def test_offline_run_writes_java_models_and_report(self):
        out = os.path.join(self.directory, "out")
        exit_code, output = self.run_offline(out)
        self.assertEqual(exit_code, 0)
        self.assertIn("new MountComponent(wrist)", output)
        robot = os.path.join(out, "Robot_SyntheticRobot")
        self.assertEqual(sorted(os.listdir(robot)),
                         ["config.json", "model.glb", "model_0.glb", "model_1.glb", "model_2.glb", "model_3.glb"])
        self.assertTrue(os.path.exists(os.path.join(out, "java", "WristCadConstants.java")))

    def test_diff_lists_changed_constants(self):
        old, new = os.path.join(self.directory, "old"), os.path.join(self.directory, "new")
        self.run_offline(old)
        self.run_offline(new)
        summary_path = os.path.join(new, "cad.json")
        with open(summary_path, encoding="utf-8") as file:
            summary = json.load(file)
        summary["mechanisms"]["Wrist"]["constants"]["MASS_KG"] = 1.8
        del summary["mechanisms"]["Turret"]
        with open(summary_path, "w", encoding="utf-8") as file:
            json.dump(summary, file)
        exit_code, output = run_cli("cad", "--diff", old, new)
        self.assertEqual(exit_code, 0)
        self.assertIn("Wrist.MASS_KG: 1.5 -> 1.8", output)
        self.assertIn("Turret: removed", output)
        self.assertEqual(run_cli("cad", "--diff", old, old)[1].strip(), "no changes")
