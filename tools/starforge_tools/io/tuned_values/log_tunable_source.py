from starforge_tools.io.tuned_values.tuned_value_source import TunedValueSource
from starforge_tools.io.wpilog_reader import numeric_series, read_wpilog
from starforge_tools.source.tuned_value import TunedValue
from starforge_tools.source.tuned_value_naming import constant_name_of

DEFAULT_TUNABLE_PREFIX = "TunableInputs/Tuning/"
KEY_SEPARATOR = "/"


def last_value(log, key):
    series = numeric_series(log, key)
    return series[-1][1] if series else None


class LogTunableSource(TunedValueSource):
    """Final values of dashboard tunables (AdvantageKit LoggedNetworkNumber) in a log.

    `TunableInputs/Tuning/Steer/KP` becomes the constant name `KP` with the full key as origin,
    so a rename can target either.
    """

    def __init__(self, log_path, prefix=DEFAULT_TUNABLE_PREFIX):
        self.log_path = log_path
        self.prefix = prefix

    def load(self):
        log = read_wpilog(self.log_path)
        keys = sorted(key for key in log if key.startswith(self.prefix))
        values = ((key, last_value(log, key)) for key in keys)
        return [
            TunedValue(constant_name_of(key.rsplit(KEY_SEPARATOR, 1)[-1]), value, key)
            for key, value in values
            if value is not None
        ]
