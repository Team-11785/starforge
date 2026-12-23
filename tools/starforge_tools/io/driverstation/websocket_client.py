import base64
import os
import socket
import threading

from starforge_tools.io.driverstation.websocket_frames import (
    CLOSE_OPCODE,
    CONTINUATION_OPCODE,
    PING_OPCODE,
    PONG_OPCODE,
    TEXT_OPCODE,
    client_frame,
    read_frame,
)

WEBSOCKET_KEY_BYTES = 16
CONNECT_TIMEOUT_S = 5.0
SWITCHING_PROTOCOLS = b" 101 "
HEADER_END = (b"\r\n", b"")


def handshake_request(host: str, port: int, path: str) -> bytes:
    key = base64.b64encode(os.urandom(WEBSOCKET_KEY_BYTES)).decode()
    lines = [
        f"GET {path} HTTP/1.1",
        f"Host: {host}:{port}",
        "Upgrade: websocket",
        "Connection: Upgrade",
        f"Sec-WebSocket-Key: {key}",
        "Sec-WebSocket-Version: 13",
    ]
    return ("\r\n".join(lines) + "\r\n\r\n").encode()


class WebSocketClient:
    """A text WebSocket client on nothing but the standard library. One thread may send while
    another receives."""

    def __init__(self, host: str, port: int, path: str):
        self.connection = socket.create_connection((host, port), CONNECT_TIMEOUT_S)
        self.stream = self.connection.makefile("rb")
        self.send_lock = threading.Lock()
        self.connection.sendall(handshake_request(host, port, path))
        self.expect_switching_protocols()
        self.connection.settimeout(None)

    def expect_switching_protocols(self) -> None:
        status = self.stream.readline()
        if SWITCHING_PROTOCOLS not in status:
            raise OSError(f"the server refused the WebSocket: {status!r}")
        while self.stream.readline() not in HEADER_END:
            pass

    def send_text(self, text: str) -> None:
        self.send_frame(TEXT_OPCODE, text.encode())

    def send_frame(self, opcode: int, payload: bytes) -> None:
        with self.send_lock:
            self.connection.sendall(client_frame(opcode, payload))

    def read_exactly(self, count: int) -> bytes:
        data = self.stream.read(count)
        if len(data) < count:
            raise ConnectionError("the server closed the WebSocket")
        return data

    def receive_text(self) -> str:
        """Blocks for the next whole text message, answering pings on the way."""
        parts = []
        while True:
            final, opcode, payload = read_frame(self.read_exactly)
            if opcode == CLOSE_OPCODE:
                raise ConnectionError("the server closed the WebSocket")
            if opcode == PING_OPCODE:
                self.send_frame(PONG_OPCODE, payload)
            if opcode in (TEXT_OPCODE, CONTINUATION_OPCODE):
                parts.append(payload)
                if final:
                    return b"".join(parts).decode()

    def close(self) -> None:
        """Shutting down first wakes a thread blocked in receive_text."""
        try:
            self.send_frame(CLOSE_OPCODE, b"")
            self.connection.shutdown(socket.SHUT_RDWR)
        except OSError:
            pass
        self.connection.close()
