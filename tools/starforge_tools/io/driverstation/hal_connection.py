import threading

from starforge_tools.io.driverstation.hal_messages import listed_op_modes
from starforge_tools.io.driverstation.websocket_client import WebSocketClient

HAL_WEBSOCKET_PORT = 3300
HAL_WEBSOCKET_PATH = "/wpilibws"
OP_MODES_TIMEOUT_S = 5.0


class HalConnection:
    """A connection to a sim's halsim_ws_server extension. A thread keeps reading what the robot
    sends, or the sim's send queue would fill, and remembers the OpModes it lists. Use it as a
    context manager."""

    def __init__(self, host: str):
        self.client = WebSocketClient(host, HAL_WEBSOCKET_PORT, HAL_WEBSOCKET_PATH)
        self.op_modes = ()
        self.op_modes_listed = threading.Event()
        self.reader = threading.Thread(target=self.read_until_closed, daemon=True)

    def __enter__(self) -> "HalConnection":
        self.reader.start()
        return self

    def __exit__(self, *exception) -> None:
        self.client.close()
        self.reader.join(OP_MODES_TIMEOUT_S)

    def send(self, message: str) -> None:
        self.client.send_text(message)

    def wait_for_op_modes(self) -> tuple:
        self.op_modes_listed.wait(OP_MODES_TIMEOUT_S)
        return self.op_modes

    def read_until_closed(self) -> None:
        try:
            while True:
                self.remember_op_modes(listed_op_modes(self.client.receive_text()))
        except (OSError, ValueError):
            return

    def remember_op_modes(self, op_modes) -> None:
        if op_modes:
            self.op_modes = op_modes
            self.op_modes_listed.set()
