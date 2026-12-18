import os

from starforge_tools.analysis.tracking.differences.wrapped_angle_difference import WrappedAngleDifference

PLOT_DPI = 110
FIGURE_SIZE_IN = (11, 6)
MEASURED_STYLE = {"color": "black", "linewidth": 1.0, "label": "measured"}
PREDICTED_STYLE = {"color": "tab:orange", "linewidth": 1.0, "label": "twin prediction"}
FITTED_STYLE = {"color": "tab:green", "linewidth": 0.8, "linestyle": "--", "label": "with fitted gains"}


def pyplot_or_none():
    try:
        import matplotlib

        matplotlib.use("Agg")
        from matplotlib import pyplot
    except ImportError:
        return None
    return pyplot


def plot_windows(axis, trace, windows, values_of, style):
    for index, window in enumerate(windows):
        label = style["label"] if index == 0 else None
        axis.plot(trace.times_s[window.start : window.end + 1], values_of(window), **{**style, "label": label})


def displayed_positions(twin):
    """Predicted positions wrapped like the measured ones, so a steer crossing ±π lines up."""
    if twin.wrapped:
        return lambda window: WrappedAngleDifference().difference(window.positions, 0.0)
    return lambda window: window.positions


def plot_twin(pyplot, twin, path):
    trace = twin.trace
    figure, (position_axis, velocity_axis) = pyplot.subplots(2, 1, sharex=True, figsize=FIGURE_SIZE_IN)
    velocity_axis.plot(trace.times_s, trace.velocities, **MEASURED_STYLE)
    plot_windows(velocity_axis, trace, twin.result.rollout, lambda window: window.velocities, PREDICTED_STYLE)
    if trace.positions is not None:
        position_axis.plot(trace.times_s, trace.positions, **MEASURED_STYLE)
        plot_windows(position_axis, trace, twin.result.rollout, displayed_positions(twin), PREDICTED_STYLE)
    if twin.correction is not None and twin.correction.fitted_twin is not None:
        plot_windows(velocity_axis, trace, twin.correction.fitted_twin.rollout, lambda window: window.velocities,
                     FITTED_STYLE)
    position_axis.set_ylabel("position")
    velocity_axis.set_ylabel("velocity")
    velocity_axis.set_xlabel("time (s)")
    position_axis.set_title(f"{twin.name}: measured vs twin")
    velocity_axis.legend(loc="upper right")
    figure.tight_layout()
    figure.savefig(path, dpi=PLOT_DPI)
    pyplot.close(figure)


def write_plots(directory, twins):
    """One PNG per mechanism; returns the paths, or None when matplotlib is not installed."""
    pyplot = pyplot_or_none()
    if pyplot is None:
        return None
    os.makedirs(directory, exist_ok=True)
    paths = [os.path.join(directory, f"twin_{twin.name}.png") for twin in twins]
    for twin, path in zip(twins, paths):
        plot_twin(pyplot, twin, path)
    return paths
