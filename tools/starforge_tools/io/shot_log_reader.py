"""Reads the shots a robot logged with ShotRecorder (Aiming/Shot/*)."""
import bisect

from starforge_tools.io.logged_shot import LoggedShot
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.string_series import string_records
from starforge_tools.io.wpilog_reader import numeric_series, read_wpilog

SHOT_PREFIXES = ("RealOutputs/Aiming/Shot/", "ReplayOutputs/Aiming/Shot/")
NUMBER = "Number"
DISTANCE = "DistanceMeters"
FLYWHEEL = "FlywheelRadPerSec"
HOOD = "HoodRadians"
ROBOT_SPEED = "RobotSpeedMetersPerSec"
OUTCOME_NUMBER = "OutcomeNumber"
OUTCOME = "Outcome"
HIT = "HIT"


def value_at(series, time_us):
    """The value a logged signal held at a time: AdvantageKit writes only changes."""
    index = bisect.bisect_right(series, time_us, key=lambda pair: pair[0]) - 1
    return series[index][1] if index >= 0 else None


def outcome_texts(log, prefix):
    try:
        return string_records(log, prefix + OUTCOME)
    except MissingKeyError:
        return []


def hits_by_number(log, prefix):
    """{shot number: whether it scored}; a shot marked twice keeps the last mark."""
    numbers = numeric_series(log, prefix + OUTCOME_NUMBER)
    texts = outcome_texts(log, prefix)
    change_times = sorted({time_us for time_us, _ in numbers} | {time_us for time_us, _ in texts})
    hits = {}
    for time_us in change_times:
        number = value_at(numbers, time_us)
        text = value_at(texts, time_us)
        if number and text:
            hits[int(number)] = text == HIT
    return hits


def shot_prefix_of(log, path):
    for prefix in SHOT_PREFIXES:
        if prefix + NUMBER in log:
            return prefix
    raise MissingKeyError(f"{path}: no shots logged (Aiming/Shot/Number); see ShotRecorder")


def shots_in(log, prefix):
    signals = {name: numeric_series(log, prefix + name) for name in (DISTANCE, FLYWHEEL, HOOD, ROBOT_SPEED)}
    hits = hits_by_number(log, prefix)
    return [
        LoggedShot(
            distance=value_at(signals[DISTANCE], time_us),
            speed=value_at(signals[FLYWHEEL], time_us),
            angle=value_at(signals[HOOD], time_us),
            hit=hits.get(int(number)),
            robot_speed=value_at(signals[ROBOT_SPEED], time_us),
        )
        for time_us, number in numeric_series(log, prefix + NUMBER)
        if number
    ]


def read_shots_from_log(path):
    log = read_wpilog(path)
    return shots_in(log, shot_prefix_of(log, path))
