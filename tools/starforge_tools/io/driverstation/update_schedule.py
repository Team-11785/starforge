from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.scheduled_update import ScheduledUpdate

DEFAULT_UPDATE_PERIOD_S = 0.01
"""Twice the real Driver Station's rate, on a fixed schedule: a sleep-then-send loop drifts late on a
busy machine, so its steps would run long."""
SCHEDULE_EPSILON_S = 1e-9


def step_end_times(plan: DsPlan) -> list:
    ends, elapsed = [], 0.0
    for step in plan.steps:
        elapsed += step.seconds
        ends.append(elapsed)
    return ends


def update_schedule(plan: DsPlan, period_s: float = DEFAULT_UPDATE_PERIOD_S) -> list:
    """Every update of the plan at offsets k * period_s, so lateness never accumulates."""
    ends = step_end_times(plan)
    schedule, step_index, index = [], 0, 0
    while index * period_s < plan.total_seconds - SCHEDULE_EPSILON_S:
        offset_s = index * period_s
        while offset_s >= ends[step_index] - SCHEDULE_EPSILON_S:
            step_index += 1
        schedule.append(ScheduledUpdate(offset_s, plan.steps[step_index]))
        index += 1
    return schedule
