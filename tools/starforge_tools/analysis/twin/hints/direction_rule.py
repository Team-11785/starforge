from starforge_tools.analysis.twin.hints.hint_rule import HintRule

GRAVITY_HINT = "sim off in one direction only → kG wrong (gravity helps one way and fights the other)"
FREE_HINT = "sim off in one direction only → direction-dependent friction, or a sign/offset in the applied volts"


class DirectionRule(HintRule):
    def matches(self, stat, gravity_name):
        return stat.binning == "direction"

    def text(self, stat, gravity_name):
        return FREE_HINT if gravity_name == "none" else GRAVITY_HINT
