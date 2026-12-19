from abc import ABC, abstractmethod


class RowFit(ABC):
    """Strategy: turns the shots of one distance bin into the speed and angle to use there."""

    method = ""

    @abstractmethod
    def usable(self, shots):
        """Whether these shots carry the data this fit needs."""

    @abstractmethod
    def speed_and_angle(self, distance, shots):
        """Returns (speed, angle), or None when the bin cannot give a row."""

    def hits(self, shots):
        return None
