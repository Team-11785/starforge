import math

import numpy as np

from starforge_tools.analysis.tracking.enabled_segments import enabled_segments
from starforge_tools.analysis.twin.rollout_window import RolloutWindow

STABLE_STEP_FRACTION_OF_TIME_CONSTANT = 0.5
MIN_HORIZON_SAMPLES = 1


def horizon_spans(trace, horizon_s):
    """(start, end) sample pairs: each run of counted intervals cut into horizon-long pieces."""
    horizon_samples = max(MIN_HORIZON_SAMPLES, round(horizon_s / trace.period_s))
    spans = []
    for first, stop in enabled_segments(trace.interval_counted, trace.interval_count):
        spans.extend((start, min(start + horizon_samples, stop)) for start in range(first, stop, horizon_samples))
    return spans


def substeps_per_interval(model, period_s, min_substeps):
    """Enough substeps to keep fixed-step integration stable for the model's time constant."""
    longest_stable_step_s = STABLE_STEP_FRACTION_OF_TIME_CONSTANT * model.time_constant_s()
    return max(min_substeps, math.ceil(period_s / longest_stable_step_s))


def substep(model, integrator, state, volts, interval_index, step_s):
    applied = model.limited_volts(volts, state[1], interval_index)
    next_state = integrator.step(lambda current: model.state_derivative(current, applied), state, step_s)
    if model.sticks(state[1], next_state[1], applied, state[0]):
        return next_state[0], 0.0
    return next_state


def advance_interval(model, integrator, state, volts, interval_index, step_s, substeps):
    for _ in range(substeps):
        state = substep(model, integrator, state, volts, interval_index, step_s)
    return state


def measured_state(trace, sample):
    position = 0.0 if trace.positions is None else float(trace.positions[sample])
    return position, float(trace.velocities[sample])


def roll_window(model, trace, span, settings, substeps):
    start, end = span
    step_s = trace.period_s / substeps
    state = measured_state(trace, start)
    states = [state]
    for interval in range(start, end):
        state = advance_interval(model, settings.integrator, state, float(trace.interval_volts[interval]),
                                 interval, step_s, substeps)
        states.append(state)
    positions, velocities = np.array(states).T
    if not np.all(np.isfinite(velocities)):
        raise ValueError(f"the model diverged at {trace.times_s[start]:.2f}s; try more --substeps")
    return RolloutWindow(start, end, positions, velocities)


def roll_out(model, trace, settings):
    """Predicts the mechanism from the logged voltage alone, restarting from the measured state
    at the start of every horizon."""
    substeps = substeps_per_interval(model, trace.period_s, settings.min_substeps)
    return [roll_window(model, trace, span, settings, substeps) for span in horizon_spans(trace, settings.horizon_s)]
