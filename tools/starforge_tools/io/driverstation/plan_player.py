from typing import Optional

from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.hal_connection import HalConnection
from starforge_tools.io.driverstation.op_mode import OpMode, op_mode_named
from starforge_tools.io.driverstation.scripted_driver_station import ScriptedDriverStation
from starforge_tools.io.robotsim.sim_settings import SimSettings


def picked_op_mode(plan: DsPlan, connection: HalConnection) -> Optional[OpMode]:
    if plan.op_mode is None:
        return None
    return op_mode_named(connection.wait_for_op_modes(), plan.op_mode)


def play_plan(plan: DsPlan, settings: SimSettings) -> int:
    """Picks the plan's OpMode, then plays its steps over the HAL WebSocket. Returns updates sent."""
    with HalConnection(settings.host) as connection:
        driver_station = ScriptedDriverStation(connection.send, settings.alliance_station, settings.update_period_s)
        return driver_station.play(plan, picked_op_mode(plan, connection))
