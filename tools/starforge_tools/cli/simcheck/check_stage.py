from dataclasses import dataclass


@dataclass(frozen=True)
class CheckStage:
    """One sim run in a sim check: play a plan, grade its log, and optionally replay it."""

    name: str
    plan: str
    step_tests: tuple = ()
    criteria: tuple = ()
    replay: bool = False
