from abc import ABC, abstractmethod


class SourcePatcher(ABC):
    """Strategy: finds the numeric literal a tuned value name refers to in Java source."""

    @abstractmethod
    def handles(self, name):
        """Whether this patcher understands names of this shape."""

    @abstractmethod
    def matches(self, source_file, name):
        """Every ValueMatch for name in the file; more than one in total means ambiguous."""
