from starforge_tools.analysis.simcheck.criterion import Criterion
from starforge_tools.analysis.simcheck.event_sampler import EventSampler
from starforge_tools.analysis.simcheck.extreme_sampler import ExtremeSampler
from starforge_tools.analysis.simcheck.pose_criterion import PoseCriterion
from starforge_tools.analysis.simcheck.value_bounds import ValueBounds
from starforge_tools.analysis.simcheck.value_criterion import ValueCriterion
from starforge_tools.analysis.simcheck.value_sampler import ValueSampler
from starforge_tools.analysis.simcheck.window_choice import AUTO_WINDOW
from starforge_tools.analysis.simcheck.window_end_sampler import WindowEndSampler

POSE_KIND = "pose"
VALUE_KIND = "value"
EVENT_SAMPLE = "event"
SIMPLE_SAMPLERS = {"end": WindowEndSampler, "min": ExtremeSampler.lowest, "max": ExtremeSampler.highest}


def parse_sampler(table: dict) -> ValueSampler:
    sample = table.get("sample", "end")
    if sample == EVENT_SAMPLE:
        return EventSampler(table["event_key"], table.get("event", "first_true"), table.get("event_index", 0))
    if sample not in SIMPLE_SAMPLERS:
        choices = ", ".join([*SIMPLE_SAMPLERS, EVENT_SAMPLE])
        raise ValueError(f"unknown sample {sample!r}; use one of {choices}")
    return SIMPLE_SAMPLERS[sample]()


def parse_bounds(table: dict) -> ValueBounds:
    return ValueBounds(table.get("expected"), table.get("tolerance", 0.0), table.get("at_least"), table.get("at_most"))


def parse_value_criterion(table: dict) -> ValueCriterion:
    return ValueCriterion(
        table["name"],
        table["key"],
        parse_sampler(table),
        parse_bounds(table),
        table.get("window", AUTO_WINDOW),
        table.get("index", 0),
        table.get("unit", ""),
    )


def parse_pose_criterion(table: dict) -> PoseCriterion:
    target = table.get("target")
    return PoseCriterion(
        table["name"],
        table["key"],
        table["tolerance_m"],
        table["heading_tolerance_deg"],
        table.get("window", AUTO_WINDOW),
        table.get("target_key", ""),
        tuple(target) if target else None,
        table.get("reference_key", ""),
    )


CRITERION_PARSERS = {POSE_KIND: parse_pose_criterion, VALUE_KIND: parse_value_criterion}


def parse_criterion(table: dict) -> Criterion:
    kind = table.get("kind", VALUE_KIND)
    if kind not in CRITERION_PARSERS:
        raise ValueError(f"unknown criterion kind {kind!r}; use one of {', '.join(CRITERION_PARSERS)}")
    return CRITERION_PARSERS[kind](table)
