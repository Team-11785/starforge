from starforge_tools.analysis.simcheck.log_values import first_timestamp, last_timestamp, number_series
from starforge_tools.analysis.simcheck.log_window import LogWindow
from starforge_tools.io.string_series import string_records

ENABLED_KEY = "DriverStation/Enabled"
ROBOT_MODE_KEY = "DriverStation/RobotMode"
AUTONOMOUS_MODE = "AUTONOMOUS"


def flag_changes(log: dict) -> list:
    """(timestamp, key, flag) of both conditions of an auto, in time order."""
    changes = [(t, ENABLED_KEY, bool(value)) for t, value in number_series(log, ENABLED_KEY)]
    changes += [(t, ROBOT_MODE_KEY, mode == AUTONOMOUS_MODE) for t, mode in string_records(log, ROBOT_MODE_KEY)]
    return sorted(changes)


def auto_stretches(log: dict) -> list:
    """(start, end) of every stretch enabled in autonomous. AdvantageKit logs a value only when it
    changes, so both are replayed as step functions; a run still going ends with the log."""
    state = {ENABLED_KEY: False, ROBOT_MODE_KEY: False}
    stretches, start = [], None
    for timestamp, key, value in flag_changes(log):
        state[key] = value
        running = state[ENABLED_KEY] and state[ROBOT_MODE_KEY]
        if running and start is None:
            start = timestamp
        if not running and start is not None:
            stretches.append((start, timestamp))
            start = None
    if start is not None:
        stretches.append((start, last_timestamp(log)))
    return stretches


def longest_auto_window(log: dict) -> LogWindow:
    """The longest autonomous run. A disabled loop restarts the auto, so the
    longest run is the one graded and the others count as restarts."""
    stretches = auto_stretches(log)
    if not stretches:
        raise ValueError("the robot never ran autonomous")
    start, end = max(stretches, key=stretch_length)
    return LogWindow(start, end, len(stretches) - 1)


def stretch_length(stretch: tuple) -> int:
    return stretch[1] - stretch[0]


def whole_log_window(log: dict) -> LogWindow:
    return LogWindow(first_timestamp(log), last_timestamp(log))
