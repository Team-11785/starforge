import re

from starforge_tools.io.key_summary import KeySummary
from starforge_tools.io.wpilog_reader import decode_numbers

MICROSECONDS_PER_SECOND = 1e6


def compile_pattern(pattern):
    try:
        return re.compile(pattern or "", re.IGNORECASE)
    except re.error as error:
        raise ValueError(f"bad --grep pattern '{pattern}': {error}") from error


def numeric_records(kind, records):
    return [(timestamp, numbers) for timestamp, payload in records if (numbers := decode_numbers(kind, payload))]


def summary_of(name, kind, records):
    """The summary of one entry, or None when it has no numeric samples."""
    numeric = numeric_records(kind, records)
    if not numeric:
        return None
    times_s = [timestamp / MICROSECONDS_PER_SECOND for timestamp, _ in numeric]
    return KeySummary(name, len(numeric), min(times_s), max(times_s), len(numeric[0][1]))


def summarize_numeric_keys(log, pattern=None):
    """Numeric keys of a parsed log whose name matches the regular expression, sorted by name."""
    matcher = compile_pattern(pattern)
    summaries = (summary_of(name, *log[name]) for name in sorted(log) if matcher.search(name))
    return [summary for summary in summaries if summary is not None]
