import struct
import unittest

from starforge_tools.analysis.replay.replay_comparison import compare_key, compare_replay, values_match
from starforge_tools.io.wpilog_writer import WpilogWriter
from tests.sim_logs import append_poses, read_back

TIMES_S = [0.0, 0.02, 0.04]
POSES = [(0.0, 0.0, 0.0), (0.1, 0.0, 0.0), (0.2, 0.05, 0.1)]


def replayed_log(replay_heights, extra_real_only=False):
    writer = WpilogWriter()
    writer.append_doubles("RealOutputs/Elevator/Goal", TIMES_S, [0.0, 0.5, 0.9])
    writer.append_doubles("ReplayOutputs/Elevator/Goal", TIMES_S, replay_heights)
    writer.append_doubles("RealOutputs/LoopTime/Total", TIMES_S, [1.0, 2.0, 3.0])
    writer.append_doubles("ReplayOutputs/LoopTime/Total", TIMES_S, [9.0, 9.0, 9.0])
    append_poses(writer, "RealOutputs/Odometry/Robot", TIMES_S, POSES)
    append_poses(writer, "ReplayOutputs/Odometry/Robot", TIMES_S, POSES)
    if extra_real_only:
        writer.append_doubles("ReplayOutputs/OnlyReplayed", TIMES_S, [1.0, 1.0, 1.0])
    return read_back(writer)


class ValuesMatchTest(unittest.TestCase):
    def test_doubles_within_tolerance_match(self):
        self.assertTrue(values_match("double", struct.pack("<d", 1.0), struct.pack("<d", 1.0 + 1e-12)))

    def test_doubles_beyond_tolerance_differ(self):
        self.assertFalse(values_match("double", struct.pack("<d", 1.0), struct.pack("<d", 1.0 + 1e-6)))

    def test_non_double_bytes_must_be_equal(self):
        self.assertFalse(values_match("string", b"a", b"b"))
        self.assertTrue(values_match("string", b"a", b"a"))

    def test_only_shared_timestamps_are_compared(self):
        real = [(0, struct.pack("<d", 1.0)), (20, struct.pack("<d", 2.0))]
        replay = [(20, struct.pack("<d", 2.0)), (40, struct.pack("<d", 5.0))]
        comparison = compare_key("Key", "double", real, replay)
        self.assertEqual((comparison.compared, comparison.mismatched), (1, 0))


class CompareReplayTest(unittest.TestCase):
    def test_identical_outputs_pass_and_loop_time_is_ignored(self):
        report = compare_replay(replayed_log([0.0, 0.5, 0.9]))
        self.assertTrue(report.passed)
        self.assertEqual(report.output_count, 2)
        self.assertEqual(report.compared, 6)
        self.assertIn("PASS: replay matches the original", report.lines())
        self.assertIn("pose went from (0.00, 0.00) to (0.20, 0.05) m, 3 samples", report.lines())

    def test_a_differing_output_fails_and_is_named(self):
        report = compare_replay(replayed_log([0.0, 0.5, 0.95]))
        self.assertFalse(report.passed)
        self.assertIn("MISMATCH Elevator/Goal: 1 of 3 values differ", report.lines())

    def test_no_replay_outputs_fails(self):
        writer = WpilogWriter()
        writer.append_doubles("RealOutputs/Elevator/Goal", TIMES_S, [0.0, 0.5, 0.9])
        report = compare_replay(read_back(writer))
        self.assertFalse(report.passed)
        self.assertEqual(report.lines(), ["FAIL: no ReplayOutputs in the log - did replay run?"])

    def test_keys_only_in_replay_are_counted_but_not_compared(self):
        report = compare_replay(replayed_log([0.0, 0.5, 0.9], extra_real_only=True))
        self.assertEqual(report.output_count, 3)
        self.assertTrue(report.passed)
