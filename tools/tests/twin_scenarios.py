"""Synthetic mechanisms for the twin tests: a "real" plant simulated with one set of gains,
checked against a model with another."""
import math

from starforge_tools.analysis.gravity.gravity_catalog import gravity_model_named
from starforge_tools.analysis.twin.correction import suggest_correction
from starforge_tools.analysis.twin.mechanism_model import MechanismModel
from starforge_tools.analysis.twin.trace_building import build_trace
from starforge_tools.analysis.twin.twin_check import check_twin
from starforge_tools.analysis.twin.twin_settings import TwinSettings
from starforge_tools.analysis.twin.twin_signals import TwinSignals
from tests.synthetic_signals import (
    position_controller,
    series,
    simulate_controlled_mechanism,
    simulate_mechanism,
    sweeping_target,
)

ROLLER_GAINS = {"kS": 0.3, "kV": 1.2, "kA": 0.15}
ELEVATOR_GAINS = {"kS": 0.3, "kV": 8.0, "kA": 0.4, "kG": 0.8}
ARM_GAINS = {"kS": 0.2, "kV": 2.0, "kA": 0.1, "kG": 0.6}
DURATION_S = 40.0
ELEVATOR_KP, ELEVATOR_KD = 40.0, 1.0
ARM_KP, ARM_KD = 12.0, 0.4


def model_from(gains, gravity="none"):
    return MechanismModel(gains["kS"], gains["kV"], gains["kA"], gains.get("kG", 0.0), gravity_model_named(gravity))


def signals_from(logged):
    times_s, volts, position, velocity = logged
    return TwinSignals(series(times_s, volts), series(times_s, velocity), series(times_s, position))


def roller_log(real_gains):
    return signals_from(simulate_mechanism(real_gains, lambda position: 0.0, DURATION_S))


def elevator_log(gravity_volts_of_height):
    target = sweeping_target(0.05, 1.2, 4.0)
    controller = position_controller(target, ELEVATOR_KP, ELEVATOR_KD, lambda height: ELEVATOR_GAINS["kG"])
    return signals_from(simulate_controlled_mechanism(ELEVATOR_GAINS, gravity_volts_of_height, controller, DURATION_S))


def arm_log(real_kg):
    target = sweeping_target(-0.4, 1.5, 3.0)
    controller = position_controller(target, ARM_KP, ARM_KD, lambda angle: ARM_GAINS["kG"] * math.cos(angle))
    gravity = lambda angle: real_kg * math.cos(angle)
    return signals_from(simulate_controlled_mechanism(ARM_GAINS, gravity, controller, DURATION_S))


def twin_of(signals, model, settings=None):
    settings = settings or TwinSettings()
    trace = build_trace(signals, settings)
    return check_twin(model, trace, settings), suggest_correction(model, signals, trace, settings)
