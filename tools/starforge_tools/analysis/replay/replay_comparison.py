import struct

from starforge_tools.analysis.replay.key_comparison import KeyComparison
from starforge_tools.analysis.replay.replay_report import ReplayReport

REAL_PREFIX = "RealOutputs/"
REPLAY_PREFIX = "ReplayOutputs/"
NOT_DETERMINISTIC_KEYS = ("LoggedRobot/", "Logger/", "Console", "LoopTime/")
DOUBLE_TOLERANCE = 1e-9
DOUBLE_SIZE = 8
DOUBLE_BASED_KINDS = ("double", "struct:")
POSE_KEY = "Odometry/Robot"
POSE_KIND = "struct:Pose2d"


def doubles_of(payload: bytes) -> tuple:
    return struct.unpack(f"<{len(payload) // DOUBLE_SIZE}d", payload)


def values_match(kind: str, first: bytes, second: bytes) -> bool:
    """Equal bytes, or double-based values (doubles, double arrays, structs) within 1e-9 each."""
    if first == second:
        return True
    same_shape = len(first) == len(second) and len(first) % DOUBLE_SIZE == 0
    if not (kind.startswith(DOUBLE_BASED_KINDS) and same_shape):
        return False
    pairs = zip(doubles_of(first), doubles_of(second))
    return all(abs(a - b) <= DOUBLE_TOLERANCE for a, b in pairs)


def compare_key(key: str, kind: str, real_records: list, replay_records: list) -> KeyComparison:
    """Compares values at timestamps both logs have; others are skipped."""
    real_by_time = dict(real_records)
    shared = [(real_by_time[t], value) for t, value in replay_records if t in real_by_time]
    mismatched = sum(1 for real, replayed in shared if not values_match(kind, real, replayed))
    return KeyComparison(key, len(shared), mismatched)


def replayed_keys(log: dict) -> list:
    keys = (name[len(REPLAY_PREFIX):] for name in log if name.startswith(REPLAY_PREFIX))
    return sorted(key for key in keys if not key.startswith(NOT_DETERMINISTIC_KEYS))


def describe_motion(log: dict) -> str:
    kind, records = log.get(REAL_PREFIX + POSE_KEY, (None, []))
    if kind != POSE_KIND or not records:
        return "no pose logged"
    start, end = doubles_of(records[0][1]), doubles_of(records[-1][1])
    return (f"pose went from ({start[0]:.2f}, {start[1]:.2f}) to ({end[0]:.2f}, {end[1]:.2f}) m, "
            f"{len(records)} samples")


def compare_replay(log: dict) -> ReplayReport:
    """Every ReplayOutputs/<key> must equal RealOutputs/<key> at the same timestamp."""
    keys = replayed_keys(log)
    comparisons = tuple(
        compare_key(key, log[REPLAY_PREFIX + key][0], log[REAL_PREFIX + key][1], log[REPLAY_PREFIX + key][1])
        for key in keys
        if REAL_PREFIX + key in log
    )
    return ReplayReport(len(keys), comparisons, describe_motion(log))
