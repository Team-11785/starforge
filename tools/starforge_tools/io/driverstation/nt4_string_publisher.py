import base64
import json
import os
import socket
import time

from starforge_tools.io.driverstation.msgpack_encoding import pack_array
from starforge_tools.io.driverstation.websocket_frames import BINARY_OPCODE, CLOSE_OPCODE, TEXT_OPCODE, client_frame

NT4_PORT = 5810
CLIENT_NAME = "starforge-ds"
SUBPROTOCOLS = "v4.1.networktables.first.wpi.edu, networktables.first.wpi.edu"
STRING_TYPE_ID = 4
PUBLISHER_ID = 1
WEBSOCKET_KEY_BYTES = 16
CONNECT_TIMEOUT_S = 5.0
HANDSHAKE_END = b"\r\n\r\n"
SWITCHING_PROTOCOLS = b" 101 "
RESPONSE_CHUNK = 4096
NANOSECONDS_PER_MICROSECOND = 1000


def handshake_request(host: str) -> bytes:
    key = base64.b64encode(os.urandom(WEBSOCKET_KEY_BYTES)).decode()
    lines = [
        f"GET /nt/{CLIENT_NAME} HTTP/1.1",
        f"Host: {host}:{NT4_PORT}",
        "Upgrade: websocket",
        "Connection: Upgrade",
        f"Sec-WebSocket-Key: {key}",
        "Sec-WebSocket-Version: 13",
        f"Sec-WebSocket-Protocol: {SUBPROTOCOLS}",
    ]
    return ("\r\n".join(lines) + "\r\n\r\n").encode()


def publish_message(topic: str) -> bytes:
    message = {"method": "publish", "params": {"name": topic, "pubuid": PUBLISHER_ID, "type": "string", "properties": {}}}
    return json.dumps([message]).encode()


def value_message(value: str, timestamp_us: int) -> bytes:
    return pack_array([PUBLISHER_ID, timestamp_us, STRING_TYPE_ID, value])


class Nt4StringPublisher:
    """Publishes one string topic over NetworkTables 4 with nothing but the standard library: the
    sim's dashboard chooser reads its selection from such a topic. Use it as a context manager;
    the topic stays published until it closes."""

    def __init__(self, host: str, topic: str):
        self.host = host
        self.topic = topic
        self.connection = None

    def __enter__(self) -> "Nt4StringPublisher":
        self.connection = socket.create_connection((self.host, NT4_PORT), CONNECT_TIMEOUT_S)
        self.connection.sendall(handshake_request(self.host))
        self.expect_switching_protocols()
        self.connection.sendall(client_frame(TEXT_OPCODE, publish_message(self.topic)))
        return self

    def set(self, value: str) -> None:
        timestamp_us = time.monotonic_ns() // NANOSECONDS_PER_MICROSECOND
        self.connection.sendall(client_frame(BINARY_OPCODE, value_message(value, timestamp_us)))

    def __exit__(self, *exception) -> None:
        self.connection.sendall(client_frame(CLOSE_OPCODE, b""))
        self.connection.close()

    def expect_switching_protocols(self) -> None:
        response = b""
        while HANDSHAKE_END not in response:
            chunk = self.connection.recv(RESPONSE_CHUNK)
            if not chunk:
                break
            response += chunk
        if SWITCHING_PROTOCOLS not in response.split(b"\r\n", 1)[0]:
            raise OSError(f"NetworkTables refused the connection: {response[:80]!r}")
