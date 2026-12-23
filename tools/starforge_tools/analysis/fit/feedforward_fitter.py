import numpy as np

from starforge_tools.analysis.fit.feedforward_fit_result import FeedforwardFitResult
from starforge_tools.analysis.fit.fit_error import FitError
from starforge_tools.analysis.fit.fit_intervals import ONE_LOOP

EXACT_MOTION = "none (position and velocity)"
STATIC_GAIN = "kS"
VELOCITY_GAIN = "kV"
ACCELERATION_GAIN = "kA"
GRAVITY_GAIN = "kG"


def rejection_text(rejections):
    return ", ".join(f"{count} {reason}" for reason, count in rejections.items() if count) or "none"


def design_matrix(samples, gravity):
    """Columns of V = kS·sign(v) + kV·v + kA·a (+ kG·g), with the gain name of each column."""
    columns = [np.sign(samples.velocity), samples.velocity, samples.acceleration]
    names = [STATIC_GAIN, VELOCITY_GAIN, ACCELERATION_GAIN]
    gravity_column = gravity.column(samples.angle_rad, samples.count)
    if gravity_column is not None:
        columns.append(gravity_column)
        names.append(GRAVITY_GAIN)
    return np.column_stack(columns), names


def r_squared_of(voltage, residuals):
    total = float(np.sum((voltage - voltage.mean()) ** 2))
    return 1.0 - float(np.sum(residuals**2)) / total if total > 0 else 0.0


def standard_errors_of(matrix, residuals, loops_shared):
    """Ordinary least-squares standard errors: sqrt(diag(σ²·(XᵀX)⁻¹)), with σ² raised because samples
    that span the same loops do not count as separate evidence."""
    degrees_of_freedom = matrix.shape[0] - matrix.shape[1]
    noise_variance = loops_shared * float(np.sum(residuals**2)) / degrees_of_freedom
    covariance = noise_variance * np.linalg.pinv(matrix.T @ matrix)
    return np.sqrt(np.clip(np.diag(covariance), 0.0, None))


def fit_feedforward(samples, settings):
    matrix, names = design_matrix(samples, settings.gravity)
    if samples.count <= matrix.shape[1]:
        raise FitError(f"only {samples.count} usable samples for {matrix.shape[1]} gains;"
                       f" dropped {rejection_text(samples.rejections)}")
    gains, *_ = np.linalg.lstsq(matrix, samples.voltage, rcond=None)
    residuals = samples.voltage - matrix @ gains
    return FeedforwardFitResult(
        gains=dict(zip(names, map(float, gains))),
        standard_errors=dict(zip(names, map(float, standard_errors_of(matrix, residuals, samples.loops_shared)))),
        r_squared=r_squared_of(samples.voltage, residuals),
        residual_rms_volts=float(np.sqrt(np.mean(residuals**2))),
        residual_max_abs_volts=float(np.max(np.abs(residuals))),
        sample_count=samples.count,
        rejections=samples.rejections,
        min_velocity=samples.min_velocity,
        gravity=settings.gravity.name,
        derivative=settings.derivative.name if samples.loops_shared == ONE_LOOP else EXACT_MOTION,
        voltage_sample=settings.voltage_sample,
    )
