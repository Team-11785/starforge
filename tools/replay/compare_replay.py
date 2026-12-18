#!/usr/bin/env python3
"""Checks that a replayed log matches the original: every ReplayOutputs/<key> value must equal
RealOutputs/<key> at the same timestamp.

Usage: compare_replay.py <replay_log_sim.wpilog>
Exit code 0 when everything matches, 1 otherwise. Needs nothing but Python 3.
"""
import os
import struct
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "common"))
from wpilog import read_wpilog  # noqa: E402

REAL_PREFIX = "RealOutputs/"
REPLAY_PREFIX = "ReplayOutputs/"
NOT_DETERMINISTIC_KEYS = ("LoggedRobot/", "Logger/", "Console", "LoopTime/")
DOUBLE_TOLERANCE = 1e-9
POSE_KEY = "Odometry/Robot"


def values_match(kind, first, second):
    if first == second:
        return True
    is_double_based = kind.startswith(("double", "struct:")) and len(first) == len(second)
    if not is_double_based or len(first) % 8 != 0:
        return False
    count = len(first) // 8
    first_values = struct.unpack(f"<{count}d", first)
    second_values = struct.unpack(f"<{count}d", second)
    return all(abs(a - b) <= DOUBLE_TOLERANCE for a, b in zip(first_values, second_values))


def compare_key(kind, real_records, replay_records):
    """Returns (values compared, values that differ) over timestamps both logs have."""
    real_by_time = dict(real_records)
    compared = mismatched = 0
    for timestamp, replay_value in replay_records:
        if timestamp not in real_by_time:
            continue
        compared += 1
        if not values_match(kind, real_by_time[timestamp], replay_value):
            mismatched += 1
    return compared, mismatched


def describe_motion(log):
    kind, records = log.get(REAL_PREFIX + POSE_KEY, (None, []))
    if kind != "struct:Pose2d" or not records:
        return "no pose logged"
    start = struct.unpack("<3d", records[0][1])
    end = struct.unpack("<3d", records[-1][1])
    return (
        f"pose went from ({start[0]:.2f}, {start[1]:.2f}) to ({end[0]:.2f}, {end[1]:.2f}) m, "
        f"{len(records)} samples"
    )


def main(path):
    log = read_wpilog(path)
    replay_keys = sorted(
        name[len(REPLAY_PREFIX) :]
        for name in log
        if name.startswith(REPLAY_PREFIX) and not name[len(REPLAY_PREFIX) :].startswith(NOT_DETERMINISTIC_KEYS)
    )
    if not replay_keys:
        print("FAIL: no ReplayOutputs in the log - did replay run?")
        return 1

    failures = 0
    total_compared = 0
    for key in replay_keys:
        real_name = REAL_PREFIX + key
        if real_name not in log:
            continue
        kind, replay_records = log[REPLAY_PREFIX + key]
        compared, mismatched = compare_key(kind, log[real_name][1], replay_records)
        total_compared += compared
        if mismatched:
            failures += 1
            print(f"MISMATCH {key}: {mismatched} of {compared} values differ")

    print(describe_motion(log))
    print(f"{len(replay_keys)} outputs, {total_compared} values compared, {failures} outputs differ")
    if total_compared == 0:
        print("FAIL: nothing was compared")
        return 1
    print("PASS: replay matches the original" if failures == 0 else "FAIL: replay differs")
    return 0 if failures == 0 else 1


if __name__ == "__main__":
    if len(sys.argv) != 2:
        print(__doc__)
        sys.exit(2)
    sys.exit(main(sys.argv[1]))
