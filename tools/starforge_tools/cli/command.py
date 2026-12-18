from abc import ABC, abstractmethod


class Command(ABC):
    """Strategy: one `starforge` subcommand."""

    name = ""
    help = ""

    @abstractmethod
    def configure(self, parser):
        """Adds this command's arguments to its argparse subparser."""

    @abstractmethod
    def run(self, args):
        """Runs with parsed arguments and returns the process exit code."""
