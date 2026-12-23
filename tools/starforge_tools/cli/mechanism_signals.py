"""Finds a Starforge mechanism's signals and voltage test in a log from its name alone."""
from dataclasses import dataclass

from starforge_tools.analysis.time_window import TimeWindow
from starforge_tools.io.missing_key_error import MissingKeyError
from starforge_tools.io.string_series import string_series

OUTPUT_PREFIXES = ("RealOutputs/", "ReplayOutputs/")
PASS_KEY = "/VoltageTest/Pass"
NOT_RUNNING = "None"
VOLTAGE_SUFFIX = "/AppliedVolts"
VELOCITY_SUFFIXES = ("/VelocityMetersPerSecond", "/VelocityRadiansPerSecond")
POSITION_SUFFIXES = ("/PositionMeters", "/PositionRadians")


@dataclass(frozen=True)
class MechanismSignals:
    """The log keys of one mechanism; position is None for one that only spins."""

    voltage: str
    velocity: str
    position: str | None
    windows: tuple


def first_present(log, name, suffixes):
    return next((name + suffix for suffix in suffixes if name + suffix in log), None)


def voltage_test_windows(log, name):
    """When a voltage pass was pushing the mechanism; raises MissingKeyError when none ever did."""
    key = next((prefix + name + PASS_KEY for prefix in OUTPUT_PREFIXES if prefix + name + PASS_KEY in log), None)
    if key is None:
        raise MissingKeyError(f"no voltage test for '{name}' in this log; run MechanismVoltageTest, "
                              "or choose the data with --window")
    records = string_series(log, key)
    ends = [time_s for time_s, _ in records[1:]] + [float("inf")]
    return tuple(TimeWindow(start_s, end_s) for (start_s, text), end_s in zip(records, ends) if text != NOT_RUNNING)


def mechanism_signals(log, name, windows=()):
    """The keys of a mechanism, with its voltage test as the windows unless some are given."""
    velocity = first_present(log, name, VELOCITY_SUFFIXES)
    if velocity is None or name + VOLTAGE_SUFFIX not in log:
        raise MissingKeyError(f"no mechanism called '{name}' in this log")
    position = first_present(log, name, POSITION_SUFFIXES)
    return MechanismSignals(name + VOLTAGE_SUFFIX, velocity, position, windows or voltage_test_windows(log, name))
