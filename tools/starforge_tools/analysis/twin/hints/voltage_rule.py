from starforge_tools.analysis.twin.hints.hint_rule import HintRule

HIGH_VOLTAGE_HINT = ("error at high voltage → kV, or a current limit/battery sag the sim does not model "
                     "(give stator_limit_amps in the params, or --battery-key)")
LOW_VOLTAGE_HINT = "error at low voltage → kS (friction) wrong"


class VoltageRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "voltage" and stat.label in ("high voltage", "low voltage")

    def text(self, stat, gravity_name):
        return HIGH_VOLTAGE_HINT if stat.label == "high voltage" else LOW_VOLTAGE_HINT
