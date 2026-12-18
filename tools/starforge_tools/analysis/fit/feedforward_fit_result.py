from dataclasses import asdict, dataclass


@dataclass(frozen=True)
class FeedforwardFitResult:
    """Fitted gains with their standard errors and how well the model explains the voltage."""

    gains: dict
    standard_errors: dict
    r_squared: float
    residual_rms_volts: float
    residual_max_abs_volts: float
    sample_count: int
    rejections: dict
    min_velocity: float
    gravity: str
    derivative: str
    voltage_sample: str

    def to_dict(self):
        return asdict(self)
