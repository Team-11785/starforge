from abc import ABC, abstractmethod


class TunedValueSource(ABC):
    """Strategy: where saveback gets its values from."""

    @abstractmethod
    def load(self):
        """Returns a list of TunedValue."""
