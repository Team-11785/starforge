import socket
import subprocess
import threading
import unittest

from starforge_tools.cli.main import build_parser
from starforge_tools.cli.operator_relay_command import DEFAULT_LISTEN_PORT, chosen_robot_host
from starforge_tools.io.relay.adb_reverse import adb_reverse_command, run_adb_reverse
from starforge_tools.io.relay.robot_address import robot_host
from starforge_tools.io.relay.tcp_relay import TcpRelay

LOCALHOST = "127.0.0.1"
ANY_PORT = 0
TIMEOUT_S = 3.0
GREETING = b"robot says hi"


class FakeRobot:
    """A TCP server that greets each client, then echoes what it gets back in upper case."""

    def __init__(self):
        self.server = socket.create_server((LOCALHOST, ANY_PORT))
        self.port = self.server.getsockname()[1]
        self.received = []
        threading.Thread(target=self.serve, daemon=True).start()

    def serve(self):
        while True:
            try:
                connection, _ = self.server.accept()
            except OSError:
                return
            threading.Thread(target=self.answer, args=(connection,), daemon=True).start()

    def answer(self, connection):
        connection.sendall(GREETING)
        while data := connection.recv(1024):
            self.received.append(data)
            connection.sendall(data.upper())
        connection.close()

    def close(self):
        self.server.close()


def closed_port():
    with socket.socket() as probe:
        probe.bind((LOCALHOST, ANY_PORT))
        return probe.getsockname()[1]


def receive_exactly(connection, count):
    data = b""
    while len(data) < count:
        chunk = connection.recv(count - len(data))
        if not chunk:
            break
        data += chunk
    return data


class TcpRelayTest(unittest.TestCase):
    def setUp(self):
        self.robot = FakeRobot()
        self.relay = TcpRelay(LOCALHOST, ANY_PORT, LOCALHOST, self.robot.port, log=lambda text: None).start()

    def tearDown(self):
        self.relay.close()
        self.robot.close()

    def connect(self):
        return socket.create_connection((LOCALHOST, self.relay.port), TIMEOUT_S)

    def test_forwards_both_ways(self):
        with self.connect() as app:
            self.assertEqual(GREETING, receive_exactly(app, len(GREETING)))
            app.sendall(b"select c3")
            self.assertEqual(b"SELECT C3", receive_exactly(app, len(b"SELECT C3")))

    def test_binary_frames_pass_unchanged(self):
        frame = bytes(range(256))
        with self.connect() as app:
            receive_exactly(app, len(GREETING))
            app.sendall(frame)
            self.assertEqual(frame.upper(), receive_exactly(app, len(frame)))
        self.assertEqual(frame, b"".join(self.robot.received))

    def test_serves_several_apps_at_once(self):
        with self.connect() as first, self.connect() as second:
            self.assertEqual(GREETING, receive_exactly(first, len(GREETING)))
            self.assertEqual(GREETING, receive_exactly(second, len(GREETING)))

    def test_closes_the_app_when_the_robot_is_down(self):
        unreachable = TcpRelay(LOCALHOST, ANY_PORT, LOCALHOST, closed_port(), log=lambda text: None).start()
        try:
            with socket.create_connection((LOCALHOST, unreachable.port), TIMEOUT_S) as app:
                app.settimeout(TIMEOUT_S)
                self.assertEqual(b"", app.recv(1))
        finally:
            unreachable.close()


class RobotAddressTest(unittest.TestCase):
    def test_five_digit_team(self):
        self.assertEqual("10.117.85.2", robot_host(11785))

    def test_small_team(self):
        self.assertEqual("10.2.54.2", robot_host(254))
        self.assertEqual("10.0.1.2", robot_host(1))

    def test_refuses_nonsense(self):
        with self.assertRaises(ValueError):
            robot_host(0)


class AdbReverseTest(unittest.TestCase):
    def test_command(self):
        self.assertEqual(["adb", "reverse", "tcp:5810", "tcp:5811"], adb_reverse_command(5810, 5811))

    def test_reports_adb_errors(self):
        def failing(command, **kwargs):
            return subprocess.CompletedProcess(command, 1, "", "error: no devices/emulators found")

        self.assertEqual("error: no devices/emulators found", run_adb_reverse(5810, 5811, "adb", run=failing))

    def test_success_is_quiet(self):
        def succeeding(command, **kwargs):
            return subprocess.CompletedProcess(command, 0, "5810\n", "")

        self.assertEqual("", run_adb_reverse(5810, 5811, "adb", run=succeeding))


class OperatorRelayArgumentsTest(unittest.TestCase):
    def parse(self, *argv):
        return build_parser().parse_args(["operator-relay", *argv])

    def test_defaults_to_the_sim(self):
        args = self.parse()
        self.assertEqual("localhost", chosen_robot_host(args))
        self.assertEqual(DEFAULT_LISTEN_PORT, args.port)
        self.assertEqual(5810, args.robot_port)

    def test_team_picks_the_field_address(self):
        self.assertEqual("10.117.85.2", chosen_robot_host(self.parse("--team", "11785")))

    def test_robot_host_wins(self):
        self.assertEqual("172.22.11.2", chosen_robot_host(self.parse("--robot-host", "172.22.11.2")))

    def test_team_and_host_together_is_an_error(self):
        with self.assertRaises(SystemExit):
            self.parse("--team", "1", "--robot-host", "x")


if __name__ == "__main__":
    unittest.main()
