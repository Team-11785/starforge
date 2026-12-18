"""Synthetic mechanisms with known answers, shared by the tests."""
import numpy as np

from starforge_tools.io.time_series import TimeSeries

SIMULATION_STEP_S = 0.0005
LOG_PERIOD_S = 0.02


def excitation_volts(times_s):
    return 8.0 * np.sin(2 * np.pi * 0.3 * times_s) + 2.5 * np.sin(2 * np.pi * 1.1 * times_s)


def simulate_mechanism(gains, gravity_of_angle, duration_s, volts_of_time=excitation_volts):
    """Euler-integrates V = kS·sign(v) + kV·v + kA·a + kG·g(θ) and samples it every log period.

    Returns (times, volts, position, velocity) at the log rate. Like an AdvantageKit input, the
    volts logged at a sample are the ones applied during the loop that just ended.
    """
    steps_per_sample = round(LOG_PERIOD_S / SIMULATION_STEP_S)
    sample_count = int(duration_s / LOG_PERIOD_S)
    position, velocity, applied_volts = 0.0, 0.0, 0.0
    log = []
    for sample in range(sample_count):
        time_s = sample * LOG_PERIOD_S
        log.append((time_s, applied_volts, position, velocity))
        volts = float(volts_of_time(np.array(time_s)))
        applied_volts = volts
        for _ in range(steps_per_sample):
            gravity = gains.get("kG", 0.0) * gravity_of_angle(position)
            driving = volts - gains["kS"] * np.sign(velocity) - gains["kV"] * velocity - gravity
            velocity += driving / gains["kA"] * SIMULATION_STEP_S
            position += velocity * SIMULATION_STEP_S
    return tuple(np.array(column) for column in zip(*log))


def series(times_s, values):
    return TimeSeries(np.asarray(times_s, float), np.asarray(values, float))


def first_order_step(time_constant_s, start, target, duration_s, period_s=LOG_PERIOD_S, step_time_s=0.5):
    times_s = np.arange(0.0, duration_s, period_s)
    elapsed_s = np.clip(times_s - step_time_s, 0.0, None)
    measurement = target + (start - target) * np.exp(-elapsed_s / time_constant_s)
    setpoint = np.where(times_s >= step_time_s, target, start)
    return times_s, setpoint, measurement


def underdamped_step(damping_ratio, natural_frequency, duration_s, period_s, step_time_s=0.1):
    times_s = np.arange(0.0, duration_s, period_s)
    elapsed_s = np.clip(times_s - step_time_s, 0.0, None)
    damped_frequency = natural_frequency * np.sqrt(1 - damping_ratio**2)
    decay = np.exp(-damping_ratio * natural_frequency * elapsed_s)
    phase_term = damping_ratio / np.sqrt(1 - damping_ratio**2) * np.sin(damped_frequency * elapsed_s)
    measurement = 1.0 - decay * (np.cos(damped_frequency * elapsed_s) + phase_term)
    setpoint = np.where(times_s >= step_time_s, 1.0, 0.0)
    return times_s, setpoint, measurement


def simulate_controlled_mechanism(gains, gravity_volts_of, controller, duration_s, max_volts=12.0):
    """Like simulate_mechanism, but closed loop: controller(time, position, velocity) gives the
    volts for each loop, and gravity_volts_of(position) the gravity load (so it can change with
    height, like a stage being picked up)."""
    steps_per_sample = round(LOG_PERIOD_S / SIMULATION_STEP_S)
    position, velocity, applied_volts = 0.0, 0.0, 0.0
    log = []
    for sample in range(int(duration_s / LOG_PERIOD_S)):
        time_s = sample * LOG_PERIOD_S
        log.append((time_s, applied_volts, position, velocity))
        applied_volts = float(np.clip(controller(time_s, position, velocity), -max_volts, max_volts))
        for _ in range(steps_per_sample):
            friction = gains["kS"] * np.sign(velocity)
            driving = applied_volts - friction - gains["kV"] * velocity - gravity_volts_of(position)
            velocity += driving / gains["kA"] * SIMULATION_STEP_S
            position += velocity * SIMULATION_STEP_S
    return tuple(np.array(column) for column in zip(*log))


def sweeping_target(low, high, period_s):
    """A smooth back-and-forth setpoint with a few holds, like an elevator or arm going between
    scoring positions."""
    middle, amplitude = (low + high) / 2, (high - low) / 2
    return lambda time_s: middle + amplitude * np.clip(1.4 * np.sin(2 * np.pi * time_s / period_s), -1.0, 1.0)


def position_controller(target_of_time, kp, kd, feedforward_of_position):
    def controller(time_s, position, velocity):
        error = target_of_time(time_s) - position
        return kp * error - kd * velocity + feedforward_of_position(position)

    return controller
