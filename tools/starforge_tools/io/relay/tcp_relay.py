import socket
import threading

from starforge_tools.io.relay.byte_pipe import close_quietly, pipe_both_ways

CONNECT_TIMEOUT_S = 3.0
ACCEPT_POLL_S = 0.2
LISTEN_BACKLOG = 8


class TcpRelay:
    """Forwards every connection on a laptop port to the robot's port, bytes unchanged. NT4 is a
    WebSocket over TCP, so the operator app's WebSocket passes straight through to the robot."""

    def __init__(self, listen_host: str, listen_port: int, robot_host: str, robot_port: int, log=print):
        self.robot_address = (robot_host, robot_port)
        self.log = log
        self.server = socket.create_server((listen_host, listen_port), backlog=LISTEN_BACKLOG, reuse_port=False)
        self.server.settimeout(ACCEPT_POLL_S)
        self.stopping = threading.Event()
        self.thread = None

    @property
    def port(self) -> int:
        return self.server.getsockname()[1]

    def start(self) -> "TcpRelay":
        self.thread = threading.Thread(target=self.serve_forever, daemon=True)
        self.thread.start()
        return self

    def serve_forever(self) -> None:
        while not self.stopping.is_set():
            try:
                client, address = self.server.accept()
            except socket.timeout:
                continue
            except OSError:
                return
            self.forward(client, address)

    def forward(self, client: socket.socket, address) -> None:
        try:
            robot = socket.create_connection(self.robot_address, CONNECT_TIMEOUT_S)
        except OSError as error:
            self.log(f"app {address[0]}:{address[1]} connected, robot {self.robot_text()} unreachable: {error}")
            close_quietly(client)
            return
        robot.settimeout(None)
        self.log(f"app {address[0]}:{address[1]} <-> robot {self.robot_text()}")
        pipe_both_ways(client, robot)

    def robot_text(self) -> str:
        return f"{self.robot_address[0]}:{self.robot_address[1]}"

    def close(self) -> None:
        self.stopping.set()
        self.server.close()
        if self.thread is not None:
            self.thread.join()

    def __enter__(self) -> "TcpRelay":
        return self.start()

    def __exit__(self, *exception) -> None:
        self.close()
