from difflib import get_close_matches

import numpy as np

from starforge_tools.io.key_selector import KeySelector
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.time_series import TimeSeries
from starforge_tools.io.wpilog_reader import numeric_series

MICROSECONDS_PER_SECOND = 1e6
SUGGESTION_COUNT = 3


def missing_key_message(log, selector):
    suggestions = get_close_matches(selector.name, list(log), n=SUGGESTION_COUNT)
    hint = f" (did you mean {', '.join(suggestions)}?)" if suggestions else ""
    return f"no numeric data for key '{selector.name}' index {selector.index}{hint}"


def load_series(log, key_text):
    """Reads one numeric signal from a parsed log; raises MissingKeyError when absent."""
    selector = KeySelector.parse(key_text)
    pairs = numeric_series(log, selector.name, selector.index)
    if not pairs:
        raise MissingKeyError(missing_key_message(log, selector))
    times_us, values = zip(*pairs)
    return TimeSeries(np.asarray(times_us) / MICROSECONDS_PER_SECOND, np.asarray(values, float))


def load_optional_series(log, key_text):
    return None if key_text is None else load_series(log, key_text)


def keys_with_prefix(log, prefix):
    return sorted(name for name in log if name.startswith(prefix))
