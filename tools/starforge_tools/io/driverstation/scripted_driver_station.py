import time
from dataclasses import dataclass, field
from typing import Callable, Optional

from starforge_tools.io.driverstation.alliance_station import DEFAULT_ALLIANCE_STATION, alliance_station_name
from starforge_tools.io.driverstation.ds_mode import DsMode
from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.hal_messages import step_messages
from starforge_tools.io.driverstation.op_mode import OpMode
from starforge_tools.io.driverstation.plan_step import PlanStep
from starforge_tools.io.driverstation.update_schedule import DEFAULT_UPDATE_PERIOD_S, update_schedule

DISABLED_STEP = PlanStep(0.0, DsMode.DISABLED)


@dataclass
class ScriptedDriverStation:
    """Plays a DsPlan to WPILib's halsim_ws_server extension, and always leaves the robot disabled:
    the sim holds the last state it was sent. The clock, sleep and send are injected so tests can run
    a plan on a fake, late clock."""

    send: Callable[[str], None]
    alliance_station: str = DEFAULT_ALLIANCE_STATION
    period_s: float = DEFAULT_UPDATE_PERIOD_S
    clock: Callable[[], float] = time.monotonic
    sleep: Callable[[float], None] = time.sleep
    sent: int = field(default=0, init=False)

    def play(self, plan: DsPlan, op_mode: Optional[OpMode] = None) -> int:
        station = alliance_station_name(self.alliance_station)
        start = self.clock()
        try:
            for scheduled in update_schedule(plan, self.period_s):
                self.sleep(max(0.0, start + scheduled.offset_s - self.clock()))
                self.send_step(scheduled.step, station, op_mode)
                self.sent += 1
        finally:
            self.send_step(DISABLED_STEP, station, None)
        return self.sent

    def send_step(self, step: PlanStep, station: str, op_mode: Optional[OpMode]) -> None:
        for message in step_messages(step, station, op_mode):
            self.send(message)
