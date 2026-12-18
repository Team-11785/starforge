from abc import ABC, abstractmethod


class TableRenderer(ABC):
    """Strategy: how a table of already-formatted cells is drawn."""

    @abstractmethod
    def render(self, headers, rows):
        """Returns the table as one string."""
