from dataclasses import replace

from starforge_tools.analysis.twin.hints.acceleration_rule import AccelerationRule
from starforge_tools.analysis.twin.hints.angle_rule import AngleRule
from starforge_tools.analysis.twin.hints.cruise_rule import CruiseRule
from starforge_tools.analysis.twin.hints.direction_rule import DirectionRule
from starforge_tools.analysis.twin.hints.high_speed_rule import HighSpeedRule
from starforge_tools.analysis.twin.hints.low_speed_rule import LowSpeedRule
from starforge_tools.analysis.twin.hints.overall_rule import OverallRule
from starforge_tools.analysis.twin.hints.position_rule import PositionRule
from starforge_tools.analysis.twin.hints.reversal_rule import ReversalRule
from starforge_tools.analysis.twin.hints.stall_rule import StallRule
from starforge_tools.analysis.twin.hints.voltage_rule import VoltageRule

FALLBACK_HINT = "mismatch concentrated here; compare the model with the fitted gains"


def default_hint_rules():
    return (OverallRule(), StallRule(), HighSpeedRule(), LowSpeedRule(), ReversalRule(), AccelerationRule(), CruiseRule(), PositionRule(),
            AngleRule(), DirectionRule(), VoltageRule())


def hint_for(stat, gravity_name, rules):
    rule = next((rule for rule in rules if rule.matches(stat, gravity_name)), None)
    return FALLBACK_HINT if rule is None else rule.text(stat, gravity_name)


def hinted(stat, gravity_name, rules):
    """A significant region gets a hint; any other keeps an empty one."""
    return replace(stat, hint=hint_for(stat, gravity_name, rules)) if stat.significant else stat


def with_hints(stats, gravity_name, rules):
    return [hinted(stat, gravity_name, rules) for stat in stats]
