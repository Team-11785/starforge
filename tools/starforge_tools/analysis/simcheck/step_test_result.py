from dataclasses import dataclass


@dataclass(frozen=True)
class StepTestResult:
    mechanism: str
    found: bool
    passed: bool = False
    reach_s: float = 0.0
    settle_s: float = 0.0
    overshoot: float = 0.0

    @property
    def line(self) -> str:
        if not self.found:
            return f"FAIL {self.mechanism}: no step test in the log"
        verdict = "PASS" if self.passed else "FAIL"
        return (f"{verdict} {self.mechanism}: reach {self.reach_s:.3f} s, settle {self.settle_s:.3f} s, "
                f"overshoot {self.overshoot:.5f}")
