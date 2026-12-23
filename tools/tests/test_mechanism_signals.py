import os
import tempfile
import unittest

import numpy as np

from starforge_tools.cli.mechanism_signals import mechanism_signals
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.wpilog_reader import read_wpilog
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.synthetic_signals import simulate_mechanism
from tests.test_cli import run_cli

GAINS = {"kS": 0.25, "kV": 3.0, "kA": 0.05, "kG": 0.4}
DURATION_S = 6.0


class MechanismSignalsTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.path = os.path.join(directory.name, "sim.wpilog")

    def save(self, passes=()):
        times_s, volts, position, velocity = simulate_mechanism(GAINS, lambda angle: 1.0, DURATION_S)
        writer = WpilogWriter()
        writer.append_doubles("Elevator/AppliedVolts", times_s, volts)
        writer.append_doubles("Elevator/VelocityMetersPerSecond", times_s, velocity)
        writer.append_doubles("Elevator/PositionMeters", times_s, position)
        if passes:
            writer.append_strings("RealOutputs/Elevator/VoltageTest/Pass", *zip(*passes))
        writer.save(self.path)

    def test_only_the_passes_become_windows(self):
        self.save([(1.0, "RampForward"), (2.0, "None"), (3.0, "StepForward")])
        windows = mechanism_signals(read_wpilog(self.path), "Elevator").windows
        self.assertEqual([(1.0, 2.0), (3.0, np.inf)], [(window.start_s, window.end_s) for window in windows])

    def test_the_name_alone_is_enough_to_fit(self):
        self.save([(0.0, "RampForward"), (DURATION_S, "None")])
        exit_code, output = run_cli("fit", self.path, "--mechanism", "Elevator", "--gravity", "elevator")
        self.assertEqual(0, exit_code)
        self.assertIn("kG", output)
        self.assertIn("position and velocity", output)

    def test_a_log_without_the_test_says_what_to_run(self):
        self.save()
        with self.assertRaisesRegex(MissingKeyError, "MechanismVoltageTest"):
            mechanism_signals(read_wpilog(self.path), "Elevator")

    def test_an_unknown_mechanism_is_named(self):
        self.save()
        with self.assertRaisesRegex(MissingKeyError, "Climber"):
            mechanism_signals(read_wpilog(self.path), "Climber")


if __name__ == "__main__":
    unittest.main()
