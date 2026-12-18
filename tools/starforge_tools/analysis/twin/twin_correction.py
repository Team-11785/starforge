from dataclasses import dataclass


@dataclass(frozen=True)
class TwinCorrection:
    """`starforge fit` on the same samples, and how the twin error changes with its gains.

    fitted_twin is None when the fitted gains cannot be rolled forward (kA ≤ 0), with the reason
    in note.
    """

    fit: object | None
    gain_deltas: dict
    fitted_twin: object | None
    note: str = ""

    def velocity_rms_improvement(self, model_twin):
        if self.fitted_twin is None or model_twin.metrics.velocity_rms == 0:
            return None
        return 1.0 - self.fitted_twin.metrics.velocity_rms / model_twin.metrics.velocity_rms

    def unphysical_gains(self):
        """Gains a fit should never return negative; a negative one means the data cannot
        separate them (one speed only, no reversals) or the model is missing an effect."""
        if self.fit is None:
            return []
        return [name for name, value in self.fit.gains.items() if name != "kG" and value < 0]

    def to_dict(self, model_twin):
        return {
            "fit": None if self.fit is None else self.fit.to_dict(),
            "gain_deltas": self.gain_deltas,
            "fitted_metrics": None if self.fitted_twin is None else self.fitted_twin.metrics.to_dict(),
            "velocity_rms_improvement": self.velocity_rms_improvement(model_twin),
            "unphysical_gains": self.unphysical_gains(),
            "note": self.note,
        }
