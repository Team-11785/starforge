#!/usr/bin/env python3
"""Health report for robot .wpilog files: loop overruns, per-stage loop time, brownouts, battery,
CAN bus utilization and motor temperatures.

Usage: check_health.py LOG.wpilog [LOG.wpilog ...]
Exit code 1 when any threshold below is breached, 0 otherwise. Needs nothing but Python 3.
"""
import math
import os
import re
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "common"))
from wpilog import numeric_series, read_wpilog  # noqa: E402

LOOP_PERIOD_MS = 20.0
MAX_OVERRUN_FRACTION = 0.02
MAX_TOTAL_LOOP_P95_MS = 15.0
MIN_BATTERY_VOLTS = 7.0
MAX_CAN_UTILIZATION_FRACTION = 0.80
MAX_MOTOR_TEMP_CELSIUS = 80.0

FULL_CYCLE_KEY = "RealOutputs/LoggedRobot/FullCycleMS"
LOOP_STAGE_PATTERN = re.compile(r"^RealOutputs/LoopTime/(\w+)Ms$")
TOTAL_STAGE = "Total"
BROWNOUT_KEY = "SystemStats/BrownedOut"
BATTERY_KEY = "SystemStats/BatteryVoltage"
CAN_UTILIZATION_KEY = "SystemStats/CANBus/Utilization"
MOTOR_TEMP_PATTERN = re.compile(r"^Drive/(Module\d+)/(Drive|Turn)TempCelsius$")


def values_of(log, name):
    return [value for _, value in numeric_series(log, name)]


def percentile(sorted_values, fraction):
    index = max(0, math.ceil(fraction * len(sorted_values)) - 1)
    return sorted_values[index]


def describe_stage(name, values):
    ordered = sorted(values)
    return (
        f"  {name:<16} p50 {percentile(ordered, 0.5):6.2f}  p95 {percentile(ordered, 0.95):6.2f}"
        f"  max {ordered[-1]:6.2f} ms"
    )


def check_overruns(log, problems):
    cycles = values_of(log, FULL_CYCLE_KEY)
    if not cycles:
        print("loop overruns: no data")
        return
    overruns = [cycle for cycle in cycles if cycle > LOOP_PERIOD_MS]
    worst = max(cycles)
    print(f"loop overruns: {len(overruns)} of {len(cycles)} cycles over {LOOP_PERIOD_MS:g} ms, worst {worst:.2f} ms")
    if len(overruns) > MAX_OVERRUN_FRACTION * len(cycles):
        problems.append(f"more than {MAX_OVERRUN_FRACTION:.0%} of loops overran")


def check_stage_times(log, problems):
    print("loop stage times:")
    found = False
    for name in sorted(log):
        match = LOOP_STAGE_PATTERN.match(name)
        values = values_of(log, name) if match else []
        if not values:
            continue
        found = True
        print(describe_stage(match.group(1), values))
        if match.group(1) == TOTAL_STAGE and percentile(sorted(values), 0.95) > MAX_TOTAL_LOOP_P95_MS:
            problems.append(f"total loop p95 above {MAX_TOTAL_LOOP_P95_MS:g} ms")
    if not found:
        print("  no LoopTime/ data")


def check_brownouts(log, problems):
    flags = values_of(log, BROWNOUT_KEY)
    browned_out = any(flags)
    print(f"brownouts: {'YES' if browned_out else 'none'}")
    if browned_out:
        problems.append("robot browned out")


def check_battery(log, problems):
    volts = values_of(log, BATTERY_KEY)
    if not volts:
        print("battery: no data")
        return
    print(f"battery: min {min(volts):.2f} V")
    if min(volts) < MIN_BATTERY_VOLTS:
        problems.append(f"battery below {MIN_BATTERY_VOLTS:g} V")


def check_can(log, problems):
    utilization = values_of(log, CAN_UTILIZATION_KEY)
    if not utilization:
        print("CAN utilization: no data")
        return
    print(f"CAN utilization: max {max(utilization):.0%}")
    if max(utilization) > MAX_CAN_UTILIZATION_FRACTION:
        problems.append(f"CAN utilization above {MAX_CAN_UTILIZATION_FRACTION:.0%}")


def check_temperatures(log, problems):
    print("motor temperature max (C):")
    found = False
    for name in sorted(log):
        match = MOTOR_TEMP_PATTERN.match(name)
        values = values_of(log, name) if match else []
        if not values:
            continue
        found = True
        hottest = max(values)
        print(f"  {match.group(1)} {match.group(2).lower():<5} {hottest:5.1f}")
        if hottest > MAX_MOTOR_TEMP_CELSIUS:
            problems.append(f"{match.group(1)} {match.group(2).lower()} motor above {MAX_MOTOR_TEMP_CELSIUS:g} C")
    if not found:
        print("  no data")


def check_log(path):
    print(f"== {path}")
    log = read_wpilog(path)
    problems = []
    check_overruns(log, problems)
    check_stage_times(log, problems)
    check_brownouts(log, problems)
    check_battery(log, problems)
    check_can(log, problems)
    check_temperatures(log, problems)
    for problem in problems:
        print(f"BREACH: {problem}")
    return problems


def main(paths):
    all_problems = [problem for path in paths for problem in check_log(path)]
    print("FAIL: thresholds breached" if all_problems else "PASS: all within thresholds")
    return 1 if all_problems else 0


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    sys.exit(main(sys.argv[1:]))
