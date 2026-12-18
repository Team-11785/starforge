import socket
import time
from dataclasses import dataclass, field
from typing import Callable

from starforge_tools.io.driverstation.alliance_station import DEFAULT_ALLIANCE_STATION, alliance_station_byte
from starforge_tools.io.driverstation.ds_packet import ds_packet
from starforge_tools.io.driverstation.ds_plan import DsPlan
from starforge_tools.io.driverstation.packet_schedule import DEFAULT_PACKET_PERIOD_S, packet_schedule

DS_SOCKET_PORT = 1110


def udp_sender(host: str) -> Callable[[bytes], None]:
    sender = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

    def send(packet: bytes) -> None:
        sender.sendto(packet, (host, DS_SOCKET_PORT))

    return send


@dataclass
class ScriptedDriverStation:
    """Plays a DsPlan to WPILib's halsim_ds_socket extension. The clock, sleep and send are
    injected so tests can run a plan on a fake, late clock."""

    send: Callable[[bytes], None]
    alliance_station: str = DEFAULT_ALLIANCE_STATION
    period_s: float = DEFAULT_PACKET_PERIOD_S
    clock: Callable[[], float] = time.monotonic
    sleep: Callable[[float], None] = time.sleep
    sent: int = field(default=0, init=False)

    def play(self, plan: DsPlan) -> int:
        station = alliance_station_byte(self.alliance_station)
        start = self.clock()
        for scheduled in packet_schedule(plan, self.period_s):
            self.sleep(max(0.0, start + scheduled.offset_s - self.clock()))
            self.send(ds_packet(self.sent, scheduled.step.mode.control_byte, station, scheduled.step.joysticks))
            self.sent += 1
        return self.sent
