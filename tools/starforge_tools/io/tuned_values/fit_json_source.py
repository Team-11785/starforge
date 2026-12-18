import json

from starforge_tools.io.tuned_values.tuned_value_source import TunedValueSource
from starforge_tools.source.tuned_value import TunedValue

GAINS_FIELD = "gains"


class FitJsonSource(TunedValueSource):
    """The `gains` object of a `starforge fit --json` file: kS, kV, kA and maybe kG."""

    def __init__(self, path):
        self.path = path

    def load(self):
        with open(self.path) as json_file:
            gains = json.load(json_file)[GAINS_FIELD]
        return [TunedValue(name, float(value), f"{self.path}:{name}") for name, value in gains.items()]
