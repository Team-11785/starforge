import math
from dataclasses import dataclass
from typing import Optional

from starforge_tools.analysis.simcheck.criterion import Criterion
from starforge_tools.analysis.simcheck.criterion_result import CriterionResult
from starforge_tools.analysis.simcheck.log_values import values_in
from starforge_tools.analysis.simcheck.window_choice import window_named
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.wpilog_reader import decode_numbers

CENTIMETERS_PER_METER = 100.0


def poses(log: dict, key: str) -> list:
    """[(timestamp_us, (x, y, heading radians))] of a Pose2d key."""
    if key not in log:
        raise MissingKeyError(f"{key} is not in the log")
    kind, records = log[key]
    return [(t, tuple(decode_numbers(kind, payload) or ())) for t, payload in records]


def pose_error(pose: tuple, target: tuple) -> tuple:
    distance = math.hypot(pose[0] - target[0], pose[1] - target[1])
    heading = math.atan2(math.sin(pose[2] - target[2]), math.cos(pose[2] - target[2]))
    return distance, abs(heading)


@dataclass
class PoseCriterion(Criterion):
    """The pose came within tolerance of the target at its closest approach in the window. The
    target is the last value of target_key, or a fixed (x, y, heading degrees)."""

    name: str
    key: str
    tolerance_m: float
    heading_tolerance_deg: float
    window: str
    target_key: str = ""
    target: Optional[tuple] = None
    reference_key: str = ""

    def target_pose(self, log: dict) -> tuple:
        if self.target is not None:
            return self.target[0], self.target[1], math.radians(self.target[2])
        return poses(log, self.target_key)[-1][1]

    def closest(self, log: dict, key: str, target: tuple) -> tuple:
        window = window_named(log, self.window)
        return min(pose_error(pose, target) for pose in values_in(poses(log, key), window.start_us, window.end_us))

    def grade(self, log: dict) -> CriterionResult:
        target = self.target_pose(log)
        distance, heading = self.closest(log, self.key, target)
        passed = distance <= self.tolerance_m and heading <= math.radians(self.heading_tolerance_deg)
        detail = (f"within {distance * CENTIMETERS_PER_METER:.1f} cm and {math.degrees(heading):.2f} deg of "
                  f"({target[0]:.2f}, {target[1]:.2f}, {math.degrees(target[2]):.0f} deg)")
        return CriterionResult(self.name, passed, detail + self.reference_detail(log, target))

    def reference_detail(self, log: dict, target: tuple) -> str:
        if not self.reference_key:
            return ""
        distance, _ = self.closest(log, self.reference_key, target)
        return f" ({self.reference_key} within {distance * CENTIMETERS_PER_METER:.1f} cm)"
