from starforge_tools.analysis.twin.twin_signals import TwinSignals
from starforge_tools.io.log_series import load_optional_series, load_series


def load_twin_signals(log, spec, enabled=None, battery_key=None):
    """Reads one mechanism's keys; raises MissingKeyError (with suggestions) when one is absent."""
    return TwinSignals(
        voltage=load_series(log, spec.voltage_key),
        velocity=load_series(log, spec.velocity_key),
        position=load_optional_series(log, spec.position_key),
        enabled=enabled,
        battery=load_optional_series(log, battery_key),
    )
