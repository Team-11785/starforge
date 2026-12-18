from abc import ABC, abstractmethod


class VoltageClamp(ABC):
    """Strategy: one limit the motor controller puts on the requested voltage."""

    @abstractmethod
    def clamp(self, volts, back_emf_volts, interval_index):
        """The voltage that reaches the motor during this log interval, given the model's
        back-EMF (kV·v) at the moment."""
