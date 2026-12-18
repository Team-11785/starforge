from contextlib import nullcontext

from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.nt4_string_publisher import Nt4StringPublisher
from starforge_tools.io.driverstation.scripted_driver_station import ScriptedDriverStation, udp_sender
from starforge_tools.io.robotsim.sim_settings import SimSettings


def chooser_publisher(plan: DsPlan, host: str):
    if plan.chooser is None:
        return nullcontext()
    return Nt4StringPublisher(host, plan.chooser.topic)


def play_plan(plan: DsPlan, settings: SimSettings) -> int:
    """Picks the plan's chooser option over NetworkTables, then plays its steps over the DS
    socket; the chooser topic stays published until the plan ends. Returns packets sent."""
    driver_station = ScriptedDriverStation(udp_sender(settings.host), settings.alliance_station, settings.packet_period_s)
    with chooser_publisher(plan, settings.host) as publisher:
        if publisher is not None:
            publisher.set(plan.chooser.option)
        return driver_station.play(plan)
