from dataclasses import fields

from starforge_tools.cli.simcheck.check_stage import CheckStage
from starforge_tools.cli.simcheck.config_file import read_config_file
from starforge_tools.cli.simcheck.criterion_parsing import parse_criterion
from starforge_tools.cli.simcheck.plan_parsing import parse_plan
from starforge_tools.cli.simcheck.sim_check_config import SimCheckConfig
from starforge_tools.io.robotsim.sim_settings import SimSettings

DEFAULT_CONFIG_PATH = "tools/starforge-sim.toml"


def parse_stage(table: dict) -> CheckStage:
    return CheckStage(
        table["name"],
        table["plan"],
        tuple(table.get("step_tests", ())),
        tuple(parse_criterion(criterion) for criterion in table.get("criteria", ())),
        bool(table.get("replay", False)),
    )


def parse_settings(table: dict) -> SimSettings:
    known = {field.name for field in fields(SimSettings)}
    unknown = sorted(set(table) - known)
    if unknown:
        raise ValueError(f"unknown [sim] settings {', '.join(unknown)}; use {', '.join(sorted(known))}")
    return SimSettings(**table)


def parse_config(document: dict) -> SimCheckConfig:
    plans = {name: parse_plan(name, table) for name, table in document.get("plans", {}).items()}
    config = SimCheckConfig(
        parse_settings(document.get("sim", {})),
        plans,
        tuple(parse_stage(stage) for stage in document.get("stages", ())),
        document.get("replay", {}).get("plan", ""),
    )
    for stage in config.stages:
        config.plan(stage.plan)
    return config


def load_sim_check_config(path: str) -> SimCheckConfig:
    return parse_config(read_config_file(path))
