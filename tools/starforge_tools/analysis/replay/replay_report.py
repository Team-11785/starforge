from dataclasses import dataclass

from starforge_tools.analysis.replay.key_comparison import KeyComparison


@dataclass(frozen=True)
class ReplayReport:
    output_count: int
    comparisons: tuple
    motion: str

    @property
    def compared(self) -> int:
        return sum(comparison.compared for comparison in self.comparisons)

    @property
    def mismatches(self) -> list:
        return [comparison for comparison in self.comparisons if comparison.mismatched]

    @property
    def passed(self) -> bool:
        return self.compared > 0 and not self.mismatches

    def lines(self) -> list:
        if not self.output_count:
            return ["FAIL: no ReplayOutputs in the log - did replay run?"]
        lines = [mismatch_line(mismatch) for mismatch in self.mismatches]
        lines += [self.motion, f"{self.output_count} outputs, {self.compared} values compared, "
                               f"{len(self.mismatches)} outputs differ"]
        return lines + [self.verdict()]

    def verdict(self) -> str:
        if self.compared == 0:
            return "FAIL: nothing was compared"
        return "PASS: replay matches the original" if self.passed else "FAIL: replay differs"


def mismatch_line(comparison: KeyComparison) -> str:
    return f"MISMATCH {comparison.key}: {comparison.mismatched} of {comparison.compared} values differ"
