from dataclasses import dataclass

from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.robotsim.sim_settings import SimSettings


@dataclass(frozen=True)
class SimCheckConfig:
    """A robot's starforge-sim.toml: sim settings, named DS plans, sim-check stages, and the plan
    replay-check records when it is not given a log."""

    settings: SimSettings
    plans: dict
    stages: tuple
    replay_plan: str = ""

    def plan(self, name: str) -> DsPlan:
        if name not in self.plans:
            raise ValueError(f"no plan {name!r}; the config has {', '.join(self.plans) or 'none'}")
        return self.plans[name]
