from abc import ABC, abstractmethod

from starforge_tools.analysis.simcheck.criterion_result import CriterionResult
from starforge_tools.io.missing_key_error import MissingKeyError


class Criterion(ABC):
    """Strategy: one pass/fail check on a sim log; subclasses carry a name."""


    def evaluate(self, log: dict) -> CriterionResult:
        try:
            return self.grade(log)
        except (MissingKeyError, ValueError) as error:
            return CriterionResult(self.name, False, str(error).strip("'\""))

    @abstractmethod
    def grade(self, log: dict) -> CriterionResult:
        """Grades the log; a missing key raises and fails the criterion."""
