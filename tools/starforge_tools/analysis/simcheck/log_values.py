from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.wpilog_reader import numeric_series


def number_series(log: dict, key: str, index: int = 0) -> list:
    """[(timestamp_us, number)] of one key; numbers, booleans, arrays and all-double structs."""
    series = numeric_series(log, key, index)
    if not series:
        raise MissingKeyError(f"{key} is not in the log")
    return series


def value_at(series: list, timestamp_us: int) -> float:
    """The last value logged at or before the timestamp (AdvantageKit logs only changes)."""
    earlier = [value for t, value in series if t <= timestamp_us]
    return earlier[-1] if earlier else series[0][1]


def values_in(series: list, start_us: int, end_us: int) -> list:
    """Values inside the window, plus the one already in effect when it opened."""
    inside = [value for t, value in series if start_us < t <= end_us]
    return [value_at(series, start_us)] + inside


def last_timestamp(log: dict) -> int:
    return max(records[-1][0] for _, records in log.values() if records)


def first_timestamp(log: dict) -> int:
    return min(records[0][0] for _, records in log.values() if records)
