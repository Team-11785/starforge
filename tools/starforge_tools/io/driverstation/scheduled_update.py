from dataclasses import dataclass

from starforge_tools.io.driverstation.plan_step import PlanStep


@dataclass(frozen=True)
class ScheduledUpdate:
    """Send this step's state at offset_s after the plan starts."""

    offset_s: float
    step: PlanStep
