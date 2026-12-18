from dataclasses import dataclass


@dataclass(frozen=True)
class CriterionResult:
    name: str
    passed: bool
    detail: str

    @property
    def line(self) -> str:
        return f"{'PASS' if self.passed else 'FAIL'} {self.name}: {self.detail}"
