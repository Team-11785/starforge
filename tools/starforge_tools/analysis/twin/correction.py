from starforge_tools.analysis.fit.feedforward_fitter import fit_feedforward
from starforge_tools.analysis.fit.fit_error import FitError
from starforge_tools.analysis.fit.fit_settings import FitSettings
from starforge_tools.analysis.fit.fit_signals import FitSignals
from starforge_tools.analysis.fit.sample_preparation import prepare_fit_samples
from starforge_tools.analysis.time_window import TimeWindow
from starforge_tools.analysis.tracking.enabled_segments import enabled_segments
from starforge_tools.analysis.twin.twin_check import check_twin
from starforge_tools.analysis.twin.twin_correction import TwinCorrection


def counted_time_windows(trace):
    """The trace's counted stretches (enabled, inside --window) as time windows for the fit."""
    return tuple(
        TimeWindow(float(trace.times_s[first]), float(trace.times_s[stop]))
        for first, stop in enabled_segments(trace.interval_counted, trace.interval_count)
    )


def fit_settings_for(model, trace, settings):
    return FitSettings(
        gravity=model.gravity,
        windows=counted_time_windows(trace),
        period_s=trace.period_s,
        voltage_sample=settings.voltage_sample,
    )


def fit_signals_for(model, signals):
    angle = signals.position if model.gravity.needs_angle else None
    return FitSignals(voltage=signals.voltage, velocity=signals.velocity, position=signals.position, angle=angle)


def gain_delta(model_value, fitted_value):
    ratio = fitted_value / model_value if model_value else None
    return {"model": model_value, "fitted": fitted_value, "delta": fitted_value - model_value, "ratio": ratio}


def gain_deltas(model, fitted_gains):
    model_gains = model.gains()
    return {name: gain_delta(model_gains[name], value) for name, value in fitted_gains.items()}


def fitted_twin(model, fitted_gains, trace, settings):
    try:
        return check_twin(model.with_gains(fitted_gains), trace, settings), ""
    except ValueError as error:
        return None, f"fitted gains not rolled out: {error}"


def suggest_correction(model, signals, trace, settings):
    """Fits kS/kV/kA(/kG) on exactly the samples the twin used and reruns the twin with them."""
    fit_settings = fit_settings_for(model, trace, settings)
    try:
        fit = fit_feedforward(prepare_fit_samples(fit_signals_for(model, signals), fit_settings), fit_settings)
    except FitError as error:
        return TwinCorrection(fit=None, gain_deltas={}, fitted_twin=None, note=f"fit failed: {error}")
    twin, note = fitted_twin(model, fit.gains, trace, settings)
    return TwinCorrection(fit=fit, gain_deltas=gain_deltas(model, fit.gains), fitted_twin=twin, note=note)
