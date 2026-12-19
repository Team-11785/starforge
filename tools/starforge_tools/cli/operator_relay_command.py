import time

from starforge_tools.cli.command import Command
from starforge_tools.io.relay.adb_reverse import find_adb, run_adb_reverse
from starforge_tools.io.relay.robot_address import NT4_PORT, SIM_HOST, robot_host
from starforge_tools.io.relay.tcp_relay import TcpRelay

DEFAULT_LISTEN_PORT = 5811
LISTEN_HOST = "127.0.0.1"
IDLE_SLEEP_S = 1.0
NO_ADB_MESSAGE = "adb not on PATH: run `adb reverse tcp:{device} tcp:{laptop}` yourself"


def flushed_print(text: str) -> None:
    print(text, flush=True)


def chosen_robot_host(args) -> str:
    if args.robot_host:
        return args.robot_host
    if args.team:
        return robot_host(args.team)
    return SIM_HOST


def set_up_adb_reverse(args, log=flushed_print) -> None:
    adb = find_adb()
    if adb is None:
        log(NO_ADB_MESSAGE.format(device=args.device_port, laptop=args.port))
        return
    problem = run_adb_reverse(args.device_port, args.port, adb)
    if problem:
        log(f"adb reverse failed (is the pad plugged in with USB debugging on?): {problem}")
    else:
        log(f"adb reverse: the pad's localhost:{args.device_port} -> laptop :{args.port}")


class OperatorRelayCommand(Command):
    name = "operator-relay"
    help = "forward the operator app (USB, adb reverse) to the robot's NetworkTables server"

    def configure(self, parser):
        target = parser.add_mutually_exclusive_group()
        target.add_argument("--team", type=int, help="team number: the robot is at 10.TE.AM.2")
        target.add_argument("--robot-host", help=f"robot address (default {SIM_HOST}, the sim)")
        parser.add_argument("--port", type=int, default=DEFAULT_LISTEN_PORT,
                            help=f"laptop port the relay listens on (default {DEFAULT_LISTEN_PORT})")
        parser.add_argument("--robot-port", type=int, default=NT4_PORT,
                            help=f"robot NetworkTables port (default {NT4_PORT})")
        parser.add_argument("--device-port", type=int, default=NT4_PORT,
                            help=f"port the app connects to on the pad (default {NT4_PORT})")
        parser.add_argument("--no-adb", action="store_true", help="do not run adb reverse")

    def run(self, args):
        if not args.no_adb:
            set_up_adb_reverse(args)
        with TcpRelay(LISTEN_HOST, args.port, chosen_robot_host(args), args.robot_port, flushed_print) as relay:
            print(f"relaying laptop :{relay.port} -> robot {relay.robot_text()}; Ctrl+C to stop", flush=True)
            wait_for_interrupt()
        return 0


def wait_for_interrupt() -> None:
    try:
        while True:
            time.sleep(IDLE_SLEEP_S)
    except KeyboardInterrupt:
        pass
