from starforge_tools.io.tuned_values.tuned_value_source import TunedValueSource
from starforge_tools.source.tuned_value import TunedValue


def parse_assignment(text):
    name, separator, value = text.partition("=")
    if not separator or not name.strip():
        raise ValueError(f"expected NAME=VALUE, got '{text}'")
    return TunedValue(name.strip(), float(value), "command line")


class KeyValueSource(TunedValueSource):
    """`NAME=VALUE` pairs typed on the command line."""

    def __init__(self, assignments):
        self.assignments = assignments

    def load(self):
        return [parse_assignment(text) for text in self.assignments]
