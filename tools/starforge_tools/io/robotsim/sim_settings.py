from dataclasses import dataclass

from starforge_tools.io.driverstation.alliance_station import DEFAULT_ALLIANCE_STATION
from starforge_tools.io.driverstation.packet_schedule import DEFAULT_PACKET_PERIOD_S

DEFAULT_STARTUP_TIMEOUT_S = 90.0
DEFAULT_REPLAY_TIMEOUT_S = 120.0
DEFAULT_HOST = "127.0.0.1"


@dataclass(frozen=True)
class SimSettings:
    """How the sim is run and driven: the [sim] table of a robot's starforge-sim.toml."""

    java_home: str = ""
    startup_timeout_s: float = DEFAULT_STARTUP_TIMEOUT_S
    replay_timeout_s: float = DEFAULT_REPLAY_TIMEOUT_S
    packet_period_s: float = DEFAULT_PACKET_PERIOD_S
    alliance_station: str = DEFAULT_ALLIANCE_STATION
    host: str = DEFAULT_HOST
