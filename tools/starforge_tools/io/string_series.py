from starforge_tools.io.missing_key_error import MissingKeyError

MICROSECONDS_PER_SECOND = 1e6
STRING_KIND = "string"


def string_records(log, name):
    """Returns [(timestamp_us, text)] for a string entry; raises MissingKeyError when absent."""
    if name not in log or log[name][0] != STRING_KIND:
        raise MissingKeyError(f"no string data for key '{name}'")
    return [(timestamp, payload.decode()) for timestamp, payload in log[name][1]]


def string_series(log, name):
    """Returns [(time_s, text)] for a string entry; raises MissingKeyError when absent."""
    return [(timestamp / MICROSECONDS_PER_SECOND, text) for timestamp, text in string_records(log, name)]


def last_text(log, name, default=None):
    """The last value of a string entry, or the default when there is none."""
    if name not in log or not log[name][1]:
        return default
    return log[name][1][-1][1].decode()
