import os
import tempfile
import unittest

from starforge_tools.io.key_summaries import summarize_numeric_keys
from starforge_tools.io.wpilog_reader import read_wpilog
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.test_cli import run_cli

TIMES_S = [0.0, 0.5, 1.0, 1.5]


class KeysCommandTest(unittest.TestCase):
    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.log_path = os.path.join(directory.name, "keys.wpilog")
        writer = WpilogWriter()
        writer.append_doubles("Elevator/PositionMeters", TIMES_S, [0.0, 0.1, 0.2, 0.3])
        writer.append_doubles("Elevator/AppliedVolts", TIMES_S[1:], [1.0, 2.0, 3.0])
        writer.append_doubles("Arm/PositionRad", TIMES_S[:2], [0.0, 1.0])
        writer.start_entry("Meta/Name", "string")
        writer.save(self.log_path)

    def test_lists_numeric_keys_with_counts_and_spans(self):
        exit_code, output = run_cli("keys", self.log_path)
        self.assertEqual(exit_code, 0)
        self.assertRegex(output, r"Elevator/PositionMeters\s+4\s+0\.000\s+1\.500\s+1")
        self.assertRegex(output, r"Elevator/AppliedVolts\s+3\s+0\.500\s+1\.500\s+1")
        self.assertNotIn("Meta/Name", output)

    def test_grep_filters_case_insensitively(self):
        exit_code, output = run_cli("keys", self.log_path, "--grep", "elevator/.*volts")
        self.assertEqual(exit_code, 0)
        self.assertIn("Elevator/AppliedVolts", output)
        self.assertNotIn("Arm/PositionRad", output)

    def test_no_match_says_so(self):
        _, output = run_cli("keys", self.log_path, "--grep", "nothing-like-this")
        self.assertIn("no numeric keys match", output)

    def test_bad_pattern_is_a_usage_error(self):
        with self.assertRaises(ValueError):
            summarize_numeric_keys(read_wpilog(self.log_path), "(")
        exit_code, _ = run_cli("keys", self.log_path, "--grep", "(")
        self.assertEqual(exit_code, 2)


if __name__ == "__main__":
    unittest.main()
