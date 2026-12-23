import os

from starforge_tools.io.string_series import last_text
from starforge_tools.io.wpilog_reader import numeric_series

EVENT_KEY = "DriverStation/EventName"
MATCH_TYPE_KEY = "DriverStation/MatchType"
MATCH_NUMBER_KEY = "DriverStation/MatchNumber"
MATCH_TYPE_LETTERS = {1: "P", 2: "Q", 3: "E"}


def last_number(log, name):
    samples = numeric_series(log, name)
    return int(samples[-1][1]) if samples else 0


def match_label(log, path):
    """`Q12` with the event before it when known; the file name for a log without a match."""
    letter = MATCH_TYPE_LETTERS.get(last_number(log, MATCH_TYPE_KEY))
    if letter is None:
        return os.path.basename(path)
    event = last_text(log, EVENT_KEY, "")
    return f"{event} {letter}{last_number(log, MATCH_NUMBER_KEY)}".strip()
