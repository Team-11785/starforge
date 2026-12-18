from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.scheduled_packet import ScheduledPacket

DEFAULT_PACKET_PERIOD_S = 0.01
"""Twice the real Driver Station's rate, on a fixed schedule. A sleep-then-send loop drifts late on a
busy machine, and one late packet disables the robot for a loop, which restarts the auto."""
SCHEDULE_EPSILON_S = 1e-9


def step_end_times(plan: DsPlan) -> list:
    ends, elapsed = [], 0.0
    for step in plan.steps:
        elapsed += step.seconds
        ends.append(elapsed)
    return ends


def packet_schedule(plan: DsPlan, period_s: float = DEFAULT_PACKET_PERIOD_S) -> list:
    """Every packet of the plan at offsets k * period_s, so lateness never accumulates."""
    ends = step_end_times(plan)
    schedule, step_index, index = [], 0, 0
    while index * period_s < plan.total_seconds - SCHEDULE_EPSILON_S:
        offset_s = index * period_s
        while offset_s >= ends[step_index] - SCHEDULE_EPSILON_S:
            step_index += 1
        schedule.append(ScheduledPacket(offset_s, plan.steps[step_index]))
        index += 1
    return schedule
